package com.example.tp4.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity representing an application user account.
 */
@Entity(tableName = "app_accounts")
public class AppAccount {
    @PrimaryKey(autoGenerate = true)
    private int uid;
    
    private String loginName;
    private String contactEmail;
    private String secretKeyHash; // Stored securely as a hash
    
    public AppAccount(String loginName, String contactEmail, String secretKeyHash) {
        this.loginName = loginName;
        this.contactEmail = contactEmail;
        this.secretKeyHash = secretKeyHash;
    }
    
    public int getUid() {
        return uid;
    }
    
    public void setUid(int uid) {
        this.uid = uid;
    }
    
    public String getLoginName() {
        return loginName;
    }
    
    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }
    
    public String getSecretKeyHash() {
        return secretKeyHash;
    }
    
    public void setSecretKeyHash(String secretKeyHash) {
        this.secretKeyHash = secretKeyHash;
    }
    
    @Override
    public String toString() {
        return "AppAccount{" +
                "uid=" + uid +
                ", loginName='" + loginName + '\'' +
                ", contactEmail='" + contactEmail + '\'' +
                '}';
    }
}
