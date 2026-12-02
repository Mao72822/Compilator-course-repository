# Project D — Interpreter

This file is the agreement for the last stage: **how a correct program runs**.
Like `grammar.md` and `semantics.md`, every rule here has a place in the code (section 8).

---

## 1. Pipeline

```
source ─► Lexer ─► SyntaxAnalyzer ─► SemanticChecker ─► Optimizer ─► Interpreter
                       AST            errors, warnings    new AST      output
```

- The interpreter runs only if the semantic checker found **no errors**.
- It gets the **optimized** AST and runs it directly, node by node
  (a *tree-walking interpreter*). There is no bytecode and no target code.
- `execute(Stmt)` runs one statement, `evaluate(Expr)` computes one expression.
  Both are a `switch` over the sealed interfaces `Stmt` / `Expr`, so every node type is handled.

Why not bytecode + a virtual machine: D is a small dynamic language, the course allows
"code generation **or** interpretation", and walking the tree is much simpler to write,
read and debug. The checks before running are done by the semantic checker; the
optimizations by the optimizer (constant folding, dead code, ...).

---

## 2. Values

D values are plain Java objects:

| D type   | Java class               | Example                 |
|----------|--------------------------|-------------------------|
| `int`    | `Long`                   | `5`                     |
| `real`   | `Double`                 | `2.5`                   |
| `string` | `String`                 | `"abc"`                 |
| `bool`   | `Boolean`                | `true`                  |
| `none`   | `NoneValue.NONE` (one object) | `none`, `var x`    |
| array    | `ArrayValue`             | `[1, 2]`                |
| tuple    | `TupleValue`             | `{a := 1, 2}`           |
| `func`   | `FunctionValue`          | `func(x) => x + 1`      |

`x is T` is true when the type of the current value of `x` is `T`.

---

## 3. Arrays and tuples

### 3.1 Arrays

- An array is an **associative array with int keys** (as in the spec). `[a, b, c]` has the
  keys 1, 2, 3. Assignment to any key `k >= 1` creates or changes an element:
  ```
  var t := []
  t[10] := 25          // t is [10:=25]
  ```
- Reading a key that does not exist is a runtime error. An index must be an `int >= 1`.
- `a + b` is a **new** array: the elements of `b` get the keys after the last key of `a`.
- Arrays are **references**: after `var b := a`, changing `b[1]` also changes `a[1]`
  (as in JavaScript and Python). Use `a + []` to make a copy.

### 3.2 Tuples

- A tuple has a fixed number of elements; elements are numbered from 1, some have names.
- `t.name` and `t.2` read an element; `t.name := v` and `t.2 := v` change its **value**.
  The set of elements never changes (spec: "the structure of tuples cannot be modified").
- `t1 + t2` is a new tuple. If both tuples have an element with the same name,
  it is a runtime error (element names are unique).
- Tuples are references, like arrays.

### 3.3 Equality

`=` and `/=` work for any two values (`semantics.md`, 4.1):
numbers are compared by value (`1 = 1.0`), arrays and tuples element by element,
functions and `none` by identity. Values of different types are not equal.

---

## 4. Scopes and variables

The runtime scopes are the same as in `semantics.md`, section 2.1.
A scope at runtime is an `Environment`: a map *name → value* with a link to the parent.

| Construct                          | New environment                              |
|------------------------------------|----------------------------------------------|
| Program                            | the global environment                       |
| `then` part, `else` part           | a new one each time the part runs            |
| `while` / `loop` body              | a new one for **every iteration**            |
| `for` loop                         | a new one for every iteration: loop variable + body |
| function call                      | a new one: parameters + body; its parent is the **closure** |

- `var x := e` first computes `e`, then creates `x` (so `var x := x + 1` uses an outer `x`).
  Without an initializer the value is `none`.
- `x := e` changes `x` in the environment where `x` was declared.

### 4.1 Functions and closures

- A function literal creates a `FunctionValue` = the function code + the environment where
  it was created (the **closure**). The function can use the variables of that environment
  even after it was left:
  ```
  var makeAdder := func(x) => func(y) => x + y
  var add5 := makeAdder(5)
  print add5(3)          // 8: the inner function still sees x = 5
  ```
- The closure is a reference, not a copy: the function sees later changes of the variables.
- Recursion works because in `var f := func ...` the name `f` is declared in the same
  environment that the function has captured.
- A call checks that the callee is a function and that the number of arguments is equal
  to the number of parameters. Arguments are computed left to right before the call.
