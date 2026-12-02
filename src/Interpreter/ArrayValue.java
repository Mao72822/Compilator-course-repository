package Interpreter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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

    public Object get(long index) {
        return elements.get(index);
    }

    public void set(long index, Object value) {
        elements.put(index, value);
    }

    public Collection<Object> values() {
        return elements.values();
    }

    public Collection<Map.Entry<Long, Object>> entries() {
        return elements.entrySet();
    }

    public boolean hasNoGaps() {
        return elements.isEmpty() || (elements.firstKey() == 1 && elements.lastKey() == elements.size());
    }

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
