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
1. Variable scopes, shadowing, and default initialization to `none`
2. Loops over ranges and tuples, nested `exit`, and `while`
3. Recursive functions, closures, and returning functions as values
4. Sparse arrays, shared references, and functions stored in arrays
5. Tuple access, updates, concatenation, and equality
6. Runtime error for adding an `int` and a `string`
7. Runtime error for division by zero
8. Runtime error for reading a missing array element
9. Runtime error for accessing a missing tuple field
10. Runtime error for the wrong number of function arguments
11. Runtime error for a non-boolean `if` condition
12. Runtime error for recursion without a base case
