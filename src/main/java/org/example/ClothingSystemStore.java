package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Saves and loads employees, clothing stock, and completed purchases in one
 * text file. Amounts in the file are integer cents.
 */
public class ClothingSystemStore {
    private static final String EMPLOYEES = "EMPLOYEES";
    private static final String CLOTHING = "CLOTHING";
    private static final String PURCHASES = "PURCHASES";
    private static final String FIELD_SEPARATOR = "\t";

    private final Path storageFile;

    /**
     * Creates a store for one file.
     *
     * @param storageFile - file that holds the clothing records
     */
    public ClothingSystemStore(Path storageFile) {
        validateStorageFile(storageFile);
        this.storageFile = storageFile;
    }

    /**
     * Loads records from the file. A missing file starts an empty system.
     *
     * @return - clothing system containing the saved records
     */
    public ClothingSystem load() {
        if (Files.notExists(storageFile)) {
            return createEmptySystem();
        }
        try {
            String fileText = Files.readString(storageFile);
            return loadRecords(fileText);
        } catch (IOException exception) {
            throw new IllegalStateException("Clothing records could not be read", exception);
        }
    } //load

    /**
     * Saves the current employees, stock, and purchases.
     *
     * @param clothingSystem - records to save
     */
    public void save(ClothingSystem clothingSystem) {
        validateClothingSystem(clothingSystem);
        try {
            writeRecords(createRecordText(clothingSystem));
        } catch (IOException exception) {
            throw new IllegalStateException("Clothing records could not be saved", exception);
        }
    } //save

    /**
     * Creates a system with empty records.
     *
     * @return - empty clothing system
     */
    private ClothingSystem createEmptySystem() {
        return new ClothingSystem(new EmployeeDirectory(), new ClothingInventory(), new PurchaseHistory(), this);
    } //createEmptySystem

    /**
     * Loads records from file text.
     *
     * @param fileText - saved clothing records
     * @return - clothing system containing the saved records
     */
    private ClothingSystem loadRecords(String fileText) {
        if (fileText.isBlank()) {
            return createEmptySystem();
        }
        List<String> employeeLines = new ArrayList<>();
        List<String> clothingLines = new ArrayList<>();
        List<String> purchaseLines = new ArrayList<>();
        readSections(fileText.lines().toList(), employeeLines, clothingLines, purchaseLines);

        EmployeeDirectory employeeDirectory = readEmployees(employeeLines);
        ClothingInventory clothingInventory = readClothing(clothingLines);
        PurchaseHistory purchaseHistory = readPurchases(purchaseLines, employeeDirectory, clothingInventory);
        return new ClothingSystem(employeeDirectory, clothingInventory, purchaseHistory, this);
    } //loadRecords

    /**
     * Splits the file into employee, clothing, and purchase lines.
     *
     * @param lines - lines from the file
     * @param employeeLines - employee lines found in the file
     * @param clothingLines - clothing lines found in the file
     * @param purchaseLines - purchase lines found in the file
     */
    private void readSections(List<String> lines, List<String> employeeLines, List<String> clothingLines,
                              List<String> purchaseLines) {
        String section = "";
        for (int i = 0; i < lines.size(); i++) {
            section = addLineToSection(lines.get(i), section, employeeLines, clothingLines, purchaseLines);
        }
    } //readSections

    /**
     * Adds one line to the current section.
     *
     * @param line - line from the file
     * @param section - current section name
     * @param employeeLines - employee lines found in the file
     * @param clothingLines - clothing lines found in the file
     * @param purchaseLines - purchase lines found in the file
     * @return - section name after reading the line
     */
    private String addLineToSection(String line, String section, List<String> employeeLines,
                                    List<String> clothingLines, List<String> purchaseLines) {
        if (line.isBlank()) {
            return section;
        } else if (isSectionHeading(line)) {
            return line;
        } else if (section.equals(EMPLOYEES)) {
            employeeLines.add(line);
            return section;
        } else if (section.equals(CLOTHING)) {
            clothingLines.add(line);
            return section;
        } else if (section.equals(PURCHASES)) {
            purchaseLines.add(line);
            return section;
        }
        throw new IllegalArgumentException("Clothing records contain an unknown section");
    } //addLineToSection

    /**
     * Checks whether a line names a file section.
     *
     * @param line - line from the file
     * @return - true when the line is a section heading
     */
    private boolean isSectionHeading(String line) {
        return line.equals(EMPLOYEES) || line.equals(CLOTHING) || line.equals(PURCHASES);
    } //isSectionHeading

