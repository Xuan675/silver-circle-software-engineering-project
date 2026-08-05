package com.example.silvercirlcejava10.Auth;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.silvercirlcejava10.Data.FirebaseRepository;
import com.example.silvercirlcejava10.View.HomePage;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.Date;

public class EmailAuth{
    private final Activity activity;
    private final FirebaseAuth firebaseAuth;
    private final FirebaseRepository database;
    private int loginAttempts, lockCount;
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final long BASE_LOCK_DURATION_MS = 60 * 1000; // 60 seconds in milliseconds
    private SharedPreferences preferences;
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_ATTEMPTS = "login_attempts";
    private static final String KEY_FIRST_ATTEMPT_TIME = "first_attempt_time";
    private static final String KEY_LOCK_TIME = "lock_time";
    private static final String KEY_LOCK_COUNT = "lock_count";

    public EmailAuth(Activity activity) {
        this.activity = activity;
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.database = new FirebaseRepository();
        this.preferences = activity.getSharedPreferences(PREF_NAME, Activity.MODE_PRIVATE);
        this.loginAttempts = preferences.getInt(KEY_ATTEMPTS, 0);
        this.lockCount = preferences.getInt(KEY_LOCK_COUNT, 0);
    }

    public void signIn(String email, String password) {

        // Normalize email for use in preference keys
        String normalizedEmail = normalizeEmail(email);

        // Check if the account is locked
        if (isAccountLocked(normalizedEmail)) {
            // Get the remaining time in seconds
            long remainingTime = getRemainingLockTime(normalizedEmail);
            // Convert to minutes and seconds
            int remainingSeconds = (int) ((remainingTime / 1000) % 60);
            int remainingMinutes = (int) ((remainingTime / 1000) / 60);

            if (remainingMinutes > 0) {
                // Display minutes and secs
                Toast.makeText(activity, "Account is locked. Try again in " + remainingMinutes + " minutes and " + remainingSeconds + " seconds.", Toast.LENGTH_LONG).show();
            }
            else {
                // Display secs
                Toast.makeText(activity, "Account is locked. Try again in " + remainingSeconds + " seconds.", Toast.LENGTH_LONG).show();
            }
            return;
        }

        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            // Login successfully
            if (task.isSuccessful()) {
                // Reset the login attempts and lock count
                resetLoginAttempts(normalizedEmail);

                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null && user.isEmailVerified()) {
                    activity.startActivity(new Intent(activity, HomePage.class));
                } else {
                    Toast.makeText(activity, "Please verify your email.", Toast.LENGTH_SHORT).show();
                    if (user != null) user.sendEmailVerification();
                }
            }

