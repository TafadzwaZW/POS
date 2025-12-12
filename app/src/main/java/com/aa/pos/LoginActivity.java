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
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.settings.shop.ShopInformationActivity;
import com.aa.pos.z_fisc.CertificateSaver;
import com.aa.pos.zimra_fiscalisation.GetConfigRequest;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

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
                }  else if (usernameEditText.getText().toString().equals("settings") && passwordEditText.getText().toString().equals("values")) {
                    Intent intent = new Intent(LoginActivity.this, ShopInformationActivity.class);
                    startActivity(intent);
                    finish();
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
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Configs.createMainURL(getApplicationContext())+Configs.URL_AUTHENTICATE_USER,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Configs.logStaff("login yadzosa : " + response);
                        Configs.logStaff("login yadzosa : " + response);

                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            String status = jsonResponse.getString("status");

                            if (status.equals("Authenticated")) {
                                String username = jsonResponse.getString("username");
                                String email = jsonResponse.optString("email", "");
                                String name = jsonResponse.optString("name", "");
                                String surname = jsonResponse.optString("surname", "");
                                String role = jsonResponse.optString("role", "");
                                String is_cashier = jsonResponse.optString("is_cashier", "");
                                String is_administrator = jsonResponse.optString("is_administrator", "");
                                String shop = jsonResponse.optString("shop", "");

                                SharedPreferences sharedPreferences = getSharedPreferences("Login", MODE_PRIVATE);
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putBoolean("logged", true);
                                editor.putString("username", username);
                                editor.putString("email", email);
                                editor.putString("name", name);
                                editor.putString("surname", surname);
                                editor.putString("role", role);
                                editor.putString("shop", shop);
                                editor.apply();

                                showToast(LoginActivity.this, role.toUpperCase() + ": " + username.toUpperCase(), "196A05");


                                // ✅ Now handle settings array
                                JSONArray settingsArray = jsonResponse.optJSONArray("settings");

                                DatabaseAccess databaseAccess = DatabaseAccess.getInstance(getApplicationContext());
                                databaseAccess.open();


                                if (settingsArray != null) {
                                    for (int i = 0; i < settingsArray.length(); i++) {
                                        JSONObject settingObj = settingsArray.getJSONObject(i);
                                        String key = settingObj.optString("setting");
                                        String value = settingObj.optString("value");

                                        // Save each setting into your DB
                                        String msg = databaseAccess.setSetting(key, value);
                                        Configs.logStaff("Saved setting: " + key + " = " + value + " | Result: " + msg);
                                    }
                                }

                                if (jsonResponse.optString("is_cashier", "").equals("true")) {
                                    Intent intent = new Intent(LoginActivity.this, CashierDashboard.class);
                                    startActivity(intent);
                                    finish();
                                } else if (jsonResponse.optString("is_administrator", "").equals("true")) {
                                    Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else
                                    showToast(LoginActivity.this, "User Role Not Known", "F40707");


                            } else {
                                showToast(LoginActivity.this, jsonResponse.getString("res"), "F40707");
                            }
                        } catch (JSONException e) {
                            showToast(LoginActivity.this, "Login failed: Invalid response", "F40707");
                            Configs.logStaff("JSON error: " + e.getMessage());
                        }
                    }

                }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {
                Configs.logStaff(error.toString());
                String message;
                if (error instanceof com.android.volley.TimeoutError) {
                    message = "Request timed out. Please try again.";
                } else if (error instanceof com.android.volley.AuthFailureError) {
                    message = "Auth failed. Mismatched username/password.";
                } else if (error instanceof com.android.volley.NoConnectionError) {
                    message = "No connection. Please check your network.";
                } else if (error instanceof com.android.volley.ServerError) {
                    message = "Server error. Please try later.";
                } else if (error.networkResponse != null) {
                    // Inspect HTTP status code
                    int statusCode = error.networkResponse.statusCode;
                    String responseBody = new String(error.networkResponse.data);
                    message = "Error " + statusCode + ": " + responseBody;
                } else {
                    message = "Unexpected error: " + error.toString();
                }

                showToast(LoginActivity.this, message, "F40707");
            }


        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                int selectedId = userType.getCheckedRadioButtonId();
                RadioButton selectedRadioButton = findViewById(selectedId);
                String userTypeText = selectedRadioButton.getText().toString();

                params.put("username", usernameEditText.getText().toString());
                params.put("password", passwordEditText.getText().toString());
                params.put("usertype", userTypeText); // Send the actual text, not the ID

                return params;
            }

        };

//        Volley.newRequestQueue(this).add(stringRequest);
        Volley.newRequestQueue(this, new CustomHttpStack()).add(stringRequest);
        VolleySingleton.getInstance(this).getRequestQueue().getCache().remove(Configs.createMainURL(getApplicationContext())+Configs.URL_AUTHENTICATE_USER);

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
