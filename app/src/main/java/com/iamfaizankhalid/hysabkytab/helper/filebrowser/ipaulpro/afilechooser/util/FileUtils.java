package com.iamfaizankhalid.hysabkytab.helper.filebrowser.ipaulpro.afilechooser.util;

import java.io.File;
import java.io.FileFilter;
import java.util.Comparator;

public class FileUtils {


    public static Comparator<File> comparator = new FileNameComparator();


    public static FileFilter fileFilter = new VisibleFileFilter();


    public static FileFilter hiddenFileFilter = new HiddenFileFilter();


    
    static class FileNameComparator implements Comparator<File> {
        FileNameComparator() {
        }

        @Override

        public int compare(File file, File secondItem) {
            return file.getName().toLowerCase().compareTo(secondItem.getName().toLowerCase());
        }
    }


    static class VisibleFileFilter implements FileFilter {
        VisibleFileFilter() {
        }

        @Override
        public boolean accept(File file) {
            return file.isFile() && !file.getName().startsWith(".");
        }
    }


    static class HiddenFileFilter implements FileFilter {
        HiddenFileFilter() {
        }

        @Override
        public boolean accept(File file) {
            return file.isDirectory() && !file.getName().startsWith(".");
        }
    }
}
