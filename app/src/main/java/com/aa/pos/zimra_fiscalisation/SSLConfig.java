package com.aa.pos.zimra_fiscalisation;

import android.content.Context;
import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;

public class SSLConfig {

    // Create SSLContext for mTLS
    public static SSLContext createSSLContext(Context context, String certFileName, String keyFileName) {
        try {
            // Load the client certificate
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            InputStream certInputStream = context.openFileInput(certFileName);
            X509Certificate clientCertificate = (X509Certificate) cf.generateCertificate(certInputStream);
            certInputStream.close();

            // Load the private key
            InputStream keyInputStream = context.openFileInput(keyFileName);
            byte[] keyBytes = readKeyFile(keyInputStream);
            keyInputStream.close();

            byte[] rawKeyBytes = decodePEM(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(rawKeyBytes);
            PrivateKey privateKey = keyFactory.generatePrivate(privateKeySpec);

            // Initialize KeyStore with the client certificate and private key
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(null, null);
            keyStore.setCertificateEntry("client-cert", clientCertificate);
            keyStore.setKeyEntry("client-key", privateKey, null, new Certificate[]{clientCertificate});

            // Set up KeyManagerFactory
            KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            keyManagerFactory.init(keyStore, null);

            // Initialize SSLContext
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(keyManagerFactory.getKeyManagers(), null, new SecureRandom());

            Log.i("SSLConfig", "SSLContext successfully initialized.");
            return sslContext;
        } catch (Exception e) {
            Log.e("SSLConfig", "Failed to create SSLContext: " + e.getMessage(), e);
            throw new RuntimeException("Failed to create SSLContext", e);
        }
    }

    // Helper to read input stream bytes
    private static byte[] readKeyFile(InputStream inputStream) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(data)) != -1) {
            buffer.write(data, 0, bytesRead);
        }
        return buffer.toByteArray();
    }

    // Decode PEM format
    private static byte[] decodePEM(byte[] pemBytes) throws Exception {
        String pemContent = new String(pemBytes);
        pemContent = pemContent.replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", ""); // Remove whitespaces and line breaks
        return Base64.decode(pemContent, Base64.DEFAULT);
    }
}