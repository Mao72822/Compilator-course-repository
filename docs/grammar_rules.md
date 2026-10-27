# Project D — Grammar Rules

`{ X }` = 0 or more times, `[ X ]` = optional, `|` = or.
Tokens in quotes are symbols: `'('`, `':='` ...
`IDENT INTEGER REAL STRING NEWLINE EOF` are token types from the lexer.

```
Program       -> Block EOF

Block         -> { Sep } { Statement { Sep } }
Sep           -> ';'
Sep           -> NEWLINE
LineBody      -> Statement { ';' Statement } [ ';' ]

Statement     -> Declaration
Statement     -> Assignment
Statement     -> If
Statement     -> IfShort
Statement     -> WhileLoop
Statement     -> ForLoop
Statement     -> Exit
Statement     -> Return
Statement     -> Print
Statement     -> CallStatement

Declaration   -> var VarDef { ',' VarDef }
VarDef        -> IDENT [ ':=' Expr ]

Assignment    -> Reference ':=' Expr
CallStatement -> Reference

If            -> if Expr then Block [ else Block ] end
IfShort       -> if Expr '=>' LineBody

WhileLoop     -> while Expr LoopBody
ForLoop       -> [ ForHeader ] LoopBody
ForHeader     -> for [ IDENT in ] Expr [ '..' Expr ]
LoopBody      -> loop Block end

Exit          -> exit
Return        -> return [ Expr ]
Print         -> print Expr { ',' Expr }

Expr          -> Relation { or|and|xor Relation }
Relation      -> Factor [ '<'|'<='|'>'|'>='|'='|'/=' Factor ]
Factor        -> Term { '+'|'-' Term }
Term          -> Unary { '*'|'/' Unary }
Unary         -> [ '+'|'-'|not ] TypeTest
TypeTest      -> Primary [ is TypeIndicator ]

Primary       -> Literal
Primary       -> FuncLiteral
Primary       -> '(' Expr ')'
Primary       -> Reference

TypeIndicator -> int
TypeIndicator -> real
TypeIndicator -> bool
TypeIndicator -> string
TypeIndicator -> none
TypeIndicator -> func
TypeIndicator -> '[' ']'
TypeIndicator -> '{' '}'

Reference     -> IDENT { Accessor }
Accessor      -> '[' Expr ']'
Accessor      -> '(' [ Expr { ',' Expr } ] ')'
Accessor      -> '.' IDENT
Accessor      -> '.' INTEGER

Literal       -> INTEGER
Literal       -> REAL
Literal       -> STRING
Literal       -> true
Literal       -> false
Literal       -> none
Literal       -> Array
Literal       -> Tuple

Array         -> '[' [ Expr { ',' Expr } ] ']'
Tuple         -> '{' [ TupleElem { ',' TupleElem } ] '}'
TupleElem     -> [ IDENT ':=' ] Expr

FuncLiteral   -> func [ '(' [ IDENT { ',' IDENT } ] ')' ] FunBody
FunBody       -> is Block end
FunBody       -> '=>' Expr
```
