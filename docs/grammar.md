# Project D — Grammar

This file is the agreement between the **parser** and the **AST**.
Every rule below becomes a `parseXxx()` method in the parser, and section 6 says
which AST class each rule produces.

---

## 1. Notation

| Notation      | Meaning                                  |
|---------------|------------------------------------------|
| `UpperCamel`  | non-terminal (a grammar rule)            |
| `UPPER_CASE`  | terminal = token type from `Lexer.Token`  |
| `{ X }`       | X repeated zero or more times            |
| `[ X ]`       | X is optional                            |
| `( A \| B )`  | A or B                                   |
| `// text`     | comment                                  |

---

## 2. Tokens (from the lexer)

The grammar uses the token names from `Lexer.Token` exactly.

| Group       | Tokens |
|-------------|--------|
| Keywords    | `VAR IF THEN ELSE END WHILE FOR IN LOOP EXIT RETURN PRINT IS NOT AND OR XOR TRUE FALSE NONE FUNC` |
| Literals    | `INTEGER REAL STRING IDENTIFIER` |
| Operators   | `PLUS MINUS MULTIPLY DIVIDE ASSIGN(:=) EQUAL(=) NOT_EQUAL(/=) LESS LESS_EQUAL GREATER GREATER_EQUAL ARROW(=>) RANGE(..)` |
| Delimiters  | `LPAREN RPAREN LBRACKET RBRACKET LBRACE RBRACE COMMA DOT SEMICOLON NEWLINE EOF` |

Notes about the lexer:

- `int`, `real`, `bool`, `string` are **not** keywords. The lexer returns them as
  `IDENTIFIER`. The parser checks their text only inside `TypeIndicator`.
  (So they can also be used as variable names.)
- Every `\n` becomes a `NEWLINE` token, including empty lines and lines with only a
  comment. The parser must skip repeated `NEWLINE`s (see section 4).
- `1..3` is lexed correctly as `INTEGER RANGE INTEGER`.
- **Known issue:** `t.1.2` is lexed as `IDENTIFIER DOT REAL("1.2")` instead of
  `IDENTIFIER DOT INTEGER DOT INTEGER`. Fix: in `Lexer.number()`, do not read a real
  number if the previous token was `DOT`.

---

## 3. Grammar rules

### 3.1 Program and blocks

```
Program       : Block EOF

Block         : { Separator } { Statement { Separator } }
                // two statements must have at least one Separator between them
                // a Block ends when the next token is one of its terminators (see 4.2)

Separator     : SEMICOLON | NEWLINE

LineBody      : Statement { SEMICOLON Statement } [ SEMICOLON ]
                // used only by IfShort; everything is on ONE line
                // ends before NEWLINE, END, ELSE or EOF
```

### 3.2 Statements

```
Statement     : Declaration
              | Assignment
              | If
              | IfShort
              | WhileLoop
              | ForLoop
              | Exit
              | Return
              | Print
              | CallStatement

Declaration   : VAR VariableDef { COMMA VariableDef }
VariableDef   : IDENTIFIER [ ASSIGN Expression ]

Assignment    : Reference ASSIGN Expression
                // the Reference must NOT end with a call: f(1) := 2 is an error

CallStatement : Reference
                // the Reference MUST end with a call: f(1) is ok, x alone is an error

If            : IF Expression THEN Block [ ELSE Block ] END
IfShort       : IF Expression ARROW LineBody

WhileLoop     : WHILE Expression LoopBody
ForLoop       : [ ForHeader ] LoopBody
ForHeader     : FOR [ IDENTIFIER IN ] Expression [ RANGE Expression ]
LoopBody      : LOOP Block END

Exit          : EXIT
Return        : RETURN [ Expression ]
Print         : PRINT Expression { COMMA Expression }
```

### 3.3 Expressions

```
Expression    : Relation { ( OR | AND | XOR ) Relation }
Relation      : Factor [ ( LESS | LESS_EQUAL | GREATER | GREATER_EQUAL | EQUAL | NOT_EQUAL ) Factor ]
Factor        : Term { ( PLUS | MINUS ) Term }
Term          : Unary { ( MULTIPLY | DIVIDE ) Unary }
Unary         : [ PLUS | MINUS | NOT ] TypeTest
TypeTest      : Primary [ IS TypeIndicator ]

Primary       : Literal
              | FunctionLiteral
              | LPAREN Expression RPAREN
              | Reference

TypeIndicator : IDENTIFIER("int")
              | IDENTIFIER("real")
              | IDENTIFIER("bool")
              | IDENTIFIER("string")
              | NONE
              | FUNC
              | LBRACKET RBRACKET      // array type
              | LBRACE RBRACE          // tuple type
```

