package com.example.tp4.security;

import android.util.Log;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LoginManager {
    private static final String TAG = "LoginManager";
    private static final String HASH_ALGO = "PBKDF2WithHmacSHA256";
    private static final int HASH_ROUNDS = 15000;
    private static final int OUTPUT_BITS = 256;
    private static final int SALT_BYTES = 16;
    
    public static String secureHash(String pass) {
        try {
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            
            byte[] hash = executeHashing(pass.toCharArray(), salt, HASH_ROUNDS, OUTPUT_BITS);
            
            byte[] combined = new byte[salt.length + hash.length];
            System.arraycopy(salt, 0, combined, 0, salt.length);
            System.arraycopy(hash, 0, combined, salt.length, hash.length);
            
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            Log.e(TAG, "Hashing error: " + e.getMessage());
            return null;
        }
    }
    
    public static boolean authenticate(String inputPass, String storedHash) {
        try {
            byte[] combined = Base64.getDecoder().decode(storedHash);
            
            byte[] salt = new byte[SALT_BYTES];
            System.arraycopy(combined, 0, salt, 0, SALT_BYTES);
            
            byte[] actualHash = new byte[combined.length - SALT_BYTES];
            System.arraycopy(combined, SALT_BYTES, actualHash, 0, actualHash.length);
            
            byte[] testHash = executeHashing(inputPass.toCharArray(), salt, HASH_ROUNDS, OUTPUT_BITS);
            
            return Arrays.equals(actualHash, testHash);
        } catch (Exception e) {
            Log.e(TAG, "Auth error: " + e.getMessage());
            return false;
        }
    }
    
    private static byte[] executeHashing(char[] pass, byte[] salt, int rounds, int length)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(pass, salt, rounds, length);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(HASH_ALGO);
        return skf.generateSecret(spec).getEncoded();
    }
}
