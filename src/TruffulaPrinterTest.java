import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TruffulaPrinterTest {

    /**
     * Checks if the current operating system is Windows.
     *
     * This method reads the "os.name" system property and checks whether it
     * contains the substring "win", which indicates a Windows-based OS.
     * 
     * You do not need to modify this method.
     *
     * @return true if the OS is Windows, false otherwise
     */
    private static boolean isWindows() {
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("win");
    }

    /**
     * Creates a hidden file in the specified parent folder.
     * 
     * The filename MUST start with a dot (.).
     *
     * On Unix-like systems, files prefixed with a dot (.) are treated as hidden.
     * On Windows, this method also sets the DOS "hidden" file attribute.
     * 
     * You do not need to modify this method, but you SHOULD use it when creating hidden files
     * for your tests. This will make sure that your tests work on both Windows and UNIX-like systems.
     *
     * @param parentFolder the directory in which to create the hidden file
     * @param filename the name of the hidden file; must start with a dot (.)
     * @return a File object representing the created hidden file
     * @throws IOException if an I/O error occurs during file creation or attribute setting
     * @throws IllegalArgumentException if the filename does not start with a dot (.)
     */
    private static File createHiddenFile(File parentFolder, String filename) throws IOException {
        if(!filename.startsWith(".")) {
            throw new IllegalArgumentException("Hidden files/folders must start with a '.'");
        }
        File hidden = new File(parentFolder, filename);
        hidden.createNewFile();
        if(isWindows()) {
            Path path = Paths.get(hidden.toURI());
            Files.setAttribute(path, "dos:hidden", Boolean.TRUE, LinkOption.NOFOLLOW_LINKS);
        }
        return hidden;
    }

    @Test
    public void testPrintTree_ExactOutput_WithCustomPrintStream(@TempDir File tempDir) throws IOException {
        // Build the example directory structure:
        // myFolder/
        //    .hidden.txt
        //    Apple.txt
        //    banana.txt
        //    Documents/
        //       images/
        //          Cat.png
        //          cat.png
        //          Dog.png
        //       notes.txt
        //       README.md
        //    zebra.txt

        // Create "myFolder"
        File myFolder = new File(tempDir, "myFolder");
        assertTrue(myFolder.mkdir(), "myFolder should be created");

        // Create visible files in myFolder
        File apple = new File(myFolder, "Apple.txt");
        File banana = new File(myFolder, "banana.txt");
        File zebra = new File(myFolder, "zebra.txt");
        apple.createNewFile();
        banana.createNewFile();
        zebra.createNewFile();

        // Create a hidden file in myFolder
        createHiddenFile(myFolder, ".hidden.txt");

        // Create subdirectory "Documents" in myFolder
        File documents = new File(myFolder, "Documents");
        assertTrue(documents.mkdir(), "Documents directory should be created");

        // Create files in Documents
        File readme = new File(documents, "README.md");
        File notes = new File(documents, "notes.txt");
        readme.createNewFile();
        notes.createNewFile();

        // Create subdirectory "images" in Documents
        File images = new File(documents, "images");
        assertTrue(images.mkdir(), "images directory should be created");

        // Create files in images
        File cat = new File(images, "cat.png");
        File dog = new File(images, "Dog.png");
        cat.createNewFile();
        dog.createNewFile();

        // Set up TruffulaOptions with showHidden = false and useColor = true
        TruffulaOptions options = new TruffulaOptions(myFolder, false, true);

        // Capture output using a custom PrintStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(baos);

        // Instantiate TruffulaPrinter with custom PrintStream
        TruffulaPrinter printer = new TruffulaPrinter(options, printStream);

        // Call printTree (output goes to printStream)
        printer.printTree();

        // Retrieve printed output
        String output = baos.toString();
        String nl = System.lineSeparator();

        // Build expected output with exact colors and indentation
        ConsoleColor reset = ConsoleColor.RESET;
        ConsoleColor white = ConsoleColor.WHITE;
        ConsoleColor purple = ConsoleColor.PURPLE;
        ConsoleColor yellow = ConsoleColor.YELLOW;

        StringBuilder expected = new StringBuilder();
        expected.append(white).append("myFolder/").append(nl).append(reset);
        expected.append(purple).append("   Apple.txt").append(nl).append(reset);
        expected.append(purple).append("   banana.txt").append(nl).append(reset);
        expected.append(purple).append("   Documents/").append(nl).append(reset);
        expected.append(yellow).append("      images/").append(nl).append(reset);
        expected.append(white).append("         cat.png").append(nl).append(reset);
        expected.append(white).append("         Dog.png").append(nl).append(reset);
        expected.append(yellow).append("      notes.txt").append(nl).append(reset);
        expected.append(yellow).append("      README.md").append(nl).append(reset);
        expected.append(purple).append("   zebra.txt").append(nl).append(reset);

        // Assert that the output matches the expected output exactly
        assertEquals(expected.toString(), output);
    }

    /** Runs printTree with the given options and returns the captured output. */
    private static String runPrinter(TruffulaOptions options) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        new TruffulaPrinter(options, new PrintStream(baos)).printTree();
        return baos.toString();
    }

    /** Removes ANSI color codes so tests can check structure without color. */
    private static String stripColors(String s) {
        return s.replaceAll("\u001B\\[[0-9;]*m", "");
    }

    // ---------- Wave 4: structure (no color, no order) ----------

    @Test
    public void testEmptyDirectoryPrintsOnlyRoot(@TempDir File tempDir) {
        File root = new File(tempDir, "empty");
        assertTrue(root.mkdir());

        String output = stripColors(runPrinter(new TruffulaOptions(root, false, false)));

        assertEquals("empty/" + System.lineSeparator(), output);
    }

    @Test
    public void testSingleFileIndented(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        assertTrue(root.mkdir());
        new File(root, "a.txt").createNewFile();

        String nl = System.lineSeparator();
        String output = stripColors(runPrinter(new TruffulaOptions(root, false, false)));

        assertEquals("root/" + nl + "   a.txt" + nl, output);
    }

    @Test
    public void testNestedDirectoriesIndentation(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        File sub = new File(root, "sub");
        File deeper = new File(sub, "deeper");
        assertTrue(deeper.mkdirs());
        new File(deeper, "leaf.txt").createNewFile();

        String nl = System.lineSeparator();
        String output = stripColors(runPrinter(new TruffulaOptions(root, false, false)));

        String expected = "root/" + nl
            + "   sub/" + nl
            + "      deeper/" + nl
            + "         leaf.txt" + nl;
        assertEquals(expected, output);
    }

    @Test
    public void testAllFilesAppearRegardlessOfOrder(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        assertTrue(root.mkdir());
        new File(root, "one.txt").createNewFile();
        new File(root, "two.txt").createNewFile();
        assertTrue(new File(root, "dir").mkdir());

        String output = stripColors(runPrinter(new TruffulaOptions(root, false, false)));

        assertTrue(output.contains("   one.txt"));
        assertTrue(output.contains("   two.txt"));
        assertTrue(output.contains("   dir/"));
    }

    // ---------- Wave 5: hidden files ----------

    @Test
    public void testHiddenFilesExcludedByDefault(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        assertTrue(root.mkdir());
        new File(root, "visible.txt").createNewFile();
        createHiddenFile(root, ".secret");

        String output = stripColors(runPrinter(new TruffulaOptions(root, false, false)));

        assertTrue(output.contains("visible.txt"));
        assertFalse(output.contains(".secret"));
    }

    @Test
    public void testHiddenFilesShownWhenEnabled(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        assertTrue(root.mkdir());
        new File(root, "visible.txt").createNewFile();
        createHiddenFile(root, ".secret");

        String output = stripColors(runPrinter(new TruffulaOptions(root, true, false)));

        assertTrue(output.contains("visible.txt"));
        assertTrue(output.contains("   .secret"));
    }

    // ---------- Wave 6: colors ----------

    @Test
    public void testColorsCycleByDepth(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        File a = new File(root, "a");
        File b = new File(a, "b");
        File c = new File(b, "c");
        assertTrue(c.mkdirs());

        String nl = System.lineSeparator();
        ConsoleColor reset = ConsoleColor.RESET;
        String expected = ConsoleColor.WHITE + "root/" + nl + reset
            + ConsoleColor.PURPLE + "   a/" + nl + reset
            + ConsoleColor.YELLOW + "      b/" + nl + reset
            + ConsoleColor.WHITE + "         c/" + nl + reset;

        assertEquals(expected, runPrinter(new TruffulaOptions(root, false, true)));
    }

    @Test
    public void testNoColorPrintsAllWhite(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        File a = new File(root, "a");
        assertTrue(a.mkdirs());
        new File(a, "f.txt").createNewFile();

        String nl = System.lineSeparator();
        ConsoleColor white = ConsoleColor.WHITE;
        ConsoleColor reset = ConsoleColor.RESET;
        String expected = white + "root/" + nl + reset
            + white + "   a/" + nl + reset
            + white + "      f.txt" + nl + reset;

        assertEquals(expected, runPrinter(new TruffulaOptions(root, false, false)));
    }

    @Test
    public void testCustomColorSequence(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        File a = new File(root, "a");
        assertTrue(a.mkdirs());
        new File(a, "f.txt").createNewFile();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        TruffulaOptions options = new TruffulaOptions(root, false, true);
        new TruffulaPrinter(options, new PrintStream(baos),
            List.of(ConsoleColor.RED, ConsoleColor.GREEN)).printTree();

        String nl = System.lineSeparator();
        ConsoleColor reset = ConsoleColor.RESET;
        String expected = ConsoleColor.RED + "root/" + nl + reset
            + ConsoleColor.GREEN + "   a/" + nl + reset
            + ConsoleColor.RED + "      f.txt" + nl + reset;

        assertEquals(expected, baos.toString());
    }

    // ---------- Wave 7: alphabetical order ----------

    @Test
    public void testCaseInsensitiveAlphabeticalOrder(@TempDir File tempDir) throws IOException {
        File root = new File(tempDir, "root");
        assertTrue(root.mkdir());
        new File(root, "zebra.txt").createNewFile();
        new File(root, "Apple.txt").createNewFile();
        new File(root, "banana.txt").createNewFile();
        assertTrue(new File(root, "Middle").mkdir());

        String nl = System.lineSeparator();
        String expected = "root/" + nl
            + "   Apple.txt" + nl
            + "   banana.txt" + nl
            + "   Middle/" + nl
            + "   zebra.txt" + nl;

        assertEquals(expected, stripColors(runPrinter(new TruffulaOptions(root, false, false))));
    }
}
