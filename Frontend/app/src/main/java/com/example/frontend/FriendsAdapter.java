package com.example.frontend;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;

import java.util.List;

public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {
    private List<Friend> friends;
    private final HomeActivity activity;

    public FriendsAdapter(List<Friend> friends, HomeActivity activity) {
        this.friends = friends;
        this.activity = activity;
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_friend, parent, false);
        return new FriendViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Friend friend = friends.get(position);
        holder.usernameTextView.setText(friend.getUsername());
        
        holder.itemView.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(activity, v);
            popup.getMenuInflater().inflate(R.menu.friend_options_menu, popup.getMenu());
            
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.remove_friend) {
                    removeFriend(friend.getUserId());
                    return true;
                }
                return false;
            });
            
            popup.show();
        });
    }

    private void removeFriend(int friendId) {
        String url = "http://coms-3090-045.class.las.iastate.edu:8080/api/friends/" + activity.getUserId() + "/" + friendId;
        
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> {
                    Toast.makeText(activity, "Friend removed", Toast.LENGTH_SHORT).show();
                    activity.refreshFriendsList(); // Refresh the friends list
                },
                error -> Toast.makeText(activity, "Error removing friend", Toast.LENGTH_SHORT).show()
        );

        VolleySingleton.getInstance(activity.getApplicationContext()).addToRequestQueue(request);
    }

    @Override
    public int getItemCount() {
        return friends.size();
    }

    public void updateFriends(List<Friend> newFriends) {
        this.friends = newFriends;
        notifyDataSetChanged();
    }

    public List<Friend> getFriends() {
        return friends;
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        TextView usernameTextView;
        FriendViewHolder(View itemView) {
            super(itemView);
            usernameTextView = itemView.findViewById(R.id.usernameTextView);
        }
    }
} 