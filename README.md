# Compilator-course-repository

### Test Description
1. Basic arithmetic
2. Basic if else
3. Loop with exit
4. Array with for in
5. Function as a value
6. Concatenation of strings, arryays, and tuples
7. Dynamic type change, is operator
8. Conditional statements, statement separators (; and \n)
9. Arithmetic and unary operators
10. Comparisons and logical operations
11. Arrays in arrays
12. Tuples in tuples
13. High-order functions
14. High-order functions and nested structures
15. Binary search
16. Программа нахождения 2 чисел, сумма который равна третьему числу, с помощью 2 указателей
17. Программа для переворачивания массива
18. Bubble sort
19. Программа: нахожденние самой большой суммы k подряд идущих чисел (sliding window)

### Semantic tests (`tests/semantic/`)
1. `return` outside of a function
2. `exit` outside of a loop
3. Undeclared variables
4. Assignment to an undeclared variable
5. Duplicate names (variables, parameters, tuple elements)
6. Recursion is allowed, mutual recursion is not
7. Operations that always fail (`1 + "a"`, `for i in 5`, ...)
8. Warnings: unused variables, unreachable code
9. Optimization: constant folding
10. Optimization: constant `if` / `while` conditions
11. Optimization: dead code after `return` / `exit`
12. Optimization: unused variables

The rules are described in `docs/semantics.md`.

### Interpreter tests (`tests/interpreter/`)

Tests `01`–`05` demonstrate successful execution. Tests `06`–`12` pass semantic analysis and exercise runtime error handling.

| Test | What it checks | Example result |
| --- | --- | --- |
| [`01_scopes`](tests/interpreter/01_scopes) | Block scope, shadowing, assignment to an outer variable, declaration order, and default initialization to `none`. | The inner `x` is `2`, the outer `x` is `1`, and the assignment updates `y` to `11`. |
| [`02_loops`](tests/interpreter/02_loops) | Inclusive and empty ranges, a range loop without a loop variable, tuple iteration, nested `exit`, and a `while` condition. | `1..3` visits `1`, `2`, `3`. `exit` leaves the inner loop, and the final `k` is `3`. |
| [`03_functions`](tests/interpreter/03_functions) | Direct recursion, returning functions as values, independent closure state, captured variables, and functions that return `none`. | `fact(10)` is `3628800`, `sum(100)` is `5050`, and the counters print `1 2 3` and `1`. `addBase(17)` prints `217` after `base` changes to `200`. |
| [`04_arrays`](tests/interpreter/04_arrays) | Sparse indices, functions and tuples stored in arrays, mutation through a shared reference, concatenation, and structural equality. | `t[100](1)` returns `2`. Updating an alias changes the original array, and concatenation creates a separate array. |
| [`05_tuples`](tests/interpreter/05_tuples) | Field access by name and position, element updates, concatenation, and structural equality. | The appended city is accessible as both `q.city` and `q.4`. |
| [`06_error_operation`](tests/interpreter/06_error_operation) | Applying `+` to variables whose runtime values are an `int` and a `string`. | `before` is printed, then a runtime error stops execution before `after`. |
| [`07_error_division`](tests/interpreter/07_error_division) | Division by zero when the divisor comes from a variable. | Reports `division by zero`. |
| [`08_error_array`](tests/interpreter/08_error_array) | Reading a missing array element. | Prints `3` for `a[3]` and reports that `a[4]` does not exist. |
| [`09_error_tuple`](tests/interpreter/09_error_tuple) | Accessing a missing named tuple field. | Reports that the tuple has no element `b`. |
| [`10_error_call`](tests/interpreter/10_error_call) | Checking the number of arguments at function call time. | `f(1, 2)` prints `3`, then `f(1)` reports that two arguments were expected. |
| [`11_error_condition`](tests/interpreter/11_error_condition) | Using a variable whose value is an `int` as an `if` condition. | Reports that the condition must be `bool`. |
| [`12_error_recursion`](tests/interpreter/12_error_recursion) | Handling recursion without a base case. | Reports `too deep recursion`. |
