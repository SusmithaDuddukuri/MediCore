import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Compiles the app and tests on any operating system: java tools/Build.java */
public class Build {
    public static void main(String[] args) throws IOException {
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) fail("A JDK (not only a JRE) is required");
        Path out = Path.of("out");
        if (Files.exists(out)) {
            try (Stream<Path> old = Files.walk(out)) {
                old.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
        compile(compiler, "src", "out/main", null);
        compile(compiler, "test", "out/test", "out/main");
        System.out.println("Build OK");
    }

    static void compile(javax.tools.JavaCompiler compiler, String source, String target, String classpath) throws IOException {
        List<String> options = new ArrayList<>(List.of("--release", "17", "-encoding", "UTF-8", "-d", target));
        if (classpath != null) options.addAll(List.of("-cp", classpath));
        try (var files = compiler.getStandardFileManager(null, null, null); Stream<Path> walk = Files.walk(Path.of(source))) {
            var units = files.getJavaFileObjectsFromPaths(walk.filter(p -> p.toString().endsWith(".java")).toList());
            if (!compiler.getTask(null, files, null, options, null, units).call()) fail("Compilation failed");
        }
    }

    static void fail(String message) {
        System.err.println(message);
        System.exit(1);
    }
}
