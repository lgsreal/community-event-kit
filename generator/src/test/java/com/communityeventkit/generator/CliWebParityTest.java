package com.communityeventkit.generator;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.communityeventkit.generator.cli.GenerateCommand;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

/**
 * The CLI and the admin route must produce the same bytes: they are two
 * adapters over one service, and this test is what keeps them that way.
 */
@QuarkusTest
class CliWebParityTest {

    @Inject
    GenerationService generation;

    @Inject
    CommandLine.IFactory factory;

    @Test
    void cliAndWebProduceIdenticalAssets() throws IOException {
        Path cliOutput = Files.createTempDirectory("cek-cli");
        int exitCode = new CommandLine(new GenerateCommand(generation), factory)
                .execute(TestEvents.SAMPLE.toString(), "--qr", "--output", cliOutput.toString());
        assertTrue(exitCode == 0, "CLI exited with " + exitCode);

        byte[] fromCli = Files.readAllBytes(cliOutput.resolve("qr-code.png"));
        byte[] fromWeb = given()
                .auth().form("admin", "test-admin-password", TestAuth.FORM)
                .multiPart("locale", "pt-BR")
                .when().post("/admin/generate/qr-code")
                .then().statusCode(200)
                .extract().asByteArray();

        assertArrayEquals(fromCli, fromWeb);
    }

    @Test
    void cliGeneratesTheDefaultAssetSet() throws IOException {
        Path output = Files.createTempDirectory("cek-cli-all");

        new CommandLine(new GenerateCommand(generation), factory)
                .execute(TestEvents.SAMPLE.toString(), "--output", output.toString());

        assertTrue(Files.size(output.resolve("agenda.pdf")) > 0);
        assertTrue(Files.size(output.resolve("youtube-banner.png")) > 0);
        assertTrue(Files.exists(output.resolve("linkedin-post.md")));
        assertTrue(Files.notExists(output.resolve("website.html")), "website is opt-in");
    }

    @Test
    void singleAssetDownloadsLeaveNoTemporaryDirectoryBehind() throws IOException {
        long before = temporaryOutputDirectories();

        given().auth().form("admin", "test-admin-password", TestAuth.FORM)
                .multiPart("locale", "pt-BR")
                .when().post("/admin/generate/qr-code")
                .then().statusCode(200);

        assertTrue(temporaryOutputDirectories() <= before,
                "temporary output directories were not cleaned up");
    }

    private static long temporaryOutputDirectories() throws IOException {
        Path tmp = Path.of(System.getProperty("java.io.tmpdir"));
        try (var entries = Files.list(tmp)) {
            return entries.filter(Files::isDirectory)
                    .filter(path -> path.getFileName().toString().startsWith("cek-output"))
                    .count();
        }
    }

    @Test
    void submittingTheFormWithNoFileFallsBackToTheConfiguredEvent() {
        given().auth().form("admin", "test-admin-password", TestAuth.FORM)
                .multiPart("locale", "en")
                .multiPart("group", "qr")
                .when().post("/admin/generate")
                .then().statusCode(200).contentType(ContentType.HTML);
    }

    @Test
    void webRejectsUnknownGenerators() {
        given().auth().form("admin", "test-admin-password", TestAuth.FORM)
                .multiPart("locale", "pt-BR")
                .when().post("/admin/generate/nope")
                .then().statusCode(404);
    }

    @Test
    void adminPageIsHtml() {
        given().auth().form("admin", "test-admin-password", TestAuth.FORM)
                .when().get("/admin")
                .then().statusCode(200).contentType(ContentType.HTML);
    }
}
