package org.example;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClothingSystemConsoleTest {

    @Test
    void employeeCanRegisterClothingAndCompleteACheckout() throws Exception {
        Path storageFile = Files.createTempDirectory("clothing-console").resolve("clothing-system.txt");
        String menuInput = """
                2
                4
                Jane
                Doe
                
                
                101
                2
                Polo Shirt
                Shirt
                15.00
                2
                5
                1
                101
                Polo Shirt
                1
                done
                y
                3
                all
                4
                """;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Main.run(storageFile, new Scanner(menuInput), new PrintStream(output, true, StandardCharsets.UTF_8));

        String menuOutput = output.toString(StandardCharsets.UTF_8);
        assertTrue(menuOutput.contains("Employee registered."));
        assertTrue(menuOutput.contains("Clothing added."));
        assertTrue(menuOutput.contains("Purchase complete."));
        assertTrue(menuOutput.contains("Allowance: $25.00"));
        assertTrue(menuOutput.contains("Total: $15.00"));

        ClothingSystem loadedSystem = new ClothingSystemStore(storageFile).load();
        assertEquals(2500, loadedSystem.getAllowanceBalance(101));
        assertEquals(1, loadedSystem.getQuantityAvailable("Polo Shirt"));
        assertEquals(1, loadedSystem.getPurchases().size());
    }
}
