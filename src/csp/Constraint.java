package csp;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A rule that must hold over a fixed set of variables (its scope).
 *
 * <p>The solver only evaluates a constraint once every variable in its scope
 * has a value, except during forward checking where a single unassigned
 * variable is tested against each candidate value.
 */
public interface Constraint<V> {

    /** The variables this rule talks about. */
    List<String> scope();

    /** Evaluates the rule. The map is guaranteed to contain every scope variable. */
    boolean holds(Map<String, V> assignment);

    default String name() {
        return scope().toString();
    }

    /** Builds a constraint from a predicate over the scope's values. */
    static <V> Constraint<V> of(List<String> scope, Predicate<Map<String, V>> predicate, String name) {
        return new Predicated<>(List.copyOf(scope), predicate, name);
    }

    /** Binary constraint: the two variables must take different values. */
    static <V> Constraint<V> notEqual(String x, String y) {
        return Constraint.<V>of(List.of(x, y), a -> !a.get(x).equals(a.get(y)), x + " != " + y);
    }

    /** Default implementation backed by a {@link Predicate}. */
    record Predicated<V>(List<String> scope, Predicate<Map<String, V>> predicate, String name)
            implements Constraint<V> {

        @Override
        public boolean holds(Map<String, V> assignment) {
            Map<String, V> restricted = new HashMap<>();
            for (String v : scope) {
                restricted.put(v, assignment.get(v));
            }
            return predicate.test(restricted);
        }
    }
}
