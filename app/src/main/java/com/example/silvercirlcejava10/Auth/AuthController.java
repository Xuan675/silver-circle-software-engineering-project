package com.example.silvercirlcejava10.Auth;

import android.app.Activity;
import android.content.Intent;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;

public class AuthController {
    private final GoogleAuth googleAuthService;
    private final EmailAuth emailAuthService;

    public AuthController(Activity activity, ActivityResultLauncher<Intent> launcher) {
        this.googleAuthService = new GoogleAuth(activity, launcher);
        this.emailAuthService = new EmailAuth(activity);
    }

    public void signInWithGoogle() {
        googleAuthService.launchSignIn();
    }

    public void handleGoogleSignInResult(ActivityResult result) {
        googleAuthService.handleResult(result);
    }

    public void signInWithEmail(String email, String password) {
        emailAuthService.signIn(email, password);
    }
}
