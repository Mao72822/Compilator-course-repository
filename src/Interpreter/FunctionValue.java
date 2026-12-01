package Interpreter;

import AST.FuncLit;

public record FunctionValue(FuncLit code, Environment closure) {
}