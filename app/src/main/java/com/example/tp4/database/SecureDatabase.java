package com.example.tp4.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import net.sqlcipher.database.SQLiteDatabase;
import net.sqlcipher.database.SupportFactory;

import java.security.SecureRandom;

@Database(entities = {AppAccount.class, SecureMemo.class}, version = 1, exportSchema = false)
public abstract class SecureDatabase extends RoomDatabase {
    
    private static final String DB_FILE_NAME = "encrypted_app_data.db";
    private static SecureDatabase dbInstance;
    
    public abstract AccountDao accountDao();
    public abstract MemoDao memoDao();
    
    /**
     * Gets a singleton instance of the encrypted database.
     * @param context Application context
     * @param key Secret key for encryption
     * @return SecureDatabase instance
     */
    public static synchronized SecureDatabase getDatabase(Context context, char[] key) {
        if (dbInstance == null) {
            // SQLCipher expects bytes for the passphrase
            byte[] keyBytes = SQLiteDatabase.getBytes(key);
            
            // Create the SQLCipher factory
            SupportFactory encryptionFactory = new SupportFactory(keyBytes);
            
            // Build Room database with SQLCipher support
            dbInstance = Room.databaseBuilder(context.getApplicationContext(),
                    SecureDatabase.class, DB_FILE_NAME)
                    .openHelperFactory(encryptionFactory)
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return dbInstance;
    }
    
    /**
     * Generates a random secure key.
     * @param len Desired key length
     * @return Generated character array key
     */
    public static char[] createSecureKey(int len) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+";
        SecureRandom rng = new SecureRandom();
        char[] key = new char[len];
        
        for (int i = 0; i < len; i++) {
            key[i] = chars.charAt(rng.nextInt(chars.length()));
        }
        
        return key;
    }
}
