package com.example.tp4.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AccountDao {
    @Insert
    long saveAccount(AppAccount account);
    
    @Update
    void modifyAccount(AppAccount account);
    
    @Delete
    void removeAccount(AppAccount account);
    
    @Query("SELECT * FROM app_accounts WHERE uid = :uid")
    AppAccount findAccountById(int uid);
    
    @Query("SELECT * FROM app_accounts WHERE loginName = :loginName")
    AppAccount findAccountByLogin(String loginName);
    
    @Query("SELECT * FROM app_accounts")
    List<AppAccount> retrieveAllAccounts();
}
