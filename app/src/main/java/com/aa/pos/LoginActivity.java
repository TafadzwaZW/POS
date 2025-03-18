package com.aa.pos;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.zimra_fiscalisation.CertificateSaver;
import com.aa.pos.zimra_fiscalisation.GetConfigRequest;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.security.NoSuchAlgorithmException;
import es.dmoral.toasty.Toasty;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;
    RadioGroup userType;
//    DatabaseHelper myDabas;


    private static long backPressed;

    public static String item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();

        item = Configs.getLoggedUserType(getApplicationContext());

        usernameEditText = findViewById(R.id.uusername);
        passwordEditText = findViewById(R.id.upassword);
        userType = findViewById(R.id.user_type);

        Button loginButton = findViewById(R.id.login);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(TextUtils.isEmpty(usernameEditText.getText()) || TextUtils.isEmpty(passwordEditText.getText()) ) {
                    showToast(LoginActivity.this, "Enter Username and Password", "F40707");
                } else if (userType.getCheckedRadioButtonId () == -1) {
                    showToast(LoginActivity.this, "Please Select the User Type", "F40707");
                } else {
                    try {
                        authenticateUser();
                    } catch (NoSuchAlgorithmException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

    }


    @Override
    public void onBackPressed() {
        if (backPressed + 2000 > System.currentTimeMillis()) {
            finishAffinity();
        } else {
            Toasty.info((Context) this, (int) R.string.press_once_again_to_exit, Toasty.LENGTH_SHORT).show();
        }
        backPressed = System.currentTimeMillis();
    }

    private void authenticateUser() throws NoSuchAlgorithmException {
        System.out.println(userType.getCheckedRadioButtonId());
        System.out.println(R.id.radio_admin);
        System.out.println(userType.getCheckedRadioButtonId() == R.id.radio_admin);

        if (userType.getCheckedRadioButtonId() == R.id.radio_admin &&
                passwordEditText.getText().toString().equals("Admin") &&
                usernameEditText.getText().toString().equals("Administrator")
        )
        {

            SharedPreferences sharedPreferences = getSharedPreferences("Login", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("logged", true);
            editor.putString("user", "Admin");
            editor.putString("username", usernameEditText.getText().toString());
            editor.apply();  // or editor.commit();

//            editor.putString("name", jsonResponse.getString("name"));
//            editor.putString("surname", jsonResponse.getString("surname"));

            Intent i = new Intent(LoginActivity.this, DashboardActivity.class);
            startActivity(i);
        } else if (userType.getCheckedRadioButtonId() == R.id.radio_cashier &&
                passwordEditText.getText().toString().equals("Cashier") &&
                usernameEditText.getText().toString().equals("Cashier")
        ) {

            SharedPreferences sharedPreferences = getSharedPreferences("Login", MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("logged", true);
            editor.putString("user", "Cashier");
            editor.putString("username", usernameEditText.getText().toString());

            Intent i = new Intent(LoginActivity.this, CashierDashboard.class);
            startActivity(i);
        }
//        else if (etUsername.getText().toString().equals("Dzwa") && etPassword.getText().toString().equals("123456") && item.equals("Warehouse")) {
//            Intent i = new Intent(LoginActivity.this, WarehouseDashboard.class);
//            startActivity(i);
//        }
        else
            showToast(LoginActivity.this, "Wrong Credentials", "F40707");



    }

    private void showToast(Context context, String message, String color) {
        color = color != null ? color : "00cc00";
        Toast.makeText(context, Html.fromHtml("<font color='#" + color + "' ><b>" + message + "</b></font>"), Toast.LENGTH_LONG).show();
    }

    public void certSavenUse(View view) {
            String jsonResponse = "{  \"certificate\": \"-----BEGIN CERTIFICATE-----\\nMIIEIzCCAwugAwIBAgIIfrllIjJxXsswDQYJKoZIhvcNAQELBQAwVDELMAkGA1UE\\nBhMCTFQxEDAOBgNVBAgMB1ZpbG5pdXMxEDAOBgNVBAcMB1ZpbG5pdXMxDjAMBgNV\\nBAoMBVpJTVJBMREwDwYDVQQDDAhaSU1SQV9DQTAeFw0yNTAzMTEwNjQ0NTFaFw0y\\nODAzMTEwNjQ0NTFaMGYxCzAJBgNVBAYTAlpXMREwDwYDVQQIDAhaaW1iYWJ3ZTEj\\nMCEGA1UECgwaWmltYmFid2UgUmV2ZW51ZSBBdXRob3JpdHkxHzAdBgNVBAMMFlpJ\\nTVJBLXRyYi0xLTAwMDAwMjIzMDMwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEK\\nAoIBAQCoZwf8eYr8qVf2l4SnKGd/RqQUDivPGWRE78Q15IvHAnQDHM6bkhH7/frz\\nw0e9PRVpvC5Wh/JJ+4qagd0QTYWpqwsCp6UuvSKvsf1xJbb4RxsNwkPC5GwGzZri\\nO3RMN5mzMHaQDA0ze34yrPfVqkDbaSjRncooeKWpHCinZj571x47uMGVtXxNBgoH\\n1TTgxAOBrMOrVG4Ne/iLlkFZ+XqENEfLKPOsTVvbvtgA8VWWInbchoP2Cg9eFEv5\\nf0DakTLeXzYPCs7kCGq9MdUYvWze1iC/HwcSJTy0vMiqCYTWaTjF11oJuJT6QOOe\\n8fpzOgSv+4NO42+kOfrOZYS6b0fpAgMBAAGjgeYwgeMwCQYDVR0TBAIwADAdBgNV\\nHQ4EFgQUU2AsQWBp0YeHQIuQXFi5ku1H4Y8wgZEGA1UdIwSBiTCBhoAUU7/avL3r\\nxixSYklqUei9iWSpTjahWKRWMFQxCzAJBgNVBAYTAkxUMRAwDgYDVQQIDAdWaWxu\\naIVzMRAwDgYDVQQHDAdWaWxuaXVzMQ4wDAYDVQQKDAVaSU1SQTERMA8GA1UEAwwI\\nWklNUkFfQ0GCFHDBnrsbY/FDI3iqezfqBp0Wqo5gMA4GA1UdDwEB/wQEAwIF4DAT\\nBgNVHSUEDDAKBggrBgEFBQcDAjANBgkqhkiG9w0BAQsFAAOCAQEAnnavh6LZYtb+\\nBg+TN4vBMN/Rh//Y2jk6WR43aPyXUID8lZAV1Cj7s1vns29MnJzR1irP+s3BAZXP\\nCPrr1S29qo2yUDUat7IJfUOynEmRMSWsihT0mlU6IjWhagzM9/UXEMiLVWlXoGQb\\n0awSBv5khw0gyNGFeAPcVGaUIYzew/tl3lzwbHfIhggo5vg2vFD6pWP09WUQD5mO\\nP4RwDu8zkVd4fWJ6y6JS9DSyoEHhOMaR1HFMkENytLfK25huKIE4HVp4aBkVIjDp\\nbI/yhNqRzgzvRLPz0oYid3zEsaD/HNLnT9WQ3LNwz9oICfv94dlDX9tfwlkpyNlY\\n2kpx7ceGgw==\\n-----END CERTIFICATE-----\",\n" +
                    "  \"operationID\": \"0HNAIC4REJTR0:00000001\"}"; // Your JSON response here
            try {
                // Parse the JSON response using Gson
                JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();

                // Extract the certificate
                if (jsonObject.has("certificate")) {
                    String certificate = jsonObject.get("certificate").getAsString().replace("\\n", "\n");
                    // Save the certificate to a file
                    String certFileName = "device-cert.pem";
                    CertificateSaver.saveCertificate(this, certificate, certFileName);
                    // Log success
                    Log.i("LoginActivity", "Certificate saved successfully to: " + certFileName);
                    // Send the GetConfig request
                    GetConfigRequest.sendRequestAsync(this);
                } else {
                    Log.e("LoginActivity", "Invalid JSON response: 'certificate' field not found.");
                }
            } catch (Exception e) {
                Log.e("LoginActivity", "Error processing certificate: " + e.getMessage(), e);
            }
        }

}