- A function returns the value of `return e`, or `none` after `return` without a value
  or at the end of the body.

---

## 5. Statements

| Statement                 | What happens |
|---------------------------|--------------|
| `if c then A else B end`  | `c` must be bool; runs `A` or `B` |
| `while c loop A end`      | checks `c` (must be bool) before every iteration |
| `loop A end`              | repeats `A` until `exit` |
| `for i in a..b loop`      | `a` and `b` are computed once and must be int; `i` goes from `a` to `b` **including** `b`; nothing happens if `a > b` |
| `for x in e loop`         | `e` must be an array (values in the order of keys) or a tuple (in order) |
| `exit`                    | leaves the innermost loop |
| `return [e]`              | leaves the function |
| `print e1, e2, ...`       | prints the values on one line (section 6) |

`exit` and `return` are implemented with Java exceptions (`ExitSignal`, `ReturnSignal`):
they must jump out of several nested Java calls at once. The loop catches `ExitSignal`,
the function call catches `ReturnSignal`. The semantic checker guarantees that there is
always someone to catch them.

`and` / `or` do not compute the right operand when the result is already known
(`false and ...`, `true or ...`), so `i <= n and a[i] > 0` is safe.

---

## 6. Output

`print` puts its values on one line, separated by one space. No space is added after a
value that already ends with a space, so both styles of the tests work:

```
print "x = ", x        // x = 10
print a, b, c          // 1 2 3
```

| Value   | Printed as                              |
|---------|-----------------------------------------|
| string  | the text itself (`abc`); inside an array or a tuple with quotes (`"abc"`) |
| int, real, bool, none | `5`, `2.5`, `10.0`, `true`, `none` |
| array   | `[1, 2, "a"]`; with gaps in the keys: `[10:=25, 100:=7]` |
| tuple   | `{a:=1, b:="x", 3}`                      |
| func    | `func`                                  |

---

## 7. Runtime errors

A runtime error stops the program. The message has the same form as the semantic ones:
`runtime error [line L symbol C] text`.

| Error                              | Message |
|------------------------------------|---------|
| Wrong operand types                | `operator '+' cannot be applied to int and string` |
| Division by zero                   | `division by zero` |
| Condition is not bool              | `condition of 'while' must be bool, found int` |
| Range bound is not int             | `range bounds must be int, found real` |
| Iterating over a non-collection    | `cannot iterate over int` |
| Indexing a non-array               | `cannot index a value of type int` |
| Index is not int / is below 1      | `index must be int, found string`, `array indexes start from 1, found 0` |
| Missing array element              | `array has no element with index 4` |
| Element of a non-tuple             | `cannot access an element of a value of type int` |
| Missing tuple element              | `tuple has no element 'b'`, `tuple has 2 element(s), found .5` |
| Duplicate name in `t1 + t2`        | `tuple element 'a' is declared twice` |
| Calling a non-function             | `cannot call a value of type int` |
| Wrong number of arguments          | `the function expects 2 argument(s), found 1` |
| Infinite recursion                 | `runtime error: too deep recursion` |

The type rules of the operators are taken from `SemanticAnalyzer.Operations`
(the same class the optimizer uses), so folded and interpreted code give the same result.

---

## 8. Code

| File                              | What it does |
|-----------------------------------|--------------|
| `Interpreter/Interpreter.java`    | sections 4–7: `execute`, `evaluate`, calls, `exit` / `return` |
| `Interpreter/Environment.java`    | one runtime scope (section 4) |
| `Interpreter/Values.java`         | type of a value, `=`, printing (sections 2, 3.3, 6) |
| `Interpreter/ArrayValue.java`     | array (section 3.1) |
| `Interpreter/TupleValue.java`     | tuple (section 3.2) |
| `Interpreter/FunctionValue.java`  | function + closure (section 4.1) |
| `Interpreter/NoneValue.java`      | the value `none` |
| `Interpreter/RuntimeError.java`   | a runtime error with its position (section 7) |

Usage:

```java
try {
    new Interpreter().run(optimized);
} catch (RuntimeError e) {
    IO.println(e.getMessage());
}
```

Tests are in `tests/interpreter/`; each file has comments with the expected output.
`Main` runs all tests and prints the output of every correct program.
With program arguments (e.g. `tests/13`; in IntelliJ: Run configuration → Program arguments)
`Main` runs only the given files. `PRINT_AST = false` in `Main` hides the trees.
