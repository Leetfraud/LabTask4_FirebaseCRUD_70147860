package com.uol.internshiptracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Scenario 1, step 2 - the launcher activity.
 *
 * Registers a new student with createUserWithEmailAndPassword(), signs an
 * existing one in with signInWithEmailAndPassword(), validates both fields
 * with setError(), remembers the email in SharedPreferences, and skips
 * straight to MainActivity when getCurrentUser() is not null.
 */
public class LoginActivity extends AppCompatActivity {

    private static final String PREFS = "login_prefs";
    private static final String KEY_REMEMBER = "remember_email";
    private static final String KEY_EMAIL = "saved_email";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialCheckBox cbRemember;

    private FirebaseAuth auth;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        // Already signed in from a previous run - do not show the login form.
        if (auth.getCurrentUser() != null) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);

        // Lab 8 - SharedPreferences: fill the email in again if it was saved.
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            etEmail.setText(prefs.getString(KEY_EMAIL, ""));
            cbRemember.setChecked(true);
        }

        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> register());
    }

    /** Returns true only when the email and password are both acceptable. */
    private boolean isInputValid(String email, String password) {
        boolean valid = true;

        if (TextUtils.isEmpty(email)) {
            etEmail.setError(getString(R.string.error_email_required));
            valid = false;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            etPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }

        return valid;
    }

    /** Lab 11 - sign an existing student in. */
    private void login() {
        String email = textOf(etEmail);
        String password = textOf(etPassword);
        if (!isInputValid(email, password)) {
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    saveEmailPreference(email);
                    openMain();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                getString(R.string.error_login_failed, e.getMessage()),
                                Toast.LENGTH_LONG).show());
    }

    /** Lab 11 - create a new account. */
    private void register() {
        String email = textOf(etEmail);
        String password = textOf(etPassword);
        if (!isInputValid(email, password)) {
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    saveEmailPreference(email);
                    Toast.makeText(this, R.string.account_created,
                            Toast.LENGTH_SHORT).show();
                    openMain();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                getString(R.string.error_register_failed, e.getMessage()),
                                Toast.LENGTH_LONG).show());
    }

    /** Lab 8 - store or clear the remembered email. */
    private void saveEmailPreference(String email) {
        SharedPreferences.Editor editor = prefs.edit();
        if (cbRemember.isChecked()) {
            editor.putBoolean(KEY_REMEMBER, true).putString(KEY_EMAIL, email);
        } else {
            editor.putBoolean(KEY_REMEMBER, false).remove(KEY_EMAIL);
        }
        editor.apply();
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
