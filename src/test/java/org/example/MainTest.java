package org.example;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void mainOpensTheClothingMenu() throws Exception {
        Path storageFile = Files.createTempDirectory("clothing-main").resolve("clothing-system.txt");
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        Main.run(storageFile, new Scanner("4\n"), new PrintStream(output, true, StandardCharsets.UTF_8));

        String menu = output.toString(StandardCharsets.UTF_8);
        assertTrue(menu.contains("Employee Clothing Management System"));
        assertTrue(menu.contains("1. Check out clothing"));
        assertTrue(menu.contains("4. Exit"));
    }
}
