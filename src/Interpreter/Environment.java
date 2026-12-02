package Interpreter;

import java.util.HashMap;
import java.util.Map;

/** Stores runtime bindings for one lexical scope. */
public final class Environment {

    private final Environment parent;
    private final Map<String, Object> values = new HashMap<>();

    /**
     * Creates an empty scope.
     * @param parent the enclosing environment, or {@code null} for the outermost scope
     */
    public Environment(Environment parent) {
        this.parent = parent;
    }

    /**
     * Creates or replaces a binding in the current scope.
     * @param name the name to bind
     * @param value the runtime value
     */
    public void declare(String name, Object value) {
        values.put(name, value);
    }

    /**
     * Reads the nearest binding for a name.
     * @param name the name to resolve
     * @return the bound value
     * @throws IllegalStateException if the name is absent
     */
    public Object get(String name) {
        return find(name).values.get(name);
    }

    /**
     * Updates the nearest existing binding for a name.
     * @param name the name to resolve
     * @param value the new runtime value
     * @throws IllegalStateException if the name is absent
     */
    public void assign(String name, Object value) {
        find(name).values.put(name, value);
    }

    private Environment find(String name) {
        for (Environment env = this; env != null; env = env.parent) {
            if (env.values.containsKey(name)) {
                return env;
            }
        }
        throw new IllegalStateException("'" + name + "' is not declared");
    }
}
