import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Reads the HumanEval-X dataset and saves each chosen problem as a Main.java file. */
public class ExtractJava {

    /** One line of the dataset. The field names must match the names in the JSON file. */
    static class Problem {
        String task_id;
        String prompt;
        String canonical_solution;
        String test;
    }

    public static void main(String[] args) throws IOException {
        Path dataset = Path.of("humaneval_java.jsonl", "humaneval_java.jsonl");
        Set<String> targets = Set.of("Java/71", "Java/124", "Java/160");
        Gson gson = new Gson();
        int count = 0;

        for (String line : Files.readAllLines(dataset)) {
            Problem problem = gson.fromJson(line, Problem.class);
            // An empty line gives null
            if (problem == null || !targets.contains(problem.task_id)) {
                continue;
            }

            Path folder = Path.of("extracted_java", problem.task_id.replace("/", "_"));
            Files.createDirectories(folder);

            String code = problem.prompt + problem.canonical_solution + "\n\n" + problem.test;
            Path file = folder.resolve("Main.java");
            Files.writeString(file, code);

            System.out.println("Extracted " + problem.task_id + " -> " + file);
            count++;
        }

        System.out.println("Done! Extracted " + count + " files.");
    }
}
