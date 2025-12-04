package com.example.simplemessenger.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.simplemessenger.ChatActivity;
import com.example.simplemessenger.databinding.CallsFragmentBinding;
import com.example.simplemessenger.model.Call;
import com.example.simplemessenger.ui.adapter.CallAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CallsFragment extends Fragment implements CallAdapter.OnCallClickListener {
    private CallsFragmentBinding binding;
    private CallAdapter adapter;
    private DatabaseReference callsRef;
    private String currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = CallsFragmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        callsRef = FirebaseDatabase.getInstance().getReference("calls");

        setupRecyclerView();
        loadCalls();
    }

    private void setupRecyclerView() {
        adapter = new CallAdapter(this);
        binding.callsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.callsRecyclerView.setAdapter(adapter);
    }

    private void loadCalls() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.emptyState.setVisibility(View.GONE);

        callsRef.orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Call> callsList = new ArrayList<>();

                        for (DataSnapshot callSnapshot : snapshot.getChildren()) {
                            Call call = callSnapshot.getValue(Call.class);
                            if (call != null) {
                                // Only show calls involving current user
                                if (call.getCallerId().equals(currentUserId) ||
                                        call.getReceiverId().equals(currentUserId)) {
                                    callsList.add(call);
                                }
                            }
                        }

                        // Sort by timestamp (newest first)
                        Collections.reverse(callsList);

                        binding.progressBar.setVisibility(View.GONE);

                        if (callsList.isEmpty()) {
                            binding.emptyState.setVisibility(View.VISIBLE);
                            binding.callsRecyclerView.setVisibility(View.GONE);
                        } else {
                            binding.emptyState.setVisibility(View.GONE);
                            binding.callsRecyclerView.setVisibility(View.VISIBLE);
                            adapter.setCalls(callsList);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.emptyState.setVisibility(View.VISIBLE);
                        Toast.makeText(getContext(), "Failed to load calls: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onCallClick(Call call) {
        // Open chat with the other user
        String otherUserId = call.getCallerId().equals(currentUserId) ?
                call.getReceiverId() : call.getCallerId();
        String otherUserName = call.getDisplayName(currentUserId);

        Intent intent = new Intent(getContext(), ChatActivity.class);
        intent.putExtra("otherUserId", otherUserId);
        intent.putExtra("otherUserName", otherUserName);
        startActivity(intent);
    }

    @Override
    public void onCallButtonClick(Call call) {
        // For now, just show a toast. In a real app, this would initiate a call
        String callType = "video".equals(call.getCallType()) ? "Video" : "Voice";
        Toast.makeText(getContext(), callType + " calling feature coming soon!",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
