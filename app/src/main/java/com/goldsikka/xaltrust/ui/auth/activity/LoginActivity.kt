package com.goldsikka.xaltrust.ui.auth.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.auth.request.LoginRequest
import com.goldsikka.xaltrust.databinding.ActivityLoginBinding
import com.goldsikka.xaltrust.ui.auth.viewModel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    lateinit var binding: ActivityLoginBinding

    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        val view: View = binding.root
        setContentView(view)
        binding.progressBar.visibility = View.INVISIBLE

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(0, 0, 0, imeInsets.bottom)
            insets
        }

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        observeViewModel()
        binding.loginButton.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE
            binding.loginButton.visibility = View.INVISIBLE

            val mobile = binding.emailEditText.text.toString()
            val password = binding.passwordEditText.text.toString()

            when {
                mobile.isEmpty() -> {
                    showError("Enter mobile number")
                }

                mobile.length != 10 -> {
                    showError("Enter 10 digit number")
                }

                mobile[0] !in listOf('6','7','8','9') -> {
                    showError("Enter Valid Number")
                }

                password.isEmpty() -> {
                    showError("Enter password")
                }

                else -> {
                    val loginRequest = LoginRequest(mobile, password)
                    authViewModel.login(loginRequest)
                }
            }
        }

    }
    fun showError(message: String) {
        binding.progressBar.visibility = View.INVISIBLE
        binding.loginButton.visibility = View.VISIBLE
        binding.emailEditText.error = message
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {

            authViewModel.loginResponse.collect { state ->
                when (state) {
                    is NetworkResult.Loading -> {

                    }

                    is NetworkResult.Success -> {
                        binding.errorLoginText.setText("")
                        binding.progressBar.visibility = View.INVISIBLE
                        binding.loginButton.visibility = View.VISIBLE
                        val intent = Intent(this@LoginActivity, VerifyOtpActivity::class.java)
                        intent.putExtra("number", binding.emailEditText.text.toString())
                        startActivity(intent)
                        finish()
                    }

                    is NetworkResult.Error -> {
                        binding.errorLoginText.setText(state.message)
                        binding.progressBar.visibility = View.INVISIBLE
                        binding.loginButton.visibility = View.VISIBLE
                    }
                }
            }
        }

    }

}