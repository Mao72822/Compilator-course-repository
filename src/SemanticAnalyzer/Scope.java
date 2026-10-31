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

    /** Adds a symbol to this scope. Returns false if the name is already declared here. */
    public boolean declare(Symbol symbol) {
        if (symbols.containsKey(symbol.getName())) {
            return false;
        }
        symbols.put(symbol.getName(), symbol);
        return true;
    }

    /** Finds a name in this scope or in any enclosing scope. Returns null if not found. */
    public Symbol lookup(String name) {
        for (Scope scope = this; scope != null; scope = scope.parent) {
            Symbol symbol = scope.symbols.get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }

    public Collection<Symbol> getSymbols() {
        return symbols.values();
    }
}
