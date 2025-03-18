package com.aa.pos.z_fisc;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Utility class to build fiscal receipt JSON payloads
 */
public class FiscalReceiptBuilder {

    private final String deviceId;
    private final JSONObject receipt;
    private final List<JSONObject> receiptLines;
    private final List<JSONObject> receiptTaxes;
    private final List<JSONObject> receiptPayments;
    private double totalAmount = 0;


    public FiscalReceiptBuilder(String deviceId) throws JSONException {
        this.deviceId = deviceId;
        this.receipt = new JSONObject();
        this.receiptLines = new ArrayList<>();
        this.receiptTaxes = new ArrayList<>();
        this.receiptPayments = new ArrayList<>();

        // Set default values with proper formats
        receipt.put("receiptType", "FiscalInvoice");
        receipt.put("receiptCurrency", "ZWL"); // Zimbabwe currency
        receipt.put("receiptCounter", 1);
        receipt.put("receiptGlobalNo", 1);
        receipt.put("receiptLinesTaxInclusive", true);
        receipt.put("receiptPrintForm", "Receipt48");
        receipt.put("deviceID", Integer.parseInt(deviceId)); // Add deviceID as integer

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        receipt.put("receiptDate", dateFormat.format(new Date()));

        // Set fiscal day number
        receipt.put("fiscalDayNo", 1);
    }

    public JSONObject build() throws JSONException {
        // Add all receipt lines
        JSONArray linesArray = new JSONArray();
        for (JSONObject line : receiptLines) {
            linesArray.put(line);
        }
        receipt.put("receiptLines", linesArray);

        // Add all taxes
        JSONArray taxesArray = new JSONArray();
        for (JSONObject tax : receiptTaxes) {
            taxesArray.put(tax);
        }
        receipt.put("receiptTaxes", taxesArray);

        // Add all payments
        JSONArray paymentsArray = new JSONArray();
        for (JSONObject payment : receiptPayments) {
            paymentsArray.put(payment);
        }
        receipt.put("receiptPayments", paymentsArray);

        // Set total amount
        receipt.put("receiptTotal", totalAmount);

        // Make sure currency is correct
        receipt.put("receiptCurrency", "ZWL");

        // Create the main payload structure as expected by the server
        JSONObject mainPayload = new JSONObject();
        mainPayload.put("receipt", receipt);

        return mainPayload;
    }

    public FiscalReceiptBuilder addReceiptLine(String productName, double price,
                                               double quantity, String taxCode,
                                               double taxPercent, int taxId) throws JSONException {
        JSONObject line = new JSONObject();
        line.put("receiptLineType", "Sale");
        line.put("receiptLineNo", receiptLines.size() + 1);
        line.put("receiptLineHSCode", ""); // Empty string for HSCode
        line.put("receiptLineName", productName);
        line.put("receiptLinePrice", price);
        line.put("receiptLineQuantity", quantity);

        double lineTotal = price * quantity;
        line.put("receiptLineTotal", lineTotal);
        line.put("taxCode", taxCode);
        line.put("taxPercent", taxPercent);
        line.put("taxID", taxId);

        receiptLines.add(line);
        totalAmount += lineTotal;

        // Update or add tax info
        updateTaxes(taxCode, taxPercent, taxId, lineTotal);

        return this;
    }

    private void updateTaxes(String taxCode, double taxPercent, int taxId, double amount) throws JSONException {
        boolean taxFound = false;

        // Check if we already have this tax in our list
        for (JSONObject tax : receiptTaxes) {
            if (tax.getInt("taxID") == taxId) {
                // Update existing tax
                double currentAmount = tax.getDouble("salesAmountWithTax");
                double newAmount = currentAmount + amount;
                tax.put("salesAmountWithTax", newAmount);

                // Update tax amount - calculate correctly
                double taxAmount = (newAmount * taxPercent) / (100 + taxPercent); // For tax-inclusive prices
                tax.put("taxAmount", taxAmount);

                taxFound = true;
                break;
            }
        }

        // If tax not found, add new tax entry
        if (!taxFound) {
            JSONObject tax = new JSONObject();
            tax.put("taxCode", taxCode);
            tax.put("taxPercent", taxPercent);
            tax.put("taxID", taxId);
            tax.put("salesAmountWithTax", amount);

            // Calculate tax amount correctly for tax-inclusive prices
            double taxAmount = (amount * taxPercent) / (100 + taxPercent);
            tax.put("taxAmount", taxAmount);

            receiptTaxes.add(tax);
        }
    }


