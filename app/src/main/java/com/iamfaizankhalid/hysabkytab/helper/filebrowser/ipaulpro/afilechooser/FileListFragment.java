package com.iamfaizankhalid.hysabkytab.helper.filebrowser.ipaulpro.afilechooser;

import android.app.Activity;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ListView;
import androidx.fragment.app.ListFragment;
import androidx.loader.app.LoaderManager;
import androidx.loader.content.Loader;
import com.iamfaizankhalid.hysabkytab.R;
import java.io.File;
import java.util.List;

public class FileListFragment extends ListFragment implements LoaderManager.LoaderCallbacks<List<File>> {
    private FileListAdapter adapter;
    private String absolutePath;
    private Callback fileListCallback;

    public interface Callback {
        void newInstanceWithPath(File file);
    }

    public static FileListFragment setPath(String path) {
        FileListFragment fileListFragment = new FileListFragment();
        Bundle bundle = new Bundle();
        bundle.putString("path", path);
        fileListFragment.setArguments(bundle);
        return fileListFragment;
    }

    @Override
    public void onListItemClick(ListView listView, View clickView, int clickValue, long fileListValue) {
        FileListAdapter fileListAdapter = (FileListAdapter) listView.getAdapter();
        if (fileListAdapter != null) {
            File clickFile = fileListAdapter.getItem(clickValue);
            this.absolutePath = clickFile.getAbsolutePath();
            this.fileListCallback.newInstanceWithPath(clickFile);
        }
    }

    @Override
    public Loader<List<File>> onCreateLoader(int loaderValue, Bundle bundle) {
        return new FileLoader(getActivity(), this.absolutePath);
    }

    @Override
    public void onLoadFinished(Loader<List<File>> loader, List<File> list) {
        this.adapter.setFileList(list);
        setListShown(true);
    }

    @Override
    public void onLoaderReset(Loader<List<File>> loader) {
        this.adapter.reloadFiles();
    }

    @Override
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setEmptyText(getString(R.string.empty_directory));
        setListAdapter(this.adapter);
        setListShown(false);
        getLoaderManager().initLoader(0, null, this);
    }

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        try {
            this.fileListCallback = (Callback) activity;
        } catch (ClassCastException unused) {
            throw new ClassCastException(activity.toString() + " must implement FileListFragment.Callbacks");
        }
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.adapter = new FileListAdapter(getActivity());
        this.absolutePath = getArguments() != null ? getArguments().getString("path") : Environment.getExternalStorageDirectory().getAbsolutePath();
    }
}
