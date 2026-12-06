package utils.standalone;

import org.maven.util.design.writer.WriterConsole;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.maven.util.design.writer.WriterConsole.println;

/**
 * Утилита генерации актуального дерева каталогов проекта
 */
public final class ProjectTree {

    private static final Set<String> IGNORED_DIRS = Set.of(
            ".git", ".gitignore", ".idea", "target", "build", "out", "node_modules", ".gradle", ".mvn"
    );

    private ProjectTree() {
    }

    static void main() {
        generate2Console(Path.of("."));
    }

    /**
     * Генерирует дерево каталогов от корня проекта и записывает в указанный файл
     */
    public static void generate2Console(Path rootDir) {
        if (rootDir == null) return;

        List<String> lines = new ArrayList<>();
        lines.add(rootDir.toAbsolutePath().normalize().getFileName() + "/");

        try {
            buildTree(rootDir, "", lines);
            println(String.join(System.lineSeparator(), lines));
        } catch (IOException e) {
            WriterConsole.printError(e);
        }
    }

    private static void buildTree(Path currentDir, String prefix, List<String> lines) throws IOException {
        if (!Files.isDirectory(currentDir)) return;

        List<Path> entries;
        try (Stream<Path> stream = Files.list(currentDir)) {
            entries = stream
                    .filter(p -> !IGNORED_DIRS.contains(p.getFileName().toString()))
                    .sorted(Comparator
                            .comparing((Path p) -> !Files.isDirectory(p))
                            .thenComparing(p -> p.getFileName().toString().toLowerCase()))
                    .toList();
        }

        for (int i = 0; i < entries.size(); i++) {
            Path entry = entries.get(i);
            boolean isLast = (i == entries.size() - 1);
            String connector = isLast ? "└── " : "├── ";
            String name = entry.getFileName().toString() + (Files.isDirectory(entry) ? "/" : "");

            lines.add(prefix + connector + name);

            if (Files.isDirectory(entry)) {
                String nextPrefix = prefix + (isLast ? "    " : "│   ");
                buildTree(entry, nextPrefix, lines);
            }
        }
    }
}