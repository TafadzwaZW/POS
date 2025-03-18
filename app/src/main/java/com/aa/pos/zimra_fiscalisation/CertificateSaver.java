package com.aa.pos.zimra_fiscalisation;


import android.content.Context;
import android.util.Log;
import java.io.FileOutputStream;
import java.io.IOException;

public class CertificateSaver {

    public static void saveCertificate(Context context, String certificate, String fileName) {
        try (FileOutputStream fos = context.openFileOutput(fileName, Context.MODE_PRIVATE)) {
            fos.write(certificate.getBytes());
            Log.i("CertificateSaver", "Certificate saved to: " + context.getFilesDir() + "/" + fileName);
        } catch (IOException e) {
            Log.e("CertificateSaver", "Failed to save certificate: " + e.getMessage(), e);
        }
    }
}