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
java -cp lib/gson-2.13.2.jar ExtractJava.java
```

It reads the dataset and saves each problem (prompt, solution and tests) in `extracted_java/<problem>/Main.java`. The JSON is read with the [Gson](https://github.com/google/gson) library (Apache License 2.0), which is included in `lib`.
