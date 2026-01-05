package com.example.frontend;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class IncomingRequestAdapter extends RecyclerView.Adapter<IncomingRequestAdapter.RequestViewHolder> {
    private List<Friend> requests = new ArrayList<>();
    private final Context context;
    private final OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAccept(int theirUserId);
        void onDecline(int theirUserId);
    }

    public IncomingRequestAdapter(Context context, OnRequestActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_incoming_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Friend request = requests.get(position);
        holder.usernameTextView.setText(request.getUsername());
        
        holder.acceptButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAccept(request.getUserId());
            }
        });
        
        holder.declineButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDecline(request.getUserId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public void updateRequests(List<Friend> newRequests) {
        this.requests = newRequests;
        notifyDataSetChanged();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView usernameTextView;
        MaterialButton acceptButton;
        MaterialButton declineButton;

        RequestViewHolder(View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.usernameTextView);
            acceptButton = itemView.findViewById(R.id.acceptButton);
            declineButton = itemView.findViewById(R.id.declineButton);
        }
    }
} 