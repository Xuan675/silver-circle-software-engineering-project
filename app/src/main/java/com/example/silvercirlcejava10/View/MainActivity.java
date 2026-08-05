// MainActivity.java
package com.example.silvercirlcejava10.View;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.silvercirlcejava10.Auth.AuthController;
import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.ViewModel.MessageViewModel;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private EditText username, password;
    private TextView txt_enterUsername, txt_enterPassword;
    private MessageViewModel viewModel;
    private AuthController authManager;
    private ImageView img_viewPassword;
    private boolean password_shown = false;
    private Typeface originalTypeface;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        setupUI();
        setupFirebase();

        ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> authManager.handleGoogleSignInResult(result)
        );

        authManager = new AuthController(this, googleSignInLauncher);

        findViewById(R.id.btn_Glogin).setOnClickListener(v -> authManager.signInWithGoogle());
        findViewById(R.id.btn_Login).setOnClickListener(this);
        findViewById(R.id.btn_Register).setOnClickListener(this);
        findViewById(R.id.btn_resetPassword).setOnClickListener(this);
        findViewById(R.id.img_viewPassword).setOnClickListener(this);
    }

    private void setupUI() {
        username = findViewById(R.id.edittxt_Username);
        password = findViewById(R.id.edittxt_Password);
        txt_enterUsername = findViewById(R.id.txt_enterUsername);
        txt_enterPassword = findViewById(R.id.txt_enterPassword);
        img_viewPassword = findViewById(R.id.img_viewPassword);
        originalTypeface = password.getTypeface();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupFirebase() {
        viewModel = new ViewModelProvider(this).get(MessageViewModel.class);
        viewModel.getMessage().observe(this, message -> {
            // Log or update UI if needed
        });
        viewModel.listenForUpdates();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_Login) {
            String email = username.getText().toString().trim();
            String pass = password.getText().toString().trim();

            boolean isValid = true;
            if (email.isEmpty()) {
                username.setError("Enter Email");
//                txt_enterUsername.setText("Enter Email");
                isValid = false;
            }
//            else {
//                txt_enterUsername.setText("");
//            }

            if (pass.isEmpty()) {
                password.setError("Enter Password");
//                txt_enterPassword.setText("Enter Password");
                isValid = false;
            }
//            else {
//                txt_enterPassword.setText("");
//            }

            if (isValid) authManager.signInWithEmail(email, pass);

        } else if (v.getId() == R.id.btn_Register) {
            startActivity(new Intent(this, RegisterPage.class));
        } else if (v.getId() == R.id.btn_resetPassword) {
            startActivity(new Intent(this, ResetPasswordPage.class));
        }
        else if (v.getId() == R.id.img_viewPassword){
            if (password_shown){
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                img_viewPassword.setImageResource(R.drawable.password_hide);
            }
            else{
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                img_viewPassword.setImageResource(R.drawable.password_show);
            }
            password_shown = !password_shown;
            password.setTypeface(originalTypeface);
            // Move cursor to end
            password.setSelection(password.getText().length());
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        boolean from_register = getIntent().getBooleanExtra("register", false);
        if (FirebaseAuth.getInstance().getCurrentUser() != null && !from_register) {
            Intent intent = new Intent(MainActivity.this, HomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }
}
