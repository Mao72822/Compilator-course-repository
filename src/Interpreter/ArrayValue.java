package Interpreter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A mutable array with one-based integer indices and optional gaps. */
public final class ArrayValue {

    private final TreeMap<Long, Object> elements = new TreeMap<>();

    public ArrayValue() {
    }

    public ArrayValue(List<Object> values) {
        long key = 1;
        for (Object value : values) {
            elements.put(key, value);
            key++;
        }
    }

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

    public void set(long index, Object value) {
        elements.put(index, value);
    }

    /** {@return a live view of values in ascending index order} */
    public Collection<Object> values() {
        return elements.values();
    }

    /** {@return a live view of index-value entries in ascending index order} */
    public Collection<Map.Entry<Long, Object>> entries() {
        return elements.entrySet();
    }

    /** {@return whether the indices form a consecutive sequence starting at one, or the array is empty} */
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
