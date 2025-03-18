package com.aa.pos.zimra_fiscalisation;

import android.content.Context;
import android.util.Log;

import com.aa.pos.zimra_fiscalisation.TrustManagerUtil;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import javax.net.ssl.SSLContext;
import javax.net.ssl.X509TrustManager;

public class GetConfigRequest {

    public static void sendRequestAsync(Context context) {
        new Thread(() -> {
            try {
                // Paths to the certificate and private key
                String certFileName = "device-cert.pem";
                String keyFileName = "device-key.pem";

                // Create SSLContext for mutual TLS
                SSLContext sslContext = SSLConfig.createSSLContext(context, certFileName, keyFileName);

                // Get a TrustManager
                X509TrustManager trustManager = TrustManagerUtil.getTrustManager(); // Use getInsecureTrustManager() for testing

                // Create OkHttpClient with SSLContext and TrustManager
                OkHttpClient client = new OkHttpClient.Builder()
                        .sslSocketFactory(sslContext.getSocketFactory(), trustManager)
                        .build();

                // Define the URL for GetConfig
                String url = "https://fdmsapitest.zimra.co.zw/Device/v1/22303/GetConfig";

                // Create GET request
                Request request = new Request.Builder()
                        .url(url)
                        .addHeader("accept", "application/json")
                        .addHeader("DeviceModelName", "Server")
                        .addHeader("DeviceModelVersion", "v1")
                        .build();

                // Execute the request
                Response response = client.newCall(request).execute();
                String responseBody = response.body().string();
                Log.i("GetConfigRequest", "Response Code: " + response.code());
                Log.i("GetConfigRequest", "Response Body: " + responseBody);

                // Close the response
                response.close();
            } catch (Exception e) {
                Log.e("GetConfigRequest", "Failed to send GetConfig request: " + e.getMessage(), e);
            }
        }).start();
    }
}