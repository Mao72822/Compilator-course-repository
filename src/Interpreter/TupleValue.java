package Interpreter;

import java.util.ArrayList;
import java.util.List;

/** An ordered tuple with mutable values and optional element names. */
public final class TupleValue {

    private final List<String> names;    // null for an element without a name
    private final List<Object> values;

    /**
     * Creates a tuple backed by the supplied lists.
     * @param names the element names, using {@code null} for unnamed positions
     * @param values the element values, in the same order and with the same length as the names
     */
    public TupleValue(List<String> names, List<Object> values) {
        this.names = names;
        this.values = values;
    }

    /** {@return the number of tuple elements} */
    public int size() {
        return values.size();
    }

    /**
     * Looks up an element name.
     * @param index the one-based tuple position
     * @return the name, or {@code null} if unnamed
     */
    public String getName(int index) {
        return names.get(index - 1);
    }

    /**
     * Looks up an element value.
     * @param index the one-based tuple position
     * @return the stored value
     */
    public Object get(int index) {
        return values.get(index - 1);
    }

    /**
     * Replaces an element value.
     * @param index the one-based tuple position
     * @param value the new runtime value
     */
    public void set(int index, Object value) {
        values.set(index - 1, value);
    }

    /**
     * Finds the first occurrence of a name.
     * @param name the name to find, or {@code null} for an unnamed element
     * @return the one-based position, or zero when absent
     */
    public int indexOf(String name) {
        return names.indexOf(name) + 1;
    }

    /**
     * Exposes the tuple's backing list.
     * @return the stored values in tuple order
     */
    public List<Object> values() {
        return values;
    }

    /**
     * Copies the names and values of both tuples in order.
     * @param other the tuple to append
     * @return a new tuple sharing the original element values
     */
    public TupleValue concat(TupleValue other) {
        List<String> newNames = new ArrayList<>(names);
        newNames.addAll(other.names);
        List<Object> newValues = new ArrayList<>(values);
        newValues.addAll(other.values);
        return new TupleValue(newNames, newValues);
    }
}