### 3.4 References

```
Reference     : IDENTIFIER { Accessor }

Accessor      : LBRACKET Expression RBRACKET                          // a[i]
              | LPAREN [ Expression { COMMA Expression } ] RPAREN     // f(x, y)
              | DOT IDENTIFIER                                        // t.name
              | DOT INTEGER                                           // t.2
```

### 3.5 Literals and functions

```
Literal       : INTEGER
              | REAL
              | STRING
              | TRUE
              | FALSE
              | NONE
              | Array
              | Tuple

Array         : LBRACKET [ Expression { COMMA Expression } ] RBRACKET
Tuple         : LBRACE [ TupleElement { COMMA TupleElement } ] RBRACE
TupleElement  : [ IDENTIFIER ASSIGN ] Expression

FunctionLiteral : FUNC [ LPAREN [ IDENTIFIER { COMMA IDENTIFIER } ] RPAREN ] FunBody
FunBody         : IS Block END
                | ARROW Expression
```

---

## 4. Rules for the parser

### 4.1 Operator precedence (weakest → strongest)

| Level | Operators                      | Associativity          |
|-------|--------------------------------|------------------------|
| 1     | `or` `and` `xor` (all equal)   | left                   |
| 2     | `<` `<=` `>` `>=` `=` `/=`     | none (`a < b < c` is an error) |
| 3     | `+` `-`                        | left                   |
| 4     | `*` `/`                        | left                   |
| 5     | unary `+` `-` `not`            | prefix                 |
| 6     | `is`                           | postfix                |
| 7     | `[ ]` `( )` `.` (accessors)    | left                   |

Examples:
- `1 + 2 * 3` = `1 + (2 * 3)`
- `a or b and c` = `(a or b) and c` (same level, left to right — as in the spec)
- `not a and b` = `(not a) and b`
- `not x is int` = `not (x is int)`

### 4.2 Separators and newlines

**Between statements.** A Block reads statements until it sees one of its terminators:

| Block                   | Terminators       |
|-------------------------|-------------------|
| `Program`               | `EOF`             |
| `If` — then-part        | `ELSE`, `END`     |
| `If` — else-part        | `END`             |
| `LoopBody`              | `END`             |
| `FunBody` (`is … end`)  | `END`             |

After each statement, the next token must be a `Separator` or a terminator.
Otherwise → error ("expected ';' or new line").
Any number of separators in a row is allowed (empty lines, `;;`).

```java
import Lexer.Token;

List<Stmt> parseBlock(Set<Token.Type> terminators) {
    List<Stmt> stmts = new ArrayList<>();
    skipSeparators();
    while (!terminators.contains(peek().getType())) {
        stmts.add(parseStatement());
        if (terminators.contains(peek().getType())) break;
        expectSeparator();          // error if not SEMICOLON or NEWLINE
        skipSeparators();
    }
    return stmts;
}
```

**Short if.** `IfShort` body is on one line. Statements are separated only by `;`.
It stops before `NEWLINE`, `END`, `ELSE` or `EOF` (it does **not** consume them).

```
if i = 100 => exit                  // ok
if i = 100 => print i; exit         // ok, two statements
loop if i = 100 => exit end         // ok, body stops before END
```

**Inside brackets.** `NEWLINE` is skipped:
- right after `(`, `[`, `{`
- right after `,`
- right before `)`, `]`, `}`

This applies to arrays, tuples, call arguments, indexes, function parameters and
`( Expression )`. It lets you write:

```
var t := {
    a := 1,
    b := 2
}
```

Everywhere else, `NEWLINE` ends the statement. A line cannot be continued after an
operator (`x := 1 +` ↵ `2` is an error).

### 4.3 Places where the parser must look ahead

| Situation                          | How to decide |
|------------------------------------|---------------|
| Statement starts with `IDENTIFIER` | Parse a `Reference`. If next is `ASSIGN` → `Assignment`. Otherwise it must end with a call → `CallStatement`. |
| Statement starts with `IF`         | Parse `Expression`. Next `THEN` → `If`. Next `ARROW` → `IfShort`. |
| Statement starts with `FOR`        | If tokens are `IDENTIFIER IN` → loop variable. Otherwise the header is just an expression. |
| Statement starts with `LOOP`       | `ForLoop` without header (infinite loop). |
| Inside `{ }`                       | If tokens are `IDENTIFIER ASSIGN` → named element. Otherwise unnamed element. |
| After `RETURN`                     | No expression if next is `SEMICOLON`, `NEWLINE`, `END`, `ELSE` or `EOF`. |
| After a `Primary`                  | If next is `IS` → type test. |

