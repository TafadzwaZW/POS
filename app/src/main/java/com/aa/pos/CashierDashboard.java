package com.aa.pos;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.aa.pos.cashier.PosActivity;
import com.aa.pos.expense.ExpenseActivity;
import com.aa.pos.print.OrdersActivity;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.DexterError;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.PermissionRequestErrorListener;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;

import java.util.List;
import java.util.Objects;

import es.dmoral.toasty.Toasty;

public class CashierDashboard extends AppCompatActivity {

    private static long back_pressed;
    ImageView imageView_Profile;

    CardView cardView_kaca;
    CardView cardView_pigura;

    CardView cardView_kasir;
    CardView cardView_print;
    CardView cardView_expense;
    CardView cardView_data;
    CardView cardView_settings;
    CardView cardView_report;
    CardView cardView_suppliers;

    TextView tvUserType;
    ImageView imgLogout;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Objects.requireNonNull(getSupportActionBar()).hide();

        tvUserType = findViewById(R.id.welcome);
        imgLogout = findViewById(R.id.logout);
        progressBar = findViewById(R.id.progressBar);

        imageView_Profile = findViewById(R.id.profile);


        this.cardView_kasir = findViewById(R.id.card_kasir);
        this.cardView_print = findViewById(R.id.card_print);
        this.cardView_expense = findViewById(R.id.card_expense);

//        this.cardView_kaca = findViewById(R.id.card_kaca);
        this.cardView_data = findViewById(R.id.card_data);
        this.cardView_settings = findViewById(R.id.card_settings);
        this.cardView_report = findViewById(R.id.card_report);
        this.cardView_suppliers = findViewById(R.id.card_suppliers);

        if (Build.VERSION.SDK_INT >= 23) {
            requestPermission();
        }

        this.imageView_Profile.setOnClickListener(v -> {
            Intent i = new Intent();
            i.setAction(Intent.ACTION_VIEW);
            i.setData(Uri.parse("https://github.com/TafadzwaZW"));
            startActivity(i);
        });

        tvUserType.setText(getResources().getString(R.string.welcome) + " Till Cashier");

        this.cardView_data.setVisibility(View.GONE);
        this.cardView_settings.setVisibility(View.GONE);
        this.cardView_report.setVisibility(View.GONE);
        this.cardView_suppliers.setVisibility(View.GONE);
        this.progressBar.setVisibility(View.GONE);

        this.cardView_kasir.setOnClickListener(v -> CashierDashboard.this.startActivity(new Intent(CashierDashboard.this, PosActivity.class)));
        this.cardView_print.setOnClickListener(v -> CashierDashboard.this.startActivity(new Intent(CashierDashboard.this, OrdersActivity.class)));
        this.cardView_expense.setOnClickListener(v -> CashierDashboard.this.startActivity(new Intent(CashierDashboard.this, ExpenseActivity.class)));

        logout();


        Configs.loadProducts(getApplicationContext());
    }

    private void requestPermission() {
        Dexter.withContext(this)
                .withPermissions(
                        Manifest.permission.CAMERA,
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE)
                .withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        if (report.areAllPermissionsGranted()) {
                            //Toast.makeText(getApplicationContext(), "All permissions are granted!", Toast.LENGTH_SHORT).show();
                            Log.d("Dexter", "All permissions are granted!");
                        } else if (report.isAnyPermissionPermanentlyDenied()) {
                            showSettingsDialog();
                        }
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> list, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).withErrorListener(new PermissionRequestErrorListener() {
            @Override
            public void onError(DexterError error) {
                Toast.makeText(CashierDashboard.this.getApplicationContext(), R.string.error, Toast.LENGTH_SHORT).show();
            }
        }).onSameThread().check();
    }

    private void showSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(CashierDashboard.this);
        builder.setTitle("Need Permissions");
        builder.setMessage("This app needs permission to use this feature. You can grant them in app settings.");
        builder.setPositiveButton("GOTO SETTINGS", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                openSettings();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        //builder.show();
        AlertDialog alert_show = builder.create();
        alert_show.show();

        Button button_positive = alert_show.getButton(DialogInterface.BUTTON_POSITIVE);
        button_positive.setTextColor(Color.BLACK);

        Button button_negative = alert_show.getButton(DialogInterface.BUTTON_NEGATIVE);
        button_negative.setTextColor(Color.RED);
    }

    private void openSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getPackageName(), null);
        intent.setData(uri);
        startActivityForResult(intent, 101);
    }

    public void onBackPressed() {
        super.onBackPressed();
        if (back_pressed + 2000 > System.currentTimeMillis()) {
            finishAffinity();
        } else {
            Toasty.info((Context) this, (int) R.string.press_once_again_to_exit, Toasty.LENGTH_SHORT).show();
        }
        back_pressed = System.currentTimeMillis();
    }

    public void logout() {
        imgLogout.setOnClickListener(v -> {
            startActivity(new Intent(CashierDashboard.this, LoginActivity.class));
            Toast.makeText(getApplicationContext(), "Kasir Logout", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.VISIBLE);
            progressBar.setIndeterminate(true);
            finish();
        });
    }
}