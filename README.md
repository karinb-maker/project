# How good are the tests in HumanEval-X?

This tool measures the quality of the hidden tests of three Java problems from the HumanEval-X benchmark. It is written in Java and runs with one command.

| Problem | Method | Why we chose it |
| --- | --- | --- |
| Java/71 | `triangleArea` | Easy: one condition and one formula |
| Java/124 | `validDate` | Medium: many rules, so many boundaries to test |
| Java/160 | `doAlgebra` | Hard: operator priority and order of evaluation, with only 4 checks |

## Extract the problems from the dataset

You need a JDK, version 17 or later. Run this from the main folder of the repository:

```
java -cp lib/gson-2.13.2.jar src/ExtractJava.java
```

It reads the dataset and saves each problem (prompt, solution and tests) in `extracted_java/<problem>/Main.java`. The JSON is read with the [Gson](https://github.com/google/gson) library (Apache License 2.0), which is included in `lib`.

## Run the mutation testing

Windows:

```
.\mvnw.cmd
```

Linux or macOS:

```
sh mvnw
```

The first run needs an internet connection, because it downloads Maven and the libraries. The mutants are created by PIT (https://pitest.org), and the results are saved in `results/mutants.csv` and `results/mutation_summary.csv`. It covers all three problems.

## Repository structure

| Path | What it is |
| --- | --- |
| `data/` | The HumanEval-X Java dataset |
| `problems/` | One folder per problem: solution, tests and our analysis |
| `src/` | The code of the tool |
| `lib/` | The Gson library |
| `results/` | The output of the tool |
| `pom.xml`, `mvnw`, `mvnw.cmd` | Maven settings, and the command that runs the tool |
| `DELETE_report.txt`, `DELETE_slides.txt`, `DELETE_video.txt` | Placeholders for files that are still missing |

The files that start with `DELETE_` are placeholders in Hebrew. Each one says what goes there and what it should look like. Delete them before submission.
