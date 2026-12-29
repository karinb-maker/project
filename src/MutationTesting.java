import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Mutation testing with PIT.
 * PIT makes small changes (mutants) in the official solution and runs the tests on each one.
 * If a test fails, the mutant is killed. If all the tests pass, it survived.
 */
public class MutationTesting {

    /** The problems to check. To add one, write its OfficialTests class and add its number here. */
    static final String[] PROBLEMS = {"71", "124", "160"};

    public static void main(String[] args) throws IOException, InterruptedException {
        List<String> mutantRows = new ArrayList<>();
        List<String> summaryRows = new ArrayList<>();
        mutantRows.add("problem,tests,line,code,change,result");
        summaryRows.add("problem,tests,killed,total,score_percent");

        for (String id : PROBLEMS) {
            String official = "OfficialTests" + id;
            String improved = "ImprovedTests" + id;
            measure(id, "official", official, mutantRows, summaryRows);
            // The improved tests are optional
            if (Files.exists(Path.of("problems", "Java-" + id, improved + ".java"))) {
                measure(id, "official+improved", official + "," + improved, mutantRows, summaryRows);
            }
        }

        Files.createDirectories(Path.of("results"));
        Files.write(Path.of("results", "mutants.csv"), mutantRows);
        Files.write(Path.of("results", "mutation_summary.csv"), summaryRows);
        System.out.println("Saved results/mutants.csv and results/mutation_summary.csv");
    }

    /** Runs PIT on one problem with the given tests, and adds the results to the two tables. */
    static void measure(String id, String testsName, String testClasses,
                        List<String> mutantRows, List<String> summaryRows)
            throws IOException, InterruptedException {
        Path problemFolder = Path.of("problems", "Java-" + id);
        Path reportFolder = Path.of("target", "pit", id + "-" + testsName);
        runPit("Solution" + id, testClasses, problemFolder, reportFolder);

        List<String> code = Files.readAllLines(problemFolder.resolve("Java_" + id + ".java"));
        int killed = 0;
        int total = 0;

        // One line per mutant: file, class, kind of change, method, line number, result, killing test
        for (String row : Files.readAllLines(reportFolder.resolve("mutations.csv"))) {
            String[] parts = row.split(",");
            String change = describe(parts[2]);
            int line = Integer.parseInt(parts[4]);
            boolean survived = parts[5].equals("SURVIVED") || parts[5].equals("NO_COVERAGE");

            total++;
            if (!survived) {
                killed++;
            }
            String codeLine = code.get(line - 1).trim().replace("\"", "\"\"");
            mutantRows.add(id + "," + testsName + "," + line + ",\"" + codeLine + "\"," + change + ","
                    + (survived ? "survived" : "killed"));
        }

        long score = Math.round(100.0 * killed / total);
        summaryRows.add(id + "," + testsName + "," + killed + "," + total + "," + score);
        System.out.println("Java/" + id + ", " + testsName + " tests: killed " + killed
                + " of " + total + " mutants (" + score + "%)");
    }

    /** Turns the name of a PIT mutator into a short description. */
    static String describe(String mutator) {
        String name = mutator.substring(mutator.lastIndexOf('.') + 1);
        if (name.equals("ConditionalsBoundaryMutator")) return "moved the boundary (< to <= or > to >=)";
        if (name.startsWith("RemoveConditional")) return "made one condition always false";
        if (name.equals("MathMutator")) return "changed the calculation (for example + to - or * to /)";
        if (name.equals("IncrementsMutator")) return "changed ++ to -- or -- to ++";
        if (name.equals("PrimitiveReturnsMutator")) return "returned 0 instead";
        if (name.equals("BooleanTrueReturnValsMutator")) return "returned true instead";
        if (name.equals("BooleanFalseReturnValsMutator")) return "returned false instead";
        return name;
    }

    /** Starts PIT as a separate Java program and waits until it finishes. */
    static void runPit(String solutionClass, String testClasses, Path sources, Path reportFolder)
            throws IOException, InterruptedException {
        Files.createDirectories(reportFolder);
        Path log = reportFolder.resolve("pit.log");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

        Process pit = new ProcessBuilder(
                java, "-cp", System.getProperty("java.class.path"),
                "org.pitest.mutationtest.commandline.MutationCoverageReport",
                "--targetClasses", solutionClass,
                "--targetTests", testClasses,
                "--mutators", "DEFAULTS",
                "--sourceDirs", sources.toString(),
                "--reportDir", reportFolder.toString(),
                "--outputFormats", "CSV,HTML",
                "--timestampedReports=false")
                .redirectErrorStream(true)
                .redirectOutput(log.toFile())
                .start();

        if (pit.waitFor() != 0) {
            throw new IOException("PIT failed. See " + log);
        }
    }
}
