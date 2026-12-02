package Interpreter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A mutable array with one-based integer indices and optional gaps. */
public final class ArrayValue {

    private final TreeMap<Long, Object> elements = new TreeMap<>();

    /** Creates an empty array. */
    public ArrayValue() {
    }

    /**
     * Creates a densely indexed array.
     * @param values the values to store at consecutive indices starting at one
     */
    public ArrayValue(List<Object> values) {
        long key = 1;
        for (Object value : values) {
            elements.put(key, value);
            key++;
        }
    }

    /**
     * Checks whether an index is present.
     * @param index the array index
     * @return whether the index is present
     */
    public boolean has(long index) {
        return elements.containsKey(index);
    }

    /**
     * Looks up an element.
     * @param index the array index
     * @return the stored value, or {@code null} if the index is absent
     */
    public Object get(long index) {
        return elements.get(index);
    }

    /**
     * Stores a value at an index, adding the index if needed.
     * @param index the array index
     * @param value the value to store
     */
    public void set(long index, Object value) {
        elements.put(index, value);
    }

    /**
     * Exposes the stored values.
     * @return a live view in ascending index order
     */
    public Collection<Object> values() {
        return elements.values();
    }

    /**
     * Exposes the stored indices and their values.
     * @return a live view of entries in ascending index order
     */
    public Collection<Map.Entry<Long, Object>> entries() {
        return elements.entrySet();
    }

    /**
     * Checks whether the array is dense.
     * @return whether the indices form a consecutive sequence starting at one, or the array is empty
     */
    public boolean hasNoGaps() {
        return elements.isEmpty() || (elements.firstKey() == 1 && elements.lastKey() == elements.size());
    }

    /**
     * Copies this array's entries and appends the other array's values after its highest index.
     * @param other the array whose values are appended in ascending index order
     * @return a new array sharing the original element values
     */
    public ArrayValue concat(ArrayValue other) {
        ArrayValue result = new ArrayValue();
        result.elements.putAll(elements);
        long next = elements.isEmpty() ? 1 : elements.lastKey() + 1;
        for (Object value : other.elements.values()) {
            result.elements.put(next, value);
            next++;
        }
        return result;
    }
}
