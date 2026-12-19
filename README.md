# Constraint Satisfaction Puzzle Solver

A Java Swing desktop app that solves Sudoku, map colouring and cryptarithmetic puzzles using AC-3, forward checking and MRV ordering. Includes a login screen backed by MySQL.

## Requirements

- Java 25 or newer
- MySQL 8 or newer

## Setup

1. Download `csp-solver.jar` and `csp_app.sql` from the Releases page.
2. Import the database: `mysql -u root -p < csp_app.sql`
3. Create a file named `db.properties` next to the JAR containing:

       db.url=jdbc:mysql://localhost:3306/csp_app
       db.user=root
       db.password=YOUR_PASSWORD

4. Run: `java -jar csp-solver.jar`
