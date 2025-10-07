package com.india.fitpass.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.india.fitpass.R
import com.india.fitpass.databinding.FragmentRegisterScreenBinding
import com.segment.analytics.Analytics
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RegisterScreen : Fragment() {

    private var _binding: FragmentRegisterScreenBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var appsFlyerLib: AppsFlyerLib

    @Inject
    lateinit var segment: Analytics


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentRegisterScreenBinding.inflate(layoutInflater)
        return _binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnRegister.setOnClickListener {
            val appsFlyerId = appsFlyerLib.getAppsFlyerUID(requireContext())
            val customerId = segment.analyticsContext.traits().anonymousId()

            val eventValues = mapOf(
                "af_login_method" to "fitpass",
                "success" to true,
                "apps_flyer_id" to appsFlyerId,
                "customer_id" to customerId,
                "email" to binding.etEmail.text.toString(),
                "timestamp" to System.currentTimeMillis()
            )

            appsFlyerLib.logEvent(
                requireContext(),
                "USER_REGISTRATION",   // 👈 standard AF event
                eventValues,
                object : AppsFlyerRequestListener {
                    override fun onSuccess() {
                        Log.d("AppsFlyer", "register  event sent successfully ✅")


                    }

                    override fun onError(errorCode: Int, errorDesc: String) {
                        Log.e("AppsFlyer", "register event failed ❌: $errorCode | $errorDesc")
                    }
                }
            )
            findNavController().navigate(R.id.action_registerScreen_to_dashBoardFragment)
        }
    }

}