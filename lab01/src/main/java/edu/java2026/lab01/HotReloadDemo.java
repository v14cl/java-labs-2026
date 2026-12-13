package edu.java2026.lab01;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;

public final class HotReloadDemo {
    private static final Duration CHECK_INTERVAL = Duration.ofMillis(250);

    private HotReloadDemo() {}

    public static void main(String[] args) {
        try {
            Path source = args.length == 0 ? defaultSource() : Path.of(args[0]);
            watch(source.toAbsolutePath().normalize());
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            System.err.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static Path defaultSource() throws IOException {
        Path relative = Path.of("src/main/java/edu/java2026/lab01/TestModule.java");
        for (Path module : List.of(Path.of("lab01"), Path.of("."), Path.of("java-labs-2026/lab01"))) {
            Path source = module.resolve(relative);
            if (Files.isRegularFile(source)) {
                return source;
            }
        }
        throw new IOException("TestModule.java was not found. Pass its path as an argument.");
    }

    private static void watch(Path source) throws IOException, InterruptedException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("Run the reloading demo with a JDK that includes javac.");
        }
        if (!Files.isRegularFile(source)) {
            throw new IOException("Source file not found: " + source);
        }

        System.out.println("Watching " + source);
        String previous = null;
        while (true) {
            previous = reloadIfChanged(source, compiler, previous);
            Thread.sleep(CHECK_INTERVAL);
        }
    }

    private static String reloadIfChanged(Path source, JavaCompiler compiler, String previous) throws IOException {
        String current;
        try {
            current = Files.readString(source);
        } catch (NoSuchFileException | MalformedInputException e) {
            return previous;
        }
        if (!current.equals(previous)) {
            compileAndPrint(source.getFileName(), current, compiler);
        }
        return current;
    }

    private static void compileAndPrint(Path fileName, String source, JavaCompiler compiler) throws IOException {
        Path work = Files.createTempDirectory("lab01-reload-");
        try {
            Path snapshot = Files.writeString(work.resolve(fileName), source);
            int exitCode = compiler.run(null, null, null, "-encoding", "UTF-8",
                    "-classpath", work.toString(), "-d", work.toString(), snapshot.toString());
            if (exitCode != 0) {
                System.err.println("Compilation failed. Watching for the next edit.");
                return;
            }

            Path classFile;
            try (var files = Files.walk(work)) {
                classFile = files.filter(file -> file.getFileName().toString().equals("TestModule.class"))
                        .findFirst().orElseThrow(() -> new ClassNotFoundException("TestModule"));
            }
            String relativeName = work.relativize(classFile).toString();
            String className = relativeName.substring(0, relativeName.length() - ".class".length())
                    .replace(work.getFileSystem().getSeparator(), ".");
            ClassLoader loader = new ModuleClassLoader(work);
            Object instance = loader.loadClass(className).getDeclaredConstructor().newInstance();
            System.out.println(instance);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            System.err.println("Could not run the compiled module: " + e.getMessage());
        } finally {
            List<Path> files;
            try (var paths = Files.walk(work)) {
                files = paths.sorted(Comparator.reverseOrder()).toList();
            }
            for (Path file : files) {
                Files.delete(file);
            }
        }
    }

    private static final class ModuleClassLoader extends ClassLoader {
        private final Path classes;

        ModuleClassLoader(Path classes) {
            super(ClassLoader.getPlatformClassLoader());
            this.classes = classes;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            Path file = classes.resolve(name.replace('.', '/') + ".class");
            try {
                byte[] bytes = Files.readAllBytes(file);
                return defineClass(name, bytes, 0, bytes.length);
            } catch (IOException e) {
                throw new ClassNotFoundException(name, e);
            }
        }
    }
}
