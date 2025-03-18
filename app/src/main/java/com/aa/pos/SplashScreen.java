package com.aa.pos;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.transactions.TransactionManager;
import com.aa.pos.utils.TransactionWorker;
import com.google.android.gms.auth.api.credentials.CredentialsApi;

import java.util.concurrent.TimeUnit;

public class SplashScreen extends AppCompatActivity {

    public static int splashTimeOut = CredentialsApi.CREDENTIAL_PICKER_REQUEST_CODE;
    DatabaseAccess myDabas;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        getSupportActionBar().hide();

        myDabas=DatabaseAccess.getInstance(this);

        myDabas.open();

        loadTerminalHostNetwork("192.168.15.109", "8000");

        upLoadTransactions();

        scheduleTransactionWork();

        Configs.logStaff("loading some staff");


        Configs.loadSuppliers(getApplicationContext());
        Configs.loadCategories(getApplicationContext());
        Configs.loadUnits(getApplicationContext());
        Configs.loadProducts(getApplicationContext());
        Configs.loadSettings(getApplicationContext());

        new Handler().postDelayed(new Runnable() {
            public void run() {
                String userType = Configs.getLoggedUserType(getApplicationContext());

                if (userType.equals("Admin")) {
                    Intent intent = new Intent(SplashScreen.this, DashboardActivity.class);
                    startActivity(intent);
                    finish();
                }
                else if (userType.equals("Cashier")) { //User is not logged in, redirect to LoginActivity
                    Intent intent = new Intent(SplashScreen.this, CashierDashboard.class);
                    startActivity(intent);
                }
                else {
                    Intent intent = new Intent(SplashScreen.this, LoginActivity.class);
                    startActivity(intent);
                }
                finish();

            }
        }, (long) splashTimeOut);

        myDabas.close();
    }


    private void scheduleTransactionWork() {
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(TransactionWorker.class, 15, TimeUnit.MINUTES).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "TransactionWork",
                ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
        );
    }


    private void loadTerminalHostNetwork(String ip, String port) {
        try {
            String saved_ip =  myDabas.getSetting("host_ip");
            if (saved_ip.equals("")) {
                String msg = myDabas.setSetting("host_ip", ip);
                Configs.logStaff(msg);
                msg = myDabas.setSetting("host_port", port);
                Configs.logStaff(msg);
            } else
                Configs.logStaff("host params are already set");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    private void upLoadTransactions() {
        TransactionManager.getInstance().upLoadTransactions(getApplicationContext());
//        TransactionManager.getInstance().upLoadTransactionsBack(getApplicationContext());
    }

}