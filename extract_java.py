import gzip
import json
import os

filename = "humaneval_java.jsonl/humaneval_java.jsonl"
output_dir = "extracted_java"
target_rows = {71, 124, 160}  # Change to {70, 123, 159} if counting from line 1

open_func = gzip.open if filename.endswith(".gz") else open

count = 0
with open_func(filename, "rt", encoding="utf-8") as f:
    for index, line in enumerate(f):
        if index not in target_rows:
            continue

        line = line.strip()
        if not line:
            continue

        problem = json.loads(line)
        task_id = problem.get("task_id", f"task_{index}").replace("/", "_")

        task_folder = os.path.join(output_dir, task_id)
        os.makedirs(task_folder, exist_ok=True)

        full_code = (
            problem.get("prompt", "")
            + problem.get("canonical_solution", "")
            + "\n\n"
            + problem.get("test", "")
        )

        java_path = os.path.join(task_folder, "Main.java")
        with open(java_path, "w", encoding="utf-8") as out:
            out.write(full_code)

        print(f"Extracted row {index} ({task_id}) -> {java_path}")
        count += 1

print(f"Done! Extracted {count} files.")