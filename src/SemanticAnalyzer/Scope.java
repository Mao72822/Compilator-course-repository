package SemanticAnalyzer;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One level of the symbol table. Scopes are nested: a lookup that fails here
 * continues in the parent scope.
 */
public final class Scope {

    private final Scope parent;
    private final Map<String, Symbol> symbols = new LinkedHashMap<>();

    public Scope(Scope parent) {
        this.parent = parent;
    }

    public Scope getParent() {
        return parent;
    }

    /**
     * Registers a symbol in this scope.
     * @param symbol the declaration to register
     * @return whether the name was absent from this scope
     */
    public boolean declare(Symbol symbol) {
        if (symbols.containsKey(symbol.getName())) {
            return false;
        }
        symbols.put(symbol.getName(), symbol);
        return true;
    }

    /**
     * Resolves a name from this scope outward.
     * @param name the name to resolve
     * @return the nearest matching symbol, or {@code null} if absent
     */
    public Symbol lookup(String name) {
        for (Scope scope = this; scope != null; scope = scope.parent) {
            Symbol symbol = scope.symbols.get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }

    /** {@return a live view of symbols declared in this scope, in declaration order} */
    public Collection<Symbol> getSymbols() {
        return symbols.values();
    }
}
