package com.india.fitpass.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.appsflyer.AppsFlyerLib
import com.google.android.material.snackbar.Snackbar
import com.india.fitpass.R
import com.india.fitpass.databinding.FragmentLoginBinding
import com.segment.analytics.Analytics
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val correctEmail = "test@gmail.com"
    private val correctPassword = "test123"

    @Inject
    lateinit var segment: Analytics

    @Inject
    lateinit var appsFlyerLib: AppsFlyerLib

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Track screen with Segment + AppsFlyer
        segment.screen("Login Screen")
        appsFlyerLib.logEvent(
            requireContext(),
            "screenName",
            mapOf("loginScreen" to "Login Viewed")
        )

        // Navigate to signup
        binding.tvSignup.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerScreen)
        }

        // Handle login button click
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Snackbar.make(binding.root, "Please enter email and password", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email == correctEmail && password == correctPassword) {
                // ✅ Login successful
                Toast.makeText(requireContext(), "Login Successful!", Toast.LENGTH_SHORT).show()
                sendAppsFlyerLoginEvent(email)

                findNavController().navigate(R.id.action_loginFragment_to_dashBoardFragment)
            } else {
                // ❌ Login failed
                Snackbar.make(binding.root, "Invalid email or password", Snackbar.LENGTH_SHORT).show()
                sendAppsFlyerLoginFailedEvent(email)
            }
        }
    }

    private fun sendAppsFlyerLoginEvent(email: String) {
        val appsFlyerId = appsFlyerLib.getAppsFlyerUID(requireContext())
        val customerId = segment.analyticsContext.traits().anonymousId()

        val eventValues = mapOf(
            "af_login_method" to "fitpass",
            "success" to true,
            "apps_flyer_id" to appsFlyerId,
            "customer_id" to customerId,
            "email" to email,
            "timestamp" to System.currentTimeMillis()
        )

        appsFlyerLib.logEvent(
            requireContext(),
            "USER_LOGIN",
            eventValues,
            object : AppsFlyerRequestListener {
                override fun onSuccess() {
                    Log.d("AppsFlyer", "Login event sent successfully ✅")
                }

                override fun onError(errorCode: Int, errorDesc: String) {
                    Log.e("AppsFlyer", "Login event failed ❌: $errorCode | $errorDesc")
                }
            }
        )
    }

    private fun sendAppsFlyerLoginFailedEvent(email: String) {
        val eventValues = mapOf(
            "af_login_method" to "fitpass",
            "success" to false,
            "email" to email,
            "timestamp" to System.currentTimeMillis()
        )

        appsFlyerLib.logEvent(requireContext(), "USER_LOGIN_FAILED", eventValues)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
