import os

exts = (".java", ".xml", ".json", ".md", ".properties", ".yml")
ignore_dirs = {"target", "data", "out", "build"}
lines = ["# Full Project Codebase: leonardo-c0dex\n\n## Directory Tree\n```text\n"]

for root, dirs, files in os.walk("."):
    dirs[:] = sorted([d for d in dirs if not d.startswith(".") and d not in ignore_dirs])
    for f in sorted(files):
        if not f.startswith(".") and f != "CODEBASE.md":
            lines.append(os.path.join(root, f)[2:].replace("\\", "/") + "\n")

lines.append("```\n\n")

for root, dirs, files in os.walk("."):
    dirs[:] = sorted([d for d in dirs if not d.startswith(".") and d not in ignore_dirs])
    for f in sorted(files):
        if f.endswith(exts) and f != "CODEBASE.md":
            filepath = os.path.join(root, f)
            if os.path.getsize(filepath) > 100_000:
                continue
            path = filepath[2:].replace("\\", "/")
            ext = f.rsplit(".", 1)[-1]
            lines.append(f"---\n## File: `{path}`\n```{ext}\n")
            with open(filepath, "r", encoding="utf-8", errors="replace") as fp:
                lines.append(fp.read())
            lines.append("\n```\n\n")

with open("CODEBASE.md", "w", encoding="utf-8") as out:
    out.writelines(lines)
