package com.uol.internshiptracker;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Scenario 2, step 1 - the RecyclerView adapter (Lab 7).
 *
 * The click and long-click listeners are attached once in the ViewHolder
 * constructor, not in onBindViewHolder(), and the row is found with
 * getBindingAdapterPosition().
 */
public class ApplicationAdapter
        extends RecyclerView.Adapter<ApplicationAdapter.ApplicationViewHolder> {

    /** How MainActivity hears about a tap and a long press. */
    public interface OnApplicationClickListener {
        void onApplicationClick(InternshipApplication application);

        void onApplicationLongClick(InternshipApplication application);
    }

    private final List<InternshipApplication> applications;
    private final OnApplicationClickListener listener;

    public ApplicationAdapter(List<InternshipApplication> applications,
                              OnApplicationClickListener listener) {
        this.applications = applications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ApplicationViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                    int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_application, parent, false);
        return new ApplicationViewHolder(view, applications, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplicationViewHolder holder, int position) {
        holder.bind(applications.get(position));
    }

    @Override
    public int getItemCount() {
        return applications.size();
    }

    /** Static inner ViewHolder, so it holds no reference to the adapter. */
    static class ApplicationViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvCompany;
        private final TextView tvRole;
        private final TextView tvStatus;
        private final TextView tvAppliedOn;

        ApplicationViewHolder(@NonNull View itemView,
                              List<InternshipApplication> applications,
                              OnApplicationClickListener listener) {
            super(itemView);

            tvCompany = itemView.findViewById(R.id.tvCompany);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvAppliedOn = itemView.findViewById(R.id.tvAppliedOn);

            // Attached once per ViewHolder - about ten times, not once per bind.
            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onApplicationClick(applications.get(position));
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onApplicationLongClick(applications.get(position));
                    return true;
                }
                return false;
            });
        }

        void bind(InternshipApplication application) {
            tvCompany.setText(application.getCompany());
            tvRole.setText(application.getRole());
            tvStatus.setText(application.getStatus());
            tvAppliedOn.setText(application.getAppliedOn());

            tvStatus.setBackgroundTintList(
                    ColorStateList.valueOf(colourFor(application.getStatus())));
        }

        /** A different colour for each of the four statuses. */
        private int colourFor(String status) {
            if (status == null) {
                return Color.parseColor("#9E9E9E");
            }
            switch (status) {
                case "Applied":
                    return Color.parseColor("#1565C0");
                case "Interview":
                    return Color.parseColor("#EF6C00");
                case "Offer":
                    return Color.parseColor("#2E7D32");
                case "Rejected":
                    return Color.parseColor("#C62828");
                default:
                    return Color.parseColor("#9E9E9E");
            }
        }
    }
}
