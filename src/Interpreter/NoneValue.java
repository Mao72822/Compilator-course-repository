package Interpreter;

/** Represents the Project D value {@code none}. */
public final class NoneValue {

    /** The singleton runtime value for {@code none}. */
    public static final NoneValue NONE = new NoneValue();

    private NoneValue() {
    }

    /**
     * Returns the source spelling.
     * @return the string {@code none}
     */
    @Override
    public String toString() {
        return "none";
    }
}
