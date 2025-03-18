package com.aa.pos.transactions;

public interface TransactionDownloadCallback {
    void onDownloadComplete();

    void onDownloadError(Exception e);
}
