package com.iamfaizankhalid.hysabkytab.helper.filebrowser.ipaulpro.afilechooser;

import android.app.ActionBar;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.iamfaizankhalid.hysabkytab.R;
import java.io.File;

public class FileChooserActivity extends FragmentActivity implements FragmentManager.OnBackStackChangedListener, FileListFragment.Callback {
    public static final String chooserText = Environment.getExternalStorageDirectory().getAbsolutePath();
    private static final boolean chooserFlag;


    private FragmentManager fragmentManager;
    private BroadcastReceiver broadcastReceiver = new StorageRemovedReceiver();
    private String path;

    class StorageRemovedReceiver extends BroadcastReceiver {
        StorageRemovedReceiver() {
        }

        @Override
        public void onReceive(Context context, Intent intent) {
            Toast.makeText(context, R.string.storage_removed, 1).show();
            FileChooserActivity.this.finishWithFile(null);
        }
    }

    static {
        chooserFlag = Build.VERSION.SDK_INT >= 11;
    }

    private void showFileList() {
        FileListFragment fileListFragment = FileListFragment.setPath(this.path);
        FragmentTransaction fragmentTransaction = this.fragmentManager.beginTransaction();
        fragmentTransaction.add(android.R.id.content, fileListFragment);
        fragmentTransaction.commit();
    }


    public void finishWithFile(File file) {
        if (file == null) {
            setResult(0);
            finish();
        } else {
            setResult(-1, new Intent().setData(Uri.fromFile(file)));
            finish();
        }
    }

    private void registerMediaReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.MEDIA_REMOVED");
        registerReceiver(this.broadcastReceiver, intentFilter);
    }

    private void setPath(File file) {
        String absolutePath = file.getAbsolutePath();
        this.path = absolutePath;
        FileListFragment fileListFragment = FileListFragment.setPath(absolutePath);
        FragmentTransaction fragmentTransaction = this.fragmentManager.beginTransaction();
        fragmentTransaction.replace(android.R.id.content, fileListFragment);
        fragmentTransaction.setTransition(4097);
        fragmentTransaction.addToBackStack(this.path);
        fragmentTransaction.commit();
    }

    private void unregisterMediaReceiver() {
        unregisterReceiver(this.broadcastReceiver);
    }

    @Override
    public void onBackStackChanged() {
        int backStackEntryCount = this.fragmentManager.getBackStackEntryCount();
        if (backStackEntryCount > 0) {
            this.path = this.fragmentManager.getBackStackEntryAt(backStackEntryCount - 1).getName();
        } else {
            this.path = chooserText;
        }
        setTitle(this.path);
        if (chooserFlag) {
            invalidateOptionsMenu();
        }
    }

    @Override
    public void newInstanceWithPath(File file) {
        if (file == null) {
            Toast.makeText(this, R.string.error_selecting_file, 0).show();
        } else if (file.isDirectory()) {
            setPath(file);
        } else {
            finishWithFile(file);
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        this.fragmentManager = supportFragmentManager;
        supportFragmentManager.addOnBackStackChangedListener(this);
        if (bundle == null) {
            this.path = chooserText;
            showFileList();
        } else {
            this.path = bundle.getString("path");
        }
        setTitle(this.path);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (chooserFlag) {
            boolean optionsFlag = this.fragmentManager.getBackStackEntryCount() > 0;
            ActionBar actionBar = getActionBar();
            actionBar.setDisplayHomeAsUpEnabled(optionsFlag);
            actionBar.setHomeButtonEnabled(optionsFlag);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() != 16908332) {
            return super.onOptionsItemSelected(menuItem);
        }
        this.fragmentManager.popBackStack();
        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterMediaReceiver();
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerMediaReceiver();
    }

    @Override
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putString("path", this.path);
    }
}