            // Login fails
            else {
                database.verifyEmail(email, new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        // Email is correct
                        if (snapshot.exists()) {

                            // Track the first attempt time if this is the first attempt
                            long currentTime = new Date().getTime();

                            // Get current attempt count for this email
                            loginAttempts = getLoginAttempts(normalizedEmail);

//                            if (loginAttempts == 0) {
//                                preferences.edit().putLong(KEY_FIRST_ATTEMPT_TIME, currentTime).apply();
//                            }

                            // Track the first attempt time if this is the first attempt
                            if (loginAttempts == 0) {
                                preferences.edit().putLong(getEmailPrefKey(normalizedEmail, KEY_FIRST_ATTEMPT_TIME), currentTime).apply();
                            }

                            // Increment the login counter
                            loginAttempts++;
//                            preferences.edit().putInt(KEY_ATTEMPTS, loginAttempts).apply();
                            preferences.edit().putInt(getEmailPrefKey(normalizedEmail, KEY_ATTEMPTS), loginAttempts).apply();

                            // Check if the login attempts is 5 then restrict the login
                            if (loginAttempts >= MAX_LOGIN_ATTEMPTS) {
                                // Save the current lock time
//                                preferences.edit().putLong(KEY_LOCK_TIME, currentTime).apply();
                                preferences.edit().putLong(getEmailPrefKey(normalizedEmail, KEY_LOCK_TIME), currentTime).apply();
                                // Lock the account and save the lock count
//                                lockCount++;
                                lockCount = getLockCount(normalizedEmail) + 1;
//                                preferences.edit().putInt(KEY_LOCK_COUNT, lockCount).apply();
                                preferences.edit().putInt(getEmailPrefKey(normalizedEmail, KEY_LOCK_COUNT), lockCount).apply();

                                // Get the progressive lock duration
                                long lockDuration = getLockDuration(normalizedEmail);
                                // Convert to minutes
                                long lockTimeMinutes = (int) ((lockDuration / 1000) / 60);

                                Toast.makeText(activity, "Too many failed attempts. Account locked for " + lockTimeMinutes + " minute.", Toast.LENGTH_LONG).show();

                                // Reset login attempts
                                loginAttempts = 0;
                                preferences.edit().putInt(getEmailPrefKey(normalizedEmail, KEY_ATTEMPTS), 0).apply();
                            }

                            // Try again
                            else {
                                Toast.makeText(activity, "Email or password is incorrect." + "Please try again" +
                                                " Remaining Attempts: " + (MAX_LOGIN_ATTEMPTS - loginAttempts),
                                        Toast.LENGTH_LONG).show();
                            }
                        }

                        // Email does not exists
                        else {
                            Toast.makeText(activity, "Please enter a valid email.", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(activity, "Please enter a valid email.", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    // Normalize email for use in preference keys
    private String normalizeEmail(String email) {
        return email.replace("@", "_at_").replace(".", "_dot_");
    }

    // Create a preference key specific to an email
    private String getEmailPrefKey(String normalizedEmail, String keyName) {
        return "account_" + normalizedEmail + "_" + keyName;
    }

    private int getLoginAttempts(String normalizedEmail) {
        return preferences.getInt(getEmailPrefKey(normalizedEmail, KEY_ATTEMPTS), 0);
    }

    private int getLockCount(String normalizedEmail) {
        return preferences.getInt(getEmailPrefKey(normalizedEmail, KEY_LOCK_COUNT), 0);
    }

    // Method to get the lock duration
    private long getLockDuration(String normalizedEmail) {
        // Get the lock count for this specific email
        lockCount = preferences.getInt(getEmailPrefKey(normalizedEmail, KEY_LOCK_COUNT), 0);

        // Progressive lock duration
        return (BASE_LOCK_DURATION_MS * lockCount);
    }

    // Method to check whether the account is locked
    private boolean isAccountLocked(String normalizedEmail) {
//        long lockTime = preferences.getLong(KEY_LOCK_TIME, 0);
//        long currentTime = new Date().getTime();
//        return (currentTime - lockTime) < getLockDuration();
        long lockTime = preferences.getLong(getEmailPrefKey(normalizedEmail, KEY_LOCK_TIME), 0);
//        if (lockTime == 0) return false;
        long currentTime = new Date().getTime();
        return (currentTime - lockTime) < getLockDuration(normalizedEmail);

    }

    // Method to get the remaining lock time for display
    private long getRemainingLockTime(String normalizedEmail) {
//        long lockTime = preferences.getLong(KEY_LOCK_TIME, 0);
        long lockTime = preferences.getLong(getEmailPrefKey(normalizedEmail, KEY_LOCK_TIME), 0);
        long currentTime = new Date().getTime();
        long elapsedTime = currentTime - lockTime;

        return Math.max(0, getLockDuration(normalizedEmail) - elapsedTime);
    }

    // Method to reset the login attempts and lock count
    private void resetLoginAttempts(String normalizedEmail) {
        loginAttempts = 0;
        lockCount = 0;
//        preferences.edit()
//                .putInt(KEY_ATTEMPTS, 0)
//                .putInt(KEY_LOCK_COUNT, 0)
//                .putLong(KEY_FIRST_ATTEMPT_TIME, 0)
//                .putLong(KEY_LOCK_TIME, 0)
//                .apply();
        preferences.edit()
                .putInt(getEmailPrefKey(normalizedEmail, KEY_ATTEMPTS), 0)
                .putInt(getEmailPrefKey(normalizedEmail, KEY_LOCK_COUNT), 0)
                .putLong(getEmailPrefKey(normalizedEmail, KEY_FIRST_ATTEMPT_TIME), 0)
                .putLong(getEmailPrefKey(normalizedEmail, KEY_LOCK_TIME), 0)
                .apply();
    }
}
