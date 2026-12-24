package com.vallesites.studio;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Exposes exactly one explicitly shared draft, read-only, by a temporary URI grant. */
public final class BriefProvider extends ContentProvider {
    public boolean onCreate() { return true; }
    private File file(Uri uri) throws FileNotFoundException {
        if (!"/project-brief.txt".equals(uri.getPath())) throw new FileNotFoundException();
        File f=new File(getContext().getCacheDir(),"project-brief.txt");
        if (!f.isFile()) throw new FileNotFoundException();
        return f;
    }
    public String getType(Uri uri) { return "text/plain"; }
    public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort) {
        try { File f=file(uri); MatrixCursor c=new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}); c.addRow(new Object[]{"ValleSites-project-brief.txt",f.length()}); return c; }
        catch(FileNotFoundException e) { return null; }
    }
    public Uri insert(Uri uri,ContentValues values) { throw new UnsupportedOperationException(); }
    public int update(Uri uri,ContentValues v,String s,String[] a) { throw new UnsupportedOperationException(); }
    public int delete(Uri uri,String s,String[] a) { throw new UnsupportedOperationException(); }
}
