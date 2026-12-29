# How good are the tests in HumanEval-X?

This tool measures the quality of the hidden tests of three Java problems from the HumanEval-X benchmark. It is written in Java and runs with one command.

| Problem | Method | Why we chose it |
| --- | --- | --- |
| Java/71 | `triangleArea` | Easy: one condition and one formula |
| Java/124 | `validDate` | Medium: many rules, so many boundaries to test |
| Java/160 | `doAlgebra` | Hard: operator priority and order of evaluation, with only 4 checks |
