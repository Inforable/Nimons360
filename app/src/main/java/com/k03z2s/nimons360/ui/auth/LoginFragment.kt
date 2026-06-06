package com.k03z2s.nimons360.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.MainActivity
import com.k03z2s.nimons360.di.ServiceLocator
import com.k03z2s.nimons360.databinding.FragmentLoginBinding
import com.k03z2s.nimons360.utils.ErrorHandler

class LoginFragment : Fragment() {

    // ViewBinding
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    // Lazy ViewModel initialization
    private val viewModel: AuthViewModel by lazy {
        val authRepository = ServiceLocator.getAuthRepository(requireContext())
        val factory = AuthViewModelFactory(authRepository)
        androidx.lifecycle.ViewModelProvider(this, factory).get(AuthViewModel::class.java)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate layout XML dan setup binding
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeLoginState()
    }

    private fun setupClickListeners() {
        binding.btnSignIn.setOnClickListener {
            // Ambil input user
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            binding.tilEmail.error = null
            binding.tilPassword.error = null
            
            var isValid = true
            
            if (email.isEmpty()) {
                binding.tilEmail.error = "Email tidak boleh kosong"
                isValid = false
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Format email tidak valid"
                isValid = false
            }
            
            if (password.isEmpty()) {
                binding.tilPassword.error = "Password tidak boleh kosong"
                isValid = false
            } else if (password.length < 8) {
                binding.tilPassword.error = "Password minimal 8 karakter"
                isValid = false
            }
            
            if (isValid) {
                viewModel.login(email, password)
            }
        }
    }

    // Observation
    private fun observeLoginState() {
        viewModel.loginState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is LoginState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.btnSignIn.isEnabled = false
                }

                is LoginState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.btnSignIn.isEnabled = true

                    // Navigate and reload graph
                    findNavController().navigate(
                        R.id.action_loginFragment_to_homeFragment,
                        null,
                        androidx.navigation.NavOptions.Builder()
                            .setPopUpTo(R.id.loginFragment, inclusive = true)
                            .build()
                    )

                    // Reload navigation graph from auth to main after successful login
                    (requireActivity() as MainActivity).reloadNavGraph()

                    viewModel.resetState()
                }

                is LoginState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.btnSignIn.isEnabled = true

                    // Clear previous errors
                    binding.tilEmail.error = null
                    binding.tilPassword.error = null

                    if (state.message.contains("Email atau password salah", ignoreCase = true)) {
                        Toast.makeText(
                            requireContext(),
                            state.message,
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        val fieldError = ErrorHandler.getFieldErrorMessage(state.message)
                        
                        when {
                            state.message.contains("email", ignoreCase = true) && fieldError != null -> {
                                binding.tilEmail.error = fieldError
                            }
                            state.message.contains("password", ignoreCase = true) && fieldError != null -> {
                                binding.tilPassword.error = fieldError
                            }
                            else -> {
                                Toast.makeText(
                                    requireContext(),
                                    state.message,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }

                    viewModel.resetState()
                }

                null -> Unit
            }
        }
    }

    // Cleanup
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}