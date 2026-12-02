package Interpreter;

import AST.FuncLit;

/**
 * A function literal and the lexical environment captured at evaluation time.
 * @param code the function's parameters and body
 * @param closure the captured environment, shared with the enclosing code
 */
public record FunctionValue(FuncLit code, Environment closure) {
}