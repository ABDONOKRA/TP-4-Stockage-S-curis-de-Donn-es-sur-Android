package com.example.tp4.database;

import android.content.Context;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DataRegistry {
    private static final String TAG = "DataRegistry";
    private static final String DB_KEY_STORE_PREFS = "registry_security_prefs";
    private static final String STORAGE_KEY_ALIAS = "encrypted_db_key";
    private static final int KEY_SIZE = 32;
    
    private final Context appContext;
    private final Executor taskExecutor;
    private SecureDatabase secureDb;
    private char[] securityKey;
    
    public DataRegistry(Context context) {
        this.appContext = context;
        this.taskExecutor = Executors.newSingleThreadExecutor();
        setupDatabase();
    }
    
    private void setupDatabase() {
        try {
            securityKey = fetchOrGenerateKey();
            secureDb = SecureDatabase.getDatabase(appContext, securityKey);
            Log.d(TAG, "Database engine initialized.");
        } catch (Exception e) {
            Log.e(TAG, "Initialization failed: " + e.getMessage());
        }
    }
    
    private char[] fetchOrGenerateKey() throws GeneralSecurityException, IOException {
        MasterKey mainKey = new MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();
        
        EncryptedSharedPreferences securePrefs = (EncryptedSharedPreferences) EncryptedSharedPreferences.create(
                appContext,
                DB_KEY_STORE_PREFS,
                mainKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );
        
        String savedKey = securePrefs.getString(STORAGE_KEY_ALIAS, null);
        if (savedKey == null) {
            char[] newKey = SecureDatabase.createSecureKey(KEY_SIZE);
            savedKey = new String(newKey);
            securePrefs.edit().putString(STORAGE_KEY_ALIAS, savedKey).apply();
            Log.d(TAG, "Generated and stored a new security key.");
            return newKey;
        } else {
            Log.d(TAG, "Retrieved existing security key.");
            return savedKey.toCharArray();
        }
    }
    
    public void addAccount(AppAccount account, RegistryCallback<Long> resultCallback) {
        taskExecutor.execute(() -> {
            try {
                long id = secureDb.accountDao().saveAccount(account);
                resultCallback.onCompletion(id);
            } catch (Exception e) {
                Log.e(TAG, "Error adding account: " + e.getMessage());
                resultCallback.onFailure(e);
            }
        });
    }
    
    public void getAccountByLogin(String login, RegistryCallback<AppAccount> resultCallback) {
        taskExecutor.execute(() -> {
            try {
                AppAccount account = secureDb.accountDao().findAccountByLogin(login);
                resultCallback.onCompletion(account);
            } catch (Exception e) {
                Log.e(TAG, "Error retrieving account: " + e.getMessage());
                resultCallback.onFailure(e);
            }
        });
    }
    
    public void getAllAccounts(RegistryCallback<List<AppAccount>> resultCallback) {
        taskExecutor.execute(() -> {
            try {
                List<AppAccount> list = secureDb.accountDao().retrieveAllAccounts();
                resultCallback.onCompletion(list);
            } catch (Exception e) {
                Log.e(TAG, "Error listing accounts: " + e.getMessage());
                resultCallback.onFailure(e);
            }
        });
    }
    
    public void addMemo(SecureMemo memo, RegistryCallback<Long> resultCallback) {
        taskExecutor.execute(() -> {
            try {
                long id = secureDb.memoDao().saveMemo(memo);
                resultCallback.onCompletion(id);
            } catch (Exception e) {
                Log.e(TAG, "Error adding memo: " + e.getMessage());
                resultCallback.onFailure(e);
            }
        });
    }
    
    public void getMemosByOwner(int ownerId, RegistryCallback<List<SecureMemo>> resultCallback) {
        taskExecutor.execute(() -> {
            try {
                List<SecureMemo> list = secureDb.memoDao().findMemosByOwner(ownerId);
                resultCallback.onCompletion(list);
            } catch (Exception e) {
                Log.e(TAG, "Error retrieving memos: " + e.getMessage());
                resultCallback.onFailure(e);
            }
        });
    }
    
    public interface RegistryCallback<T> {
        void onCompletion(T data);
        void onFailure(Exception error);
    }
}
