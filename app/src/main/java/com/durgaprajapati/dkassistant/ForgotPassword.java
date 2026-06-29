package com.durgaprajapati.dkassistant;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPassword extends AppCompatActivity {

    private Button btnForgot;
    private EditText inputEmail;
    private ImageView backButton;
    private final String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        btnForgot = findViewById(R.id.btnForgot);
        inputEmail = findViewById(R.id.inputEmail);
        backButton = findViewById(R.id.backButton);

        // Simple single navigation return layout
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPassword.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnForgot.setOnClickListener(v -> {
            String email = inputEmail.getText().toString().trim();

            if (email.isEmpty()) {
                inputEmail.setError("Please enter your email");
                inputEmail.requestFocus();
            } else if (!email.matches(emailPattern)) {
                inputEmail.setError("Enter a valid email address");
                inputEmail.requestFocus();
            } else {
                FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    Toast.makeText(ForgotPassword.this, "Reset link sent! Please check your email", Toast.LENGTH_SHORT).show();
                                    // Clean return to login
                                    Intent intent = new Intent(ForgotPassword.this, LoginActivity.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    // FIX: Captures the genuine Firebase error string message instead of object reference
                                    String errorMsg = task.getException() != null ? task.getException().getMessage() : "Failed to send email";
                                    Toast.makeText(ForgotPassword.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                                }
                            }
                        });
            }
        });
    }
}