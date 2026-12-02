package Interpreter;

/** Represents the Project D value {@code none}. */
public final class NoneValue {

    public static final NoneValue NONE = new NoneValue();

    private NoneValue() {
    }

    @Override
    public String toString() {
        return "none";
    }
}
