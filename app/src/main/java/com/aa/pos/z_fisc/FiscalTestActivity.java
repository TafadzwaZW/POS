package com.aa.pos.z_fisc;

import static com.aa.pos.Configs.DEVICE_ID;

import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aa.pos.Configs;
import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

public class FiscalTestActivity extends AppCompatActivity {
    private static final String TAG = "FiscalTestActivity";
    private static final String BASE_URL = "https://fdmsapitest.zimra.co.zw";

    // Cache the SSL context to avoid recreating it for each request
    private SSLContext sslContext;

    // Request types and methods
    private enum RequestMethod {
        GET, POST
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fiscal_test);

        Button btGetConfig = findViewById(R.id.btGetConfig);
        Button btGetStatus = findViewById(R.id.btGetStatus);
        Button btOpenDay = findViewById(R.id.btOpenDay);
        Button btIssueCertificate = findViewById(R.id.btIssueCertificate);
        Button btSubmitReceipt = findViewById(R.id.btSubmitReceipt);
        Button btCloseDay = findViewById(R.id.btCloseDay);
        Button btPing = findViewById(R.id.btPing); // Add the Ping button

        // Initialize SSL context once
        initializeSSLContext();

        findViewById(R.id.btGetReceiptCounter).setOnClickListener(v ->{
            DatabaseAccess dbAccess = DatabaseAccess.getInstance(this);
            dbAccess.open();

            String globalReceiptNumber =  dbAccess.getSetting("globalReceiptNumber");
            String invoiceNumber =  dbAccess.getSetting("invoiceNumber");

            Configs.logStaff("receiptCounter "+dbAccess.getSetting("receiptCounter"));
            Configs.logStaff("globalReceiptNumber "+globalReceiptNumber);
            Configs.logStaff("invoiceNumber "+invoiceNumber);

//            Configs.updateReceiptCounters(this);
        });

        btGetConfig.setOnClickListener(v ->
                executeApiRequest("getConfig", RequestMethod.GET, null));

        btGetStatus.setOnClickListener(v -> {
            executeApiRequest("getStatus", RequestMethod.GET, null);
        });

