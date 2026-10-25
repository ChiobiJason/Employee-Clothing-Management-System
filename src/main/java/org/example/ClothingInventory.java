package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * The clothing catalogue and its stock. Items are added here, then viewed,
 * restocked, and checked before checkout.
 */
public class ClothingInventory {
    private final List<Clothing> clothingItems;

    /**
     * Creates an empty clothing inventory.
     */
    public ClothingInventory() {
        clothingItems = new ArrayList<>();
    }

    /**
     * Adds a clothing item to the catalogue.
     *
     * @param clothing - clothing item to add
     */
    public void addClothing(Clothing clothing) {
        validateClothing(clothing);
        validateClothingNameIsNew(clothing);
        clothingItems.add(clothing);
    } //addClothing

    /**
     * Returns every clothing item in the catalogue.
     *
     * @return - clothing items
     */
    public List<Clothing> getClothingItems() {
        return List.copyOf(clothingItems);
    } //getClothingItems

    /**
     * Finds a clothing item by its name.
     *
     * @param itemName - clothing name
     * @return - matching clothing item
     */
    public Clothing findClothing(String itemName) {
        validateItemName(itemName);
        return findRequiredClothing(itemName);
    } //findClothing

    /**
     * Returns the quantity in stock for a clothing item.
     *
     * @param itemName - clothing name
     * @return - quantity in stock
     */
    public int getQuantityAvailable(String itemName) {
        return findClothing(itemName).getQuantityAvailable();
    } //getQuantityAvailable

    /**
     * Adds stock to a clothing item already in the catalogue.
     *
     * @param itemName - clothing name
     * @param quantity - quantity to add
     */
    public void restock(String itemName, int quantity) {
        findClothing(itemName).restock(quantity);
    } //restock

    /**
     * Checks whether a clothing item has at least the requested quantity.
     *
     * @param itemName - clothing name
     * @param quantity - quantity needed
     * @return - true when that quantity is in stock
     */
    public boolean isAvailable(String itemName, int quantity) {
        validateRequestedQuantity(quantity);
        return getQuantityAvailable(itemName) >= quantity;
    } //isAvailable

    /**
     * Checks that the clothing item exists.
     *
     * @param clothing - clothing item to add
     */
    private void validateClothing(Clothing clothing) {
        if (clothing == null) {
            throw new IllegalArgumentException("Clothing item cannot be null");
        }
    } //validateClothing

    /**
     * Checks that the catalogue does not already contain this clothing name.
     *
     * @param clothing - clothing item to add
     */
    private void validateClothingNameIsNew(Clothing clothing) {
        if (containsClothingName(clothing.getItemName())) {
            throw new IllegalArgumentException("Clothing item is already in the inventory");
        }
    } //validateClothingNameIsNew

    /**
     * Checks that a clothing name was provided.
     *
     * @param itemName - clothing name
     */
    private void validateItemName(String itemName) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Clothing item name cannot be null or blank");
        }
    } //validateItemName

    /**
     * Checks that the requested quantity is greater than zero.
     *
     * @param quantity - quantity needed
     */
    private void validateRequestedQuantity(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    } //validateRequestedQuantity

    /**
     * Finds a clothing item and reports a missing name.
     *
     * @param itemName - clothing name
     * @return - matching clothing item
     */
    private Clothing findRequiredClothing(String itemName) {
        for (int i = 0; i < clothingItems.size(); i++) {
            Clothing clothing = clothingItems.get(i);
            if (clothing.getItemName().equals(itemName)) {
                return clothing;
            }
        }
        throw new IllegalArgumentException("Clothing item cannot be found");
    } //findRequiredClothing

    /**
     * Checks whether the catalogue already contains a clothing name.
     *
     * @param itemName - clothing name
     * @return - true when the name is already in the catalogue
     */
    private boolean containsClothingName(String itemName) {
        for (int i = 0; i < clothingItems.size(); i++) {
            if (clothingItems.get(i).getItemName().equals(itemName)) {
                return true;
            }
        }
        return false;
    } //containsClothingName
}
