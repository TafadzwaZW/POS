package com.aa.pos.settings.shop;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.internal.view.SupportMenu;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.database.DatabaseOpenHelper;
import com.aa.pos.settings.SettingsActivity;
//import com.itextpdf.text.io.PagedChannelRandomAccessSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;

/*
 * Edidited by Abu Raniya on 10/12/2025
 */


public class ShopInformationActivity extends AppCompatActivity {

    private LinearLayout settingsContainer;
    private TextView textView_Edit;
    private TextView textView_Update;
    private List<SettingItem> settingItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_information);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.shop_information);

        this.settingsContainer = findViewById(R.id.settings_container);
        this.textView_Edit = findViewById(R.id.tv_shop_edit);
        this.textView_Update = findViewById(R.id.tv_shop_update);
        this.textView_Update.setVisibility(View.GONE);

        loadSettings();

        this.textView_Edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enableEditing(true);
                textView_Edit.setVisibility(View.GONE);
                textView_Update.setVisibility(View.VISIBLE);
            }
        });

        this.textView_Update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateSettings();
            }
        });
    }

    private void loadSettings() {
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();
        HashMap<String, String> shopData = databaseAccess.getShopInformation();
        databaseAccess.close();

        settingsContainer.removeAllViews();
        settingItems.clear();

        for (Map.Entry<String, String> entry : shopData.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            // Create a setting item view
            View settingView = createSettingView(key, value);
            settingsContainer.addView(settingView);
        }
    }

    private View createSettingView(String key, String value) {
        // Create a container for this setting
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 8, 0, 8);
        container.setLayoutParams(params);

        // Create label
        TextView label = new TextView(this);
        label.setText(formatLabel(key));
        label.setTextSize(14);
        label.setTextColor(Color.GRAY);
        container.addView(label);

        // Create EditText
        EditText editText = new EditText(this);
        editText.setText(value);
        editText.setEnabled(false);
        editText.setTextColor(Color.DKGRAY);
        editText.setTextSize(16);
        editText.setPadding(16, 16, 16, 16);
        editText.setBackgroundResource(android.R.drawable.edit_text);

        // Set input type based on key
        if (key.contains("email")) {
            editText.setInputType(InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        } else if (key.contains("phone") || key.contains("contact")) {
            editText.setInputType(InputType.TYPE_CLASS_PHONE);
        } else if (key.contains("tax") || key.contains("percent")) {
            editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        } else if (key.contains("port")) {
            editText.setInputType(InputType.TYPE_CLASS_NUMBER);
        } else {
            editText.setInputType(InputType.TYPE_CLASS_TEXT);
        }

        container.addView(editText);

        // Store the setting item
        settingItems.add(new SettingItem(key, editText));

        return container;
    }

    private String formatLabel(String key) {
        // Convert underscore/camelCase to readable format
        String formatted = key.replace("_", " ");

        // Handle camelCase
        formatted = formatted.replaceAll("([a-z])([A-Z])", "$1 $2");

        // Capitalize first letter of each word
        String[] words = formatted.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return result.toString().trim();
    }

    @SuppressLint("RestrictedApi")
    private void enableEditing(boolean enable) {
        for (SettingItem item : settingItems) {
            item.editText.setEnabled(enable);
            if (enable) {
                item.editText.setTextColor(SupportMenu.CATEGORY_MASK);
            } else {
                item.editText.setTextColor(Color.DKGRAY);
            }
        }
    }

    private void updateSettings() {
        // Validate all fields
        for (SettingItem item : settingItems) {
            String value = item.editText.getText().toString().trim();
            String key = item.key;

            if (value.isEmpty()) {
                item.editText.setError(formatLabel(key) + " cannot be empty");
                item.editText.requestFocus();
                return;
            }

            // Email validation
            if (key.contains("email") && (!value.contains("@") || !value.contains("."))) {
                item.editText.setError("Enter valid email");
                item.editText.requestFocus();
                return;
            }
        }

        // Update all settings in database
        DatabaseAccess databaseAccess = DatabaseAccess.getInstance(this);
        databaseAccess.open();

        boolean allUpdated = true;
        for (SettingItem item : settingItems) {
            String value = item.editText.getText().toString().trim();
            boolean updated = databaseAccess.updateSetting(item.key, value);
            if (!updated) {
                allUpdated = false;
            }
        }

        databaseAccess.close();

        if (allUpdated) {
            Toasty.success(this, R.string.shop_information_updated_successfully, Toasty.LENGTH_SHORT).show();
            enableEditing(false);
            textView_Update.setVisibility(View.GONE);
            textView_Edit.setVisibility(View.VISIBLE);
        } else {
            Toasty.error(this, R.string.failed, Toasty.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Helper class to store setting items
    private static class SettingItem {
        String key;
        EditText editText;

        SettingItem(String key, EditText editText) {
            this.key = key;
            this.editText = editText;
        }
    }
}