package com.example.lakewatch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.lakewatch.auth.AuthManager;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

/** Login and sign-up with email and password, using Firebase Authentication. */
public class LoginActivity extends AppCompatActivity {
    private static final int MIN_PASSWORD_LENGTH = 6; // Firebase's minimum

    private View root;
    private View progress;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!AuthManager.isConfigured(this)) {
            openApp();
            return;
        }
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        root = findViewById(R.id.login_root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        progress = findViewById(R.id.login_progress);
        emailLayout = findViewById(R.id.til_email);
        passwordLayout = findViewById(R.id.til_password);
        emailInput = findViewById(R.id.et_email);
        passwordInput = findViewById(R.id.et_password);

        findViewById(R.id.btn_login).setOnClickListener(v -> {
            if (validEmail() && validPassword()) {
                logIn();
            }
        });
        findViewById(R.id.btn_signup).setOnClickListener(v -> {
            if (validEmail() && validPassword()) {
                createAccount();
            }
        });
        findViewById(R.id.btn_forgot).setOnClickListener(v -> resetPassword());
        findViewById(R.id.btn_guest).setOnClickListener(v -> {
            AuthManager.setGuest(this, true);
            openApp();
        });
    }

    // Without this, the open keyboard's space is carried into the next screen's bottom menu.
    private void hideKeyboard() {
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .hide(WindowInsetsCompat.Type.ime());
    }

    private void logIn() {
        hideKeyboard();
        setLoading(true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email(), password())
                .addOnCompleteListener(this, result -> {
                    setLoading(false);
                    if (result.isSuccessful()) {
                        AuthManager.setGuest(this, false);
                        openApp();
                    } else {
                        showMessage(errorText(result.getException()));
                    }
                });
    }

    private void createAccount() {
        hideKeyboard();
        setLoading(true);
        Task<AuthResult> task = FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email(), password());
        // Firebase logs a new user in automatically. Log out so they must log in themselves.
        task.addOnSuccessListener(result -> FirebaseAuth.getInstance().signOut());
        task.addOnCompleteListener(this, result -> {
            setLoading(false);
            if (result.isSuccessful()) {
                showAccountCreated();
            } else {
                showMessage(errorText(result.getException()));
            }
        });
    }

    private void showAccountCreated() {
        emailInput.setText("");
        passwordInput.setText("");
        new MaterialAlertDialogBuilder(this)
                .setTitle("Account created")
                .setMessage("Your account has been created. Please log in with your email and password.")
                .setPositiveButton("OK", (dialog, which) -> emailInput.requestFocus())
                .show();
    }

    private void resetPassword() {
        passwordLayout.setError(null);
        if (!validEmail()) return;
        setLoading(true);
        FirebaseAuth.getInstance().sendPasswordResetEmail(email()).addOnCompleteListener(this, result -> {
            setLoading(false);
            showMessage(result.isSuccessful()
                    ? "If this email has an account, a reset link has been sent"
                    : errorText(result.getException()));
        });
    }

    private boolean validEmail() {
        boolean valid = Patterns.EMAIL_ADDRESS.matcher(email()).matches();
        emailLayout.setError(valid ? null : "Please enter a valid email");
        return valid;
    }

    private boolean validPassword() {
        boolean valid = password().length() >= MIN_PASSWORD_LENGTH;
        passwordLayout.setError(valid ? null : "Password must have at least 6 characters");
        return valid;
    }

    private String errorText(Exception e) {
        // Weak password is a kind of invalid credentials, so it is checked first.
        if (e instanceof FirebaseAuthWeakPasswordException) return "Please choose a stronger password";
        if (e instanceof FirebaseAuthUserCollisionException) return "This email already has an account. Please log in";
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) return "Wrong email or password";
        if (e instanceof FirebaseNetworkException) return "No internet. Try again or continue as guest";
        if (e instanceof FirebaseTooManyRequestsException) return "Too many attempts. Please try again later";
        return "Something went wrong. Try again or continue as guest";
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        // Guest stays enabled so a slow connection never blocks the user.
        findViewById(R.id.btn_login).setEnabled(!loading);
        findViewById(R.id.btn_signup).setEnabled(!loading);
        findViewById(R.id.btn_forgot).setEnabled(!loading);
    }

    private void showMessage(String message) {
        Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
    }

    private void openApp() {
        if (isFinishing()) return;
        hideKeyboard();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private String email() {
        return emailInput.getText() == null ? "" : emailInput.getText().toString().trim();
    }

    private String password() {
        return passwordInput.getText() == null ? "" : passwordInput.getText().toString();
    }
}
