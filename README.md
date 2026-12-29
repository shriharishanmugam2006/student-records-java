# Student records (console)

A console app to add, list, search, update and delete student records, with a class summary.

## Requirements
Java 17 or newer. No libraries needed.

## Build and run
```
javac -d out src/edvyro/students/*.java
java -cp out edvyro.students.Main
java -cp out edvyro.students.SelfCheck
```

## Sample output (part of a test run)
```
Year (1-4): Please type a whole number from 1 to 4.
Marks (0-100): Please type a whole number from 0 to 100.
Saved S001.

Students: 1
Class average: 78.00
Top three:
ID    Name                   Course  Y  Marks
S001  Aarav Shetty           B.Tech  2   78
```

## Design
- Student: holds one record.
- StudentService: all rules and calculations.
- ConsoleApp: menu, input and printing.
- Main: starts the program.
- Bad numbers are asked again; broken rules show a clear message.

## What I would add next
- Save records to a file.
- Sort by name or marks.
