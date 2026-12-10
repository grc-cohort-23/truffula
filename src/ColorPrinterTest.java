import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColorPrinterTest {

  @Test
  void testPrintlnWithRedColorAndReset() {
    // Arrange: Capture the printed output
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(outputStream);

    ColorPrinter printer = new ColorPrinter(printStream);
    printer.setCurrentColor(ConsoleColor.RED);

    // Act: Print the message
    String message = "I speak for the trees";
    printer.println(message);


    String expectedOutput = ConsoleColor.RED + "I speak for the trees" + System.lineSeparator() + ConsoleColor.RESET;

    // Assert: Verify the printed output
    assertEquals(expectedOutput, outputStream.toString());
  }

  @Test
  void testPrintWithResetAddsResetCode() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream), ConsoleColor.GREEN);

    printer.print("Truffula", true);

    assertEquals(ConsoleColor.GREEN + "Truffula" + ConsoleColor.RESET, outputStream.toString());
  }

  @Test
  void testPrintWithoutResetOmitsResetCode() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream), ConsoleColor.BLUE);

    printer.print("Lorax", false);

    assertEquals(ConsoleColor.BLUE + "Lorax", outputStream.toString());
  }

  @Test
  void testPrintDefaultsToReset() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream), ConsoleColor.YELLOW);

    printer.print("Thneed");

    assertEquals(ConsoleColor.YELLOW + "Thneed" + ConsoleColor.RESET, outputStream.toString());
  }

  @Test
  void testPrintlnWithoutReset() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream), ConsoleColor.CYAN);

    printer.println("Once-ler", false);

    assertEquals(ConsoleColor.CYAN + "Once-ler" + System.lineSeparator(), outputStream.toString());
  }

  @Test
  void testDefaultColorIsWhite() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream));

    assertEquals(ConsoleColor.WHITE, printer.getCurrentColor());

    printer.print("Bar-ba-loot");

    assertEquals(ConsoleColor.WHITE + "Bar-ba-loot" + ConsoleColor.RESET, outputStream.toString());
  }

  @Test
  void testChangingColorBetweenPrints() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream));

    printer.setCurrentColor(ConsoleColor.RED);
    printer.print("A");
    printer.setCurrentColor(ConsoleColor.PURPLE);
    printer.print("B");

    String expected = ConsoleColor.RED + "A" + ConsoleColor.RESET
        + ConsoleColor.PURPLE + "B" + ConsoleColor.RESET;
    assertEquals(expected, outputStream.toString());
  }

  @Test
  void testPrintEmptyMessage() {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ColorPrinter printer = new ColorPrinter(new PrintStream(outputStream), ConsoleColor.BLACK);

    printer.print("");

    assertEquals(ConsoleColor.BLACK.toString() + ConsoleColor.RESET, outputStream.toString());
  }
}
