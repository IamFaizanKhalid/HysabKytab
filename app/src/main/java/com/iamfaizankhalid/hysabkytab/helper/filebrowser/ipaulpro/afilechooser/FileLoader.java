package com.iamfaizankhalid.hysabkytab.helper.filebrowser.ipaulpro.afilechooser;

import android.content.Context;
import android.os.FileObserver;
import androidx.loader.content.AsyncTaskLoader;
import com.iamfaizankhalid.hysabkytab.helper.filebrowser.ipaulpro.afilechooser.util.FileUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FileLoader extends AsyncTaskLoader<List<File>> {
    private FileObserver fileObserver;
    private List<File> fileList;
    private String loaderText;

    class FileChangeObserver extends FileObserver {
        FileChangeObserver(String fileChangeObserverText, int fileChangeObserverValue) {
            super(fileChangeObserverText, fileChangeObserverValue);
        }

        @Override
        public void onEvent(int eventValue, String eventText) {
            FileLoader.this.onContentChanged();
        }
    }

    public FileLoader(Context context, String fileLoaderText) {
        super(context);
        this.loaderText = fileLoaderText;
    }

    @Override
    public List<File> loadInBackground() {
        ArrayList<File> arrayList = new ArrayList<>();
        File file = new File(this.loaderText);
        File[] dirs = file.listFiles(FileUtils.hiddenFileFilter);
        if (dirs != null) {
            Arrays.sort(dirs, FileUtils.comparator);
            arrayList.addAll(Arrays.asList(dirs));
        }
        File[] files = file.listFiles(FileUtils.fileFilter);
        if (files != null) {
            Arrays.sort(files, FileUtils.comparator);
            arrayList.addAll(Arrays.asList(files));
        }
        return arrayList;
    }

    @Override
    public void deliverResult(List<File> list) {
        if (isReset()) {
            stopObserving();
            return;
        }
        List<File> old = this.fileList;
        this.fileList = list;
        if (isStarted()) {
            super.deliverResult(list);
        }
        if (old != null && old != list) {
            stopObserving();
        }
    }

    private void stopObserving() {
        if (this.fileObserver != null) {
            this.fileObserver.stopWatching();
            this.fileObserver = null;
        }
    }

    @Override
    protected void onStartLoading() {
        if (this.fileList != null) {
            deliverResult(this.fileList);
        }
        if (takeContentChanged() || this.fileList == null) {
            forceLoad();
        } else if (this.fileObserver == null) {
            this.fileObserver = new FileChangeObserver(this.loaderText, 4034);
            this.fileObserver.startWatching();
        }
    }

    @Override
    protected void onStopLoading() {
        cancelLoad();
    }

    @Override
    protected void onReset() {
        super.onReset();
        onStopLoading();
        stopObserving();
        this.fileList = null;
    }
}
