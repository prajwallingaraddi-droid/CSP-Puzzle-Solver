package csp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * Backtracking search with constraint propagation.
 *
 * <ul>
 *   <li><b>AC-3</b>: before searching, remove values with no support in a binary constraint.</li>
 *   <li><b>Forward checking</b>: after each assignment, prune neighbouring domains and fail early.</li>
 *   <li><b>MRV</b>: branch on the unassigned variable with the fewest remaining values.</li>
 * </ul>
 */
public final class Solver {

    /** Which techniques are enabled. */
    public record Config(boolean forwardChecking, boolean mrv, boolean ac3) {
        public static Config everything() {
            return new Config(true, true, true);
        }
    }

    /** Counters describing the most recent {@link #solve} call. */
    public static final class Stats {
        public long nodes;          // values tentatively assigned
        public long backtracks;     // dead ends
        public long valuesPruned;   // domain values removed by forward checking
        public long elapsedNanos;   // wall-clock time

        public double elapsedMillis() {
            return elapsedNanos / 1_000_000.0;
        }
    }

    private record Arc<V>(String xi, String xj, Constraint<V> constraint) {
    }

    private final Config config;
    private Stats stats = new Stats();

    public Solver(Config config) {
        this.config = config;
    }

    public Solver() {
        this(Config.everything());
    }

    public Stats stats() {
        return stats;
    }

    /** Returns one solution, or {@code null} if the problem is unsatisfiable. */
    public <V> Map<String, V> solve(CSP<V> csp) {
        stats = new Stats();
        long start = System.nanoTime();
        try {
            Map<String, LinkedHashSet<V>> domains = csp.copyDomains();
            for (LinkedHashSet<V> d : domains.values()) {
                if (d.isEmpty()) {
                    return null;
                }
            }
            if (config.ac3() && !ac3(csp, domains)) {
                return null;
            }
            return search(csp, new HashMap<>(), domains);
        } finally {
            stats.elapsedNanos = System.nanoTime() - start;
        }
    }

    // ------------------------------------------------------------------ search

    private <V> Map<String, V> search(CSP<V> csp, Map<String, V> assign,
                                      Map<String, LinkedHashSet<V>> domains) {
        if (csp.isComplete(assign)) {
            return new HashMap<>(assign);
        }

        String var = selectVariable(csp, assign, domains);

        for (V value : new ArrayList<>(domains.get(var))) {
            stats.nodes++;
            assign.put(var, value);

            if (csp.consistentFor(var, assign)) {
                Map<String, LinkedHashSet<V>> next = copy(domains);
                next.put(var, new LinkedHashSet<>(List.of(value)));

                if (!config.forwardChecking() || forwardCheck(csp, var, assign, next)) {
                    Map<String, V> result = search(csp, assign, next);
                    if (result != null) {
                        return result;
                    }
                }
            }
            assign.remove(var);
        }

        stats.backtracks++;
        return null;
    }

    private <V> String selectVariable(CSP<V> csp, Map<String, V> assign,
                                      Map<String, LinkedHashSet<V>> domains) {
        List<String> unassigned = new ArrayList<>();
        for (String v : csp.variables()) {
            if (!assign.containsKey(v)) {
                unassigned.add(v);
            }
        }
        if (!config.mrv()) {
            return unassigned.get(0);
        }

        String best = null;
        int bestSize = Integer.MAX_VALUE;
        int bestDegree = -1;
        for (String v : unassigned) {
            int size = domains.get(v).size();
            int degree = degree(csp, v, assign);
            if (size < bestSize || (size == bestSize && degree > bestDegree)) {
                best = v;
                bestSize = size;
                bestDegree = degree;
            }
        }
        return best;
    }

