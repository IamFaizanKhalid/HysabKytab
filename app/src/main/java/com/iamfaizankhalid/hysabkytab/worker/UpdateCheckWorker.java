package com.iamfaizankhalid.hysabkytab.worker;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.iamfaizankhalid.hysabkytab.helper.UpdateManager;

/** Daily background update check and download. */
public class UpdateCheckWorker extends Worker {
    public UpdateCheckWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        UpdateManager.runBackgroundCheck(getApplicationContext());
        return Result.success();
    }
}
