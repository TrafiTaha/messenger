package com.example.simplemessenger;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.simplemessenger.databinding.ActivityLoginBinding;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private static final int RC_SIGN_IN = 9001;
    private boolean isSignupMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Ensure Firebase is initialized
        try {
            com.google.firebase.FirebaseApp.initializeApp(this);
            Log.d(TAG, "Firebase initialized in LoginActivity");
        } catch (Exception e) {
            Log.d(TAG, "Firebase already initialized");
        }

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Log Firebase configuration
        Log.d(TAG, "Firebase App Name: " + com.google.firebase.FirebaseApp.getInstance().getName());
        Log.d(TAG, "Firebase Options: " + com.google.firebase.FirebaseApp.getInstance().getOptions().getApplicationId());

        // Check if user is already signed in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            navigateToMain();
            return;
        }

        // Configure Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        setupListeners();
    }

    private void setupListeners() {
        binding.loginBtn.setOnClickListener(v -> {
            if (isSignupMode) {
                signupWithEmail();
            } else {
                loginWithEmail();
            }
        });

        binding.signupBtn.setOnClickListener(v -> toggleSignupMode());
        binding.googleSignInBtn.setOnClickListener(v -> signInWithGoogle());
        binding.skipBtn.setOnClickListener(v -> signInAnonymously());
    }

    private void toggleSignupMode() {
        isSignupMode = !isSignupMode;
        if (isSignupMode) {
            binding.loginBtn.setText("Sign Up");
            binding.signupBtn.setText("Already have an account? Login");
            binding.titleText.setText("Create Account");
            binding.subtitleText.setText("Join and start messaging");
        } else {
            binding.loginBtn.setText("Login");
            binding.signupBtn.setText("Sign Up");
            binding.titleText.setText("Welcome Back");
            binding.subtitleText.setText("Connect with friends and family");
        }
    }

    private void loginWithEmail() {
        String email = binding.emailInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            binding.emailInput.setError("Email is required");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailInput.setError("Please enter a valid email");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.passwordInput.setError("Password is required");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loginBtn.setEnabled(false);

        Log.d(TAG, "Attempting to login with email: " + email);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loginBtn.setEnabled(true);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Login successful");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            updateUserInDatabase(user);
                            navigateToMain();
                        }
                    } else {
                        Log.e(TAG, "Login failed", task.getException());
                        String errorMessage = "Authentication failed";
                        if (task.getException() != null) {
                            errorMessage = task.getException().getMessage();
                        }
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void signupWithEmail() {
        String email = binding.emailInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            binding.emailInput.setError("Email is required");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailInput.setError("Please enter a valid email");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            binding.passwordInput.setError("Password must be at least 6 characters");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loginBtn.setEnabled(false);

        Log.d(TAG, "Attempting to create user with email: " + email);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.loginBtn.setEnabled(true);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "User created successfully");
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Send email verification
                            user.sendEmailVerification()
                                    .addOnCompleteListener(emailTask -> {
                                        if (emailTask.isSuccessful()) {
                                            Log.d(TAG, "Verification email sent");
                                        }
                                    });
                            createUserInDatabase(user);
                        } else {
                            Log.e(TAG, "User is null after successful signup");
                            Toast.makeText(LoginActivity.this, "Error: User data not available", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Log.e(TAG, "Signup failed", task.getException());
                        String errorMessage = "Sign up failed";
                        if (task.getException() != null) {
                            errorMessage = task.getException().getMessage();
                        }
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    private void signInAnonymously() {
        binding.progressBar.setVisibility(View.VISIBLE);
        mAuth.signInAnonymously()
                .addOnCompleteListener(this, task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        createUserInDatabase(user);
                        navigateToMain();
                    } else {
                        Toast.makeText(LoginActivity.this, "Anonymous sign in failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, "Google sign in failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        binding.progressBar.setVisibility(View.VISIBLE);
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    binding.progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        createUserInDatabase(user);
                        navigateToMain();
                    } else {
                        Toast.makeText(LoginActivity.this, "Authentication failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createUserInDatabase(FirebaseUser user) {
        if (user == null) {
            Log.e(TAG, "Cannot create user in database: user is null");
            return;
        }

        Log.d(TAG, "Creating user in database: " + user.getUid());

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Map<String, Object> userData = new HashMap<>();
        userData.put("userId", user.getUid());
        userData.put("displayName", user.getDisplayName() != null ? user.getDisplayName() : "User");
        userData.put("email", user.getEmail() != null ? user.getEmail() : "");
        userData.put("username", user.getEmail() != null ? user.getEmail().split("@")[0] : "user");
        userData.put("profileImageUrl", user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "");
        userData.put("bio", "Hey there! I'm using SimpleMessenger");
        userData.put("isOnline", true);
        userData.put("lastSeen", System.currentTimeMillis());
        userData.put("createdAt", System.currentTimeMillis());

        usersRef.child(user.getUid()).setValue(userData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User data saved successfully");
                    navigateToMain();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to save user data", e);
                    Toast.makeText(LoginActivity.this,
                            "Failed to save user data: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void updateUserInDatabase(FirebaseUser user) {
        if (user == null) return;

        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        Map<String, Object> updates = new HashMap<>();
        updates.put("isOnline", true);
        updates.put("lastSeen", System.currentTimeMillis());

        usersRef.child(user.getUid()).updateChildren(updates);
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}

