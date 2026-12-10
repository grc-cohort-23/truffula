# Truffula Notes
As part of Wave 0, please fill out notes for each of the below files. They are in the order I recommend you go through them. A few bullet points for each file is enough. You don't need to have a perfect understanding of everything, but you should work to gain an idea of how the project is structured and what you'll need to implement. Note that there are programming techniques used here that we have not covered in class! You will need to do some light research around things like enums and and `java.io.File`.

PLEASE MAKE FREQUENT COMMITS AS YOU FILL OUT THIS FILE.

## App.java
Central File, has the Main method and will call out to outside classes and methods

## ConsoleColor.java
Contains ENUMS of basic colors, literally just variables holding the color code value

## ColorPrinter.java / ColorPrinterTest.java
Pretty much like a scanner object and controls what gets printed, where, and what color.

Example Usage:

`ColorPrinter printer = new ColorPrinter(System.out);`
`printer.setCurrentColor(ConsoleColor.RED);`
`printer.println("This is red text");`

## TruffulaOptions.java / TruffulaOptionsTest.java
Is pretty much a options menu for the truffula

## TruffulaPrinter.java / TruffulaPrinterTest.java
Connects truffulaOptions to the rest of the project and incudes the `PrintTree()` method


## AlphabeticalFileSorter.java
Only contains the already finished alphabetical sorting method for the files