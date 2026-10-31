# Project D — Semantic Analysis

This file is the agreement for everything that happens **after parsing and before
interpretation**: which programs are rejected, which get warnings, and how the AST is
simplified. Like `grammar.md`, every rule here has a place in the code (section 7).

---

## 1. Pipeline

```
source ─► Lexer ─► SyntaxAnalyzer ─► SemanticChecker ─► Optimizer ─► (Interpreter)
                       AST            errors, warnings    new AST
```

- **SemanticChecker** walks the AST once. It does not change the tree. It collects
  **errors** and **warnings** into a list (it does not stop at the first one).
- If there is at least one error, the program is not optimized and must not run.
- **Optimizer** takes the correct AST and returns a **new, simplified AST**.
  The AST classes are immutable, so the original tree stays unchanged
  (useful for printing "before" and "after").

D is a dynamic language: the type of a variable is known only at runtime.
So the checker does **not** do type checking of variables. It only reports
errors that are certain without running the program (section 3).

---

## 2. Scopes and declarations

### 2.1 Where scopes start

| Construct                         | New scope contains            |
|-----------------------------------|-------------------------------|
| Program                           | global variables              |
| `func (...) is ... end` / `=>`    | parameters + function body    |
| `if ... then` part, `else` part   | each part has its own scope   |
| `while` / `loop` body             | loop body                     |
| `for i in ...` body               | loop variable `i` + body      |

A name is visible in its own scope and in all scopes inside it.
A name declared in an inner scope **hides** the same name from an outer scope (allowed).

### 2.2 Rules

1. A variable must be declared (`var`) **before** it is used or assigned.
   The order in the source text matters, also inside function bodies.
2. **Recursion is allowed:** in `var f := func ...`, the name `f` is declared before
   the function body is checked, so the body can call `f`.
3. **Mutual recursion is not allowed** (strict rule 1): a function cannot use a
   variable declared below it.
   ```
   var isEven := func(n) is ... isOdd(n - 1) ... end   // error: 'isOdd' is not declared
   var isOdd  := func(n) is ... isEven(n - 1) ... end
   ```
4. For any other initializer, the new name is declared **after** the initializer is
   checked: `var x := x + 1` is an error if there is no outer `x`.
5. Two names in **one** scope cannot be the same: variables, function parameters,
   the `for` variable and variables of the loop body (they share a scope),
   and named elements of one tuple literal.

---

## 3. Errors

All messages have the form `error [line L symbol C] text`.

| # | Error                                   | Example                          | Message |
|---|-----------------------------------------|----------------------------------|---------|
| 1 | `return` outside of a function          | `return 5` at top level          | `'return' is used outside of a function` |
| 2 | `exit` outside of a loop                | `exit` at top level              | `'exit' is used outside of a loop` |
| 3 | Undeclared name                         | `print count`                    | `'count' is not declared` |
| 4 | Assignment to an undeclared name        | `z := 10`                        | `'z' is not declared` |
| 5 | Name declared twice in one scope        | `var a := 1, a := 2`             | `'a' is already declared in this scope` |
|   | Duplicate parameter                     | `func(x, x) => x`                | `parameter 'x' is declared twice` |
|   | Duplicate tuple element                 | `{p := 1, p := 2}`               | `tuple element 'p' is declared twice` |
| 6 | Operation that always fails (section 4) | `1 + "a"`, `-[1, 2]`, `not "a"`  | `operator '+' cannot be applied to int and string` |
|   | Division by literal zero                | `x / 0`, `x / 0.0`               | `division by zero` |
|   | Condition is not bool                   | `if 1 then`, `while "a" loop`    | `condition of 'if' must be bool, found int` |
|   | Iterating over a non-collection         | `for i in 5 loop`                | `cannot iterate over int` |
|   | Range bound is not int                  | `for i in 1..2.5 loop`           | `range bounds must be int, found real` |
|   | Index is not int                        | `a["x"]`                         | `index must be int, found string` |
|   | Tuple index below 1                     | `t.0`                            | `tuple elements are numbered from 1, found .0` |

Notes:

- `exit` must be inside a loop **of the same function**. A function body resets the
  loop context:
  ```
  loop
      var f := func() is exit end   // error: there is no loop inside f
  end
  ```
- An undeclared name is reported only once, even if it is used many times
  (otherwise one mistake produces many "induced" errors).
- Error 6 is reported only when the types are known without running the program:
  literals, and expressions built from literals (`(1 < 2) + 1` is bool + int).
  `x + "a"` is **not** reported, because the type of `x` is known only at runtime.

---

## 4. Operator rules

These rules are used by the checker (types), by the optimizer (constant folding) and
must be used by the interpreter too. They live in one class: `SemanticAnalyzer.Operations`.

### 4.1 Binary operators

