import os

ignore_dirs = {"target", "out", "build", "node_modules", "assets", "fonts", "icons", "avatars"}

def build_bundle(filename, title, roots, exts):
    lines = [f"# {title}: leonardo-c0dex\n\n## Directory Tree\n```text\n"]
    for base in roots:
        if not os.path.exists(base):
            continue
        if os.path.isfile(base):
            lines.append(base.replace("\\", "/") + "\n")
            continue
        for root, dirs, files in os.walk(base):
            dirs[:] = sorted([d for d in dirs if not d.startswith(".") and d not in ignore_dirs and not d.startswith("browser_profile")])
            for f in sorted(files):
                if not f.startswith(".") and f.endswith(exts):
                    lines.append(os.path.join(root, f).replace("\\", "/") + "\n")
    lines.append("```\n\n")

    for base in roots:
        if not os.path.exists(base):
            continue
        targets = [base] if os.path.isfile(base) else []
        if not targets:
            for root, dirs, files in os.walk(base):
                dirs[:] = sorted([d for d in dirs if not d.startswith(".") and d not in ignore_dirs and not d.startswith("browser_profile")])
                for f in sorted(files):
                    if f.endswith(exts):
                        targets.append(os.path.join(root, f))
        for filepath in targets:
            if os.path.getsize(filepath) > 80_000:
                continue
            path = filepath.replace("\\", "/")
            ext = filepath.rsplit(".", 1)[-1]
            lines.append(f"---\n## File: `{path}`\n```{ext}\n")
            with open(filepath, "r", encoding="utf-8", errors="replace") as fp:
                lines.append(fp.read())
            lines.append("\n```\n\n")

    with open(filename, "w", encoding="utf-8") as out:
        out.writelines(lines)

build_bundle("BUNDLE_BACKEND.md", "Backend & Configs", ["pom.xml", "NOTES.md", "configs", "src/main"], (".java", ".xml", ".json", ".md", ".properties", ".yml"))
build_bundle("BUNDLE_FRONTEND.md", "Frontend (data/client)", ["data/client"], (".html", ".css", ".js", ".json"))
