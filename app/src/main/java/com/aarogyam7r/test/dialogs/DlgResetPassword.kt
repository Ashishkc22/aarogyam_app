package com.aarogyam7r.test.dialogs

import android.os.Bundle
import android.os.PatternMatcher
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.DlgResetPasswordBinding
import com.aarogyam7r.test.databinding.DlgResetPasswordCodeBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.AuthViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.shashank.sony.fancytoastlib.FancyToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DlgResetPassword : BottomSheetDialogFragment() {

    private lateinit var binding: DlgResetPasswordBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var email = ""

    companion object {
        @JvmStatic
        fun newInstance() = DlgResetPassword()

        const val TAG = "DlgResetPassword"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DlgResetPasswordBinding.inflate(inflater, container, false)

        setObservers()
        setListeners()

        return binding.root
    }

    private fun setObservers() {
        authViewModel.passwordResetCodeSendData.observe(viewLifecycleOwner) { response ->
            when(response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    context?.showToast(response.errorMessage)
                }
                is ApiResponse.Loading -> {
                    Common.showLoading(context)
                }
                is ApiResponse.Success -> {
                    Common.closeLoading()
                    context?.showToast(response.data?.message, toastType = FancyToast.SUCCESS)
                    DlgResetPasswordCode.newInstance(email).show(parentFragmentManager, DlgResetPasswordCode.TAG)
                    dismiss()
                }
            }
        }
    }

    private fun setListeners() {
        binding.btnGetOtp.setOnClickListener {
            email = binding.etEmail.text.toString().trim()

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.etEmailLayout.error =
                    getString(R.string.enter_valid_email_address_to_proceed)
                return@setOnClickListener
            } else {
                binding.etEmailLayout.error = null
            }

            authViewModel.sendPasswordResetCode(email)
        }
    }
}