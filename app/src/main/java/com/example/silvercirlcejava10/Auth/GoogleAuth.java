package com.example.silvercirlcejava10.Auth;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;

import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.View.HomePage;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.common.api.ApiException;
import com.google.firebase.auth.*;

public class GoogleAuth{

    private final Activity activity;
    private final FirebaseAuth firebaseAuth;
    private final GoogleSignInClient googleSignInClient;
    private final ActivityResultLauncher<Intent> launcher;

    public GoogleAuth(Activity activity, ActivityResultLauncher<Intent> launcher) {
        this.activity = activity;
        this.launcher = launcher;
        this.firebaseAuth = FirebaseAuth.getInstance();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(activity.getString(R.string.web_client))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(activity, gso);
    }

//    public void launchSignIn() {
//        launcher.launch(googleSignInClient.getSignInIntent());
//    }

    public void launchSignIn() {
        googleSignInClient.signOut().addOnCompleteListener(task -> {
            launcher.launch(googleSignInClient.getSignInIntent());
        });
    }

    public void handleResult(ActivityResult result) {
        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
                firebaseAuth.signInWithCredential(credential)
                        .addOnCompleteListener(activity, authTask -> {
                            if (authTask.isSuccessful()) {
                                activity.startActivity(new Intent(activity, HomePage.class));
                                activity.finish();
                            } else {
                                Toast.makeText(activity, "Firebase sign-in failed.", Toast.LENGTH_SHORT).show();
                            }
                        });
            } catch (ApiException e) {
                Toast.makeText(activity, "Google Sign-In failed.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
