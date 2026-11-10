package com.aotr;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class ApiControllerContractTest {

    @Test
    void controllersStayOnVersionedBackendBoundaryAndDoNotExposeProviderRoutes() throws Exception {
        Path controllers = Path.of("src", "main", "java", "com", "aotr", "controller");
        try (Stream<Path> files = Files.list(controllers)) {
            files.filter(path -> path.toString().endsWith("Controller.java"))
                    .forEach(path -> {
                        try {
                            String source = Files.readString(path);
                            assertThat(source).as(path.toString())
                                    .contains("@RestController", "/api/v1")
                                    .doesNotContain("Azure", "OpenAI", "AzureAiClient");
                        } catch (Exception exception) {
                            throw new IllegalStateException("Could not inspect " + path, exception);
                        }
                    });
        }
    }

    @Test
    void controllerResponsesUseResponseContracts() throws Exception {
        Path controllers = Path.of("src", "main", "java", "com", "aotr", "controller");
        try (Stream<Path> files = Files.list(controllers)) {
            String source = files.filter(path -> path.toString().endsWith("Controller.java"))
                    .map(path -> {
                        try {
                            return Files.readString(path);
                        } catch (Exception exception) {
                            throw new IllegalStateException(exception);
                        }
                    })
                    .reduce("", String::concat);
            assertThat(source)
                    .doesNotContain("import com.aotr.entity.UserAccount",
                            "import com.aotr.entity.Section",
                            "import com.aotr.entity.Subject",
                            "import com.aotr.entity.SourcePack",
                            "import com.aotr.entity.VerificationRecord");
        }
    }
}
