package com.example.silvercirlcejava10.View;

import static android.app.PendingIntent.getActivity;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.Data.FirebaseRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class RegisterPage extends AppCompatActivity implements View.OnClickListener{

    private EditText username, email, password, phone, confirmPassword;
    private TextView txt_enterUsername, txt_enterPassword, txt_enterEmail, txt_enterPhone;
    private FirebaseAuth mAuth;
    private FirebaseRepository firebaseRepository;
    private ImageView img_viewPassword, img_viewCfmPassword;
    private boolean passwordShown = false;
    private boolean confirmPasswordShown = false;
    private Typeface originalTypeface;
    private RadioGroup radioGender;
    private RadioButton radioMale, radioFemale;

    @Override //s
    public void onClick(View v) {
        if (v.getId() == R.id.btn_register) {
            registerUser();
        } else if (v.getId() == R.id.txt_back) {
            Intent toMain = new Intent(RegisterPage.this, MainActivity.class);
            startActivity(toMain);
        }

        else if (v.getId() == R.id.img_viewPassword) {
            if (passwordShown) {
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                img_viewPassword.setImageResource(R.drawable.password_hide);
            } else {
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                img_viewPassword.setImageResource(R.drawable.password_show);
            }
            passwordShown = !passwordShown;
            password.setTypeface(Typeface.DEFAULT); // ensure same width font
            password.setSelection(password.getText().length()); // move cursor to end
        }

        else if (v.getId() == R.id.img_viewCfmPassword) {
            if (confirmPasswordShown) {
                confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                img_viewCfmPassword.setImageResource(R.drawable.password_hide);
            } else {
                confirmPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                img_viewCfmPassword.setImageResource(R.drawable.password_show);
            }
            confirmPasswordShown = !confirmPasswordShown;
            confirmPassword.setTypeface(Typeface.DEFAULT); // ensure same width font
            confirmPassword.setSelection(confirmPassword.getText().length()); // move cursor to end
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        firebaseRepository = new FirebaseRepository();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btn_register = findViewById(R.id.btn_register);
        btn_register.setOnClickListener(this);

        TextView txt_back = findViewById(R.id.txt_back);
        txt_back.setOnClickListener(this);

        img_viewPassword = findViewById(R.id.img_viewPassword);
        img_viewPassword.setOnClickListener(this);

        img_viewCfmPassword = findViewById(R.id.img_viewCfmPassword);
        img_viewCfmPassword.setOnClickListener(this);

        username = findViewById(R.id.edittxt_username);
        email = findViewById(R.id.edittxt_email);
        password = findViewById(R.id.edittxt_password);
        phone = findViewById(R.id.edittxt_phone);
        confirmPassword = findViewById(R.id.edittxt_cfmPassword);
        txt_enterPassword = findViewById(R.id.txt_enterPassword);
        txt_enterUsername = findViewById(R.id.txt_enterUsername);
        txt_enterEmail = findViewById(R.id.txt_enterEmail);
        txt_enterPhone = findViewById(R.id.txt_enterPhone);

        radioGender = findViewById(R.id.radio_gender);
        radioMale = findViewById(R.id.radio_male);
        radioFemale = findViewById(R.id.radio_female);
    }

    private void registerUser() {
        String registeredUsername = username.getText().toString().trim();
        String registeredEmail = email.getText().toString().trim();
        String registeredPassword = password.getText().toString().trim();
        String registeredPhone = phone.getText().toString().trim();
        String registeredConfirmPass = confirmPassword.getText().toString().trim();
        double longitude = 103.6823;
        double latitude = 1.34698;

        // Input validation
        boolean isValid = true;

        // Validate username
        if (TextUtils.isEmpty(registeredUsername)) {
            username.setError("Enter Username");
            username.requestFocus();
            isValid = false;
        }

        // Validate email
        if (TextUtils.isEmpty(registeredEmail)) {
            email.setError("Enter Email");
            email.requestFocus();
            isValid = false;
        }
        else if (!validateEmail(registeredEmail)) {
            email.setError("Please enter a valid email");
            email.requestFocus();
            isValid = false;
        }

        // Validate password
        if (TextUtils.isEmpty(registeredPassword) || registeredPassword.length() < 8) {
            password.setError("Password must be at least 8 characters");
            password.requestFocus();
            isValid = false;
        }
        else if (!checkPassword(registeredPassword)) {
            password.setError("Password must contain at least 1 uppercase, 1 lowercase, 1 digit and 1 special character");
            password.requestFocus();
            isValid = false;
        }

        // Validate confirm password
        if (TextUtils.isEmpty(registeredConfirmPass) || !registeredConfirmPass.equals(registeredPassword)) {
            confirmPassword.setError("Passwords do not match");
            confirmPassword.requestFocus();
            isValid = false;
        }

        // Validate phone number
        if (TextUtils.isEmpty(registeredPhone) || registeredPhone.length() < 8 || !registeredPhone.matches("^[89]\\d{7}$")) {
            phone.setError("Enter a valid phone number");
            phone.requestFocus();
            isValid = false;
        }

        // Validate gender
        String gender = "";
        int selectedGenderId = radioGender.getCheckedRadioButtonId();
        if (selectedGenderId == R.id.radio_male) {
            gender = "Male";
        } else if (selectedGenderId == R.id.radio_female) {
            gender = "Female";
        } else {
            Toast.makeText(this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return;
        }

        String registeredGender = gender.trim();

        if (!isValid) return; // Stop if any validation fails

        // Create user in Firebase Authentication
        mAuth.createUserWithEmailAndPassword(registeredEmail, registeredPassword)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        // Send email verification
                        user.sendEmailVerification()
                            .addOnCompleteListener(verifyTask -> {
                                if (verifyTask.isSuccessful()) {
                                    // Add user to Firebase Realtime Database
                                    firebaseRepository.addUser(user.getUid(), registeredUsername, registeredEmail, registeredPhone, registeredGender, longitude, latitude);
                                    Toast.makeText(this, "Registration successful! Please check your email for verification.", Toast.LENGTH_LONG).show();

                                    // Optionally redirect to login instead of homepage
                                    Intent toMain = new Intent(RegisterPage.this, MainActivity.class);
                                    toMain.putExtra("register",true);
                                    startActivity(toMain);
                                    finish();
                                } else {
                                    Toast.makeText(this, "Failed to send verification email.", Toast.LENGTH_SHORT).show();
                                }
                            });
                    }
                } else {
                    Toast.makeText(this, "Registration Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    // Method to check whether email is valid
    private boolean validateEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return email.matches(emailPattern);
    }

    // Method to check if password meet requirement
    private boolean checkPassword(String password) {
        String passwordPattern = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password.matches(passwordPattern);
    }
}
