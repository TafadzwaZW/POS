package com.aa.pos.z_fisc;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Helper class for fiscal day operations
 */
public class FiscalDayHelper {

    /**
     * Creates a JSON payload for opening a fiscal day
     *
     * @param fiscalDayNo The fiscal day number
     * @return JSON string for the openDay request
     */
    public static JSONObject createOpenDayPayload(int fiscalDayNo) throws JSONException {
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("fiscalDayNo", fiscalDayNo);

        // Get current date in ISO 8601 format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String currentDate = dateFormat.format(new Date());
        jsonPayload.put("fiscalDayOpened", currentDate);

        return jsonPayload;
    }

    /**
     * Creates a JSON payload for closing a fiscal day
     *
     * @param fiscalDayNo The fiscal day number
     * @param receiptCounter The receipt counter value
     * @return JSON string for the closeDay request
     */
    public static JSONObject createCloseDayPayload(int fiscalDayNo, int receiptCounter) throws JSONException {
        JSONObject jsonPayload = new JSONObject();
        jsonPayload.put("fiscalDayNo", fiscalDayNo);

        // Create fiscal day counters array
        JSONArray countersArray = new JSONArray();
        addCounter(countersArray, "SaleByTax", "ZWL", 15, 1, "Cash", 0);
        jsonPayload.put("fiscalDayCounters", countersArray);

        // Create device signature
        JSONObject signature = new JSONObject();
        signature.put("hash", "string");
        signature.put("signature", "string");
        jsonPayload.put("fiscalDayDeviceSignature", signature);

        jsonPayload.put("receiptCounter", receiptCounter);

        return jsonPayload;
    }

    /**
     * Helper method to add a counter to the counters array
     */
    private static void addCounter(JSONArray countersArray, String counterType, String currency,
                                   double taxPercent, int taxId, String moneyType,
                                   double value) throws JSONException {
        JSONObject counter = new JSONObject();
        counter.put("fiscalCounterType", counterType);
        counter.put("fiscalCounterCurrency", currency);
        counter.put("fiscalCounterTaxPercent", taxPercent);
        counter.put("fiscalCounterTaxID", taxId);
        counter.put("fiscalCounterMoneyType", moneyType);
        counter.put("fiscalCounterValue", value);
        countersArray.put(counter);
    }

    /**
     * Creates a sample closeDay payload with default values
     */
    public static JSONObject createSampleCloseDayPayload() throws JSONException {
        return createCloseDayPayload(1, 0);
    }
}