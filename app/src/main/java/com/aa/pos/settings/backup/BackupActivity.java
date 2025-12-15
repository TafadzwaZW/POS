package com.aa.pos.settings.backup;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.aa.pos.Configs;
import com.aa.pos.CustomHttpStack;
import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import es.dmoral.toasty.Toasty;

public class BackupActivity extends AppCompatActivity {

    CardView cardBackupToDjango;
    CardView cardRestoreFromDjango;

    ProgressDialog loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Data Backup");

        cardBackupToDjango = findViewById(R.id.card_backup_to_django);
        cardRestoreFromDjango = findViewById(R.id.card_restore_from_django);

        cardBackupToDjango.setOnClickListener(v -> backupToDjango());
        cardRestoreFromDjango.setOnClickListener(v -> restoreFromDjango());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------
    // ✅ STEP 1: BACKUP TO DJANGO
    // ------------------------------------------------------------
    private void backupToDjango() {
        Context context = BackupActivity.this;

        DatabaseAccess dbAccess = DatabaseAccess.getInstance(context);
        dbAccess.open();

        String shopName = dbAccess.getSetting("shop_name");
        if (shopName == null || shopName.isEmpty()) {
            Toasty.error(context, "Shop name not set", Toasty.LENGTH_SHORT).show();
            dbAccess.close();
            return;
        }

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String backupName = shopName + "_" + timestamp + ".db";

        dbAccess.setSetting("db_backup", backupName);
        dbAccess.close();

        File dbFile = context.getDatabasePath(DatabaseOpenHelper.DATABASE_NAME);
        if (!dbFile.exists()) {
            Toasty.error(context, "Database file not found", Toasty.LENGTH_SHORT).show();
            return;
        }

        loading = ProgressDialog.show(context, "", "Uploading backup...", true, false);

        Map<String, String> params = new HashMap<>();
        params.put("shop_name", shopName);
        params.put("db_backup_name", backupName);

        VolleyMultipartRequest request = new VolleyMultipartRequest(
                Request.Method.POST,
                Configs.createMainURL(context) + Configs.URL_BACKUP_UPLOAD_TERMINAL_DB,
                params,
                response -> {
                    loading.dismiss();
                    Toasty.success(context, "Backup uploaded!", Toasty.LENGTH_SHORT).show();
                },
                error -> {
                    loading.dismiss();
                    Toasty.error(context, "Upload failed", Toasty.LENGTH_SHORT).show();
                },
                dbFile
        );

//        Volley.newRequestQueue(context).add(request);

        Volley.newRequestQueue(context, new CustomHttpStack()).add(request);
    }

    // ------------------------------------------------------------
    // ✅ STEP 2: RESTORE FROM DJANGO
    // ------------------------------------------------------------
    private void restoreFromDjango() {
        Context context = BackupActivity.this;

        DatabaseAccess dbAccess = DatabaseAccess.getInstance(context);
        dbAccess.open();
        String shopName = dbAccess.getSetting("shop_name");
        dbAccess.close();

        if (shopName == null || shopName.isEmpty()) {
            Toasty.error(context, "Shop name not set", Toasty.LENGTH_SHORT).show();
            return;
        }

        loading = ProgressDialog.show(context, "", "Checking backup...", true, false);

//        String url = Configs.createMainURL(getApplicationContext()) + Configs.URL_BACKUP_DOWNLOAD_TERMINAL_DB + shopName + "/";
        String encodedShopName = shopName.replace(" ", "%20");

        String url = Configs.createMainURL(getApplicationContext())
                + Configs.URL_BACKUP_DOWNLOAD_TERMINAL_DB
                + encodedShopName + "/";



        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        Configs.logStaff("response---------: " + response);
                        JSONObject json = new JSONObject(response);
                        String fileUrl = json.getString("file_url");
                        downloadBackupFile(fileUrl);
                    } catch (Exception e) {
                        loading.dismiss();
                        Toasty.error(context, "Parse error", Toasty.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    loading.dismiss();
                    Toasty.error(context, "No backup found", Toasty.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(context).add(request);
    }

    // ------------------------------------------------------------
    // ✅ STEP 3: DOWNLOAD BACKUP FILE
    // ------------------------------------------------------------

    private void downloadBackupFile(String fileUrl) {
        Context context = BackupActivity.this;

        ByteRequest request = new ByteRequest(Request.Method.GET, fileUrl,
                response -> {
                    try {
                        File dbFile = context.getDatabasePath(DatabaseOpenHelper.DATABASE_NAME);

                        // VERY IMPORTANT: close DB before overwriting
                        DatabaseAccess.getInstance(context).close();

                        FileOutputStream fos = new FileOutputStream(dbFile);
                        fos.write(response);
                        fos.close();

                        loading.dismiss();
                        Toasty.success(context, "Database restored. Restart app.", Toasty.LENGTH_LONG).show();

                    } catch (Exception e) {
                        loading.dismiss();
                        Toasty.error(context, "Restore failed", Toasty.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    loading.dismiss();
                    Toasty.error(context, "Download failed", Toasty.LENGTH_SHORT).show();
                });

        Volley.newRequestQueue(context).add(request);
    }

}
