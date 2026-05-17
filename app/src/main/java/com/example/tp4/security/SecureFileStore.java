package com.example.tp4.security;

import android.content.Context;
import android.util.Log;

import androidx.security.crypto.EncryptedFile;
import androidx.security.crypto.MasterKey;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

public class SecureFileStore {
    private static final String TAG = "SecureFileStore";
    private final Context context;
    private MasterKey rootKey;
    
    public SecureFileStore(Context context) {
        this.context = context;
        prepareRootKey();
    }
    
    private void prepareRootKey() {
        try {
            rootKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .setUserAuthenticationRequired(false)
                    .build();
            Log.d(TAG, "Root key initialized.");
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Root key initialization failed: " + e.getMessage());
        }
    }
    
    public boolean storeEncryptedData(String fileName, String data) {
        if (rootKey == null) return false;
        
        try {
            File fileObj = new File(context.getFilesDir(), fileName);
            EncryptedFile encFile = new EncryptedFile.Builder(
                    context,
                    fileObj,
                    rootKey,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build();
            
            try (OutputStream out = encFile.openFileOutput()) {
                out.write(data.getBytes(StandardCharsets.UTF_8));
            }
            Log.d(TAG, "Data securely stored in " + fileName);
            return true;
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Storage error: " + e.getMessage());
            return false;
        }
    }
    
    public String loadEncryptedData(String fileName) {
        if (rootKey == null) return null;
        
        try {
            File fileObj = new File(context.getFilesDir(), fileName);
            if (!fileObj.exists()) return null;
            
            EncryptedFile encFile = new EncryptedFile.Builder(
                    context,
                    fileObj,
                    rootKey,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build();
            
            try (InputStream in = encFile.openFileInput();
                 ByteArrayOutputStream byteOut = new ByteArrayOutputStream()) {
                
                byte[] buffer = new byte[1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    byteOut.write(buffer, 0, read);
                }
                
                return byteOut.toString(StandardCharsets.UTF_8.name());
            }
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Load error: " + e.getMessage());
            return null;
        }
    }
    
    public boolean eraseSecureFile(String fileName) {
        File fileObj = new File(context.getFilesDir(), fileName);
        return fileObj.delete();
    }
    
    public String[] fetchFileNames() {
        return context.fileList();
    }
}
