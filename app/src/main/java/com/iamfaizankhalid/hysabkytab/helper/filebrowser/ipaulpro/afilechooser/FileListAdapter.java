package com.iamfaizankhalid.hysabkytab.helper.filebrowser.ipaulpro.afilechooser;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.iamfaizankhalid.hysabkytab.R;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileListAdapter extends BaseAdapter {


    private final LayoutInflater inflater;
    private List<File> fileList = new ArrayList<>();

    public FileListAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void reloadFiles() {
        this.fileList.clear();
        notifyDataSetChanged();
    }

    @Override

    public File getItem(int position) {
        return this.fileList.get(position);
    }

    public void setFileList(List<File> list) {
        this.fileList = list;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return this.fileList.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup viewGroup) {
        if (convertView == null) {
            convertView = this.inflater.inflate(R.layout.file, viewGroup, false);
        }
        TextView textView = (TextView) convertView;
        File fileListFile = getItem(position);
        textView.setText(fileListFile.getName());
        textView.setCompoundDrawablesWithIntrinsicBounds(fileListFile.isDirectory() ? R.drawable.ic_sd_card_black_24dp : R.drawable.ic_file_document, 0, 0, 0);
        return convertView;
    }
}
