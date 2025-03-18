package com.aa.pos.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.aa.pos.Configs;

public class TransactionWorker extends Worker {

    public TransactionWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Code to push transactions to the server
        pushTransactionsToServer();
        return Result.success();
    }

    private void pushTransactionsToServer() {
        Configs.logStaff("I am trying to push transactions in very 15min time");
//        Configs.loadSuppliers(getApplicationContext());

    }
}
