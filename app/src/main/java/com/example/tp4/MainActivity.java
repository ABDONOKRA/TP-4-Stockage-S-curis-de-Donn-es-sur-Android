package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        int uid = getIntent().getIntExtra("UID", -1);
        String login = getIntent().getStringExtra("LOGIN");
        
        findViewById(R.id.btnGoToNotes).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NotesActivity.class);
            intent.putExtra("UID", uid);
            intent.putExtra("LOGIN", login);
            startActivity(intent);
        });
    }
}
