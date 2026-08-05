package com.example.silvercirlcejava10.View;

import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.example.silvercirlcejava10.Controllers.NavController;
import com.example.silvercirlcejava10.Controllers.ProfileController;
import com.example.silvercirlcejava10.Models.User;
import com.example.silvercirlcejava10.Models.Utils;
import com.example.silvercirlcejava10.R;
import com.example.silvercirlcejava10.ViewModel.ProfileViewModel;
import com.example.silvercirlcejava10.ViewModel.RequestViewModel;
import com.google.android.material.navigation.NavigationBarView;

import android.net.Uri;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.storage.UploadTask;
import com.google.firebase.storage.StorageReference;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.squareup.picasso.Picasso;

import java.util.Arrays;
import java.util.List;

public class ProfilePage extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener, View.OnClickListener {


    private NavController navController;
    private ProfileController profileController;
    EditText etname, etemail, etphone, etinterest;
    Button add_button, btn_save;
    ImageButton back_button;
    ImageView imageView;
    Uri imageUri;
    UploadTask uploadTask;
    StorageReference storageReference;
    FirebaseDatabase database = FirebaseDatabase.getInstance();
    DatabaseReference databaseReference;
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    DocumentReference documentReference;
    private static final int PICK_IMAGE = 1;
    User users;
    String currentUserId;
    private ProfileViewModel profileViewModel;
    private RequestViewModel requestViewModel;
    private RadioGroup radioGender;
    private RadioButton radioMale, radioFemale;

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_logout) {
            Intent toLoginPage = new Intent(ProfilePage.this, MainActivity.class);
            startActivity(toLoginPage);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_page);

        users = new User();
        imageView = findViewById(R.id.iv_cp);
        etname = findViewById(R.id.et_name_cp);
        etemail = findViewById(R.id.et_email_cp);
        etphone = findViewById(R.id.et_phone_cp);
        etinterest = findViewById(R.id.et_interest_cp);
        back_button = findViewById(R.id.back_button);
        add_button = findViewById(R.id.add_button);
        add_button.setVisibility(View.GONE);    // By default cannot see
        btn_save = findViewById(R.id.btn_save);
        btn_save.setOnClickListener(v -> uploadData());
        radioGender = findViewById(R.id.radio_gender);
        radioMale = findViewById(R.id.radio_male);
        radioFemale = findViewById(R.id.radio_female);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        currentUserId = user.getUid();

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

//      ------------------------------ Profile View Model --------------------------------
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        requestViewModel = new ViewModelProvider(this).get(RequestViewModel.class);
        profileController = new ProfileController(this);

