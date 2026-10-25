package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu for employee checkout, inventory management, and purchase history.
 */
public class ClothingSystemConsole {
    private final ClothingSystem clothingSystem;
    private final Scanner input;
    private final java.io.PrintStream output;

    /**
     * Creates the console for one clothing system.
     *
     * @param clothingSystem - employees, inventory, and purchases
     * @param input - input entered by the person using the menu
     * @param output - output shown by the menu
     */
    public ClothingSystemConsole(ClothingSystem clothingSystem, Scanner input, java.io.PrintStream output) {
        this.clothingSystem = clothingSystem;
        this.input = input;
        this.output = output;
    }

    /**
     * Shows the main menu until the person chooses to exit.
     */
    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            running = handleMainMenuChoice(readMenuChoice());
        }
    } //run

    /**
     * Prints the main menu.
     */
    private void printMainMenu() {
        output.println("Employee Clothing Management System");
        output.println("1. Check out clothing");
        output.println("2. Manage inventory");
        output.println("3. View purchase history");
        output.println("4. Exit");
    } //printMainMenu

    /**
     * Handles one main menu choice.
     *
     * @param choice - menu choice
     * @return - false when the person chooses to exit
     */
    private boolean handleMainMenuChoice(int choice) {
        if (choice == 1) {
            checkoutClothing();
        } else if (choice == 2) {
            manageInventory();
        } else if (choice == 3) {
            viewPurchaseHistory();
        } else if (choice == 4) {
            return false;
        } else {
            output.println("Enter a choice from 1 to 4.");
        }
        return true;
    } //handleMainMenuChoice

    /**
     * Lets an employee select clothing and confirm a purchase.
     */
    private void checkoutClothing() {
        try {
            Employee employee = readEmployeeForCheckout();
            if (employee == null) {
                return;
            }
            List<CheckoutRequestItem> requestedItems = readCheckoutItems();
            if (requestedItems.isEmpty()) {
                output.println("No items selected.");
                return;
            }
            confirmAndCompleteCheckout(employee, requestedItems);
        } catch (IllegalArgumentException | ArithmeticException exception) {
            output.println(exception.getMessage());
        }
    } //checkoutClothing

    /**
     * Reads the employee id for checkout.
     *
     * @return - employee making the purchase, or null when the id is not registered
     */
    private Employee readEmployeeForCheckout() {
        int employeeId = readInt("Employee id:");
        try {
            Employee employee = clothingSystem.findByEmployeeId(employeeId);
            output.println("Allowance: " + Account.formatCentsAsDollars(employee.getEmployeeAccount().getAccountBalance()));
            return employee;
        } catch (IllegalArgumentException exception) {
            output.println(exception.getMessage());
            return null;
        }
    } //readEmployeeForCheckout

    /**
     * Reads clothing names and quantities until the employee enters done.
     *
     * @return - requested clothing items
     */
    private List<CheckoutRequestItem> readCheckoutItems() {
        List<CheckoutRequestItem> requestedItems = new ArrayList<>();
        printClothingCatalogue();
        boolean selectingItems = true;
        while (selectingItems) {
            selectingItems = readOneCheckoutItem(requestedItems);
        }
        return requestedItems;
    } //readCheckoutItems

    /**
     * Reads one clothing request.
     *
     * @param requestedItems - requested clothing items collected so far
     * @return - true when the employee wants to enter another item
     */
    private boolean readOneCheckoutItem(List<CheckoutRequestItem> requestedItems) {
        String itemName = readLine("Enter clothing name, or done:");
        if (itemName.equalsIgnoreCase("done")) {
            return false;
        }
        try {
            addCheckoutItem(requestedItems, itemName);
        } catch (IllegalArgumentException exception) {
            output.println(exception.getMessage());
        }
        return true;
    } //readOneCheckoutItem

    /**
     * Adds one available clothing request.
     *
     * @param requestedItems - requested clothing items collected so far
     * @param itemName - clothing name
     */
    private void addCheckoutItem(List<CheckoutRequestItem> requestedItems, String itemName) {
        Clothing clothing = clothingSystem.findClothing(itemName);
        int quantity = readInt("Quantity:");
        if (!clothingSystemIsAvailable(itemName, quantity)) {
            output.println("That quantity is not available.");
            return;
        }
        requestedItems.add(new CheckoutRequestItem(clothing, quantity));
    } //addCheckoutItem

    /**
     * Checks whether the requested quantity is available.
     *
     * @param itemName - clothing name
     * @param quantity - quantity needed
     * @return - true when that quantity is in stock
     */
    private boolean clothingSystemIsAvailable(String itemName, int quantity) {
        if (quantity < 1) {
            return false;
        }
        return clothingSystem.getQuantityAvailable(itemName) >= quantity;
    } //clothingSystemIsAvailable

    /**
     * Shows the prepared amounts and completes the purchase when the employee agrees.
     *
     * @param employee - employee making the purchase
     * @param requestedItems - requested clothing items
     */
    private void confirmAndCompleteCheckout(Employee employee, List<CheckoutRequestItem> requestedItems) {
        PendingCheckout pendingCheckout = clothingSystem.prepareCheckout(employee, requestedItems);
        printPendingCheckout(pendingCheckout);
        if (!employeeApprovesCheckout(pendingCheckout)) {
            output.println("Purchase cancelled.");
            return;
        }
        Purchase purchase = clothingSystem.completeCheckout(employee, requestedItems, pendingCheckout, true);
        output.println("Purchase complete.");
        output.println("Allowance: " + Account.formatCentsAsDollars(
                purchase.getEmployeeWhoMadeThePurchase().getEmployeeAccount().getAccountBalance()));
    } //confirmAndCompleteCheckout

    /**
     * Prints the captured checkout amounts.
     *
     * @param pendingCheckout - checkout amounts shown to the employee
     */
    private void printPendingCheckout(PendingCheckout pendingCheckout) {
        output.println("Total: " + Account.formatCentsAsDollars(pendingCheckout.getTotalPurchaseCost()));
        output.println("Allowance used: " + Account.formatCentsAsDollars(pendingCheckout.getAllowanceUsedForPurchase()));
        output.println("Payroll deduction: "
                + Account.formatCentsAsDollars(pendingCheckout.getAmountToBeDeductedFromPayroll()));
    } //printPendingCheckout

    /**
     * Asks the employee to approve a payroll deduction and the purchase.
     *
     * @param pendingCheckout - checkout amounts shown to the employee
     * @return - true when the employee agrees to complete the purchase
     */
    private boolean employeeApprovesCheckout(PendingCheckout pendingCheckout) {
        if (pendingCheckout.getAmountToBeDeductedFromPayroll() > 0) {
            boolean approvesPayrollDeduction = readYesOrNo("Deduct "
                    + Account.formatCentsAsDollars(pendingCheckout.getAmountToBeDeductedFromPayroll())
                    + " from the next paycheck? (Y/N):");
            if (!approvesPayrollDeduction) {
                return false;
            }
        }
        return readYesOrNo("Complete this purchase? (Y/N):");
    } //employeeApprovesCheckout

    /**
     * Shows the inventory menu until the person goes back.
     */
    private void manageInventory() {
        boolean managingInventory = true;
        while (managingInventory) {
            printInventoryMenu();
            managingInventory = handleInventoryChoice(readMenuChoice());
        }
    } //manageInventory

    /**
     * Prints the inventory menu.
     */
    private void printInventoryMenu() {
        output.println("1. List clothing");
        output.println("2. Add clothing");
        output.println("3. Restock clothing");
        output.println("4. Register employee");
        output.println("5. Back");
    } //printInventoryMenu

    /**
     * Handles one inventory menu choice.
     *
     * @param choice - menu choice
     * @return - false when the person goes back
     */
    private boolean handleInventoryChoice(int choice) {
        try {
            return performInventoryChoice(choice);
        } catch (IllegalArgumentException | ArithmeticException exception) {
            output.println(exception.getMessage());
            return true;
        }
    } //handleInventoryChoice

    /**
     * Performs one inventory menu choice.
     *
     * @param choice - menu choice
     * @return - false when the person goes back
     */
    private boolean performInventoryChoice(int choice) {
        if (choice == 1) {
            printClothingCatalogue();
        } else if (choice == 2) {
            addClothing();
        } else if (choice == 3) {
            restockClothing();
        } else if (choice == 4) {
            registerEmployee();
        } else if (choice == 5) {
            return false;
        } else {
            output.println("Enter a choice from 1 to 5.");
        }
        return true;
    } //performInventoryChoice

    /**
     * Prints every clothing item and its stock.
     */
    private void printClothingCatalogue() {
        List<Clothing> clothingItems = clothingSystem.getClothingItems();
        if (clothingItems.isEmpty()) {
            output.println("No clothing items.");
            return;
        }
        for (int i = 0; i < clothingItems.size(); i++) {
            printClothingItem(clothingItems.get(i));
        }
    } //printClothingCatalogue

    /**
     * Prints one clothing item.
     *
     * @param clothing - clothing item to print
     */
    private void printClothingItem(Clothing clothing) {
        output.println(clothing.getItemName() + " (" + clothing.getItemType() + ") "
                + Account.formatCentsAsDollars(clothing.getItemPrice())
                + ", stock " + clothing.getQuantityAvailable());
    } //printClothingItem

    /**
     * Adds a clothing item from entered values.
     */
    private void addClothing() {
        String itemName = readLine("Clothing name:");
        String itemType = readLine("Clothing type:");
        int itemPrice = Account.parseDollarsToCents(readLine("Price in dollars:"));
        int quantity = readInt("Quantity:");
        clothingSystem.addClothing(itemName, itemType, itemPrice, quantity);
        output.println("Clothing added.");
    } //addClothing

    /**
     * Adds stock to a clothing item.
     */
    private void restockClothing() {
        String itemName = readLine("Clothing name:");
        int quantity = readInt("Quantity to add:");
        clothingSystem.restock(itemName, quantity);
        output.println("Stock updated.");
    } //restockClothing

    /**
     * Registers an employee from entered values.
     */
    private void registerEmployee() {
        String firstName = readLine("First name:");
        String lastName = readLine("Last name:");
        String middleName = blankToNull(readLine("Middle name:"));
        String preferredName = blankToNull(readLine("Preferred name:"));
        int employeeId = readInt("Employee id:");
        clothingSystem.registerEmployee(firstName, lastName, middleName, preferredName, employeeId);
        output.println("Employee registered.");
    } //registerEmployee

    /**
     * Prints completed purchases for every employee or one employee.
     */
    private void viewPurchaseHistory() {
        String employeeChoice = readLine("Enter employee id, or all:");
        if (employeeChoice.equalsIgnoreCase("all")) {
            printPurchases(clothingSystem.getPurchases());
            return;
        }
        printPurchasesForEmployee(employeeChoice);
    } //viewPurchaseHistory

    /**
     * Prints purchases for an entered employee id.
     *
     * @param employeeChoice - employee id entered by the person
     */
    private void printPurchasesForEmployee(String employeeChoice) {
        if (!isInteger(employeeChoice)) {
            output.println("Employee cannot be found");
            return;
        }
        try {
            printPurchases(clothingSystem.getPurchasesFor(Integer.parseInt(employeeChoice)));
        } catch (IllegalArgumentException exception) {
            output.println(exception.getMessage());
        }
    } //printPurchasesForEmployee

    /**
     * Prints a list of completed purchases.
     *
     * @param purchases - completed purchases
     */
    private void printPurchases(List<Purchase> purchases) {
        if (purchases.isEmpty()) {
            output.println("No purchases.");
            return;
        }
        for (int i = 0; i < purchases.size(); i++) {
            printPurchase(purchases.get(i));
        }
    } //printPurchases

    /**
     * Prints one completed purchase.
     *
     * @param purchase - completed purchase
     */
    private void printPurchase(Purchase purchase) {
        Employee employee = purchase.getEmployeeWhoMadeThePurchase();
        output.println(purchase.getPurchaseTimestamp() + " " + employee.getFirstName() + " " + employee.getLastName()
                + " (" + employee.getEmployeeId() + ")");
        output.println("Total: " + Account.formatCentsAsDollars(purchase.getTotalPurchaseCost()));
        output.println("Allowance used: " + Account.formatCentsAsDollars(purchase.getAllowanceUsedForPurchase()));
        output.println("Payroll deduction: "
                + Account.formatCentsAsDollars(purchase.getAmountToBeDeductedFromPayroll()));
    } //printPurchase

    /**
     * Reads a menu number. An invalid entry returns -1.
     *
     * @return - menu number, or -1 when the entry is not a number
     */
    private int readMenuChoice() {
        String choice = readLine("Choice:");
        if (!isInteger(choice)) {
            return -1;
        }
        return Integer.parseInt(choice);
    } //readMenuChoice

    /**
     * Reads a whole number.
     *
     * @param prompt - prompt shown before the entry
     * @return - entered number
     */
    private int readInt(String prompt) {
        String entry = readLine(prompt);
        while (!isInteger(entry)) {
            output.println("Enter a whole number.");
            entry = readLine(prompt);
        }
        return Integer.parseInt(entry);
    } //readInt

    /**
     * Reads a line of text.
     *
     * @param prompt - prompt shown before the entry
     * @return - entered text without surrounding spaces
     */
    private String readLine(String prompt) {
        output.println(prompt);
        return input.nextLine().trim();
    } //readLine

    /**
     * Reads a yes or no answer.
     *
     * @param prompt - prompt shown before the answer
     * @return - true when the answer is yes
     */
    private boolean readYesOrNo(String prompt) {
        String answer = readLine(prompt);
        while (!answer.equalsIgnoreCase("Y") && !answer.equalsIgnoreCase("N")) {
            output.println("Enter Y or N.");
            answer = readLine(prompt);
        }
        return answer.equalsIgnoreCase("Y");
    } //readYesOrNo

    /**
     * Checks whether text is a whole number.
     *
     * @param value - text to check
     * @return - true when every character is a digit
     */
    private boolean isInteger(String value) {
        if (value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    } //isInteger

    /**
     * Converts a blank entry to null.
     *
     * @param value - entered text
     * @return - null when the text is blank
     */
    private String blankToNull(String value) {
        if (value.isBlank()) {
            return null;
        }
        return value;
    } //blankToNull
}
