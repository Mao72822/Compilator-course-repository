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

    /**
     * Creates a symbol table for one lexical scope.
     * @param parent the enclosing scope, or {@code null} for the outermost scope
     */
    public Scope(Scope parent) {
        this.parent = parent;
    }

    /**
     * Returns the enclosing scope.
     * @return the parent scope, or {@code null} at the root
     */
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

    /**
     * Returns the symbols declared directly in this scope.
     * @return a live view in declaration order
     */
    public Collection<Symbol> getSymbols() {
        return symbols.values();
    }
}
