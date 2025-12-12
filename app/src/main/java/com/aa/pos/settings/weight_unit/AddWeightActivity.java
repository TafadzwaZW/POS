package com.aa.pos.settings.weight_unit;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.aa.pos.Configs;
import com.aa.pos.R;
import com.aa.pos.database.DatabaseAccess;
import com.aa.pos.suppliers.SuppliersActivity;
import com.opencsv.CSVReader;
//import com.itextpdf.text.io.PagedChannelRandomAccessSource;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;

import es.dmoral.toasty.Toasty;

public class AddWeightActivity extends AppCompatActivity {

    EditText editText_WeightUnit;
    TextView textView_Add;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_weight);

        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle(R.string.add_weight_unit);

        this.editText_WeightUnit = findViewById(R.id.et_weight_name);
        this.textView_Add = findViewById(R.id.tv_add_weight);

        this.textView_Add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String unit_name = AddWeightActivity.this.editText_WeightUnit.getText().toString().trim();
                if (unit_name.isEmpty()) {
                    AddWeightActivity.this.editText_WeightUnit.setError(AddWeightActivity.this.getString(R.string.enter_weight_unit_name));
                    AddWeightActivity.this.editText_WeightUnit.requestFocus();
                    return;
                }
                DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddWeightActivity.this);
                databaseAccess.open();
                if (databaseAccess.addWeightUnit(unit_name)) {
                    Toasty.success(AddWeightActivity.this, (int) R.string.weight_unit_added_successfully, Toasty.LENGTH_SHORT).show();
                    Intent intent = new Intent(AddWeightActivity.this, WeightActivity.class);
                    //intent.addFlags(PagedChannelRandomAccessSource.DEFAULT_TOTAL_BUFSIZE);
                    AddWeightActivity.this.startActivity(intent);
                    return;
                }
                Toasty.error(AddWeightActivity.this, (int) R.string.failed, Toasty.LENGTH_SHORT).show();
            }
        });
    }

//    public boolean onOptionsItemSelected(MenuItem item) {
//        if (item.getItemId() != android.R.id.home) {
//            return super.onOptionsItemSelected(item);
//        }
//        finish();
//        return true;
//    }



    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.add_supplier_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() != R.id.menu_import_supplier) {
            System.out.println("am working from here");
            return super.onOptionsItemSelected(item);
        } else {
            fileChooser();
            return true;
        }
    }

    private void fileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*"); // Allow all file types
        String[] mimeTypes = {"text/csv", "text/comma-separated-values", "application/csv"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(intent, 1);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            readCSVFromUri(uri);
        }
    }

    private void readCSVFromUriOLD(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            CSVReader reader = new CSVReader(new InputStreamReader(inputStream));
            String[] nextLine;

            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddWeightActivity.this);
            databaseAccess.open();

            boolean isFileReadSuccessfully = false;

            while ((nextLine = reader.readNext()) != null)
                Configs.logStaff("nextLine[0]: "+nextLine[0] + "nextLine[1] : "+nextLine[1]);
                if (!databaseAccess.isWeightUnitExists(nextLine[0],nextLine[1]))
                    if (databaseAccess.addWeightUnit(nextLine[0], nextLine[1]))
                        isFileReadSuccessfully = true;
                    else
                        Toasty.error(AddWeightActivity.this, R.string.failed, Toasty.LENGTH_SHORT).show();
                else
                    System.out.println("Category already exists");


            databaseAccess.close();

            if (isFileReadSuccessfully) {
                Toasty.success(AddWeightActivity.this, R.string.suppliers_successfully_added, Toasty.LENGTH_SHORT).show();

                Intent intent = new Intent(AddWeightActivity.this, WeightActivity.class);
                AddWeightActivity.this.startActivity(intent);
                AddWeightActivity.this.finish();
            }

        } catch (Exception e) {
            Toasty.error(AddWeightActivity.this, R.string.data_import_fail, Toasty.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void readCSVFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            CSVReader reader = new CSVReader(new InputStreamReader(inputStream));
            String[] nextLine;

            DatabaseAccess databaseAccess = DatabaseAccess.getInstance(AddWeightActivity.this);
            databaseAccess.open();

            boolean hasAtLeastOneSuccess = false;
            int totalProcessed = 0;
            int totalSkipped = 0;

            while ((nextLine = reader.readNext()) != null) {
                // Skip empty lines or lines with less than 2 columns
                if (nextLine.length < 2 || nextLine[0].trim().isEmpty() || nextLine[1].trim().isEmpty()) {
                    System.out.println("Skipping invalid line: " + Arrays.toString(nextLine));
                    totalSkipped++;
                    continue;
                }

                // Log the current line being processed
                Configs.logStaff("Processing: " + nextLine[0] + " | " + nextLine[1]);

                // Check if the weight unit already exists
                if (!databaseAccess.isWeightUnitExists(nextLine[0], nextLine[1])) {
                    // Try to add the new weight unit
                    if (databaseAccess.addWeightUnit(nextLine[0], nextLine[1])) {
                        hasAtLeastOneSuccess = true;
                        totalProcessed++;
                    } else {
                        System.out.println("Failed to add: " + nextLine[0] + ", " + nextLine[1]);
                    }
                } else {
                    System.out.println("Already exists: " + nextLine[0] + ", " + nextLine[1]);
                }
            }

            databaseAccess.close();

            // Show appropriate feedback
            if (hasAtLeastOneSuccess) {
                Toasty.success(
                        AddWeightActivity.this,
                        "Successfully added " + totalProcessed + " items (" + totalSkipped + " skipped)",
                        Toasty.LENGTH_SHORT
                ).show();

                // Navigate back to WeightActivity
                Intent intent = new Intent(AddWeightActivity.this, WeightActivity.class);
                startActivity(intent);
                finish();
            } else if (totalSkipped > 0) {
                Toasty.warning(
                        AddWeightActivity.this,
                        "No new items added (" + totalSkipped + " skipped due to errors)",
                        Toasty.LENGTH_SHORT
                ).show();
            } else {
                Toasty.info(
                        AddWeightActivity.this,
                        "All items already exist in the database",
                        Toasty.LENGTH_SHORT
                ).show();
            }

        } catch (Exception e) {
            Toasty.error(
                    AddWeightActivity.this,
                    "Error reading CSV: " + e.getMessage(),
                    Toasty.LENGTH_SHORT
            ).show();
            e.printStackTrace();
        }
    }

}