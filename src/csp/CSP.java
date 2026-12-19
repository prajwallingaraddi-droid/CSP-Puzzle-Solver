package csp;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * A constraint-satisfaction problem.
 *
 * @param <V> the type of value a variable can take (Integer for Sudoku, String for colours)
 */
public final class CSP<V> {

    private final List<String> variables;
    private final Map<String, LinkedHashSet<V>> domains = new HashMap<>();
    private final List<Constraint<V>> constraints;
    private final Map<String, List<Constraint<V>>> constraintsOf = new HashMap<>();

    public CSP(List<String> variables,
               Map<String, ? extends Collection<V>> domains,
               List<Constraint<V>> constraints) {
        if (new HashSet<>(variables).size() != variables.size()) {
            throw new IllegalArgumentException("Variables must be unique.");
        }
        this.variables = List.copyOf(variables);

        for (String v : this.variables) {
            Collection<V> values = domains.get(v);
            if (values == null || values.isEmpty()) {
                throw new IllegalArgumentException("Variable " + v + " has no domain values.");
            }
            this.domains.put(v, new LinkedHashSet<>(values));
            constraintsOf.put(v, new ArrayList<>());
        }

        this.constraints = List.copyOf(constraints);
        for (Constraint<V> c : this.constraints) {
            for (String v : c.scope()) {
                List<Constraint<V>> list = constraintsOf.get(v);
                if (list == null) {
                    throw new IllegalArgumentException(c.name() + " refers to unknown variable " + v);
                }
                list.add(c);
            }
        }

        // Unary constraints only restrict one variable, so apply them once up front.
        for (Constraint<V> c : this.constraints) {
            if (c.scope().size() == 1) {
                String v = c.scope().get(0);
                this.domains.get(v).removeIf(value -> !c.holds(Map.of(v, value)));
            }
        }
    }

    public List<String> variables() {
        return variables;
    }

    public List<Constraint<V>> constraints() {
        return constraints;
    }

    public List<Constraint<V>> constraintsOf(String variable) {
        return constraintsOf.get(variable);
    }

    public List<Constraint<V>> binaryConstraints() {
        List<Constraint<V>> result = new ArrayList<>();
        for (Constraint<V> c : constraints) {
            if (c.scope().size() == 2) {
                result.add(c);
            }
        }
        return result;
    }

    /** A deep copy of the current domains, safe for the solver to mutate. */
    public Map<String, LinkedHashSet<V>> copyDomains() {
        Map<String, LinkedHashSet<V>> copy = new HashMap<>();
        domains.forEach((k, v) -> copy.put(k, new LinkedHashSet<>(v)));
        return copy;
    }

    public boolean isComplete(Map<String, V> assignment) {
        return assignment.size() == variables.size();
    }

    /** Checks only the constraints on {@code variable} whose scopes are fully assigned. */
    public boolean consistentFor(String variable, Map<String, V> assignment) {
        for (Constraint<V> c : constraintsOf.get(variable)) {
            boolean complete = true;
            for (String v : c.scope()) {
                if (!assignment.containsKey(v)) {
                    complete = false;
                    break;
                }
            }
            if (complete && !c.holds(assignment)) {
                return false;
            }
        }
        return true;
    }

    /** Full verification: every variable has a legal value and every constraint holds. */
    public boolean isSolution(Map<String, V> assignment) {
        if (!isComplete(assignment)) {
            return false;
        }
        for (String v : variables) {
            if (!assignment.containsKey(v) || !domains.get(v).contains(assignment.get(v))) {
                return false;
            }
        }
        for (Constraint<V> c : constraints) {
            if (!c.holds(assignment)) {
                return false;
            }
        }
        return true;
    }
}
