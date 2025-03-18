package com.aa.pos.transactions;

import com.android.volley.VolleyError;

public interface TransactionUploadCallback {
    void onUploadComplete();

    void onUploadError(VolleyError error);
}


