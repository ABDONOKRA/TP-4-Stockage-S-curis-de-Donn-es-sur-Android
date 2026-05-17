package com.example.tp4.security;

import android.util.Log;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

public class KeyGeneratorUtil {
    private static final String TAG = "KeyGeneratorUtil";
    
    public static byte[] computeDerivedKey(char[] password, byte[] salt, int rounds, int length) {
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            PBEKeySpec spec = new PBEKeySpec(password, salt, rounds, length);
            SecretKey derived = skf.generateSecret(spec);
            Log.d(TAG, "PBKDF2 derivation successful.");
            return derived.getEncoded();
        } catch (GeneralSecurityException e) {
            Log.e(TAG, "Derivation error: " + e.getMessage());
            return null;
        }
    }
    
    public static byte[] createRandomSalt(int size) {
        byte[] salt = new byte[size];
        new SecureRandom().nextBytes(salt);
        return salt;
    }
    
    public static SecretKey wrapAesKey(byte[] raw) {
        return new SecretKeySpec(raw, "AES");
    }
    
    public static SecretKey generateAesFromPass(char[] pass, byte[] salt) {
        byte[] bytes = computeDerivedKey(pass, salt, 12000, 256);
        if (bytes != null) {
            return wrapAesKey(bytes);
        }
        return null;
    }
}
