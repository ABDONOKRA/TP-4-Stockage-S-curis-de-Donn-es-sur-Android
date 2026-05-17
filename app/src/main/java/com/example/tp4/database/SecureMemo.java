package com.example.tp4.database;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

/**
 * Entity representing a secure note/memo.
 */
@Entity(tableName = "secure_memos",
        foreignKeys = @ForeignKey(entity = AppAccount.class,
                                  parentColumns = "uid",
                                  childColumns = "ownerUid",
                                  onDelete = ForeignKey.CASCADE))
public class SecureMemo {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private int ownerUid;
    private String memoTitle;
    private String memoBody;
    private long timestampCreated;
    
    public SecureMemo(int ownerUid, String memoTitle, String memoBody) {
        this.ownerUid = ownerUid;
        this.memoTitle = memoTitle;
        this.memoBody = memoBody;
        this.timestampCreated = System.currentTimeMillis();
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getOwnerUid() {
        return ownerUid;
    }
    
    public void setOwnerUid(int ownerUid) {
        this.ownerUid = ownerUid;
    }
    
    public String getMemoTitle() {
        return memoTitle;
    }
    
    public void setMemoTitle(String memoTitle) {
        this.memoTitle = memoTitle;
    }
    
    public String getMemoBody() {
        return memoBody;
    }
    
    public void setMemoBody(String memoBody) {
        this.memoBody = memoBody;
    }
    
    public long getTimestampCreated() {
        return timestampCreated;
    }
    
    public void setTimestampCreated(long timestampCreated) {
        this.timestampCreated = timestampCreated;
    }
    
    @Override
    public String toString() {
        return "SecureMemo{" +
                "id=" + id +
                ", ownerUid=" + ownerUid +
                ", memoTitle='" + memoTitle + '\'' +
                ", timestampCreated=" + timestampCreated +
                '}';
    }
}