Statement start tokens (anything else → error "expected statement"):
`VAR IF WHILE FOR LOOP EXIT RETURN PRINT IDENTIFIER`

---

## 5. Changes from the spec (decisions)

1. **`Reference` has no left recursion.** `Reference : IDENTIFIER { Accessor }`.
2. **`Reference` is part of `Primary`**, so `-x` and `not flag` are valid.
3. **Typo in `Factor` fixed:** `Term { ( + | - ) Term }` (operator is required).
4. **`Literal` is defined once**, with all forms. The spec's "empty" value is `none`.
5. **`is` works after any `Primary`** (spec: only after `Reference`), and binds
   stronger than `not`, so `not x is int` means `not (x is int)`.
6. **Short if body** is one line (see 4.2).
7. **Call as a statement** (`f(5)`) is allowed. A `Reference` alone as a statement
   must end with a call (`x` alone is an error).
8. **Assignment target** cannot end with a call (`f(1) := 2` is an error).
9. **Empty forms are allowed:** `f()`, `func() is … end`, `{}` (empty tuple),
   empty blocks (`loop end`).
10. **Accessors only after a name.** `(f)(1)`, `[1,2][1]`, `{a:=1}.a` are not allowed.
11. **Types are checked at runtime, not in the grammar.** For example `-[1, 2]`,
    `not "abc"`, `1 + "a"`, `for i in 5 loop` are syntactically correct. When the
    types are known from literals (as in these examples), the semantic checker reports
    the error before running (`semantics.md`, section 3); otherwise the interpreter does.
12. **Checked after parsing (not in the grammar):** `exit` only inside a loop,
    `return` only inside a function, no two variables with the same name in one scope.
    These checks are described in `semantics.md`.

---

## 6. AST mapping

All nodes store `line` and `column` (from the first token) for error messages.

### 6.1 Statements (`interface Stmt`)

| Grammar rule            | AST class                                                           |
|-------------------------|---------------------------------------------------------------------|
| `Program`               | `Program(List<Stmt> statements)`                                    |
| `Declaration`           | `VarDecl(List<VarDef> defs)`                                        |
| `VariableDef`           | `VarDef(String name, Expr init)` — `init` is `null` if missing      |
| `Assignment`            | `Assign(Expr target, Expr value)`                                   |
| `CallStatement`         | `ExprStmt(Expr call)` — `call` is always a `CallExpr`               |
| `If`                    | `IfStmt(Expr cond, List<Stmt> thenBody, List<Stmt> elseBody)` — `elseBody` is `null` if missing |
| `IfShort`               | same `IfStmt`, `elseBody = null`                                    |
| `WhileLoop`             | `WhileStmt(Expr cond, List<Stmt> body)`                             |
| `ForLoop` without header| `LoopStmt(List<Stmt> body)` — infinite loop                         |
| `ForLoop` with header   | `ForStmt(String varName, Expr start, Expr end, List<Stmt> body)` — `varName` may be `null`; `end == null` means "iterate over array/tuple `start`", otherwise range `start..end` |
| `Exit`                  | `ExitStmt()`                                                        |
| `Return`                | `ReturnStmt(Expr value)` — `value` may be `null`                    |
| `Print`                 | `PrintStmt(List<Expr> values)`                                      |

### 6.2 Expressions (`interface Expr`)

| Grammar rule                               | AST class                                        |
|--------------------------------------------|--------------------------------------------------|
| `Expression`, `Relation`, `Factor`, `Term` | `BinaryExpr(BinaryOp op, Expr left, Expr right)` |
| `Unary` with operator                      | `UnaryExpr(UnaryOp op, Expr operand)`            |
| `TypeTest` with `is`                       | `IsExpr(Expr operand, TypeKind type)`            |
| `( Expression )`                           | no node — just the inner expression              |

Enums:
- `BinaryOp { OR, AND, XOR, LESS, LESS_EQUAL, GREATER, GREATER_EQUAL, EQUAL, NOT_EQUAL, ADD, SUB, MUL, DIV }`
- `UnaryOp { PLUS, MINUS, NOT }`
- `TypeKind { INT, REAL, BOOL, STRING, NONE, ARRAY, TUPLE, FUNC }`

`Expression`, `Relation`, `Factor` and `Term` are separate rules only to get the
precedence right. In the AST they all become `BinaryExpr`.
If a rule has only one operand (e.g. `Factor` with one `Term`), it returns that
operand directly — no extra node.

### 6.3 References

