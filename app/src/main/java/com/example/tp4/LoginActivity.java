package com.example.tp4;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp4.database.AppAccount;
import com.example.tp4.database.DataRegistry;
import com.example.tp4.security.LoginManager;

public class LoginActivity extends AppCompatActivity {
    
    private static final String TAG = "LoginActivity";
    private EditText userInput;
    private EditText passInput;
    private Button loginBtn;
    private Button registerBtn;
    
    private DataRegistry registry;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        
        registry = new DataRegistry(this);
        
        userInput = findViewById(R.id.etUsername);
        passInput = findViewById(R.id.etPassword);
        loginBtn = findViewById(R.id.btnLogin);
        registerBtn = findViewById(R.id.btnRegister);
        
        loginBtn.setOnClickListener(v -> attemptSignIn());
        registerBtn.setOnClickListener(v -> attemptSignUp());
    }
    
    private void attemptSignIn() {
        String name = userInput.getText().toString().trim();
        String pass = passInput.getText().toString();
        
        if (name.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Required fields missing", Toast.LENGTH_SHORT).show();
            return;
        }
        
        registry.getAccountByLogin(name, new DataRegistry.RegistryCallback<AppAccount>() {
            @Override
            public void onCompletion(AppAccount account) {
                if (account != null) {
                    boolean isValid = LoginManager.authenticate(pass, account.getSecretKeyHash());
                    if (isValid) {
                        runOnUiThread(() -> {
                            Toast.makeText(LoginActivity.this, "Access Granted", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            intent.putExtra("UID", account.getUid());
                            intent.putExtra("LOGIN", account.getLoginName());
                            startActivity(intent);
                            finish();
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Account not found", Toast.LENGTH_SHORT).show());
                }
            }
            
            @Override
            public void onFailure(Exception error) {
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Auth Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }
    
    private void attemptSignUp() {
        String name = userInput.getText().toString().trim();
        String pass = passInput.getText().toString();
        
        Log.d(TAG, "attemptSignUp: name=" + name + ", passLen=" + pass.length());

        if (name.isEmpty() || pass.length() < 6) {
            runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Invalid name or short password (min 6 chars)", Toast.LENGTH_SHORT).show());
            return;
        }
        
        String hashed = LoginManager.secureHash(pass);
        if (hashed == null) {
            runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Security Error during hashing", Toast.LENGTH_SHORT).show());
            return;
        }

        AppAccount newAcc = new AppAccount(name, name + "@secure.local", hashed);
        
        Log.d(TAG, "Adding account to registry...");
        registry.addAccount(newAcc, new DataRegistry.RegistryCallback<Long>() {
            @Override
            public void onCompletion(Long result) {
                Log.d(TAG, "Account added with ID: " + result);
                runOnUiThread(() -> {
                    Toast.makeText(LoginActivity.this, "Account created! Logging in...", Toast.LENGTH_SHORT).show();
                    // Direct login after successful registration
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("UID", result.intValue());
                    intent.putExtra("LOGIN", name);
                    startActivity(intent);
                    finish();
                });
            }
            
            @Override
            public void onFailure(Exception error) {
                Log.e(TAG, "Signup failed", error);
                runOnUiThread(() -> Toast.makeText(LoginActivity.this, "Signup failed: " + error.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }
}
