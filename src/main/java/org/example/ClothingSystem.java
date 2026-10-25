package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * The clothing records used by the console: employees, inventory, checkout,
 * and purchase history. Changes are saved so they survive a restart.
 */
public class ClothingSystem {
    private final EmployeeDirectory employeeDirectory;
    private final ClothingInventory clothingInventory;
    private final PurchaseHistory purchaseHistory;
    private final ClothingSystemStore store;
    private final List<PendingCheckout> completedCheckouts;

    /**
     * Creates a system around existing records and a store.
     *
     * @param employeeDirectory - registered employees
     * @param clothingInventory - clothing catalogue
     * @param purchaseHistory - completed purchases
     * @param store - file that saves these records
     */
    public ClothingSystem(EmployeeDirectory employeeDirectory, ClothingInventory clothingInventory,
                          PurchaseHistory purchaseHistory, ClothingSystemStore store) {
        validateEmployeeDirectory(employeeDirectory);
        validateClothingInventory(clothingInventory);
        validatePurchaseHistory(purchaseHistory);
        validateStore(store);
        this.employeeDirectory = employeeDirectory;
        this.clothingInventory = clothingInventory;
        this.purchaseHistory = purchaseHistory;
        this.store = store;
        this.completedCheckouts = new ArrayList<>();
    }

    /**
     * Registers an employee and saves the records.
     *
     * @param firstName - employee first name
     * @param lastName - employee last name
     * @param middleName - employee middle name
     * @param preferredName - name the employee prefers to use
     * @param employeeId - employee id
     * @return - registered employee
     */
    public Employee registerEmployee(String firstName, String lastName, String middleName, String preferredName,
                                     int employeeId) {
        Employee employee = new Employee(firstName, lastName, middleName, preferredName, employeeId, new Account());
        employeeDirectory.registerEmployee(employee);
        save();
        return employee;
    } //registerEmployee

    /**
     * Adds a clothing item and saves the records.
     *
     * @param itemName - clothing name
     * @param itemType - clothing type
     * @param itemPrice - clothing price in cents
     * @param quantityAvailable - starting quantity in stock
     */
    public void addClothing(String itemName, String itemType, int itemPrice, int quantityAvailable) {
        clothingInventory.addClothing(new Clothing(itemName, itemType, itemPrice, quantityAvailable));
        save();
    } //addClothing

    /**
     * Adds stock to a clothing item and saves the records.
     *
     * @param itemName - clothing name
     * @param quantity - quantity to add
     */
    public void restock(String itemName, int quantity) {
        clothingInventory.restock(itemName, quantity);
        save();
    } //restock

    /**
     * Prepares a checkout without changing stock or the allowance.
     *
     * @param employee - employee making the purchase
     * @param checkoutRequestItems - clothing items the employee wants to purchase
     * @return - pending checkout showing the amounts the employee can approve
     */
    public PendingCheckout prepareCheckout(Employee employee, List<CheckoutRequestItem> checkoutRequestItems) {
        CheckoutService checkoutService = new CheckoutService(employee, checkoutRequestItems, purchaseHistory);
        return checkoutService.prepareCheckout();
    } //prepareCheckout

    /**
     * Completes a pending checkout and saves the purchase, stock, and allowance.
     *
     * @param employee - employee making the purchase
     * @param checkoutRequestItems - clothing items the employee wants to purchase
     * @param pendingCheckout - checkout amounts shown to the employee
     * @param employeeApprovesPayrollDeduction - true when the employee agrees to the paycheck deduction
     * @return - completed purchase
     */
    public Purchase completeCheckout(Employee employee, List<CheckoutRequestItem> checkoutRequestItems,
                                     PendingCheckout pendingCheckout, boolean employeeApprovesPayrollDeduction) {
        validatePendingCheckoutIsOpen(pendingCheckout);
        CheckoutService checkoutService = new CheckoutService(employee, checkoutRequestItems, purchaseHistory);
        Purchase purchase = checkoutService.completeCheckout(pendingCheckout, employeeApprovesPayrollDeduction);
        completedCheckouts.add(pendingCheckout);
        save();
        return purchase;
    } //completeCheckout

