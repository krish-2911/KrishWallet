package com.example.krishwallet.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.example.krishwallet.R;
import com.example.krishwallet.data.entities.User;
import com.example.krishwallet.data.repository.AuthRepository;
import com.example.krishwallet.databinding.FragmentSignupBinding;
import com.example.krishwallet.utils.UserSessionManager;

public class SignupFragment extends Fragment {

    private FragmentSignupBinding binding;
    private AuthRepository authRepository;
    private UserSessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSignupBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authRepository = new AuthRepository(requireContext());
        sessionManager = new UserSessionManager(requireContext());

        binding.btnSignup.setOnClickListener(v -> performSignup());
        binding.btnLogin.setOnClickListener(v -> navigateToLogin());
    }

    private void performSignup() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name)) {
            binding.tilName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.tilConfirmPassword.setError("Please confirm your password");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Please enter a valid email");
            return;
        }

        if (password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        // Clear errors
        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        // Show progress
        showProgress(true);

        authRepository.registerUser(email, password, name, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(User user) {
                showProgress(false);
                // Store user session
                sessionManager.createUserSession(user.id, user.name, user.email);
                Toast.makeText(requireContext(), "Account created successfully! Welcome, " + user.name + "!", Toast.LENGTH_SHORT).show();
                navigateToDashboard();
            }

            @Override
            public void onError(String error) {
                showProgress(false);
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToLogin() {
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_signupFragment_to_loginFragment);
    }

    private void navigateToDashboard() {
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_signupFragment_to_dashboardFragment);
    }

    private void showProgress(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnSignup.setEnabled(!show);
        binding.btnLogin.setEnabled(!show);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