        btOpenDay.setOnClickListener(v -> {
            try {
                JSONObject jsonPayload = FiscalDayHelper.createOpenDayPayload(1);
                executeApiRequest("openDay", RequestMethod.POST, jsonPayload.toString());
            } catch (Exception e) {
                Log.e(TAG, "Error preparing OpenDay request", e);
                Toast.makeText(this,
                        "Error preparing request: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        btIssueCertificate.setOnClickListener(v -> {
            try {
                JSONObject jsonPayload = FiscalDayHelper.createIssueCertificatePayload();
                executeApiRequest("issueCertificate", RequestMethod.POST, jsonPayload.toString());
            } catch (Exception e) {
                Log.e(TAG, "Error preparing IssueCertificate request", e);
                showToast("Error preparing request: " + e.getMessage());
            }
        });

//        // Add click listener for Submit Receipt
//        btSubmitReceipt.setOnClickListener(v -> {
//            try {
//                // Create sample receipt using the builder
//                JSONObject receiptPayload = FiscalReceiptBuilder.createSampleReceipt(DEVICE_ID, getApplicationContext());
//                Configs.logStaff("Receipt payload yedu " +receiptPayload.toString());
//                executeApiRequest("submitReceipt", RequestMethod.POST, receiptPayload.toString());
//            } catch (Exception e) {
//                Log.e(TAG, "Error preparing SubmitReceipt request", e);
//                Toast.makeText(this,
//                        "Error preparing request: " + e.getMessage(), Toast.LENGTH_LONG).show();
//            }
//        });

        btSubmitReceipt.setOnClickListener(v -> {

            DatabaseAccess dbAccess = DatabaseAccess.getInstance(this);
            dbAccess.open();

            try {
                // Create sample receipt data (in a real app, this would come from your UI or other input)
                JSONObject receiptData = new JSONObject();
                receiptData.put("invoiceNumber", "INV-" + dbAccess.getSetting("invoiceNumber"));
                receiptData.put("currency", "USD");
                receiptData.put("receiptType", "FISCALINVOICE");

                // Add items array
                JSONArray items = new JSONArray();

                // Item 1
                JSONObject item1 = new JSONObject();
                item1.put("taxCode", "A");
                item1.put("taxPercent", 15.00);
                item1.put("price", 100.0);
                item1.put("quantity", 1.0);
                item1.put("itemCode", "1905");
                item1.put("description", "Charhons Buscuits");
                item1.put("department", 3);
                items.put(item1);

                receiptData.put("items", items);

                receiptData.put("paymentMethod", "Cash");
                receiptData.put("paymentAmount", 100.0); // Sum of all items

//                addCounter(JSONArray countersArray, String counterType, String currency,  double taxPercent, int taxId, String moneyType, double value)

                // Create receipt using the receipt data
                JSONObject receiptPayload = FiscalReceiptBuilder.createSampleReceipt(receiptData, getApplicationContext());
                Configs.logStaff("Receipt payload yedu " + receiptPayload.toString());
                executeApiRequest("submitReceipt", RequestMethod.POST, receiptPayload.toString());
            } catch (Exception e) {
                Log.e(TAG, "Error preparing SubmitReceipt request", e);
                Toast.makeText(this,
                        "Error preparing request: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });



        // Add click listener for Close Day
        btCloseDay.setOnClickListener(v -> {
            try {
                // Create the JSON payload for CloseDay
                JSONObject closeDayPayload = FiscalDayHelper.createSampleCloseDayPayload(getApplicationContext());
                Log.d(TAG, "Close Day Payload: " + closeDayPayload.toString(2));
                executeApiRequest("closeDay", RequestMethod.POST, closeDayPayload.toString());
            } catch (Exception e) {
                Log.e(TAG, "Error preparing CloseDay request", e);
                Toast.makeText(this,
                        "Error preparing request: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Add click listener for Ping
        btPing.setOnClickListener(v -> {
            try {
                // Execute Ping request - POST with no body
                executeApiRequest("ping", RequestMethod.POST, null);
            } catch (Exception e) {
                Log.e(TAG, "Error preparing Ping request", e);
                Toast.makeText(this,
                        "Error preparing request: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
    private void initializeSSLContext() {
        new Thread(() -> {
            try {
                // Load certificate and private key
                Certificate certificate = loadCertificate();
                PrivateKey privateKey = loadPrivateKey();

                // Create and store the SSL context
                sslContext = createSSLContext(certificate, privateKey);
                Log.d(TAG, "SSL context initialized successfully");
            } catch (Exception e) {
                Log.e(TAG, "Error initializing SSL context", e);
                runOnUiThread(() -> Toast.makeText(this,
                        "Error initializing SSL: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void executeApiRequest(String requestType, RequestMethod method, String jsonPayload) {
        if (sslContext == null) {
            Toast.makeText(this, "SSL context not initialized yet. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                String endpoint;

                switch (requestType) {
                    case "getConfig":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/GetConfig";
                        break;
                    case "getStatus":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/GetStatus";
                        break;
                    case "openDay":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/OpenDay";
                        break;
                    case "submitReceipt":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/SubmitReceipt";
                        break;
                    case "closeDay":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/CloseDay";
                        break;
                    case "ping":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/Ping";
                        break;
                    case "issueCertificate":
                        endpoint = "/Device/v1/" + DEVICE_ID + "/IssueCertificate";
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown request type: " + requestType);
                }

                // Send the request
                String response = sendHttpsRequest(endpoint, method, jsonPayload);

                // Process the response
                processResponse(requestType, response);

            } catch (Exception e) {
                Log.e(TAG, "Error in " + requestType, e);
                runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void processResponse(String requestType, String jsonResponse) {
        try {

            Log.e(TAG, "Received response:  " + jsonResponse);
            JSONObject response = new JSONObject(jsonResponse);

            switch (requestType) {
                case "issueCertificate":
                    handleCertificateResponse(response);
                    break;
                case "closeDay":
                    handleCloseResponse(response);
                    break;
                case "getStatus":
                    handleStatusResponse(response);
                    break;
                case "getConfig":
                    handleConfigResponse(response);
                    break;
                case "openDay":
                case "submitReceipt":
                case "ping":
                    handleGenericResponse(requestType, response);
                    break;
                default:
                    Log.w(TAG, "Unknown request type for processing: " + requestType);
                    showToast(requestType + " response received");
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing JSON response", e);
            showToast("Error parsing response");
        }
    }

    private void handleCertificateResponse(JSONObject response) {
        String operationId = response.optString("operationID", "Unknown ID");
        String certificate = response.optString("certificate", "");

        String message;
        if (certificate.startsWith("-----BEGIN CERTIFICATE-----")) {
            Log.d(TAG, "Certificate issued successfully. Operation ID: " + operationId);
            String certFileName = "fisc-certificate.pem";
            CertificateSaver.saveCertificate(this, certificate, certFileName);
            message = "Certificate saved successfully to: " + certFileName;
        } else {
            message =  response.optString("title", "").toString();
            Log.e(TAG, "Invalid Certificate, not saving anything.");
        }
        showToast(message);
        Log.e(TAG, message);

    }


    private void handleCloseResponse(JSONObject response) throws JSONException {
        String operationId = response.optString("operationID", null);

        if (operationId != null && response.length() == 1) {
            String message = "Day has been closed. Operation ID: " + operationId;
            showToast(message);
        } else {
            showToast("Full response: " + response.toString());
        }
        Log.e(TAG, "Server Response " +  response.toString());

    }

    private void handleStatusResponse(JSONObject response) throws JSONException {
        String status = response.getString("fiscalDayStatus");
        String err = response.getString("fiscalDayClosingErrorCode");
        String operationId = response.getString("operationID");

        String message = "Status: " + status + ", Error: " + err;
        showToast(message);
        Log.i(TAG, message);

        // You can extract more fields as needed from the response
        if (response.has("lastReceiptGlobalNo")) {
            int lastReceiptNo = response.getInt("lastReceiptGlobalNo");
            Log.d(TAG, "Last receipt global no: " + lastReceiptNo);
        }
    }

    private void handleConfigResponse(JSONObject response) throws JSONException {
        String taxpayerName = response.getString("taxPayerName");
        String tin = response.getString("taxPayerTIN");
        String operationId = response.getString("operationID");

        String message = "Taxpayer: " + taxpayerName + " (" + tin + ")";
        showToast(message);
        Log.i(TAG, message + ", Operation ID: " + operationId);
    }

    private void handleGenericResponse(String requestType, JSONObject response) throws JSONException {
        String operationId = response.getString("operationID");
        String message = requestType + " successful. Operation ID: " + operationId;
        showToast(message);
        Log.i(TAG, message);
    }

    private void saveCertificate(String certificatePem) {

        // Implement secure certificate storage here
        Log.d(TAG, "New certificate received:\n" + certificatePem);
    }

    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(getApplicationContext(), message, Toast.LENGTH_LONG).show());
    }
    private Certificate loadCertificate() throws Exception {
        InputStream certStream = null;
        try {
            certStream = getResources().openRawResource(R.raw.cert);
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            return cf.generateCertificate(certStream);
        } finally {
            if (certStream != null) {
                try {
                    certStream.close();
                } catch (IOException e) {
                    Log.w(TAG, "Error closing certificate stream", e);
                }
            }
        }
    }

    private PrivateKey loadPrivateKey() throws Exception {
        InputStream keyStream = null;
        try {
            keyStream = getResources().openRawResource(R.raw.private_key);
            String pemContent = readStreamAsString(keyStream);

            // Extract the key content from PEM format
            String privateKeyPEM = pemContent
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s+", "");

            // Decode the Base64 encoded key
            byte[] encodedKey = Base64.decode(privateKeyPEM, Base64.DEFAULT);

            // Create a private key using the PKCS8 encoded key spec
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePrivate(new PKCS8EncodedKeySpec(encodedKey));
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

    private SSLContext createSSLContext(Certificate certificate, PrivateKey privateKey) throws Exception {
        // Create a KeyStore and add the certificate and private key
        KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        keyStore.load(null); // Initialize an empty KeyStore
        keyStore.setCertificateEntry("certificate", certificate);
        keyStore.setKeyEntry("private", privateKey, null, new Certificate[]{certificate});

        // Initialize a KeyManagerFactory
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, null);

        // Set up SSLContext with the KeyManagerFactory
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(kmf.getKeyManagers(), null, null);

        return sslContext;
    }

    private String sendHttpsRequestTryinFixingReceipt(String endpoint, RequestMethod method, String jsonPayload) throws Exception {
        HttpsURLConnection connection = null;
        try {
            // Configure HttpsURLConnection
            URL url = new URL(BASE_URL + endpoint);
            connection = (HttpsURLConnection) url.openConnection();
            connection.setSSLSocketFactory(sslContext.getSocketFactory());
            connection.setRequestMethod(method.toString());

            // Set common headers
            connection.setRequestProperty("DeviceModelName", "Server");
            connection.setRequestProperty("DeviceModelVersion", "v1");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("deviceID", DEVICE_ID);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            // Handle payload for POST requests
            if (method == RequestMethod.POST && jsonPayload != null) {
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonPayload.getBytes("UTF-8");
                    os.write(input, 0, input.length);
                }
            }

            // Get the response
            int responseCode = connection.getResponseCode();
            Log.d(TAG, "HTTP Response Code: " + responseCode);

            if (responseCode >= 200 && responseCode < 300) {
                String response = readStreamAsString(connection.getInputStream());
                Log.d(TAG, "Response Data: " + response);
                return response;
            } else {
                String errorResponse = readStreamAsString(connection.getErrorStream());
                Log.e(TAG, "HTTP Error: " + responseCode + ", " + errorResponse);
                return "Error: " + responseCode + " - " + errorResponse;
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String sendHttpsRequest(String endpoint, RequestMethod method, String jsonPayload) throws Exception {
        HttpsURLConnection connection = null;
        try {
            // Configure HttpsURLConnection
            URL url = new URL(BASE_URL + endpoint);
            connection = (HttpsURLConnection) url.openConnection();
            connection.setSSLSocketFactory(sslContext.getSocketFactory());
            connection.setRequestMethod(method.toString());

            // Set common headers
            connection.setRequestProperty("DeviceModelName", "Server");
            connection.setRequestProperty("DeviceModelVersion", "v1");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("deviceID", DEVICE_ID);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            // Debugging: Log the request details
            Log.d(TAG, "Request URL: " + url.toString());
            Log.d(TAG, "Request Method: " + method.toString());
            Log.d(TAG, "Headers:");
            Log.d(TAG, "DeviceModelName: Server");
            Log.d(TAG, "DeviceModelVersion: v1");
            Log.d(TAG, "Content-Type: application/json");
            Log.d(TAG, "DeviceID: " + DEVICE_ID);
            if (method == RequestMethod.POST && jsonPayload != null) {
                Log.d(TAG, "Request Payload: " + jsonPayload);
            }

            // Handle payload for POST requests
            if (method == RequestMethod.POST && jsonPayload != null) {
                connection.setDoOutput(true);
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonPayload.getBytes("UTF-8");
                    os.write(input, 0, input.length);
                }
            }

            // Get the response
            int responseCode = connection.getResponseCode();
            Log.d(TAG, "HTTP Response Code: " + responseCode);

            if (responseCode >= 200 && responseCode < 300) {
                String response = readStreamAsString(connection.getInputStream());
                Log.d(TAG, "Response Data: " + response);
                return response;
            } else {
                String errorResponse = readStreamAsString(connection.getErrorStream());
                Log.e(TAG, "HTTP Error: " + responseCode + ", " + errorResponse);
                Log.d(TAG, "Error Stream Response: " + errorResponse);
//                return "Error: " + responseCode + " - " + errorResponse;
                return errorResponse;
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    // Helper method to read InputStream into a byte array
    private byte[] readInputStream(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) != -1) {
            byteArrayOutputStream.write(buffer, 0, length);
        }
        return byteArrayOutputStream.toByteArray();
    }

    // Helper method to read InputStream into a String
    private String readStreamAsString(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
        StringBuilder builder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            builder.append(line).append("\n");
        }
        return builder.toString();
    }
}