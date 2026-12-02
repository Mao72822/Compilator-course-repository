package Interpreter;

import java.util.ArrayList;
import java.util.List;

public final class TupleValue {

    private final List<String> names;    // null for an element without a name
    private final List<Object> values;

    public TupleValue(List<String> names, List<Object> values) {
        this.names = names;
        this.values = values;
    }

    public int size() {
        return values.size();
    }

    public String getName(int index) {
        return names.get(index - 1);
    }

    public Object get(int index) {
        return values.get(index - 1);
    }

    public void set(int index, Object value) {
        values.set(index - 1, value);
    }

    public int indexOf(String name) {
        return names.indexOf(name) + 1;
    }

    public List<Object> values() {
        return values;
    }

    public TupleValue concat(TupleValue other) {
        List<String> newNames = new ArrayList<>(names);
        newNames.addAll(other.names);
        List<Object> newValues = new ArrayList<>(values);
        newValues.addAll(other.values);
        return new TupleValue(newNames, newValues);
    }
}