`IDENTIFIER` gives `Ident`. Each `Accessor` wraps the previous node:

| Accessor           | AST class                                   |
|--------------------|---------------------------------------------|
| (name)             | `Ident(String name)`                        |
| `[ Expression ]`   | `IndexExpr(Expr target, Expr index)`        |
| `( args )`         | `CallExpr(Expr callee, List<Expr> args)`    |
| `. IDENTIFIER`     | `FieldAccess(Expr target, String name)`     |
| `. INTEGER`        | `TupleIndex(Expr target, int index)`        |

Example: `a[1].b(2)` → `CallExpr(FieldAccess(IndexExpr(Ident a, IntLit 1), "b"), [IntLit 2])`

### 6.4 Literals and functions

| Grammar rule       | AST class                                                 |
|--------------------|-----------------------------------------------------------|
| `INTEGER`          | `IntLit(long value)`                                      |
| `REAL`             | `RealLit(double value)`                                   |
| `STRING`           | `StringLit(String value)`                                 |
| `TRUE` / `FALSE`   | `BoolLit(boolean value)`                                  |
| `NONE`             | `NoneLit()`                                               |
| `Array`            | `ArrayLit(List<Expr> elements)`                           |
| `Tuple`            | `TupleLit(List<TupleElem> elements)`                      |
| `TupleElement`     | `TupleElem(String name, Expr value)` — `name` may be `null` |
| `FunctionLiteral`  | `FuncLit(List<String> params, List<Stmt> body)`           |

`func(x) => x + 1` is stored the same way as `func(x) is return x + 1 end`:
`body = [ ReturnStmt(x + 1) ]`. So the interpreter handles only one kind of function.

---

## 7. Examples

### 7.1 Precedence

```
var x := 1 + 2 * 3
```
```
Program
└─ VarDecl
   └─ VarDef "x"
      └─ BinaryExpr ADD
         ├─ IntLit 1
         └─ BinaryExpr MUL
            ├─ IntLit 2
            └─ IntLit 3
```

### 7.2 Infinite loop with short if

```
var i := 0
loop
    print "Hello"
    i := i + 1
    if i = 100 => exit
end
```
```
Program
├─ VarDecl
│  └─ VarDef "i" = IntLit 0
└─ LoopStmt
   ├─ PrintStmt [ StringLit "Hello" ]
   ├─ Assign
   │  ├─ target: Ident "i"
   │  └─ value:  BinaryExpr ADD (Ident "i", IntLit 1)
   └─ IfStmt
      ├─ cond: BinaryExpr EQUAL (Ident "i", IntLit 100)
      ├─ then: [ ExitStmt ]
      └─ else: null
```

### 7.3 For loops

```
for i in array loop sum := sum + i end
for 1..3 loop print "Hello" end
```
```
Program
├─ ForStmt varName="i", start=Ident "array", end=null
│  └─ Assign (Ident "sum", BinaryExpr ADD (Ident "sum", Ident "i"))
└─ ForStmt varName=null, start=IntLit 1, end=IntLit 3
   └─ PrintStmt [ StringLit "Hello" ]
```

### 7.4 Functions, tuples, references

```
var t := {a := 1, b := 2.7}
var inc := func(x) => x + 1
arr[2] := inc(t.b)
print x is int, not done
```
```
Program
├─ VarDecl
│  └─ VarDef "t" = TupleLit
│                  ├─ TupleElem "a" = IntLit 1
│                  └─ TupleElem "b" = RealLit 2.7
├─ VarDecl
│  └─ VarDef "inc" = FuncLit params=["x"]
│                    └─ ReturnStmt (BinaryExpr ADD (Ident "x", IntLit 1))
├─ Assign
│  ├─ target: IndexExpr (Ident "arr", IntLit 2)
│  └─ value:  CallExpr
│             ├─ callee: Ident "inc"
│             └─ args:   [ FieldAccess (Ident "t", "b") ]
└─ PrintStmt
   ├─ IsExpr (Ident "x", INT)
   └─ UnaryExpr NOT (Ident "done")
```

### 7.5 Syntax errors (the parser must reject these)

| Code                        | Why                                            |
|-----------------------------|------------------------------------------------|
| `a < b < c`                 | comparisons cannot be chained                  |
| `var x := 1 var y := 2`     | two statements on one line need `;`            |
| `f(1) := 2`                 | cannot assign to a call                        |
| `x`                         | a statement cannot be just a variable          |
| `if x =>` ↵ `print x`       | short if body must be on the same line         |
| `if x then print x`         | `if … then` needs `end`                        |
| `var t := {a := 1,}`        | trailing comma is not allowed                  |
