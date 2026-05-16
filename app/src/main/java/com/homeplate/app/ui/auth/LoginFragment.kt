package com.homeplate.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.homeplate.app.R
import com.homeplate.app.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()
    private var isLoginMode = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // If already logged in, go to home
        if (viewModel.isLoggedIn()) {
            navigateToHome()
            return
        }

        setupClickListeners()
        observeAuthState()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.editEmail.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            if (isLoginMode) {
                if (validateLogin(email, password)) {
                    viewModel.login(email, password)
                }
            } else {
                val confirmPassword = binding.editConfirmPassword.text.toString().trim()
                val name = binding.editName.text.toString().trim()
                if (validateSignup(email, password, confirmPassword, name)) {
                    viewModel.signup(email, password, name)
                }
            }
        }

        binding.textToggle.setOnClickListener {
            isLoginMode = !isLoginMode
            updateUI()
        }
    }

    private fun observeAuthState() {
        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = ""
                }
                is AuthState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    navigateToHome()
                }
                is AuthState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = if (isLoginMode)
                        getString(R.string.btn_login) else getString(R.string.btn_signup)
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun updateUI() {
        if (isLoginMode) {
            binding.btnLogin.text = getString(R.string.btn_login)
            binding.textToggle.text = getString(R.string.toggle_to_signup)
            binding.layoutConfirmPassword.visibility = View.GONE
            binding.layoutName.visibility = View.GONE
        } else {
            binding.btnLogin.text = getString(R.string.btn_signup)
            binding.textToggle.text = getString(R.string.toggle_to_login)
            binding.layoutConfirmPassword.visibility = View.VISIBLE
            binding.layoutName.visibility = View.VISIBLE
        }
    }

    private fun validateLogin(email: String, password: String): Boolean {
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(requireContext(), R.string.error_invalid_email, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun validateSignup(
        email: String, password: String,
        confirmPassword: String, name: String
    ): Boolean {
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(requireContext(), R.string.error_invalid_email, Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.length < 6) {
            Toast.makeText(requireContext(), R.string.error_short_password, Toast.LENGTH_SHORT).show()
            return false
        }
        if (password != confirmPassword) {
            Toast.makeText(requireContext(), R.string.error_passwords_mismatch, Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun navigateToHome() {
        findNavController().navigate(R.id.action_login_to_home)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
