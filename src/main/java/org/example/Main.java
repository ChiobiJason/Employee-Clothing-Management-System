package org.example;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Starts the Employee Clothing Management System from its saved records.
 */
public class Main {
    /**
     * Loads the saved records and opens the console menu.
     */
    static void main() {
        run(Path.of("data", "clothing-system.txt"), new Scanner(System.in), System.out);
    } //main

    /**
     * Loads records from a file and runs the console with the given input and output.
     *
     * @param storageFile - file that holds the clothing records
     * @param input - input entered by the person using the menu
     * @param output - output shown by the menu
     */
    static void run(Path storageFile, Scanner input, PrintStream output) {
        ClothingSystemStore store = new ClothingSystemStore(storageFile);
        ClothingSystem clothingSystem = store.load();
        new ClothingSystemConsole(clothingSystem, input, output).run();
    } //run
}
