package AST;

/** Base type for all statement nodes in the Project D syntax tree. */
public sealed interface Stmt extends Node
        permits Assign, ExitStmt, ExprStmt, ForStmt, IfStmt, LoopStmt, PrintStmt,
                ReturnStmt, VarDecl, WhileStmt {
}
