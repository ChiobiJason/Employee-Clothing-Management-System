package org.example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClothingInventoryTest {

    @Test
    void addClothingMakesTheItemAvailableToView() {
        ClothingInventory inventory = new ClothingInventory();
        Clothing shirt = new Clothing("Polo Shirt", "Shirt", 1500, 4);

        inventory.addClothing(shirt);

        assertEquals(List.of(shirt), inventory.getClothingItems());
        assertEquals(shirt, inventory.findClothing("Polo Shirt"));
        assertEquals(4, inventory.getQuantityAvailable("Polo Shirt"));
        assertTrue(inventory.isAvailable("Polo Shirt", 4));
        assertFalse(inventory.isAvailable("Polo Shirt", 5));
    }

    @Test
    void restockIncreasesTheQuantityCheckoutUses() {
        ClothingInventory inventory = new ClothingInventory();
        Clothing shirt = new Clothing("Polo Shirt", "Shirt", 1500, 1);
        inventory.addClothing(shirt);

        inventory.restock("Polo Shirt", 3);

        assertEquals(4, inventory.getQuantityAvailable("Polo Shirt"));
        assertEquals(4, shirt.getQuantityAvailable());
    }

    @Test
    void inventoryRejectsMissingDuplicateAndInvalidRequests() {
        ClothingInventory inventory = new ClothingInventory();
        inventory.addClothing(new Clothing("Polo Shirt", "Shirt", 1500, 2));

        assertThrows(IllegalArgumentException.class, () -> inventory.addClothing(null));
        assertThrows(IllegalArgumentException.class,
                () -> inventory.addClothing(new Clothing("Polo Shirt", "Shirt", 2000, 1)));
        assertThrows(IllegalArgumentException.class, () -> inventory.findClothing("Cap"));
        assertThrows(IllegalArgumentException.class, () -> inventory.findClothing("  "));
        assertThrows(IllegalArgumentException.class, () -> inventory.isAvailable("Polo Shirt", 0));
        assertThrows(IllegalArgumentException.class, () -> inventory.restock("Polo Shirt", 0));
        assertEquals(2, inventory.getQuantityAvailable("Polo Shirt"));
    }

    @Test
    void clothingListCannotBeModified() {
        ClothingInventory inventory = new ClothingInventory();
        inventory.addClothing(new Clothing("Polo Shirt", "Shirt", 1500, 1));

        assertThrows(UnsupportedOperationException.class, () -> inventory.getClothingItems().clear());
    }

    @Test
    void checkoutUsesCatalogueStockAndTheEmployeeAllowance() {
        ClothingInventory inventory = new ClothingInventory();
        EmployeeDirectory directory = new EmployeeDirectory();
        Clothing shirt = new Clothing("Polo Shirt", "Shirt", 1500, 2);
        Employee employee = new Employee("Jane", "Doe", 101);
        inventory.addClothing(shirt);
        directory.registerEmployee(employee);
        CheckoutService checkoutService = new CheckoutService(
                directory.findByEmployeeId(101),
                List.of(new CheckoutRequestItem(inventory.findClothing("Polo Shirt"), 1))
        );

        checkoutService.completeCheckout(checkoutService.prepareCheckout(), false);

        assertEquals(1, inventory.getQuantityAvailable("Polo Shirt"));
        assertEquals(2500, directory.getAllowanceBalance(101));
    }
}
