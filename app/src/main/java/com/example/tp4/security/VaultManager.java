package com.example.tp4.security;

import android.content.Context;
import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class VaultManager {
    private static final String TAG = "VaultManager";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String HARDWARE_PROTECTED_KEY = "vault_hw_key";
    
    private final Context context;
    
    public VaultManager(Context context) {
        this.context = context;
    }
    
    public MasterKey obtainStrongBoxKey() throws GeneralSecurityException, IOException {
        boolean hasStrongBox = checkStrongBoxSupport();
        
        MasterKey.Builder builder = new MasterKey.Builder(context, HARDWARE_PROTECTED_KEY)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .setUserAuthenticationRequired(false);
        
        if (hasStrongBox) {
            builder.setRequestStrongBoxBacked(true);
            Log.d(TAG, "StrongBox is available and will be used.");
        } else {
            Log.d(TAG, "StrongBox not found, using standard Keystore.");
        }
        
        return builder.build();
    }
    
    public boolean checkStrongBoxSupport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false;
        
        try {
            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                    "hw_test_alias",
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setIsStrongBoxBacked(true)
                    .build();
            
            KeyGenerator gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
            gen.init(spec);
            gen.generateKey();
            
            KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
            ks.load(null);
            ks.deleteEntry("hw_test_alias");
            
            return true;
        } catch (Exception e) {
            Log.d(TAG, "StrongBox check failed: " + e.getMessage());
            return false;
        }
    }
    
    public boolean createSymmetricKey(String alias) {
        try {
            KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build();
            
            KeyGenerator gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
            gen.init(spec);
            gen.generateKey();
            
            Log.d(TAG, "Key generated: " + alias);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Key generation failed: " + e.getMessage());
            return false;
        }
    }
    
    public SecretKey retrieveKey(String alias) {
        try {
            KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
            ks.load(null);
            
            KeyStore.SecretKeyEntry entry = (KeyStore.SecretKeyEntry) ks.getEntry(alias, null);
            if (entry != null) {
                return entry.getSecretKey();
            }
        } catch (Exception e) {
            Log.e(TAG, "Key retrieval failed: " + e.getMessage());
        }
        return null;
    }
    
    public boolean discardKey(String alias) {
        try {
            KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
            ks.load(null);
            ks.deleteEntry(alias);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Key deletion failed: " + e.getMessage());
            return false;
        }
    }
}
