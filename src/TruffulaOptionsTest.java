import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TruffulaOptionsTest {

  @Test
  void testValidDirectoryIsSet(@TempDir File tempDir) throws FileNotFoundException {
    // Arrange: Prepare the arguments with the temp directory
    File directory = new File(tempDir, "subfolder");
    directory.mkdir();
    String directoryPath = directory.getAbsolutePath();
    String[] args = {"-nc", "-h", directoryPath};

    // Act: Create TruffulaOptions instance
    TruffulaOptions options = new TruffulaOptions(args);

    // Assert: Check that the root directory is set correctly
    assertEquals(directory.getAbsolutePath(), options.getRoot().getAbsolutePath());
    assertTrue(options.isShowHidden());
    assertFalse(options.isUseColor());
  }

  @Test
  void testFlagOrderDoesNotMatter(@TempDir File tempDir) throws FileNotFoundException {
    String[] args = {"-h", "-nc", tempDir.getAbsolutePath()};

    TruffulaOptions options = new TruffulaOptions(args);

    assertTrue(options.isShowHidden());
    assertFalse(options.isUseColor());
  }

  @Test
  void testPathOnlyUsesDefaults(@TempDir File tempDir) throws FileNotFoundException {
    String[] args = {tempDir.getAbsolutePath()};

    TruffulaOptions options = new TruffulaOptions(args);

    assertEquals(tempDir.getAbsolutePath(), options.getRoot().getAbsolutePath());
    assertFalse(options.isShowHidden());
    assertTrue(options.isUseColor());
  }

  @Test
  void testOnlyHiddenFlag(@TempDir File tempDir) throws FileNotFoundException {
    TruffulaOptions options = new TruffulaOptions(new String[] {"-h", tempDir.getAbsolutePath()});

    assertTrue(options.isShowHidden());
    assertTrue(options.isUseColor());
  }

  @Test
  void testOnlyNoColorFlag(@TempDir File tempDir) throws FileNotFoundException {
    TruffulaOptions options = new TruffulaOptions(new String[] {"-nc", tempDir.getAbsolutePath()});

    assertFalse(options.isShowHidden());
    assertFalse(options.isUseColor());
  }

  @Test
  void testRelativePath() throws FileNotFoundException {
    TruffulaOptions options = new TruffulaOptions(new String[] {"."});

    assertEquals(new File(".").getAbsolutePath(), options.getRoot().getAbsolutePath());
  }

  @Test
  void testEmptyArgsThrows() {
    assertThrows(IllegalArgumentException.class, () -> new TruffulaOptions(new String[] {}));
  }

  @Test
  void testMissingPathThrows() {
    assertThrows(IllegalArgumentException.class, () -> new TruffulaOptions(new String[] {"-h", "-nc"}));
  }

  @Test
  void testUnknownFlagThrows(@TempDir File tempDir) {
    String[] args = {"-x", tempDir.getAbsolutePath()};
    assertThrows(IllegalArgumentException.class, () -> new TruffulaOptions(args));
  }

  @Test
  void testNonexistentDirectoryThrows(@TempDir File tempDir) {
    File missing = new File(tempDir, "doesNotExist");
    String[] args = {missing.getAbsolutePath()};
    assertThrows(FileNotFoundException.class, () -> new TruffulaOptions(args));
  }

  @Test
  void testFileInsteadOfDirectoryThrows(@TempDir File tempDir) throws IOException {
    File file = new File(tempDir, "file.txt");
    assertTrue(file.createNewFile());
    String[] args = {file.getAbsolutePath()};
    assertThrows(FileNotFoundException.class, () -> new TruffulaOptions(args));
  }
}
