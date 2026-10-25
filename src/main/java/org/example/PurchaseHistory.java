package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Completed purchases, kept separate from pending checkouts. A purchase is
 * recorded only after checkout finishes successfully.
 */
public class PurchaseHistory {
    private final List<Purchase> completedPurchases;

    /**
     * Creates an empty purchase history.
     */
    public PurchaseHistory() {
        completedPurchases = new ArrayList<>();
    }

    /**
     * Records one purchase that finished successfully.
     *
     * @param purchase - completed purchase
     */
    void recordPurchase(Purchase purchase) {
        validatePurchase(purchase);
        completedPurchases.add(purchase);
    } //recordPurchase

    /**
     * Removes a purchase that was recorded and then had to be reversed.
     *
     * @param purchase - purchase to remove
     */
    void removeRecordedPurchase(Purchase purchase) {
        validatePurchase(purchase);
        removeLastPurchaseWhenItMatches(purchase);
    } //removeRecordedPurchase

    /**
     * Returns every completed purchase, oldest first.
     *
     * @return - completed purchases
     */
    public List<Purchase> getPurchases() {
        return List.copyOf(completedPurchases);
    } //getPurchases

    /**
     * Returns completed purchases for one employee, oldest first.
     *
     * @param employee - employee whose purchases are requested
     * @return - that employee's completed purchases
     */
    public List<Purchase> getPurchasesFor(Employee employee) {
        validateEmployee(employee);
        return List.copyOf(collectPurchasesFor(employee));
    } //getPurchasesFor

    /**
     * Checks that a purchase exists.
     *
     * @param purchase - completed purchase
     */
    private void validatePurchase(Purchase purchase) {
        if (purchase == null) {
            throw new IllegalArgumentException("Purchase cannot be null");
        }
    } //validatePurchase

    /**
     * Checks that the employee exists.
     *
     * @param employee - employee whose purchases are requested
     */
    private void validateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
    } //validateEmployee

    /**
     * Collects purchases made by one employee.
     *
     * @param employee - employee whose purchases are requested
     * @return - that employee's completed purchases
     */
    private List<Purchase> collectPurchasesFor(Employee employee) {
        List<Purchase> employeePurchases = new ArrayList<>();

        for (int i = 0; i < completedPurchases.size(); i++) {
            addPurchaseWhenItBelongsToEmployee(completedPurchases.get(i), employee, employeePurchases);
        }

        return employeePurchases;
    } //collectPurchasesFor

    /**
     * Adds a purchase when it belongs to the requested employee.
     *
     * @param purchase - completed purchase
     * @param employee - employee whose purchases are requested
     * @param employeePurchases - purchases collected so far
     */
    private void addPurchaseWhenItBelongsToEmployee(Purchase purchase, Employee employee,
                                                     List<Purchase> employeePurchases) {
        if (purchase.getEmployeeWhoMadeThePurchase() == employee) {
            employeePurchases.add(purchase);
        }
    } //addPurchaseWhenItBelongsToEmployee

    /**
     * Removes the purchase when it is the most recently recorded purchase.
     *
     * @param purchase - purchase to remove
     */
    private void removeLastPurchaseWhenItMatches(Purchase purchase) {
        if (completedPurchases.isEmpty()) {
            return;
        }

        int lastPurchaseIndex = completedPurchases.size() - 1;
        if (completedPurchases.get(lastPurchaseIndex) == purchase) {
            completedPurchases.remove(lastPurchaseIndex);
        }
    } //removeLastPurchaseWhenItMatches
}
