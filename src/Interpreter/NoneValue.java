package Interpreter;

public final class NoneValue {

    public static final NoneValue NONE = new NoneValue();

    private NoneValue() {
    }

    @Override
    public String toString() {
        return "none";
    }
}
