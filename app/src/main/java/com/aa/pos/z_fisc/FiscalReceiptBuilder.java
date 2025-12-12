package com.aa.pos.z_fisc;

import static com.aa.pos.Configs.DEVICE_ID;

import android.content.Context;

import com.aa.pos.Configs;
import com.aa.pos.database.DatabaseAccess;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import android.util.Log;
import com.aa.pos.R;
/**
 * Utility class to build fiscal receipt JSON payloads
 */
public class FiscalReceiptBuilder {

    private final String deviceId;
    protected final JSONObject receipt;

    private final List<JSONObject> receiptLines;
    private final List<JSONObject> receiptTaxes;
    private final List<JSONObject> receiptPayments;
    private double totalAmount = 0;
    private String previousReceiptHash = null;
    private Context context;



    public FiscalReceiptBuilder(Context context, String deviceId) throws JSONException {

        DatabaseAccess db = DatabaseAccess.getInstance(context);
        db.open();

        this.deviceId = deviceId;
        this.receipt = new JSONObject();
        this.receiptLines = new ArrayList<>();
        this.receiptTaxes = new ArrayList<>();
        this.receiptPayments = new ArrayList<>();

        // Set mandatory fields with default values
        receipt.put("receiptType", "FiscalInvoice");
        receipt.put("receiptCurrency", "USD"); // Default currency for Zimbabwe

        receipt.put("receiptCounter",  db.getSetting("receiptCounter"));
        receipt.put("receiptGlobalNo",  db.getSetting("globalReceiptNumber"));
        receipt.put("receiptLinesTaxInclusive", true);
        receipt.put("deviceID", Integer.parseInt(deviceId));

        // Current date in ISO format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        receipt.put("receiptDate", dateFormat.format(new Date()));

        Configs.updateReceiptCounters(context);

    }

//    public static JSONObject createSampleReceipt(String deviceId, Context context) throws JSONException {

    public FiscalReceiptBuilder(String deviceId, Context context) throws JSONException {
        this.deviceId = deviceId;
        this.context = context;
        this.receipt = new JSONObject();
        this.receiptLines = new ArrayList<>();
        this.receiptTaxes = new ArrayList<>();
        this.receiptPayments = new ArrayList<>();

        DatabaseAccess db = DatabaseAccess.getInstance(context);
        db.open();

        // Get current fiscal day from settings
        String currentFiscalDay = db.getSetting("currentFiscalDay");
        String lastFiscalDay = db.getSetting("lastFiscalDay");

        // Reset counter if new fiscal day
        if (!currentFiscalDay.equals(lastFiscalDay)) {
            db.setSetting("receiptCounter", "1");
            db.setSetting("lastFiscalDay", currentFiscalDay);
        }


        receipt.put("receiptCounter",  db.getSetting("receiptCounter"));
        receipt.put("receiptGlobalNo",  db.getSetting("globalReceiptNumber"));

        // Set other default values
        receipt.put("receiptType", "FiscalInvoice");
        receipt.put("receiptCurrency", "USD"); // From config
        receipt.put("receiptLinesTaxInclusive", true);
        receipt.put("receiptPrintForm", "Receipt48");
        receipt.put("deviceID", Integer.parseInt(deviceId));

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        receipt.put("receiptDate", dateFormat.format(new Date()));
        receipt.put("fiscalDayNo", 1); // You should track this too
    }

    public FiscalReceiptBuilder setInvoiceNumber(String invoiceNo) throws JSONException {
        receipt.put("invoiceNo", invoiceNo);
        return this;
    }

    public FiscalReceiptBuilder setReceiptNotes(String notes) throws JSONException {
        receipt.put("receiptNotes", notes);
        return this;
    }


    public FiscalReceiptBuilder addReceiptLine(String taxAmount, String HScode, String productName, double price,
                                               double quantity, String taxCode,
                                               double taxPercent, int taxId) throws JSONException {
        JSONObject line = new JSONObject();
        line.put("receiptLineType", "Sale");
        line.put("receiptLineNo", receiptLines.size() + 1);
        line.put("receiptLineHSCode", HScode);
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
        updateTaxes(taxAmount, taxCode, taxPercent, taxId, lineTotal);

        return this;
    }