    public FiscalReceiptBuilder setInvoiceNumber(String invoiceNo) throws JSONException {
        receipt.put("invoiceNo", invoiceNo);
        return this;
    }

    public FiscalReceiptBuilder setReceiptNotes(String notes) throws JSONException {
        receipt.put("receiptNotes", notes);
        return this;
    }

    public FiscalReceiptBuilder setBuyerInfo(String name, String tradeName, String vatNumber,
                                             String tin, String phone, String email) throws JSONException {
        JSONObject buyerData = new JSONObject();
        buyerData.put("buyerRegisterName", name);
        buyerData.put("buyerTradeName", tradeName);
        buyerData.put("vatNumber", vatNumber);
        buyerData.put("buyerTIN", tin);

        JSONObject contacts = new JSONObject();
        contacts.put("phoneNo", phone);
        contacts.put("email", email);
        buyerData.put("buyerContacts", contacts);

        receipt.put("buyerData", buyerData);
        return this;
    }

    public FiscalReceiptBuilder setBuyerAddress(String province, String city, String street,
                                                String houseNo, String district) throws JSONException {
        if (!receipt.has("buyerData")) {
            receipt.put("buyerData", new JSONObject());
        }

        JSONObject buyerData = receipt.getJSONObject("buyerData");
        JSONObject address = new JSONObject();
        address.put("province", province);
        address.put("city", city);
        address.put("street", street);
        address.put("houseNo", houseNo);
        address.put("district", district);
        buyerData.put("buyerAddress", address);

        return this;
    }

    public FiscalReceiptBuilder addReceiptLineOLD(String productName, double price,
                                               double quantity, String taxCode,
                                               double taxPercent, int taxId) throws JSONException {
        JSONObject line = new JSONObject();
        line.put("receiptLineType", "Sale");
        line.put("receiptLineNo", receiptLines.size() + 1);
        line.put("receiptLineHSCode", "");
        line.put("receiptLineName", productName);
        line.put("receiptLinePrice", price);
        line.put("receiptLineQuantity", quantity);

        double lineTotal = price * quantity;
        line.put("receiptLineTotal", lineTotal);
        line.put("taxCode", taxCode);
        line.put("taxPercent", taxPercent);
        line.put("taxID", taxId);

        receiptLines.add(line);
        totalAmount += lineTotal;

        // Update or add tax info
        updateTaxes(taxCode, taxPercent, taxId, lineTotal);

        return this;
    }

    private void updateTaxesOld(String taxCode, double taxPercent, int taxId, double amount) throws JSONException {
        boolean taxFound = false;

        // Check if we already have this tax in our list
        for (JSONObject tax : receiptTaxes) {
            if (tax.getInt("taxID") == taxId) {
                // Update existing tax
                double currentAmount = tax.getDouble("salesAmountWithTax");
                double newAmount = currentAmount + amount;
                tax.put("salesAmountWithTax", newAmount);

                // Update tax amount
                double taxAmount = (newAmount * taxPercent) / 100;
                tax.put("taxAmount", taxAmount);

                taxFound = true;
                break;
            }
        }

        // If tax not found, add new tax entry
        if (!taxFound) {
            JSONObject tax = new JSONObject();
            tax.put("taxCode", taxCode);
            tax.put("taxPercent", taxPercent);
            tax.put("taxID", taxId);
            tax.put("salesAmountWithTax", amount);

            // Calculate tax amount
            double taxAmount = (amount * taxPercent) / 100;
            tax.put("taxAmount", taxAmount);

            receiptTaxes.add(tax);
        }
    }

    public FiscalReceiptBuilder addPayment(String paymentType, double amount) throws JSONException {
        JSONObject payment = new JSONObject();
        payment.put("moneyTypeCode", paymentType);
        payment.put("paymentAmount", amount);
        receiptPayments.add(payment);
        return this;
    }