    /**
     * Restores employees from saved lines.
     *
     * @param employeeLines - employee lines found in the file
     * @return - employee directory
     */
    private EmployeeDirectory readEmployees(List<String> employeeLines) {
        EmployeeDirectory employeeDirectory = new EmployeeDirectory();
        for (int i = 0; i < employeeLines.size(); i++) {
            employeeDirectory.registerEmployee(readEmployee(employeeLines.get(i)));
        }
        return employeeDirectory;
    } //readEmployees

    /**
     * Restores one employee.
     *
     * @param employeeLine - saved employee line
     * @return - restored employee
     */
    private Employee readEmployee(String employeeLine) {
        String[] fields = splitFields(employeeLine, 6);
        Account account = new Account(Integer.parseInt(fields[5]));
        return new Employee(fields[1], fields[2], blankToNull(fields[3]), blankToNull(fields[4]),
                Integer.parseInt(fields[0]), account);
    } //readEmployee

    /**
     * Restores clothing from saved lines.
     *
     * @param clothingLines - clothing lines found in the file
     * @return - clothing inventory
     */
    private ClothingInventory readClothing(List<String> clothingLines) {
        ClothingInventory clothingInventory = new ClothingInventory();
        for (int i = 0; i < clothingLines.size(); i++) {
            clothingInventory.addClothing(readOneClothingItem(clothingLines.get(i)));
        }
        return clothingInventory;
    } //readClothing

