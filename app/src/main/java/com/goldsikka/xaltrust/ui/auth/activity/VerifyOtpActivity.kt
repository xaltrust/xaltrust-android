package com.goldsikka.xaltrust.ui.auth.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.R
import com.goldsikka.xaltrust.data.remote.model.auth.request.LoginRequest
import com.goldsikka.xaltrust.data.remote.model.auth.request.VerifyOtpRequest
import com.goldsikka.xaltrust.databinding.ActivityLoginBinding
import com.goldsikka.xaltrust.databinding.ActivityVerifyOtpBinding
import com.goldsikka.xaltrust.ui.auth.viewModel.AuthViewModel
import com.goldsikka.xaltrust.ui.home.activity.HomeActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VerifyOtpActivity : AppCompatActivity() {

    lateinit var binding: ActivityVerifyOtpBinding

    private lateinit var authViewModel: AuthViewModel
    private lateinit var otpFields: List<EditText>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(0, 0, 0, imeInsets.bottom)
            insets
        }

        binding = ActivityVerifyOtpBinding.inflate(layoutInflater)
        val view: View = binding.root
        setContentView(view)

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        observeViewModel()
        binding.progressBar.visibility = View.GONE

        otpFields = listOf(
            binding.otp1,
            binding.otp2,
            binding.otp3,
            binding.otp4,
            binding.otp5,
            binding.otp6
        )
        verifyOtp()

    }

    fun verifyOtp() {
        otpFields.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1) {

                        if (index < otpFields.size - 1) {
                            otpFields[index + 1].requestFocus()
                        }

                        if (index == otpFields.size - 1) {
                            val otp = getEnteredOtp()

                            if (otp.length == otpFields.size) {

                                val otpRequest =
                                    VerifyOtpRequest(intent.getStringExtra("number"), otp)
                                authViewModel.verifyOtp(otpRequest)
                                binding.progressBar.visibility = View.VISIBLE
                                binding.loginButton.visibility = View.INVISIBLE
                            }
                        }
                    }
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }

        otpFields.forEachIndexed { index, editText ->
            editText.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL &&
                    event.action == KeyEvent.ACTION_DOWN &&
                    editText.text.isEmpty() &&
                    index > 0
                ) {
                    otpFields[index - 1].requestFocus()
                    otpFields[index - 1].setSelection(
                        otpFields[index - 1].text.length
                    )
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launchWhenStarted {

            authViewModel.otpResponse.collect { state ->
                when (state) {
                    is NetworkResult.Loading -> {

                    }

                    is NetworkResult.Success -> {
                        binding.errorOtpText.apply {
                            text = state.data?.message
                            setTextColor(
                                ContextCompat.getColor(
                                    this@VerifyOtpActivity,
                                    R.color.green
                                )
                            )
                        }
                        binding.progressBar.visibility = View.INVISIBLE
                        binding.loginButton.visibility = View.VISIBLE
                        val intent = Intent(this@VerifyOtpActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish()

                    }

                    is NetworkResult.Error -> {
                        binding.errorOtpText.setText(state.message)
                        binding.progressBar.visibility = View.INVISIBLE
                        binding.loginButton.visibility = View.VISIBLE
                    }
                }
            }
        }

    }

    private fun getEnteredOtp(): String {
        return otpFields.joinToString("") { it.text.toString() }
    }
}