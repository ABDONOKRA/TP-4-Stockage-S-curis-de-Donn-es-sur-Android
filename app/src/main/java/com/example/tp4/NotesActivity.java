package com.example.tp4;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp4.adapters.MemoAdapter;
import com.example.tp4.database.DataRegistry;
import com.example.tp4.database.SecureMemo;
import com.example.tp4.security.SecureFileStore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesActivity extends AppCompatActivity {
    
    private EditText titleField;
    private EditText bodyField;
    private Button saveBtn;
    private RecyclerView recyclerView;
    private TextView headerTxt;
    
    private DataRegistry registry;
    private SecureFileStore fileStore;
    private MemoAdapter adapter;
    private List<SecureMemo> memoList;
    
    private int accountUid;
    private String loginName;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);
        
        accountUid = getIntent().getIntExtra("UID", -1);
        loginName = getIntent().getStringExtra("LOGIN");
        
        if (accountUid == -1) {
            finish();
            return;
        }
        
        registry = new DataRegistry(this);
        fileStore = new SecureFileStore(this);
        
        titleField = findViewById(R.id.etNoteTitle);
        bodyField = findViewById(R.id.etNoteContent);
        saveBtn = findViewById(R.id.btnSaveNote);
        recyclerView = findViewById(R.id.rvNotes);
        headerTxt = findViewById(R.id.tvUsername);
        
        memoList = new ArrayList<>();
        adapter = new MemoAdapter(memoList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        
        headerTxt.setText("Workspace: " + loginName);
        
        saveBtn.setOnClickListener(v -> persistMemo());
        
        syncMemos();
    }
    
    private void persistMemo() {
        String t = titleField.getText().toString();
        String b = bodyField.getText().toString();
        
        if (t.isEmpty() || b.isEmpty()) return;
        
        SecureMemo m = new SecureMemo(accountUid, t, b);
        registry.addMemo(m, new DataRegistry.RegistryCallback<Long>() {
            @Override
            public void onCompletion(Long id) {
                recordOperation("Stored memo: " + t);
                m.setId(id.intValue());
                runOnUiThread(() -> {
                    memoList.add(0, m);
                    adapter.notifyItemInserted(0);
                    recyclerView.scrollToPosition(0);
                    titleField.setText("");
                    bodyField.setText("");
                });
            }
            
            @Override
            public void onFailure(Exception error) {
                runOnUiThread(() -> Toast.makeText(NotesActivity.this, "Save failed", Toast.LENGTH_SHORT).show());
            }
        });
    }
    
    private void syncMemos() {
        registry.getMemosByOwner(accountUid, new DataRegistry.RegistryCallback<List<SecureMemo>>() {
            @Override
            public void onCompletion(List<SecureMemo> data) {
                runOnUiThread(() -> {
                    memoList.clear();
                    memoList.addAll(data);
                    adapter.notifyDataSetChanged();
                    recordOperation("Sync complete. Memos: " + data.size());
                });
            }
            
            @Override
            public void onFailure(Exception error) {
                runOnUiThread(() -> Toast.makeText(NotesActivity.this, "Sync failed", Toast.LENGTH_SHORT).show());
            }
        });
    }
    
    private void recordOperation(String msg) {
        String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        String logLine = "[" + ts + "] " + msg + "\n";
        String logFile = "logs_user_" + accountUid + ".enc";
        
        String oldLogs = fileStore.loadEncryptedData(logFile);
        String updated = logLine + (oldLogs != null ? oldLogs : "");
        fileStore.storeEncryptedData(logFile, updated);
    }
}