| Operator              | Allowed operands        | Result                         |
|-----------------------|-------------------------|--------------------------------|
| `+`                   | int, int                | int                            |
|                       | int/real, int/real      | real (if at least one is real) |
|                       | string, string          | string (concatenation)         |
|                       | array, array            | array (concatenation)          |
|                       | tuple, tuple            | tuple (concatenation)          |
| `-` `*`               | int/real, int/real      | int if both int, else real     |
| `/`                   | int, int                | int (integer division: `10 / 3 = 3`) |
|                       | int/real, int/real      | real                           |
| `<` `<=` `>` `>=`     | int/real, int/real      | bool                           |
| `=` `/=`              | any, any                | bool (`1 = 1.0` is true, different types are not equal) |
| `and` `or` `xor`      | bool, bool              | bool                           |

Division by zero (int or real) is an error.

### 4.2 Unary operators

| Operator | Allowed operand | Result       |
|----------|-----------------|--------------|
| `+` `-`  | int, real       | same type    |
| `not`    | bool            | bool         |

### 4.3 Statements

- Conditions of `if` and `while` must be bool.
- `for x in e`: `e` must be an array or a tuple.
- `for a..b`: `a` and `b` must be int.
- Array indexes and tuple numbers start from 1.

---

## 5. Warnings

Warnings do not stop the program.

| Warning              | Example                                 | Message |
|----------------------|-----------------------------------------|---------|
| Unused variable      | `var t := 5` and `t` is never read      | `variable 't' is declared but never used` |
| Unreachable code     | a statement after `return` / `exit` in the same block | `unreachable code` |

- A variable that is only assigned (`x := 2`) but never read is also "unused".
- Function parameters and `for` variables never get this warning.
- "Unreachable code" is reported once per block, at the first dead statement.

---

## 6. Optimizations

The optimizer runs only if there are no errors. Each optimization keeps the program
output exactly the same.

### 6.1 Constant folding

If all operands are literals, the result is computed now (with `Operations`):

```
var a := 2 * 3 + 1      →   var a := 7
var s := "ab" + "cd"    →   var s := "abcd"
var b := not true       →   var b := false
var k := 5 is int       →   var k := true
var m := a + 2 * 3      →   var m := a + 6
```

If the operation fails (`5 / (2 - 2)`), the expression is left as it is and the
interpreter reports the error at runtime.

### 6.2 Constant conditions

```
if true then A else B end   →   A
if false then A else B end  →   B
if false then A end         →   (removed)
while false loop A end      →   (removed)
while true loop A end       →   loop A end
```

If the chosen branch declares variables, the `if` is kept as `if true then A end`,
so that those variables stay in their own scope.

### 6.3 Dead code elimination

Statements after `return` or `exit` in the same block are removed.
This also works after 6.2:

```
if true then return 1 end       →   return 1
return 2                            (removed)
```

### 6.4 Unused variables

A variable from section 5 (never read and never assigned) is removed **only if this
cannot change what the program does**:

| Initializer                                      | Action |
|--------------------------------------------------|--------|
| none, literal, variable, `func`, array/tuple of these | the variable is removed |
| exactly one call: `var t := log(5)`              | replaced by the call statement `log(5)` (the call may print something) |
| anything else: `var u := 1 + log(6)`, `var v := a[10]` | kept (computing it may print or fail) |

Optimizations that are **not** done: constant propagation, common subexpression
elimination, strength reduction, loop fusion / unrolling, tail recursion.
They give little benefit in a tree-walking interpreter.

---

## 7. Code

| File                                   | What it does |
|----------------------------------------|--------------|
| `AST/Expr.java`, `AST/Stmt.java`       | `sealed` interfaces: a `switch` over them must handle every node type |
| `AST/AstPrinter.java`                  | prints an AST as an indented tree |
| `SemanticAnalyzer/SemanticChecker.java`| sections 2, 3, 5 |
| `SemanticAnalyzer/Scope.java`          | one level of the symbol table |
| `SemanticAnalyzer/Symbol.java`         | one declared name (+ "read" and "assigned" flags) |
| `SemanticAnalyzer/Message.java`        | an error or a warning with its position |
| `SemanticAnalyzer/StaticType.java`     | type of an expression when it is known without running it |
| `SemanticAnalyzer/Operations.java`     | section 4 (shared with the interpreter) |
| `SemanticAnalyzer/Optimizer.java`      | section 6 |

Usage:

```java
SemanticChecker checker = new SemanticChecker();
checker.check(program);
checker.getMessages().forEach(IO::println);
if (!checker.hasErrors()) {
    Program optimized = new Optimizer(checker.getUnusedVariables()).optimize(program);
}
```

Tests are in `tests/semantic/`. Each file has comments with the expected
errors, warnings or optimizations. `Main` runs `tests/1`–`tests/19` and all files in
`tests/semantic/` and prints the AST, the messages and the optimized AST.
