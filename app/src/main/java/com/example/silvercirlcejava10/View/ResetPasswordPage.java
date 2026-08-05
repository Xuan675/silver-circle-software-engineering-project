package com.example.silvercirlcejava10.View;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.silvercirlcejava10.R;
import com.google.firebase.auth.FirebaseAuth;

public class ResetPasswordPage extends AppCompatActivity implements View.OnClickListener {

    private EditText email;
    private TextView txt_enterEmail;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reset_password);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mAuth = FirebaseAuth.getInstance();

        Button btn_resetPassword = findViewById(R.id.btn_resetPassword);
        btn_resetPassword.setOnClickListener(this);

        TextView txt_back = findViewById(R.id.txt_back);
        txt_back.setOnClickListener(this);

        email = findViewById(R.id.edittxt_email);
        txt_enterEmail = findViewById(R.id.txt_enterEmail);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_resetPassword) {
            sendResetEmail();
        } else if (id == R.id.txt_back) {
            startActivity(new Intent(this, MainActivity.class));
        }
    }

    private boolean validateEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return email.matches(emailPattern);
    }

    private void sendResetEmail() {
        String userEmail = email.getText().toString().trim();
        txt_enterEmail.setText("");

        if (TextUtils.isEmpty(userEmail)) {
            txt_enterEmail.setText("Enter Email");
            return;
        }

        if (!validateEmail(userEmail)){
            txt_enterEmail.setText("Enter valid Email");
            return;
        }

        mAuth.sendPasswordResetEmail(userEmail)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Reset link sent to your email!", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}