    /**
     * Returns every clothing item.
     *
     * @return - clothing items
     */
    public List<Clothing> getClothingItems() {
        return clothingInventory.getClothingItems();
    } //getClothingItems

    /**
     * Finds a clothing item by name.
     *
     * @param itemName - clothing name
     * @return - matching clothing item
     */
    public Clothing findClothing(String itemName) {
        return clothingInventory.findClothing(itemName);
    } //findClothing

    /**
     * Returns the quantity in stock for a clothing item.
     *
     * @param itemName - clothing name
     * @return - quantity in stock
     */
    public int getQuantityAvailable(String itemName) {
        return clothingInventory.getQuantityAvailable(itemName);
    } //getQuantityAvailable

    /**
     * Finds a registered employee by employee id.
     *
     * @param employeeId - employee id
     * @return - matching employee
     */
    public Employee findByEmployeeId(int employeeId) {
        return employeeDirectory.findByEmployeeId(employeeId);
    } //findByEmployeeId

    /**
     * Returns a registered employee's allowance balance in cents.
     *
     * @param employeeId - employee id
     * @return - allowance balance in cents
     */
    public int getAllowanceBalance(int employeeId) {
        return employeeDirectory.getAllowanceBalance(employeeId);
    } //getAllowanceBalance

    /**
     * Returns every completed purchase, oldest first.
     *
     * @return - completed purchases
     */
    public List<Purchase> getPurchases() {
        return purchaseHistory.getPurchases();
    } //getPurchases

    /**
     * Returns one employee's completed purchases, oldest first.
     *
     * @param employeeId - employee id
     * @return - that employee's completed purchases
     */
    public List<Purchase> getPurchasesFor(int employeeId) {
        return purchaseHistory.getPurchasesFor(findByEmployeeId(employeeId));
    } //getPurchasesFor

    /**
     * Returns the employee directory stored by this system.
     *
     * @return - employee directory
     */
    EmployeeDirectory getEmployeeDirectory() {
        return employeeDirectory;
    } //getEmployeeDirectory

    /**
     * Returns the clothing inventory stored by this system.
     *
     * @return - clothing inventory
     */
    ClothingInventory getClothingInventory() {
        return clothingInventory;
    } //getClothingInventory

    /**
     * Returns the purchase history stored by this system.
     *
     * @return - purchase history
     */
    PurchaseHistory getPurchaseHistory() {
        return purchaseHistory;
    } //getPurchaseHistory

    /**
     * Saves the current records.
     */
    private void save() {
        store.save(this);
    } //save

    /**
     * Checks that this pending checkout has not already been completed.
     *
     * @param pendingCheckout - checkout amounts shown to the employee
     */
    private void validatePendingCheckoutIsOpen(PendingCheckout pendingCheckout) {
        if (pendingCheckout == null) {
            throw new IllegalArgumentException("Pending checkout cannot be null");
        } else if (completedCheckouts.contains(pendingCheckout)) {
            throw new IllegalArgumentException("Pending checkout has already been completed");
        }
    } //validatePendingCheckoutIsOpen

    /**
     * Checks that the employee directory exists.
     *
     * @param employeeDirectory - registered employees
     */
    private void validateEmployeeDirectory(EmployeeDirectory employeeDirectory) {
        if (employeeDirectory == null) {
            throw new IllegalArgumentException("Employee directory cannot be null");
        }
    } //validateEmployeeDirectory

    /**
     * Checks that the clothing inventory exists.
     *
     * @param clothingInventory - clothing catalogue
     */
    private void validateClothingInventory(ClothingInventory clothingInventory) {
        if (clothingInventory == null) {
            throw new IllegalArgumentException("Clothing inventory cannot be null");
        }
    } //validateClothingInventory

    /**
     * Checks that the purchase history exists.
     *
     * @param purchaseHistory - completed purchases
     */
    private void validatePurchaseHistory(PurchaseHistory purchaseHistory) {
        if (purchaseHistory == null) {
            throw new IllegalArgumentException("Purchase history cannot be null");
        }
    } //validatePurchaseHistory

    /**
     * Checks that the store exists.
     *
     * @param store - file that saves these records
     */
    private void validateStore(ClothingSystemStore store) {
        if (store == null) {
            throw new IllegalArgumentException("Clothing system store cannot be null");
        }
    } //validateStore
}
