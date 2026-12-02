package Interpreter;

import java.util.HashMap;
import java.util.Map;

public final class Environment {

    private final Environment parent;
    private final Map<String, Object> values = new HashMap<>();

    public Environment(Environment parent) {
        this.parent = parent;
    }

    public void declare(String name, Object value) {
        values.put(name, value);
    }

    public Object get(String name) {
        return find(name).values.get(name);
    }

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
