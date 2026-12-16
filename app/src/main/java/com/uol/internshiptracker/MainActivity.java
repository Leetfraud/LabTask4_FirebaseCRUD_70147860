package com.uol.internshiptracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Scenario 2 - the live list.
 *
 * Reads users/<uid>/applications with addValueEventListener() so the list
 * refreshes by itself, opens AddEditActivity in edit mode on a tap, and
 * deletes with removeValue() plus an UNDO Snackbar on a long press.
 */
public class MainActivity extends AppCompatActivity
        implements ApplicationAdapter.OnApplicationClickListener {

    private RecyclerView rvApplications;
    private TextView tvEmpty;
    private ApplicationAdapter adapter;

    private final List<InternshipApplication> applications = new ArrayList<>();

    private FirebaseAuth auth;
    private DatabaseReference applicationsRef;
    private ValueEventListener applicationsListener;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        auth = FirebaseAuth.getInstance();
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            // Defensive: the session ended while the activity was away.
            backToLogin();
            return;
        }

        // Every record lives under this student's own uid - never a hard-coded path.
        applicationsRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(user.getUid())
                .child("applications");

        rvApplications = findViewById(R.id.rvApplications);
        tvEmpty = findViewById(R.id.tvEmpty);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        adapter = new ApplicationAdapter(applications, this);
        rvApplications.setLayoutManager(new LinearLayoutManager(this));
        rvApplications.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditActivity.class)));

        attachReadListener();
    }

    /**
     * Scenario 2, step 2 - the Read.
     *
     * addValueEventListener() delivers every child now and again after every
     * change, so a status edited in the Firebase Console appears on the card
     * with no tap in the app.
     */
    private void attachReadListener() {
        applicationsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applications.clear();

                for (DataSnapshot child : snapshot.getChildren()) {
                    InternshipApplication app =
                            child.getValue(InternshipApplication.class);
                    if (app != null) {
                        // push() keys sort oldest first, so keep the key as the id.
                        app.setId(child.getKey());
                        applications.add(app);
                    }
                }

                // Newest first.
                Collections.reverse(applications);
                adapter.notifyDataSetChanged();
                showEmptyMessage(applications.isEmpty());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Fires when the per-user rules refuse the read.
                Snackbar.make(rvApplications,
                        getString(R.string.error_read_failed, error.getMessage()),
                        Snackbar.LENGTH_LONG).show();
            }
        };

        applicationsRef.addValueEventListener(applicationsListener);
    }

    private void showEmptyMessage(boolean empty) {
        tvEmpty.setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);
        rvApplications.setVisibility(empty ? android.view.View.GONE : android.view.View.VISIBLE);
    }

    /**
     * Scenario 2, step 3 - a tap opens the same AddEditActivity in edit mode,
     * carrying only the record's id in an Intent extra.
     */
    @Override
    public void onApplicationClick(InternshipApplication application) {
        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_APP_ID, application.getId());
        startActivity(intent);
    }

    /**
     * Scenario 2, step 4 - a long press confirms, deletes with removeValue(),
     * then offers UNDO, which writes the same object back under the same id.
     */
    @Override
    public void onApplicationLongClick(InternshipApplication application) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, application.getCompany()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> delete(application))
                .show();
    }

    private void delete(InternshipApplication application) {
        String id = application.getId();

        applicationsRef.child(id).removeValue()
                .addOnSuccessListener(unused ->
                        Snackbar.make(rvApplications, R.string.application_deleted,
                                        Snackbar.LENGTH_LONG)
                                .setAction(R.string.undo, v ->
                                        applicationsRef.child(id).setValue(application))
                                .show())
                .addOnFailureListener(e ->
                        Snackbar.make(rvApplications,
                                getString(R.string.error_delete_failed, e.getMessage()),
                                Snackbar.LENGTH_LONG).show());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /** Scenario 2, step 5c - Logout calls signOut() and returns to LoginActivity. */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            auth.signOut();
            backToLogin();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void backToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /** The listener must be removed, or it keeps firing after the screen is gone. */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (applicationsRef != null && applicationsListener != null) {
            applicationsRef.removeEventListener(applicationsListener);
        }
    }
}