    /** Number of constraints on {@code var} that still touch unassigned variables. */
    private static <V> int degree(CSP<V> csp, String var, Map<String, V> assign) {
        int count = 0;
        for (Constraint<V> c : csp.constraintsOf(var)) {
            for (String u : c.scope()) {
                if (!u.equals(var) && !assign.containsKey(u)) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }

    /**
     * For each constraint with exactly one unassigned variable, keep only the values
     * that satisfy it. Returns false if any domain is wiped out.
     */
    private <V> boolean forwardCheck(CSP<V> csp, String var, Map<String, V> assign,
                                     Map<String, LinkedHashSet<V>> domains) {
        for (Constraint<V> c : csp.constraintsOf(var)) {
            List<String> unassigned = new ArrayList<>();
            for (String v : c.scope()) {
                if (!assign.containsKey(v)) {
                    unassigned.add(v);
                }
            }
            if (unassigned.size() != 1) {
                continue; // fully assigned (already checked) or too open to prune
            }

            String target = unassigned.get(0);
            Map<String, V> partial = new HashMap<>();
            for (String v : c.scope()) {
                if (assign.containsKey(v)) {
                    partial.put(v, assign.get(v));
                }
            }

            LinkedHashSet<V> current = domains.get(target);
            LinkedHashSet<V> kept = new LinkedHashSet<>();
            for (V value : current) {
                partial.put(target, value);
                if (c.holds(partial)) {
                    kept.add(value);
                }
            }

            stats.valuesPruned += current.size() - kept.size();
            if (kept.isEmpty()) {
                return false;
            }
            domains.put(target, kept);
        }
        return true;
    }

    // -------------------------------------------------------------- propagation

    /** AC-3 arc consistency over binary constraints. Mutates {@code domains}. */
    static <V> boolean ac3(CSP<V> csp, Map<String, LinkedHashSet<V>> domains) {
        Map<String, List<Constraint<V>>> neighbours = new HashMap<>();
        Deque<Arc<V>> queue = new ArrayDeque<>();

        for (Constraint<V> c : csp.binaryConstraints()) {
            String x = c.scope().get(0);
            String y = c.scope().get(1);
            neighbours.computeIfAbsent(x, k -> new ArrayList<>()).add(c);
            neighbours.computeIfAbsent(y, k -> new ArrayList<>()).add(c);
            queue.add(new Arc<>(x, y, c));
            queue.add(new Arc<>(y, x, c));
        }

        while (!queue.isEmpty()) {
            Arc<V> arc = queue.poll();
            if (revise(arc, domains)) {
                if (domains.get(arc.xi()).isEmpty()) {
                    return false;
                }
                for (Constraint<V> other : neighbours.getOrDefault(arc.xi(), List.of())) {
                    if (other == arc.constraint()) {
                        continue;
                    }
                    String xk = other.scope().get(0).equals(arc.xi())
                            ? other.scope().get(1)
                            : other.scope().get(0);
                    if (!xk.equals(arc.xj())) {
                        queue.add(new Arc<>(xk, arc.xi(), other));
                    }
                }
            }
        }
        return true;
    }

    /** Removes values of xi that have no supporting value in xj. */
    private static <V> boolean revise(Arc<V> arc, Map<String, LinkedHashSet<V>> domains) {
        boolean revised = false;
        LinkedHashSet<V> xiDomain = domains.get(arc.xi());
        LinkedHashSet<V> xjDomain = domains.get(arc.xj());

        Iterator<V> it = xiDomain.iterator();
        while (it.hasNext()) {
            V a = it.next();
            boolean supported = false;
            for (V b : xjDomain) {
                Map<String, V> pair = new HashMap<>();
                pair.put(arc.xi(), a);
                pair.put(arc.xj(), b);
                if (arc.constraint().holds(pair)) {
                    supported = true;
                    break;
                }
            }
            if (!supported) {
                it.remove();
                revised = true;
            }
        }
        return revised;
    }

    private static <V> Map<String, LinkedHashSet<V>> copy(Map<String, LinkedHashSet<V>> source) {
        Map<String, LinkedHashSet<V>> out = new HashMap<>(source.size());
        for (Map.Entry<String, LinkedHashSet<V>> e : source.entrySet()) {
            out.put(e.getKey(), new LinkedHashSet<>(e.getValue()));
        }
        return out;
    }
}
