import org.junit.jupiter.api.Test;

/**
 * New checks for validDate. Each one catches a bug that the 16 official tests miss.
 * The JUnit test runs them on the official solution. PIT uses it to measure the improvement.
 * Main runs them on the official solution and on our two wrong programs.
 */
public class ImprovedTests124 {

    /** Runs all the new checks on one solution and returns how many failed. */
    static int countFailures(Solution124 solution) {
        int failures = 0;
        failures += check(solution, "02-01-2000", true);   // first day in February
        failures += check(solution, "02-29-2001", true);   // last valid day in February
        failures += check(solution, "02-30-2000", false);  // one day too many in February
        failures += check(solution, "03-31-2000", true);   // last day of a month with 31 days
        failures += check(solution, "04-01-2000", true);   // first day of a month with 30 days
        failures += check(solution, "04-30-2000", true);   // last day of a month with 30 days
        failures += check(solution, "12-05-2000", true);   // the last month
        failures += check(solution, "06/04/2020", false);  // "/" instead of "-"
        return failures;
    }

    /** Returns 0 if the answer is correct. Otherwise prints the problem and returns 1. */
    static int check(Solution124 solution, String date, boolean expected) {
        boolean actual = solution.validDate(date);
        if (actual == expected) {
            return 0;
        }
        System.out.println("  " + date + ": expected " + expected + " but got " + actual);
        return 1;
    }

    @Test
    void newChecksPass() {
        if (countFailures(new Solution124()) > 0) {
            throw new AssertionError();
        }
    }

    static void run(String name, Solution124 solution) {
        System.out.println(name);
        System.out.println("  failed checks: " + countFailures(solution) + " of 8");
    }

    public static void main(String[] args) {
        run("Official solution", new Solution124());
        run("WrongFebruary124", new WrongFebruary124());
        run("WrongDecember124", new WrongDecember124());
    }
}
