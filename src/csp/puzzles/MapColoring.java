package csp.puzzles;

import csp.CSP;
import csp.Constraint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Map colouring as a constraint-satisfaction problem.
 *
 * <p>Variables: regions. Domains: the available colours.
 * Constraints: neighbouring regions must receive different colours.
 */
public final class MapColoring {

    public static final String AUSTRALIA = """
            WA: NT, SA
            NT: WA, SA, Q
            SA: WA, NT, Q, NSW, V
            Q: NT, SA, NSW
            NSW: Q, SA, V
            V: SA, NSW
            T:
            """;

    private MapColoring() {
    }

    /**
     * Parses lines of the form {@code Region: Neighbour, Neighbour}.
     * A region with no neighbours is written {@code Region:}.
     */
    public static Map<String, List<String>> parseAdjacency(String text) {
        Map<String, List<String>> adjacency = new LinkedHashMap<>();
        int lineNo = 0;
        for (String raw : text.split("\\R")) {
            lineNo++;
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            int colon = line.indexOf(':');
            if (colon < 0 || colon == 0) {
                throw new IllegalArgumentException("Line " + lineNo + ": expected 'Region: Neighbour, ...'.");
            }
            String name = line.substring(0, colon).trim();
            List<String> neighbours = adjacency.computeIfAbsent(name, k -> new ArrayList<>());
            for (String n : line.substring(colon + 1).split(",")) {
                if (!n.isBlank()) {
                    neighbours.add(n.trim());
                }
            }
        }
        return adjacency;
    }

    public static CSP<String> buildCsp(Map<String, List<String>> adjacency, List<String> colours) {
        List<String> palette = new ArrayList<>(new LinkedHashSet<>(colours));
        if (palette.isEmpty()) {
            throw new IllegalArgumentException("Select at least one colour.");
        }

        LinkedHashSet<String> regions = new LinkedHashSet<>(adjacency.keySet());
        adjacency.values().forEach(regions::addAll);

        List<Constraint<String>> constraints = new ArrayList<>();
        Set<String> edges = new LinkedHashSet<>();
        for (Map.Entry<String, List<String>> entry : adjacency.entrySet()) {
            String region = entry.getKey();
            for (String other : entry.getValue()) {
                if (other.equals(region)) {
                    throw new IllegalArgumentException(region + " cannot border itself.");
                }
                String a = region.compareTo(other) < 0 ? region : other;
                String b = region.compareTo(other) < 0 ? other : region;
                if (edges.add(a + "|" + b)) {
                    constraints.add(Constraint.notEqual(a, b));
                }
            }
        }

        Map<String, List<String>> domains = new HashMap<>();
        for (String region : regions) {
            domains.put(region, palette);
        }
        return new CSP<>(new ArrayList<>(regions), domains, constraints);
    }
}