//      -------------------------------- Profile -----------------------------------------
        // Retrieve user ID from Intent
        String userId = getIntent().getStringExtra("USER_ID");
        Log.d("Profile", "Received User Id: " + userId);
        String fromIntent = getIntent().getStringExtra("CONTEXT");
        Log.d("Profile", "Received intent called from: " + fromIntent);

        // Observe current user
        profileViewModel.getCurrentUser().observe(this, new Observer<User>() {
            @Override
            public void onChanged(User user) {
                fetchProfileImage(user.getProfileImage());
                Log.d("Profile", "Current Profile URI: " + user.getProfileImage());
                etname.setText(user.getName());
                etemail.setText(user.getEmail());
                etphone.setText(user.getPhone());
                String hobby = String.join(", ", user.getInterest());
                etinterest.setText(hobby);

                String gender = user.getGender();
                if (gender != null) {
                    if (gender.equalsIgnoreCase("Male")) {
                        radioGender.check(R.id.radio_male);
                    } else if (gender.equalsIgnoreCase("Female")) {
                        radioGender.check(R.id.radio_female);
                    }
                }
            }
        });

        // Observe friend profile
        profileViewModel.getFriendProfile().observe(this, new Observer<User>() {
            @Override
            public void onChanged(User user) {
                fetchProfileImage(user.getProfileImage());
                Log.d("Profile", "Friend Profile URI: " + user.getProfileImage());
                etphone.setVisibility(View.GONE);
                etemail.setVisibility(View.GONE);
                etname.setText(user.getName());
                String hobby = String.join(", ", user.getInterest());
                etinterest.setText(hobby);

                String gender = user.getGender();
                if (gender != null) {
                    if (gender.equalsIgnoreCase("Male")) {
                        radioGender.check(R.id.radio_male);
                    } else if (gender.equalsIgnoreCase("Female")) {
                        radioGender.check(R.id.radio_female);
                    }
                }
            }
        });

        // Observe friend request status
        requestViewModel.getRequestStatus().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String s) {

//                if (!"InterestsPage".equals(fromIntent)) {
//                    // Do nothing if it's not from InterestsPage
//                    return;
//                }

                if ("Sent".equals(s)) {
                    add_button.setVisibility(View.VISIBLE);
                    add_button.setText("Cancel");
                    add_button.setBackgroundResource(R.drawable.add_friend_btn_red);
                    add_button.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                } else if ("accepted".equals(s)) {
                    add_button.setVisibility(View.GONE);
                } else {
                    add_button.setVisibility(View.VISIBLE);
                    add_button.setText("Add Friend");
                    add_button.setBackgroundResource(R.drawable.add_friend_btn_green);
                    add_button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                }
            }
        });


        if (userId != null && !userId.equals(currentUserId)) {
            disableEdit();
            profileViewModel.fetchFriendProfile(userId);
            if ("InterestsPage".equals(fromIntent)) {
                requestViewModel.checkRequestStatus(currentUserId, userId);
                add_button.setVisibility(View.VISIBLE);

                // Show "Add Friend" as default initially
                add_button.setText("Add Friend");
                add_button.setBackgroundResource(R.drawable.add_friend_btn_green);
                add_button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                add_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String currentText = add_button.getText().toString();
                        if (currentText.equals("Add Friend")) {
                            // Immediate visual feedback
                            add_button.setText("Cancel");
                            add_button.setBackgroundResource(R.drawable.add_friend_btn_red);
                            add_button.setTextColor(getResources().getColor(android.R.color.holo_red_dark));

                            requestViewModel.sendFriendRequest(currentUserId, userId);
                            Toast.makeText(v.getContext(), "Friend request sent successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            // Immediate visual feedback
                            add_button.setText("Add Friend");
                            add_button.setBackgroundResource(R.drawable.add_friend_btn_green);
                            add_button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                            requestViewModel.cancelFriendRequest(currentUserId, userId);
                            Toast.makeText(v.getContext(), "Friend request cancelled successfully", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                back_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        profileController.goBackInterest();
                    }
                });
            }
            else if ("FriendLists".equals(fromIntent)) {
                back_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        profileController.goBackFriend();
                    }
                });
            } else if ("FriendRequests".equals(fromIntent)) {
                back_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        profileController.goBackRequest();
                    }
                });
            }
            // Called from Map
            else {

                requestViewModel.checkRequestStatus(currentUserId, userId);
                add_button.setVisibility(View.VISIBLE);

                // Show "Add Friend" as default initially
                add_button.setText("Add Friend");
                add_button.setBackgroundResource(R.drawable.add_friend_btn_green);
                add_button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                add_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String currentText = add_button.getText().toString();
                        if (currentText.equals("Add Friend")) {
                            // Immediate visual feedback
                            add_button.setText("Cancel");
                            add_button.setBackgroundResource(R.drawable.add_friend_btn_red);
                            add_button.setTextColor(getResources().getColor(android.R.color.holo_red_dark));

                            requestViewModel.sendFriendRequest(currentUserId, userId);
                            Toast.makeText(v.getContext(), "Friend request sent successfully", Toast.LENGTH_SHORT).show();
                        } else {
                            // Immediate visual feedback
                            add_button.setText("Add Friend");
                            add_button.setBackgroundResource(R.drawable.add_friend_btn_green);
                            add_button.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

                            requestViewModel.cancelFriendRequest(currentUserId, userId);
                            Toast.makeText(v.getContext(), "Friend request cancelled successfully", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                back_button.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        profileController.goBackHome();
                    }
                });
            }

            // Edit own profile info
        } else {
            profileViewModel.fetchCurrentUser(currentUserId);
            back_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    profileController.goBackHome();
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Picasso.get().load(imageUri).into(imageView); // Preview the selected image
        }
    }

    private String getFileExt(Uri uri) {
        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();
        return mimeTypeMap.getExtensionFromMimeType(contentResolver.getType(uri));
    }

    private void uploadData() {
        String name = etname.getText().toString().trim();
        String email = etemail.getText().toString().trim();
        String phone = etphone.getText().toString().trim();
        String interest = etinterest.getText().toString().trim();
        String targetUserId = getIntent().getStringExtra("USER_ID");
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        int selectedGenderId = ((RadioGroup) findViewById(R.id.radio_gender)).getCheckedRadioButtonId();
        String gender = "";
        if (selectedGenderId == R.id.radio_male) {
            gender = "Male";
        } else if (selectedGenderId == R.id.radio_female) {
            gender = "Female";
        }

        // 🔒 Prevent saving if not the current user's own profile
        if (targetUserId != null && !targetUserId.equals(currentUserId)) {
            Toast.makeText(this, "You cannot update someone else's profile.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 👇 fallback to current user if targetUserId is null
        if (targetUserId == null) {
            targetUserId = currentUserId;
        }

        if (name.isEmpty()) {
            etname.setError("Enter Name");
            etname.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etemail.setError("Enter valid email");
            etemail.requestFocus();
            return;
        }

        if (!phone.matches("^[89]\\d{7}$")) {
            etphone.setError("Enter valid phone number");
            etphone.requestFocus();
            return;
        }

        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(currentUserId);
        if (imageUri != null) {
            try {
                Bitmap bitmap = android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                byte[] imageBytes = baos.toByteArray();
                String base64String = android.util.Base64.encodeToString(imageBytes, android.util.Base64.DEFAULT);
                userRef.child("profilepicture").setValue(base64String);
                userRef.child("name").setValue(name);
                userRef.child("email").setValue(email);
                userRef.child("phone").setValue(phone);
                userRef.child("gender").setValue(gender);
                List<String> interestList = Arrays.asList(interest.split(",\\s*"));
                userRef.child("interests").setValue(interestList);
                Toast.makeText(ProfilePage.this, "Profile updated!", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(ProfilePage.this, HomePage.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(ProfilePage.this, "Failed to encode or save image", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Only update text fields
            userRef.child("name").setValue(name);
            userRef.child("email").setValue(email);
            userRef.child("phone").setValue(phone);
            userRef.child("gender").setValue(gender);
            List<String> interestList = Arrays.asList(interest.split(",\\s*"));
            userRef.child("interests").setValue(interestList);
            Toast.makeText(ProfilePage.this, "Profile updated!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(ProfilePage.this, HomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }
    }


//  -----------------------End of onCreate()----------------------------

    private void fetchProfileImage(Bitmap profileImage) {
        if (profileImage != null) {
            // Set bitmap to ImageView
            imageView.setImageBitmap(profileImage);
        } else {
            // Show image placeholder
            imageView.setImageResource(R.drawable.default_profile_picture);
        }
    }

    private void disableEdit() {
        etname.setEnabled(false);
        etinterest.setEnabled(false);
        imageView.setEnabled(false);
        btn_save.setVisibility(View.GONE);

        // Disable gender selection
        radioGender.setEnabled(false);
        radioMale.setEnabled(false);
        radioFemale.setEnabled(false);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        if (item.getItemId() == R.id.shp_home) {
            navController.navigateToHome();
        } else if (item.getItemId() == R.id.shp_interests) {
            navController.navigateToInterest();
        } else if (item.getItemId() == R.id.shp_events) {
            navController.navigateToEvent();
        }

        return true;
    }
}
