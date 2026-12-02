package io.quarkus.deployment.pkg.jar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FastJarPermissionsTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void assumePosix() {
        assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"));
    }

    @Test
    void makeReadableDoesNotGrantMoreThanTheUmaskAllows() throws IOException {
        Path file = createFile("rw-------");

        AbstractFastJarBuilder.makeReadable(file, PosixFilePermissions.fromString("rw-r-----"));

        assertThat(PosixFilePermissions.toString(Files.getPosixFilePermissions(file))).isEqualTo("rw-r-----");
    }

    @Test
    void makeReadableKeepsExistingPermissions() throws IOException {
        Path file = createFile("rwxr-x---");

        AbstractFastJarBuilder.makeReadable(file, PosixFilePermissions.fromString("rw-------"));

        assertThat(PosixFilePermissions.toString(Files.getPosixFilePermissions(file))).isEqualTo("rwxr-x---");
    }

    @Test
    void makeReadableGrantsReadToEveryoneWithPermissiveUmask() throws IOException {
        Path file = createFile("rw-------");

        AbstractFastJarBuilder.makeReadable(file, PosixFilePermissions.fromString("rw-r--r--"));

        assertThat(PosixFilePermissions.toString(Files.getPosixFilePermissions(file))).isEqualTo("rw-r--r--");
    }

    @Test
    void makeReadableHandlesFileWithoutPermissions() throws IOException {
        Path file = createFile("---------");

        AbstractFastJarBuilder.makeReadable(file, PosixFilePermissions.fromString("rw-r-----"));

        assertThat(PosixFilePermissions.toString(Files.getPosixFilePermissions(file))).isEqualTo("r--r-----");
    }

    private Path createFile(String permissions) throws IOException {
        Path file = Files.createFile(tempDir.resolve("file"));
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString(permissions));
        return file;
    }
}
