# [Your Language Name] Compiler - Lexical Analyzer

## Language Details
* [cite_start]**Language Name:** alphalang  [cite: 166]
* [cite_start]**File Extension:** `.lang` [cite: 158, 166]

---

## 1. Keywords & Meanings
[cite_start]The following keywords are reserved, case-sensitive, and exact matches[cite: 31]:

| Keyword | Meaning |
| :--- | :--- |
| `start` | Marks the entry point of the program. |
| `finish` | Marks the successful termination of the program. |
| `loop` | Initiates an iterative block (similar to while/for). |
| `condition` | Evaluates a boolean expression (similar to if). |
| `declare` | Used to initialize or define a new variable. |
| `output` | Prints data to the standard console. |
| `input` | Reads data from standard input. |
| `function` | Defines a reusable block of code. |
| `return` | Exits a function and optionally passes back a value. |
| `break` | Immediately exits the innermost `loop`. |
| `continue` | Skips the remainder of the current `loop` iteration. |
| `else` | The fallback block for a `condition` statement. |

[cite_start]*(Note: All keywords must be lowercase as per the language specification `(start|finish|loop|condition|declare|output|input|function|return|break|continue|else)` [cite: 33])*

---

## 2. Identifier Rules
[cite_start]Identifiers represent variable names, functions, and other user-defined items[cite: 168]. 
* [cite_start]**Rules:** Must begin with an Uppercase letter (A-Z)[cite: 35]. [cite_start]The remaining characters can be lowercase letters (a-z), digits (0-9), or spaces[cite: 35].
* [cite_start]**Length:** Maximum of 31 characters total[cite: 36].

**Examples:**
*  *Valid:* `Count`, `Variable name`, `Total sum 2024`, `X` [cite: 36]
*  *Invalid:* `count` (starts lowercase), `2Count` (starts with digit), `myVariable` (starts lowercase) [cite: 37]

---

## 3. Literal Formats
[cite_start]The language supports the following primitive data types[cite: 169]:

| Type | Format / Regex | Valid Examples |
| :--- | :--- | :--- |
| **Integer** | Optional sign, 1+ digits (`[+-]?[0-9]+`). | [cite_start]`42`, `+100`, `-567`, `0` [cite: 39] |
| **Float** | Optional sign, digits, mandatory decimal, 1-6 fraction digits, optional exponent. | [cite_start]`3.14`, `-0.123456`, `1.5e10` [cite: 42] |
| **String** | Enclosed in double quotes. [cite_start]Supports escapes `\n`, `\t`, `\r`, `\"`, `\\`. | `"Hello World\n"`, `"Test"` [cite: 45, 46] |
| **Character**| Enclosed in single quotes. Single char or escape sequence. | [cite_start]`'a'`, `'\n'`, `'\\'` [cite: 48] |
| **Boolean** | Exact case-sensitive match (`true|false`). | [cite_start]`true`, `false` [cite: 50] |

---

## 4. Operators & Precedence
[cite_start]Operators are evaluated based on the following precedence (Level 1 is highest)[cite: 170]:

| Precedence | Category | Operators | Associativity |
| :--- | :--- | :--- | :--- |
| 1 | Increment / Decrement | [cite_start]`++`, `--` [cite: 60] | Right-to-Left |
| 2 | Logical NOT | [cite_start]`!` [cite: 57] | Right-to-Left |
| 3 | Exponentiation | [cite_start]`**` [cite: 55] | Right-to-Left |
| 4 | Multiplicative | [cite_start]`*`, `/`, `%` [cite: 52] | Left-to-Right |
| 5 | Additive | [cite_start]`+`, `-` [cite: 52] | Left-to-Right |
| 6 | Relational | [cite_start]`<`, `>`, `<=`, `>=`, `==`, `!=` [cite: 56] | Left-to-Right |
| 7 | Logical AND | [cite_start]`&&` [cite: 57] | Left-to-Right |
| 8 | Logical OR | [cite_start]`||` [cite: 57] | Left-to-Right |
| 9 | Assignment | [cite_start]`=`, `+=`, `-=`, `*=`, `/=` [cite: 58] | Right-to-Left |

---

## 5. Comment Syntax
The scanner ignores comments but tracks lines correctly[cite: 70].
* [cite_start]**Single-line Comments:** Start with `##` and end at the newline[cite: 65].
* [cite_start]**Multi-line Comments:** Enclosed within `#*` and `*#`[cite: 66].

```text
program 1
start
    ## A simple greeting program
    declare User age = 0
    output "Enter your age: "
    input User age
    
    condition (User age >= 18) {
        output "You are an adult.\n"
    } else {
        output "You are a minor.\n"
    }
finish
program 2
start
    #* Calculate the sum of numbers
       from 1 to 10 *#
    declare Total sum = 0
    declare Counter = 1
    
    loop (Counter <= 10) {
        Total sum += Counter
        Counter++
    }
    
    output "Sum is: "
    output Total sum
finish
program 3
function Calculate area(Radius) {
    declare Pi value = 3.14159
    return Pi value * (Radius ** 2)
}

start
    declare My radius = +5.5
    declare Is valid = true
    
    condition (Is valid == true) {
        declare Area = Calculate area(My radius)
        output Area
    }
finish
## This is a single-line comment
#* This is a multi-line
   comment block *#

7. Compilation and Execution Instructions
Prerequisites
Java Development Kit (JDK) 8 or higher installed.

JFlex installed (for Part 2 compilation).

Part 1: Manual Scanner Execution
Open terminal in the src/ directory.

Compile the Java files:

Bash
javac ManualScanner.java Token.java TokenType.java SymbolTable.java ErrorHandler.java ErrorType.java
Run the scanner against a test file (e.g., test1.lang in the tests directory):

Bash
java ManualScanner ../tests/test1.lang
Part 2: JFlex Scanner Execution
Open terminal in the src/ directory.

Generate the lexer using JFlex:

Bash
jflex Scanner.flex
Compile the generated Yylex.java and required files:

Bash
javac Yylex.java Token.java TokenType.java Main.java
Run the scanner against a test file:

Bash
java Main ../tests/test1.lang
8. Team Members

Muhammad Tayyab - 23i-0738 


Abdul Mateen    - 23i-0752
