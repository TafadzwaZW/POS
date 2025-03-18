package com.aa.pos.z_fisc;

import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aa.pos.Configs;
import com.aa.pos.R;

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
    private static final String DEVICE_ID = "22303";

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
        Button btSubmitReceipt = findViewById(R.id.btSubmitReceipt);
        Button btCloseDay = findViewById(R.id.btCloseDay);
        Button btPing = findViewById(R.id.btPing); // Add the Ping button

        // Initialize SSL context once
        initializeSSLContext();

        btGetConfig.setOnClickListener(v ->
                executeApiRequest("getConfig", RequestMethod.GET, null));

        btGetStatus.setOnClickListener(v ->
                executeApiRequest("getStatus", RequestMethod.GET, null));

        btOpenDay.setOnClickListener(v -> {
            try {
                // Create the JSON payload for OpenDay
                JSONObject jsonPayload = FiscalDayHelper.createOpenDayPayload(1);
                executeApiRequest("openDay", RequestMethod.POST, jsonPayload.toString());
            } catch (Exception e) {
                Log.e(TAG, "Error preparing OpenDay request", e);
                Toast.makeText(this,
                        "Error preparing request: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Add click listener for Submit Receipt
        btSubmitReceipt.setOnClickListener(v -> {
            try {
                // Create sample receipt using the updated builder
                JSONObject receiptPayload = FiscalReceiptBuilder.createSampleReceipt(DEVICE_ID);

                // Log the complete payload for debugging
                Log.d(TAG, "Submitting receipt payload: " + receiptPayload.toString());

                // Execute the API request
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
                JSONObject closeDayPayload = FiscalDayHelper.createSampleCloseDayPayload();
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

    private void executeApiRequestOLD(String requestType, RequestMethod method, String jsonPayload) {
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
                    default:
                        throw new IllegalArgumentException("Unknown request type: " + requestType);
                }




                // Send the request
                String response = sendHttpsRequest(endpoint, method, jsonPayload);

                // Show response on UI thread
                final String finalResponse = response;
                runOnUiThread(() -> {
                    String toastMessage = requestType + " response: " +
                            (finalResponse.length() > 50 ? finalResponse.substring(0, 50) + "..." : finalResponse);
                    Toast.makeText(getApplicationContext(), toastMessage, Toast.LENGTH_LONG).show();
                    Log.d(TAG, requestType + " full response: " + finalResponse);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error in " + requestType, e);
                runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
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
                    default:
                        throw new IllegalArgumentException("Unknown request type: " + requestType);
                }

                // Log the request details for debugging
                if (jsonPayload != null) {
                    Log.d(TAG, requestType + " request payload: " + jsonPayload);
                }

                // Send the request
                String response = sendHttpsRequest(endpoint, method, jsonPayload);

                // Show response on UI thread
                final String finalResponse = response;
                runOnUiThread(() -> {
                    String toastMessage = requestType + " response: " +
                            (finalResponse.length() > 50 ? finalResponse.substring(0, 50) + "..." : finalResponse);
                    Toast.makeText(getApplicationContext(), toastMessage, Toast.LENGTH_LONG).show();
                    Log.d(TAG, requestType + " full response: " + finalResponse);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error in " + requestType, e);
                runOnUiThread(() -> Toast.makeText(getApplicationContext(),
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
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
            keyStream = getResources().openRawResource(R.raw.device_key);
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
                return "Error: " + responseCode + " - " + errorResponse;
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