    public FiscalReceiptBuilder setCreditDebitNote(int receiptId, int receiptGlobalNo, int fiscalDayNo) throws JSONException {
        JSONObject creditDebitNote = new JSONObject();
        creditDebitNote.put("receiptID", receiptId);
        creditDebitNote.put("deviceID", Integer.parseInt(deviceId));
        creditDebitNote.put("receiptGlobalNo", receiptGlobalNo);
        creditDebitNote.put("fiscalDayNo", fiscalDayNo);
        receipt.put("creditDebitNote", creditDebitNote);
        return this;
    }

    public FiscalReceiptBuilder setDeviceSignature(String hash, String signature) throws JSONException {
        JSONObject deviceSignature = new JSONObject();
        deviceSignature.put("hash", hash);
        deviceSignature.put("signature", signature);
        receipt.put("receiptDeviceSignature", deviceSignature);
        return this;
    }

    public JSONObject buildOld() throws JSONException {
        // Add all receipt lines
        JSONArray linesArray = new JSONArray();
        for (JSONObject line : receiptLines) {
            linesArray.put(line);
        }
        receipt.put("receiptLines", linesArray);

        // Add all taxes
        JSONArray taxesArray = new JSONArray();
        for (JSONObject tax : receiptTaxes) {
            taxesArray.put(tax);
        }
        receipt.put("receiptTaxes", taxesArray);

        // Add all payments
        JSONArray paymentsArray = new JSONArray();
        for (JSONObject payment : receiptPayments) {
            paymentsArray.put(payment);
        }
        receipt.put("receiptPayments", paymentsArray);

        // Set total amount
        receipt.put("receiptTotal", totalAmount);

        // Create the main payload
        JSONObject mainPayload = new JSONObject();
        mainPayload.put("receipt", receipt);

        return mainPayload;
    }

    /**
     * Creates a sample receipt for testing purposes
     */
    public static JSONObject createSampleReceiptOld(String deviceId) throws JSONException {
        return new FiscalReceiptBuilder(deviceId)
                .setInvoiceNumber("INV-" + System.currentTimeMillis())
                .setReceiptNotes("Test receipt")
                .setBuyerInfo("Test Customer", "Test Company", "12345678", "TIN123456", "1234567890", "test@example.com")
                .setBuyerAddress("Test Province", "Test City", "Test Street", "123", "Test District")
                .addReceiptLine("Test Product 1", 100, 2, "VAT", 15, 1)
                .addReceiptLine("Test Product 2", 50, 1, "VAT", 15, 1)
                .addPayment("Cash", 250)
                .setCreditDebitNote(0, 0, 1)
                .setDeviceSignature("string", "string")
                .build();
    }

    public static JSONObject createSampleReceipt(String deviceId) throws JSONException {
        // Get current date for proper timestamps
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String currentDate = dateFormat.format(new Date());

        // Generate a unique invoice number
        String invoiceNumber = "INV-" + System.currentTimeMillis();

        // Create a new builder with the specified device ID
        return new FiscalReceiptBuilder(deviceId)
                .setInvoiceNumber(invoiceNumber)
                .setReceiptNotes("Test fiscal receipt")
                // Set more specific buyer info with valid format values
                .setBuyerInfo(
                        "John Doe",
                        "ABC Trading",
                        "10012345", // Valid VAT number format
                        "12345678", // Valid TIN format
                        "+263771234567", // Valid Zimbabwe phone format
                        "customer@example.com"
                )
                .setBuyerAddress(
                        "Harare", // Province
                        "Harare", // City
                        "First Street", // Street
                        "123", // House number
                        "CBD" // District
                )
                // Add product lines with valid tax information
                .addReceiptLine("Product A", 100.00, 2, "A", 15.0, 1) // Standard rate VAT
                .addReceiptLine("Product B", 50.00, 1, "A", 15.0, 1) // Same tax code for consistency
                // Add payment - exact amount matching the total (250.00)
                .addPayment("Cash", 250.00)
                // Set device signature with proper values
                .setDeviceSignature("SHA-256", "SIGNED-" + System.currentTimeMillis())
                .build();
    }
}