package com.iamfaizankhalid.hysabkytab.helper.filebrowser.ianhanniballake.localstorage;

import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.DocumentsContract.Document;
import android.provider.DocumentsContract.Root;
import android.provider.DocumentsProvider;
import android.util.Log;
import android.webkit.MimeTypeMap;
import com.iamfaizankhalid.hysabkytab.R;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

/* Local storage DocumentsProvider. */
public class LocalStorageProvider extends DocumentsProvider {
    private static final String[] ROOT_COLUMNS = {"root_id", "flags", "title", "document_id", "icon", "available_bytes"};
    private static final String[] DOCUMENT_COLUMNS = {"document_id", "_display_name", "flags", "mime_type", "_size", "last_modified"};

    private void addDocumentRow(MatrixCursor cursor, File file) {
        MatrixCursor.RowBuilder row = cursor.newRow();
        row.add("document_id", file.getAbsolutePath());
        row.add("_display_name", file.getName());
        String type;
        try {
            type = getDocumentType(file.getAbsolutePath());
        } catch (FileNotFoundException exception) {
            type = "application/octet-stream";
        }
        row.add("mime_type", type);
        int addValue = file.canWrite() ? Document.FLAG_SUPPORTS_WRITE | Document.FLAG_SUPPORTS_DELETE : 0;
        if (type.startsWith("image/")) {
            addValue |= Document.FLAG_SUPPORTS_THUMBNAIL;
        }
        row.add("flags", addValue);
        row.add("_size", file.length());
        row.add("last_modified", file.lastModified());
    }

    @Override
    public String createDocument(String parentDocumentId, String mimeType, String displayName) throws FileNotFoundException {
        File file = new File(parentDocumentId, displayName);
        try {
            if (file.createNewFile()) {
                return file.getAbsolutePath();
            }
        } catch (IOException exception) {
            Log.e(LocalStorageProvider.class.getSimpleName(), "Error creating new file " + file, exception);
        }
        return null;
    }

    @Override
    public void deleteDocument(String documentId) throws FileNotFoundException {
        new File(documentId).delete();
    }

    @Override
    public String getDocumentType(String documentId) throws FileNotFoundException {
        File file = new File(documentId);
        if (file.isDirectory()) {
            return Document.MIME_TYPE_DIR;
        }
        int dot = file.getName().lastIndexOf(46);
        if (dot < 0) {
            return "application/octet-stream";
        }
        String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.getName().substring(dot + 1));
        return mime != null ? mime : "application/octet-stream";
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openDocument(String documentId, String mode, CancellationSignal signal) throws FileNotFoundException {
        File file = new File(documentId);
        int modeReadOnly;
        if (mode.contains("w")) {
            modeReadOnly = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
        } else if (mode.contains("r")) {
            modeReadOnly = ParcelFileDescriptor.MODE_READ_ONLY;
        } else {
            modeReadOnly = ParcelFileDescriptor.MODE_READ_ONLY;
        }
        return ParcelFileDescriptor.open(file, modeReadOnly);
    }

    @Override
    public AssetFileDescriptor openDocumentThumbnail(String documentId, Point sizeHint, CancellationSignal signal) throws FileNotFoundException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(documentId, options);
        int targetHeight = sizeHint.y * 2;
        int targetWidth = sizeHint.x * 2;
        options.inSampleSize = 1;
        if (options.outHeight > targetHeight || options.outWidth > targetWidth) {
            int halfHeight = options.outHeight / 2;
            int halfWidth = options.outWidth / 2;
            while ((halfHeight / options.inSampleSize) > targetHeight || (halfWidth / options.inSampleSize) > targetWidth) {
                options.inSampleSize *= 2;
            }
        }
        options.inJustDecodeBounds = false;
        Bitmap bitmap = BitmapFactory.decodeFile(documentId, options);
        if (bitmap == null) {
            return null;
        }
        try {
            File file = File.createTempFile("thumbnail", null, getContext().getCacheDir());
            try (FileOutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, out);
            }
            return new AssetFileDescriptor(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY), 0L, -1L);
        } catch (IOException exception) {
            Log.e(LocalStorageProvider.class.getSimpleName(), "Error writing thumbnail", exception);
            return null;
        }
    }

    @Override
    public Cursor queryChildDocuments(String parentDocumentId, String[] projection, String sortOrder) throws FileNotFoundException {
        String[] columns = projection != null ? projection : DOCUMENT_COLUMNS;
        MatrixCursor cursor = new MatrixCursor(columns);
        File[] files = new File(parentDocumentId).listFiles();
        if (files != null) {
            for (File file : files) {
                if (!file.getName().startsWith(".")) {
                    addDocumentRow(cursor, file);
                }
            }
        }
        return cursor;
    }

    @Override
    public Cursor queryDocument(String documentId, String[] projection) throws FileNotFoundException {
        String[] columns = projection != null ? projection : DOCUMENT_COLUMNS;
        MatrixCursor cursor = new MatrixCursor(columns);
        addDocumentRow(cursor, new File(documentId));
        return cursor;
    }

    @Override
    public Cursor queryRoots(String[] projection) throws FileNotFoundException {
        String[] columns = projection != null ? projection : ROOT_COLUMNS;
        MatrixCursor cursor = new MatrixCursor(columns);
        File root = Environment.getExternalStorageDirectory();
        MatrixCursor.RowBuilder row = cursor.newRow();
        row.add("root_id", root.getAbsolutePath());
        row.add("document_id", root.getAbsolutePath());
        row.add("title", getContext().getString(R.string.internal_storage));
        row.add("flags", Root.FLAG_LOCAL_ONLY | Root.FLAG_SUPPORTS_CREATE);
        row.add("icon", Integer.valueOf(R.drawable.ic_sd_card_black_24dp));
        row.add("available_bytes", root.getFreeSpace());
        return cursor;
    }
}
