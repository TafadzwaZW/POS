package com.aa.pos.z_fisc;

import android.content.Context;
import android.util.Log;

import com.aa.pos.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Signature;

/**
 * Helper class for fiscal day operations
 */
public class FiscalDayHelper {


    private static final String TAG = "FiscalDayHelper";



    /**
     * Generate hash components in a specific order
     */
    private static String generateHashComponents(int fiscalDayNo, int receiptCounter, String timestamp) {
        return String.format("%d|%d|%s", fiscalDayNo, receiptCounter, timestamp);
    }

    /**
     * Generate SHA-256 hash
     */
    private static String generateSHA256Hash(String input) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        return android.util.Base64.encodeToString(hashBytes, android.util.Base64.NO_WRAP);
    }


    /**
     * Generate device signature using private key from res/raw/private_key.pem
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
                    Log.w(TAG, "Error closing key stream", e);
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
    /**
     * Creates a sample closeDay payload with default values
     */
    public static JSONObject createSampleCloseDayPayload(Context context) throws JSONException {
        return createCloseDayPayload(1, 1, context);
    }


    /**
     * Creates a JSON payload for opening a fiscal day
     *
     * @param fiscalDayNo The fiscal day number
     * @return JSON string for the openDay request
     */
    public static JSONObject createOpenDayPayload(int fiscalDayNo) throws JSONException {
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("fiscalDayNo", fiscalDayNo);

        // Get current date in ISO 8601 format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String currentDate = dateFormat.format(new Date());
        jsonPayload.put("fiscalDayOpened", currentDate);

        return jsonPayload;
    }


    // Add this helper method to create the issueCertificate payload
    public static JSONObject createIssueCertificatePayload() throws JSONException {
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("deviceID", "22303");

        // This should be a real CSR in PEM format generated by your device
        String sampleCSR = "-----BEGIN CERTIFICATE REQUEST-----\n" +
                "MIICnDCCAYQCAQAwRjEjMCEGA1UECgwaWmltYmFid2UgUmV2ZW51ZSBBdXRob3Jp\n" +
                "dHkxHzAdBgNVBAMMFlpJTVJBLXRyYi0xLTAwMDAwMjIzMDMwggEiMA0GCSqGSIb3\n" +
                "DQEBAQUAA4IBDwAwggEKAoIBAQCtWhkcPVqaIcXe5qDKY0mJfP9GGni8wSCQs1EB\n" +
                "1UHP+pWzcPEavY8hc4Fg/mhHp7rUzGgqaEOjrUNRbN2L6nSfHa3UGsUV6UEn+xbk\n" +
                "MRimstEnZ+rpNWnfu27OUCSas3EPeZ+Zl8OzTYN4klJoY+v7J/BDNUBTREjLtIm/\n" +
                "P0D+9Z/uyIZscGapQAyxVV4bItsxCsAsbT/svJpAr7xqg49+m+B+YnrvT/dQrMuS\n" +
                "Gf7whARvhvDPghoiwVVjUXAe/E/4JB3/izFfiQM0jE44qE3gqI8i2VddMDvz64cK\n" +
                "G+4CqXuXcuvinojX0q6eqiPgxtKCIPH5WfaEFhbaWq9hKOe5AgMBAAGgETAPBgkq\n" +
                "hkiG9w0BCQ4xAjAAMA0GCSqGSIb3DQEBCwUAA4IBAQBRcEvaUUuPC7LOJpeZThLy\n" +
                "SBZE8sBZvI2Hudy9fDDRLVG/mpo1Kg+GuS8iDxyOZhXS6B1vIwJX3V33ki7PKXs1\n" +
                "0R9xSKpdnb3h2tg9Ui8yw9TNtqgFcAIC9AXn69NNNJLtzkQvPoMwmYNTSoRJWBG7\n" +
                "NCMlZXk1SZBjk6iL24c1HZ/B7F6Hju311KLLghOQJ3TzQnCuDSKFIgCMQGKGyLLc\n" +
                "9IGKiGAU3UaFcjqugh7rfAf7ZiEJpgjFh/gKvnKjlorN2+3Ef2ZY0iYgDshIBMee\n" +
                "ySnzT03HtqMRUDOLxeUDo3N8W/aYJfBWbZ/BgBBCIGqLHXhXdMrpsgvVYz1Z8xdF\n" +
                "-----END CERTIFICATE REQUEST-----\n";

        jsonPayload.put("certificateRequest", sampleCSR);

        return jsonPayload;
    }
    /**
     * Creates a JSON payload for closing a fiscal day
     *
     * @param fiscalDayNo The fiscal day number
     * @param receiptCounter The receipt counter value
     * @return JSON string for the closeDay request
     */


    /**
     * Creates a JSON payload for closing a fiscal day with the required structure
     */
    public static JSONObject createCloseDayPayload(int fiscalDayNo, int receiptCounter, Context context) throws JSONException {
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("fiscalDayNo", fiscalDayNo);

        // Create fiscal day counters array with the required structure
        JSONArray countersArray = new JSONArray();
        addCounter(countersArray, "SaleByTax", "ZWL", 15.00, 3, "Cash", 15.00);
        addCounter(countersArray, "SaleByTax", "ZWL", 15.00, 3, "Cash", 7.50);
        jsonPayload.put("fiscalDayCounters", countersArray);

        // Get current timestamp in ISO 8601 format (YYYY-MM-DD)
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String currentDate = dateFormat.format(new Date());

        try {
            // Generate the string for hash generation according to documentation
            String hashInput = generateFiscalDayHashInput(
                    "22303", // deviceID (should match your actual device)
                    fiscalDayNo,
                    currentDate,
                    countersArray
            );

            String deviceHash = generateSHA256Hash(hashInput);
            String deviceSignature = generateDeviceSignature(deviceHash, context);

            // Create device signature object
            JSONObject signature = new JSONObject();
            signature.put("hash", deviceHash);
            signature.put("signature", deviceSignature);
            jsonPayload.put("fiscalDayDeviceSignature", signature);

        } catch (Exception e) {
            Log.e(TAG, "Signature Generation Error", e);
            throw new JSONException("Failed to generate device signature: " + e.getMessage());
        }

        jsonPayload.put("receiptCounter", receiptCounter);
        return jsonPayload;
    }

    /**
     * Helper method to generate the input string for hash generation
     */
    private static String generateFiscalDayHashInput(String deviceID, int fiscalDayNo,
                                                     String fiscalDayDate, JSONArray countersArray) throws JSONException {
        StringBuilder sb = new StringBuilder();

        // Append basic fields
        sb.append(deviceID)
                .append(fiscalDayNo)
                .append(fiscalDayDate);

        // Process and append counters
        for (int i = 0; i < countersArray.length(); i++) {
            JSONObject counter = countersArray.getJSONObject(i);
            String type = counter.getString("fiscalCounterType");
            String currency = counter.getString("fiscalCounterCurrency");

            // Handle tax percent/money type
            String taxOrMoney;
            if (counter.has("fiscalCounterTaxPercent") && !counter.isNull("fiscalCounterTaxPercent")) {
                double taxPercent = counter.getDouble("fiscalCounterTaxPercent");
                taxOrMoney = String.format(Locale.US, "%.2f", taxPercent);
            } else {
                taxOrMoney = counter.getString("fiscalCounterMoneyType");
            }

            // Get value in cents
            double value = counter.getDouble("fiscalCounterValue");
            long valueInCents = Math.round(value * 100);

            // Append counter components
            sb.append(type.toUpperCase(Locale.US))
                    .append(currency.toUpperCase(Locale.US))
                    .append(taxOrMoney.toUpperCase(Locale.US))
                    .append(valueInCents);
        }

        return sb.toString();
    }

    /**
     * Helper method to add a counter to the counters array
     */
    private static void addCounter(JSONArray countersArray, String counterType, String currency,
                                   Double taxPercent, int taxId, String moneyType,
                                   double value) throws JSONException {
        JSONObject counter = new JSONObject();
        counter.put("fiscalCounterType", counterType);
        counter.put("fiscalCounterCurrency", currency);
        if (taxPercent != null) {
            counter.put("fiscalCounterTaxPercent", taxPercent);
        }
        counter.put("fiscalCounterTaxID", taxId);
        if (moneyType != null) {
            counter.put("fiscalCounterMoneyType", moneyType);
        }
        counter.put("fiscalCounterValue", value);
        countersArray.put(counter);
    }




    /**
     * Helper method to add a counter to the counters array
     */
    private static void addCounter(JSONArray countersArray, String counterType, String currency,
                                   double taxPercent, int taxId, String moneyType,
                                   double value) throws JSONException {
        JSONObject counter = new JSONObject();
        counter.put("fiscalCounterType", counterType);
        counter.put("fiscalCounterCurrency", currency);
        counter.put("fiscalCounterTaxPercent", taxPercent);
        counter.put("fiscalCounterTaxID", taxId);
        counter.put("fiscalCounterMoneyType", moneyType);
        counter.put("fiscalCounterValue", value);
        countersArray.put(counter);
    }
}