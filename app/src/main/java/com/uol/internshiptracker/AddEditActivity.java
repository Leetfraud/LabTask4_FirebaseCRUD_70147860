package com.uol.internshiptracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Scenario 1, steps 3-4 (Create) and Scenario 2, step 3 (Update).
 *
 * One screen in two modes. With no APP_ID extra it creates a record with
 * push() + setValue(); with an APP_ID extra it loads that record, shows
 * "Edit Application", and saves with updateChildren() on the same id.
 */
public class AddEditActivity extends AppCompatActivity {

    /** Lab 8 - Intent extra naming the record to edit. */
    public static final String EXTRA_APP_ID = "APP_ID";

    private TextInputEditText etCompany;
    private TextInputEditText etRole;
    private TextInputEditText etNotes;
    private TextInputEditText etAppliedOn;
    private Spinner spStatus;

    private DatabaseReference applicationsRef;

    /** Null in create mode, the record's push key in edit mode. */
    private String applicationId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        applicationsRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(user.getUid())
                .child("applications");

        etCompany = findViewById(R.id.etCompany);
        etRole = findViewById(R.id.etRole);
        etNotes = findViewById(R.id.etNotes);
        etAppliedOn = findViewById(R.id.etAppliedOn);
        spStatus = findViewById(R.id.spStatus);
        MaterialButton btnSave = findViewById(R.id.btnSave);
        Toolbar toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // Spinner for the four statuses.
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.status_options,
                android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);

        etAppliedOn.setFocusable(false);
        etAppliedOn.setOnClickListener(v -> showDatePicker());

        applicationId = getIntent().getStringExtra(EXTRA_APP_ID);

        if (applicationId == null) {
            toolbar.setTitle(R.string.add_application);
            etAppliedOn.setText(today());
        } else {
            toolbar.setTitle(R.string.edit_application);
            loadApplication();
        }

        btnSave.setOnClickListener(v -> save());
    }

    /** Scenario 1, step 3 - the applied-on date comes from a DatePickerDialog. */
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) ->
                        etAppliedOn.setText(String.format(Locale.getDefault(),
                                "%04d-%02d-%02d", year, month + 1, dayOfMonth)),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    /** Edit mode - fill the fields from Firebase. */
    private void loadApplication() {
        applicationsRef.child(applicationId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        InternshipApplication app =
                                snapshot.getValue(InternshipApplication.class);
                        if (app == null) {
                            Toast.makeText(AddEditActivity.this,
                                    R.string.error_not_found,
                                    Toast.LENGTH_LONG).show();
                            finish();
                            return;
                        }

                        etCompany.setText(app.getCompany());
                        etRole.setText(app.getRole());
                        etNotes.setText(app.getNotes());
                        etAppliedOn.setText(app.getAppliedOn());
                        selectStatus(app.getStatus());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(AddEditActivity.this,
                                getString(R.string.error_read_failed, error.getMessage()),
                                Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
    }

    private void selectStatus(String status) {
        String[] options = getResources().getStringArray(R.array.status_options);
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(status)) {
                spStatus.setSelection(i);
                return;
            }
        }
    }

    /** Create mode writes a new record; edit mode changes the existing one. */
    private void save() {
        String company = textOf(etCompany);
        String role = textOf(etRole);
        String notes = textOf(etNotes);
        String appliedOn = textOf(etAppliedOn);
        String status = spStatus.getSelectedItem().toString();

        boolean valid = true;
        if (TextUtils.isEmpty(company)) {
            etCompany.setError(getString(R.string.error_company_required));
            valid = false;
        }
        if (TextUtils.isEmpty(role)) {
            etRole.setError(getString(R.string.error_role_required));
            valid = false;
        }
        if (!valid) {
            return;
        }

        if (applicationId == null) {
            create(company, role, status, appliedOn, notes);
        } else {
            update(company, role, status, appliedOn, notes);
        }
    }

    /**
     * Scenario 1, step 4 - the Create.
     * push().getKey() makes the unique id, then child(id).setValue(app)
     * writes the whole application under it.
     */
    private void create(String company, String role, String status,
                        String appliedOn, String notes) {
        String id = applicationsRef.push().getKey();
        if (id == null) {
            Toast.makeText(this, R.string.error_key_failed, Toast.LENGTH_LONG).show();
            return;
        }

        InternshipApplication app = new InternshipApplication(
                id, company, role, status, appliedOn, notes);

        applicationsRef.child(id).setValue(app)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, R.string.application_saved,
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                getString(R.string.error_save_failed, e.getMessage()),
                                Toast.LENGTH_LONG).show());
    }

    /**
     * Scenario 2, step 3 - the Update.
     * updateChildren() changes only the fields in the map, so the id and
     * anything else under the record stay exactly as they are. push() is
     * never called here, which is why the same card changes in place instead
     * of a second card appearing.
     */
    private void update(String company, String role, String status,
                        String appliedOn, String notes) {
        Map<String, Object> changes = new HashMap<>();
        changes.put("company", company);
        changes.put("role", role);
        changes.put("status", status);
        changes.put("appliedOn", appliedOn);
        changes.put("notes", notes);

        applicationsRef.child(applicationId).updateChildren(changes)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, R.string.application_updated,
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                getString(R.string.error_save_failed, e.getMessage()),
                                Toast.LENGTH_LONG).show());
    }
        /** Today's date as yyyy-MM-dd, used as the default applied-on value. */
    private String today() {
        Calendar calendar = Calendar.getInstance();
        return String.format(Locale.getDefault(), "%04d-%02d-%02d",
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH));
    }
    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
