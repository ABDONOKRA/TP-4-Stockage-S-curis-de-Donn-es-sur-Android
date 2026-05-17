package com.example.tp4.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MemoDao {
    @Insert
    long saveMemo(SecureMemo memo);
    
    @Update
    void modifyMemo(SecureMemo memo);
    
    @Delete
    void removeMemo(SecureMemo memo);
    
    @Query("SELECT * FROM secure_memos WHERE id = :id")
    SecureMemo findMemoById(int id);
    
    @Query("SELECT * FROM secure_memos WHERE ownerUid = :ownerUid ORDER BY timestampCreated DESC")
    List<SecureMemo> findMemosByOwner(int ownerUid);
    
    @Query("SELECT * FROM secure_memos")
    List<SecureMemo> retrieveAllMemos();
}
