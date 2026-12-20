package group.esploro.regulus.cli.cmd;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DoctorCommandTest {

    @Test
    void emptyDirFailsWithMissingBuildFiles(@TempDir Path tempDir) {
        StringWriter output = new StringWriter();
        int exit = new CommandLine(new DoctorCommand())
                .setOut(new PrintWriter(output))
                .execute("--dir=" + tempDir);
        assertThat(exit).isEqualTo(1);
        assertThat(output.toString())
                .contains("✗ build.gradle.kts missing")
                .contains("✗ application.yaml missing");
    }

    @Test
    void wellFormedDirPasses(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("build.gradle.kts"),
                "dependencies {\n" +
                "    implementation(\"com.google.adk:google-adk:1.2.0\")\n" +
                "    implementation(\"group.esploro:regulus-ai-adk-plugins\")\n" +
                "}\n");
        Path appYaml = tempDir.resolve("src/main/resources/application.yaml");
        Files.createDirectories(appYaml.getParent());
        Files.writeString(appYaml,
                "regulus:\n" +
                "  compliance:\n" +
                "    profiles: [eu-ai-act]\n");

        StringWriter output = new StringWriter();
        int exit = new CommandLine(new DoctorCommand())
                .setOut(new PrintWriter(output))
                .execute("--dir=" + tempDir);
        assertThat(exit).isZero();
        assertThat(output.toString())
                .contains("✓ build.gradle.kts present")
                .contains("✓ ADK dependency declared")
                .contains("✓ Regulus YAML root present")
                .contains("regulus doctor: OK");
    }
}
