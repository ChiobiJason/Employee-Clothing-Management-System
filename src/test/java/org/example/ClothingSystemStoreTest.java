package org.example;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClothingSystemStoreTest {

    @Test
    void savedCheckoutCanBeLoadedAfterARestart() throws Exception {
        Path storageFile = Files.createTempDirectory("clothing-store").resolve("clothing-system.txt");
        ClothingSystem system = new ClothingSystemStore(storageFile).load();
        system.registerEmployee("Jane", "Doe", null, null, 101);
        system.addClothing("Polo Shirt", "Shirt", 1500, 2);
        Employee employee = system.findByEmployeeId(101);
        Clothing shirt = system.findClothing("Polo Shirt");
        List<CheckoutRequestItem> requestedItems = List.of(new CheckoutRequestItem(shirt, 1));
        PendingCheckout pendingCheckout = system.prepareCheckout(employee, requestedItems);

        Purchase purchase = system.completeCheckout(employee, requestedItems, pendingCheckout, false);
        ClothingSystem loadedSystem = new ClothingSystemStore(storageFile).load();

        assertEquals(2500, loadedSystem.getAllowanceBalance(101));
        assertEquals(1, loadedSystem.getQuantityAvailable("Polo Shirt"));
        assertEquals(1, loadedSystem.getPurchases().size());
        assertEquals(purchase.getPurchaseId(), loadedSystem.getPurchases().get(0).getPurchaseId());
        assertEquals(1500, loadedSystem.getPurchases().get(0).getTotalPurchaseCost());
        assertEquals(1500, loadedSystem.getPurchases().get(0).getPurchaseItems().get(0).getPriceAtTimeOfPurchase());
        assertEquals("Jane", loadedSystem.findByEmployeeId(101).getFirstName());
    }
}