    private void updateTaxes(String taxAmount, String taxCode, double taxPercent, int taxId, double amount) throws JSONException {
        boolean taxFound = false;

        // Check if we already have this tax in our list
        for (JSONObject tax : receiptTaxes) {
            if (tax.getInt("taxID") == taxId) {
                // Update existing tax
                double currentAmount = tax.getDouble("salesAmountWithTax");
                double newAmount = currentAmount + amount;
                tax.put("salesAmountWithTax", newAmount);

                // Update tax amount
//                double taxAmount = (newAmount * taxPercent) / 100;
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
//            double taxAmount = (amount * taxPercent) / 100;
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

        // Validate mandatory fields
        if (!receipt.has("invoiceNo")) {
            throw new JSONException("Missing mandatory field: invoiceNo");
        }

        if (receiptLines.isEmpty()) {
            throw new JSONException("At least one receipt line is required");
        }

        if (receiptTaxes.isEmpty()) {
            throw new JSONException("At least one receipt tax is required");
        }

        if (receiptPayments.isEmpty()) {
            throw new JSONException("At least one payment method is required");
        }

        if (!receipt.has("receiptDeviceSignature")) {
            throw new JSONException("Missing mandatory field: receiptDeviceSignature");
        }

        // Create the main payload
        JSONObject mainPayload = new JSONObject();
        mainPayload.put("deviceID", Integer.parseInt(deviceId));
        mainPayload.put("receipt", receipt);

        return mainPayload;
    }
    /**
     * Creates a sample receipt for testing purposes
     */


    /**
     * Creates a sample receipt with properly generated device signature
     */
    // Add a setter for previousReceiptHash
    public FiscalReceiptBuilder setPreviousReceiptHash(String hash) {
        this.previousReceiptHash = hash;
        return this;
    }

    public static JSONObject createSampleReceipt(String deviceId, Context context) throws JSONException {
        // Create a builder with the device ID
        FiscalReceiptBuilder builder = new FiscalReceiptBuilder(context, DEVICE_ID);

        // Set a consistent invoice number for testing
        String invoiceNumber = "INV-" + System.currentTimeMillis();
        builder.setInvoiceNumber(invoiceNumber);

        // Add a sample product line
        String taxCode = "A";
        double taxPercent = 15.00;
        double price = 100.0;
        double quantity = 1.0;
        double taxAmount = (price * quantity) * (taxPercent / (100 + taxPercent));

        String formattedTaxAmount = String.format("%.2f", taxAmount);

        builder.addReceiptLine(formattedTaxAmount, "1905", "Charhons Buscuits",  100.0, 1.0, "A", taxPercent, 3);

        // Add payment method
        builder.addPayment("Cash", price * quantity);

        Configs.logStaff("formatted taxAmount: " + formattedTaxAmount);
        Configs.logStaff("the taxAmount is :"+taxAmount);

        try {
            // Generate receipt hash according to documentation
            String receiptHash = generateReceiptHash(
                    deviceId,
                    "FISCALINVOICE", // Receipt type in uppercase
                    "USD",           // Currency code in uppercase
                    builder.receipt.getInt("receiptGlobalNo"),
                    builder.receipt.getString("receiptDate"),
                    price * quantity, // Receipt total
                    taxCode, taxPercent,taxAmount, price * quantity, // Tax info
                    builder.previousReceiptHash // Previous receipt hash (null for first receipt of the day)
            );

            // Generate signature using the private key
            String receiptSignature = generateDeviceSignature(receiptHash, context);

            // Set the generated hash and signature
            builder.setDeviceSignature(receiptHash, receiptSignature);

        } catch (Exception e) {
            throw new JSONException("Failed to generate device signature: " + e.getMessage());
        }

        return builder.build();
    }

    public static JSONObject createSampleReceipt(JSONObject receiptData, Context context) throws JSONException {
        String deviceId = DEVICE_ID;
        FiscalReceiptBuilder builder = new FiscalReceiptBuilder(context, deviceId);

        // Set invoice number
        builder.setInvoiceNumber(receiptData.getString("invoiceNumber"));

        // Add all receipt lines
        JSONArray items = receiptData.getJSONArray("items");
        double totalAmount = 0.0;
        double totalTaxAmount = 0.0;

        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.getJSONObject(i);
            String taxCode = item.getString("taxCode");
            double taxPercent = item.getDouble("taxPercent");
            double price = item.getDouble("price");
            double quantity = item.getDouble("quantity");
            String itemCode = item.getString("itemCode");
            String description = item.getString("description");
            int department = item.getInt("department");

            double itemTotal = price * quantity;
            double taxAmount = itemTotal * (taxPercent / (100 + taxPercent));
            String formattedTaxAmount = String.format("%.2f", taxAmount);

            builder.addReceiptLine(
                    formattedTaxAmount,
                    itemCode,
                    description,
                    price,
                    quantity,
                    taxCode,
                    taxPercent,
                    department
            );

            totalAmount += itemTotal;
            totalTaxAmount += taxAmount;
        }

        // Add payment method
        builder.addPayment(
                receiptData.getString("paymentMethod"),
                receiptData.getDouble("paymentAmount")
        );

        try {
            // Generate receipt hash
            String receiptHash = generateReceiptHash(
                    deviceId,
                    receiptData.getString("receiptType"),
                    receiptData.getString("currency"),
                    builder.receipt.getInt("receiptGlobalNo"),
                    builder.receipt.getString("receiptDate"),
                    totalAmount,
                    "MULTIPLE", // Tax code for multiple items
                    0, // Tax percent for multiple items
                    totalTaxAmount,
                    totalAmount,
                    builder.previousReceiptHash
            );

            // Generate signature using the private key
            String receiptSignature = generateDeviceSignature(receiptHash, context);

            // Set the generated hash and signature
            builder.setDeviceSignature(receiptHash, receiptSignature);

        } catch (Exception e) {
            throw new JSONException("Failed to generate device signature: " + e.getMessage());
        }

        return builder.build();
    }

    /**
     * Generate receipt hash according to ZIMRA specifications
     */
    private static String generateReceiptHash(String deviceId, String receiptType, String currency,
                                              int globalNo, String receiptDate, double total,
                                              String taxCode, double taxPercent, double taxAmount,
                                              double salesAmountWithTax, String previousReceiptHash)
            throws Exception {
        StringBuilder hashInput = new StringBuilder();

        // 1. deviceID
        hashInput.append(deviceId);

        // 2. receiptType in uppercase
        hashInput.append(receiptType);

        // 3. receiptCurrency in uppercase
        hashInput.append(currency);

        // 4. receiptGlobalNo
        hashInput.append(globalNo);

        // 5. receiptDate in ISO 8601 format
        hashInput.append(receiptDate);

        // 6. receiptTotal in cents
        long totalInCents = Math.round(total * 100);
        hashInput.append(totalInCents);

        // 7. receiptTaxes in specified format
        String formattedTaxPercent = String.format(Locale.US, "%.2f", taxPercent);
        long taxAmountInCents = Math.round(taxAmount * 100);
        long salesAmountWithTaxInCents = Math.round(salesAmountWithTax * 100);

        hashInput.append(taxCode)
                .append(formattedTaxPercent)
                .append(taxAmountInCents)
                .append(salesAmountWithTaxInCents);

        // 8. previousReceiptHash (if not the first receipt in fiscal day)
        if (previousReceiptHash != null && !previousReceiptHash.isEmpty()) {
            hashInput.append(previousReceiptHash);
        }

        // Generate SHA-256 hash and encode in Base64
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(hashInput.toString().getBytes(StandardCharsets.UTF_8));
        return android.util.Base64.encodeToString(hashBytes, android.util.Base64.NO_WRAP);
    }

    /**
     * Generate device signature using private key
     */
    private static String generateDeviceSignature(String hash, Context context) throws Exception {
        // Load private key from raw resource
        PrivateKey privateKey = loadPrivateKeyFromPem(context);

        // Use standard SHA256withRSA signature
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(hash.getBytes(StandardCharsets.UTF_8));

        // Sign and encode
        byte[] signatureBytes = signature.sign();
        return android.util.Base64.encodeToString(signatureBytes, android.util.Base64.NO_WRAP);
    }

    /**
     * Load private key from PEM file in res/raw/private_key.pem
     */
    private static PrivateKey loadPrivateKeyFromPem(Context context) throws Exception {
        InputStream keyStream = null;
        try {
            // Load the private key from raw resources
            keyStream = context.getResources().openRawResource(R.raw.private_key);
            String pemContent = readStreamAsString(keyStream);

            // Extract the key content from PEM format
            String privateKeyPEM = pemContent
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");

            // Decode the Base64 encoded key
            byte[] encodedKey = android.util.Base64.decode(privateKeyPEM, android.util.Base64.DEFAULT);

            // Create a private key using the PKCS8 encoded key spec
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(encodedKey);
            return keyFactory.generatePrivate(keySpec);
        } finally {
            if (keyStream != null) {
                try {
                    keyStream.close();
                } catch (IOException e) {
                    Log.w("FiscalReceiptBuilder", "Error closing key stream", e);
                }
            }
        }
    }

    /**
     * Helper method to read InputStream into a String
     */
    private static String readStreamAsString(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
        StringBuilder builder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            builder.append(line).append("\n");
        }
        return builder.toString();
    }
}