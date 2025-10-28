package com.example.krishwallet.ui.records;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.krishwallet.R;
import com.example.krishwallet.databinding.FragmentRecordsBinding;
import com.example.krishwallet.data.entities.Record;
import com.example.krishwallet.utils.UserSessionManager;
import com.google.android.material.snackbar.Snackbar;

public class RecordsFragment extends Fragment {

    private FragmentRecordsBinding binding;
    private RecordViewModel viewModel;
    private RecordAdapter adapter;
    private UserSessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecordsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize session manager and create user-specific ViewModel
        sessionManager = new UserSessionManager(requireContext());
        long currentUserId = sessionManager.getCurrentUserId();
        
        // Create a new ViewModel instance for this user
        viewModel = new RecordViewModel(requireActivity().getApplication());

        setupRecyclerView();
        setupObservers();
        setupSwipeToDelete();
        setupFAB();
    }

    private void setupRecyclerView() {
        adapter = new RecordAdapter();
        adapter.setOnItemClickListener(record -> {
            AddEditRecordDialogFragment dialog = new AddEditRecordDialogFragment();
            Bundle args = new Bundle();
            args.putSerializable("record", record);
            dialog.setArguments(args);
            dialog.show(getParentFragmentManager(), "AddEditRecordDialog");
        });

        binding.recyclerRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerRecords.setAdapter(adapter);

        // Add smooth entry animation
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(requireContext(), R.anim.layout_animation_fall_down);
        binding.recyclerRecords.setLayoutAnimation(animation);
    }

    private void setupObservers() {
        viewModel.getAllRecords().observe(getViewLifecycleOwner(), records -> {
            adapter.submitList(records);
            // Trigger animation when data changes
            binding.recyclerRecords.scheduleLayoutAnimation();
        });
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Record record = adapter.getRecordAt(position);
                viewModel.deleteRecord(record);
                
                Snackbar.make(binding.getRoot(), "Record deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> {
                            // Re-add the record (this will also update the account balance)
                            viewModel.addRecord(record.type, record.accountId, record.accountName, 
                                record.amount, record.currency, record.category, record.datetime);
                        })
                        .show();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.recyclerRecords);
    }

    private void setupFAB() {
        binding.fabAdd.setOnClickListener(v -> {
            AddEditRecordDialogFragment dialog = new AddEditRecordDialogFragment();
            dialog.show(getParentFragmentManager(), "AddEditRecordDialog");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}