    /**
     * Restores one clothing item.
     *
     * @param clothingLine - saved clothing line
     * @return - restored clothing item
     */
    private Clothing readOneClothingItem(String clothingLine) {
        String[] fields = splitFields(clothingLine, 4);
        return new Clothing(fields[0], fields[1], Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
    } //readOneClothingItem

    /**
     * Restores completed purchases from saved lines.
     *
     * @param purchaseLines - purchase lines found in the file
     * @param employeeDirectory - restored employees
     * @param clothingInventory - restored clothing
     * @return - purchase history
     */
    private PurchaseHistory readPurchases(List<String> purchaseLines, EmployeeDirectory employeeDirectory,
                                          ClothingInventory clothingInventory) {
        PurchaseHistory purchaseHistory = new PurchaseHistory();
        int lineIndex = 0;
        while (lineIndex < purchaseLines.size()) {
            lineIndex = readOnePurchase(purchaseLines, lineIndex, employeeDirectory, clothingInventory, purchaseHistory);
        }
        return purchaseHistory;
    } //readPurchases

    /**
     * Restores one purchase and its item lines.
     *
     * @param purchaseLines - purchase lines found in the file
     * @param lineIndex - index of the purchase header
     * @param employeeDirectory - restored employees
     * @param clothingInventory - restored clothing
     * @param purchaseHistory - history receiving the purchase
     * @return - index of the next purchase header
     */
    private int readOnePurchase(List<String> purchaseLines, int lineIndex, EmployeeDirectory employeeDirectory,
                                ClothingInventory clothingInventory, PurchaseHistory purchaseHistory) {
        String[] fields = splitFields(purchaseLines.get(lineIndex), 7);
        int itemCount = Integer.parseInt(fields[6]);
        List<PurchaseItem> purchaseItems = readPurchaseItems(purchaseLines, lineIndex + 1, itemCount, clothingInventory);
        Employee employee = employeeDirectory.findByEmployeeId(Integer.parseInt(fields[1]));
        purchaseHistory.recordPurchase(new Purchase(
                UUID.fromString(fields[0]),
                employee,
                purchaseItems,
                Integer.parseInt(fields[2]),
                Integer.parseInt(fields[3]),
                Integer.parseInt(fields[4]),
                Instant.parse(fields[5])
        ));
        return lineIndex + 1 + itemCount;
    } //readOnePurchase

    /**
     * Restores the item lines that follow a purchase header.
     *
     * @param purchaseLines - purchase lines found in the file
     * @param firstItemIndex - index of the first item line
     * @param itemCount - number of item lines
     * @param clothingInventory - restored clothing
     * @return - restored purchase lines
     */
    private List<PurchaseItem> readPurchaseItems(List<String> purchaseLines, int firstItemIndex, int itemCount,
                                                 ClothingInventory clothingInventory) {
        if (firstItemIndex + itemCount > purchaseLines.size()) {
            throw new IllegalArgumentException("Purchase record is missing an item line");
        }
        List<PurchaseItem> purchaseItems = new ArrayList<>();
        for (int i = 0; i < itemCount; i++) {
            purchaseItems.add(readPurchaseItem(purchaseLines.get(firstItemIndex + i), clothingInventory));
        }
        return purchaseItems;
    } //readPurchaseItems

    /**
     * Restores one purchase item.
     *
     * @param purchaseItemLine - saved purchase item line
     * @param clothingInventory - restored clothing
     * @return - restored purchase item
     */
    private PurchaseItem readPurchaseItem(String purchaseItemLine, ClothingInventory clothingInventory) {
        String[] fields = splitFields(purchaseItemLine, 4);
        Clothing clothing = clothingInventory.findClothing(fields[1]);
        return new PurchaseItem(UUID.fromString(fields[0]), clothing, Integer.parseInt(fields[2]),
                Integer.parseInt(fields[3]));
    } //readPurchaseItem

    /**
     * Creates the file text for the current records.
     *
     * @param clothingSystem - records to save
     * @return - file text
     */
    private String createRecordText(ClothingSystem clothingSystem) {
        StringBuilder recordText = new StringBuilder();
        appendEmployees(recordText, clothingSystem.getEmployeeDirectory().getEmployees());
        appendClothing(recordText, clothingSystem.getClothingInventory().getClothingItems());
        appendPurchases(recordText, clothingSystem.getPurchaseHistory().getPurchases());
        return recordText.toString();
    } //createRecordText

    /**
     * Adds the employee section.
     *
     * @param recordText - file text being built
     * @param employees - employees to save
     */
    private void appendEmployees(StringBuilder recordText, List<Employee> employees) {
        recordText.append(EMPLOYEES).append(System.lineSeparator());
        for (int i = 0; i < employees.size(); i++) {
            appendEmployee(recordText, employees.get(i));
        }
    } //appendEmployees

    /**
     * Adds one employee line.
     *
     * @param recordText - file text being built
     * @param employee - employee to save
     */
    private void appendEmployee(StringBuilder recordText, Employee employee) {
        validateStoredText(employee.getFirstName(), "Employee first name");
        validateStoredText(employee.getLastName(), "Employee last name");
        validateStoredText(employee.getMiddleName(), "Employee middle name");
        validateStoredText(employee.getPreferredName(), "Employee preferred name");
        recordText.append(employee.getEmployeeId()).append(FIELD_SEPARATOR);
        recordText.append(nullToBlank(employee.getFirstName())).append(FIELD_SEPARATOR);
        recordText.append(nullToBlank(employee.getLastName())).append(FIELD_SEPARATOR);
        recordText.append(nullToBlank(employee.getMiddleName())).append(FIELD_SEPARATOR);
        recordText.append(nullToBlank(employee.getPreferredName())).append(FIELD_SEPARATOR);
        recordText.append(employee.getEmployeeAccount().getAccountBalance()).append(System.lineSeparator());
    } //appendEmployee

    /**
     * Adds the clothing section.
     *
     * @param recordText - file text being built
     * @param clothingItems - clothing items to save
     */
    private void appendClothing(StringBuilder recordText, List<Clothing> clothingItems) {
        recordText.append(CLOTHING).append(System.lineSeparator());
        for (int i = 0; i < clothingItems.size(); i++) {
            appendOneClothingItem(recordText, clothingItems.get(i));
        }
    } //appendClothing

    /**
     * Adds one clothing line.
     *
     * @param recordText - file text being built
     * @param clothing - clothing item to save
     */
    private void appendOneClothingItem(StringBuilder recordText, Clothing clothing) {
        validateStoredText(clothing.getItemName(), "Clothing item name");
        validateStoredText(clothing.getItemType(), "Clothing item type");
        recordText.append(clothing.getItemName()).append(FIELD_SEPARATOR);
        recordText.append(clothing.getItemType()).append(FIELD_SEPARATOR);
        recordText.append(clothing.getItemPrice()).append(FIELD_SEPARATOR);
        recordText.append(clothing.getQuantityAvailable()).append(System.lineSeparator());
    } //appendOneClothingItem

    /**
     * Adds the purchase section.
     *
     * @param recordText - file text being built
     * @param purchases - completed purchases to save
     */
    private void appendPurchases(StringBuilder recordText, List<Purchase> purchases) {
        recordText.append(PURCHASES).append(System.lineSeparator());
        for (int i = 0; i < purchases.size(); i++) {
            appendPurchase(recordText, purchases.get(i));
        }
    } //appendPurchases

    /**
     * Adds one purchase and its item lines.
     *
     * @param recordText - file text being built
     * @param purchase - completed purchase to save
     */
    private void appendPurchase(StringBuilder recordText, Purchase purchase) {
        recordText.append(purchase.getPurchaseId()).append(FIELD_SEPARATOR);
        recordText.append(purchase.getEmployeeWhoMadeThePurchase().getEmployeeId()).append(FIELD_SEPARATOR);
        recordText.append(purchase.getTotalPurchaseCost()).append(FIELD_SEPARATOR);
        recordText.append(purchase.getAllowanceUsedForPurchase()).append(FIELD_SEPARATOR);
        recordText.append(purchase.getAmountToBeDeductedFromPayroll()).append(FIELD_SEPARATOR);
        recordText.append(purchase.getPurchaseTimestamp()).append(FIELD_SEPARATOR);
        recordText.append(purchase.getPurchaseItems().size()).append(System.lineSeparator());
        appendPurchaseItems(recordText, purchase.getPurchaseItems());
    } //appendPurchase

    /**
     * Adds the item lines for one purchase.
     *
     * @param recordText - file text being built
     * @param purchaseItems - purchase lines to save
     */
    private void appendPurchaseItems(StringBuilder recordText, List<PurchaseItem> purchaseItems) {
        for (int i = 0; i < purchaseItems.size(); i++) {
            appendPurchaseItem(recordText, purchaseItems.get(i));
        }
    } //appendPurchaseItems

    /**
     * Adds one purchase item line.
     *
     * @param recordText - file text being built
     * @param purchaseItem - purchase line to save
     */
    private void appendPurchaseItem(StringBuilder recordText, PurchaseItem purchaseItem) {
        validateStoredText(purchaseItem.getClothingItemPurchased().getItemName(), "Clothing item name");
        recordText.append(purchaseItem.getPurchaseItemId()).append(FIELD_SEPARATOR);
        recordText.append(purchaseItem.getClothingItemPurchased().getItemName()).append(FIELD_SEPARATOR);
        recordText.append(purchaseItem.getQuantityPurchased()).append(FIELD_SEPARATOR);
        recordText.append(purchaseItem.getPriceAtTimeOfPurchase()).append(System.lineSeparator());
    } //appendPurchaseItem

    /**
     * Writes the records to a temporary file and then replaces the saved file.
     *
     * @param recordText - file text
     */
    private void writeRecords(String recordText) throws IOException {
        if (storageFile.getParent() != null) {
            Files.createDirectories(storageFile.getParent());
        }
        Path temporaryFile = storageFile.resolveSibling(storageFile.getFileName() + ".tmp");
        Files.writeString(temporaryFile, recordText);
        moveTemporaryFile(temporaryFile);
    } //writeRecords

    /**
     * Replaces the saved file with the temporary file.
     *
     * @param temporaryFile - temporary file containing the new records
     */
    private void moveTemporaryFile(Path temporaryFile) throws IOException {
        try {
            Files.move(temporaryFile, storageFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException exception) {
            Files.move(temporaryFile, storageFile, StandardCopyOption.REPLACE_EXISTING);
        }
    } //moveTemporaryFile

    /**
     * Splits a line into the expected number of tab-separated fields.
     *
     * @param line - saved line
     * @param fieldCount - number of fields expected
     * @return - fields from the line
     */
    private String[] splitFields(String line, int fieldCount) {
        String[] fields = line.split(FIELD_SEPARATOR, -1);
        if (fields.length != fieldCount) {
            throw new IllegalArgumentException("Clothing record has the wrong number of fields");
        }
        return fields;
    } //splitFields

    /**
     * Converts a blank saved value to null.
     *
     * @param value - saved field
     * @return - null when the field is blank
     */
    private String blankToNull(String value) {
        if (value.isBlank()) {
            return null;
        }
        return value;
    } //blankToNull

    /**
     * Converts a null value to an empty saved field.
     *
     * @param value - value to save
     * @return - empty text when the value is null
     */
    private String nullToBlank(String value) {
        if (value == null) {
            return "";
        }
        return value;
    } //nullToBlank

    /**
     * Checks that saved text does not contain tabs or line breaks.
     *
     * @param value - value to save
     * @param fieldName - name of the value
     */
    private void validateStoredText(String value, String fieldName) {
        if (value != null && (value.contains("\t") || value.contains("\n") || value.contains("\r"))) {
            throw new IllegalArgumentException(fieldName + " cannot contain tabs or line breaks");
        }
    } //validateStoredText

    /**
     * Checks that the storage file path exists.
     *
     * @param storageFile - file that holds the clothing records
     */
    private void validateStorageFile(Path storageFile) {
        if (storageFile == null) {
            throw new IllegalArgumentException("Storage file cannot be null");
        }
    } //validateStorageFile

    /**
     * Checks that the clothing system exists.
     *
     * @param clothingSystem - records to save
     */
    private void validateClothingSystem(ClothingSystem clothingSystem) {
        if (clothingSystem == null) {
            throw new IllegalArgumentException("Clothing system cannot be null");
        }
    } //validateClothingSystem
}
