package com.example.ratelimiter;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Architecture guard: the {@code core} package must not depend on Spring.
 *
 * <p>Task: {@code doc/tasks/task000.md}, item 3.
 * Rationale: "core first, framework at the edge" in doc/tech-stack.md.
 */
class CoreIsFrameworkFreeTest {

    // Maven runs tests with the project root as the working directory,
    // so this relative path is stable on any machine.
    private static final Path CORE_SOURCES = Path.of("src/main/java/com/example/ratelimiter/core");

    // Catches both "import org.springframework..." and "import static org.springframework...".
    // A plain contains("import org.springframework") would miss static imports.
    private static final Pattern SPRING_IMPORT =
            Pattern.compile("^\\s*import\\s+(static\\s+)?org\\.springframework\\.", Pattern.MULTILINE);

    @Test
    void core_package_does_not_depend_on_spring() throws IOException {
        // We scan *source* files instead of loaded classes: simple, and no bytecode library needed.
        // ArchUnit would be the heavyweight alternative if the architecture rules ever grow.
        //
        // Files.walk throws if the directory is missing. That is deliberate: if someone renames
        // the package, this guard fails loudly instead of passing vacuously over zero files.
        try (Stream<Path> files = Files.walk(CORE_SOURCES)) {
            List<Path> offenders = files
                    .filter(path -> path.toString().endsWith(".java"))
                    .filter(path -> SPRING_IMPORT.matcher(read(path)).find())
                    .toList();

            // Asserting on the list (not on a boolean) means a failure prints the offending files.
            assertThat(offenders).as("core must stay framework-free").isEmpty();
        }
    }

    // Lambdas in a stream cannot throw checked exceptions, so we wrap IOException.
    private static String read(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
