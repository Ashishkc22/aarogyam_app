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
class DlgResetPasswordCode : BottomSheetDialogFragment() {

    private lateinit var binding: DlgResetPasswordCodeBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var email = ""

    companion object {
        @JvmStatic
        fun newInstance(email: String) = DlgResetPasswordCode().apply {
            arguments = Bundle().apply {
                putString("email", email)
            }
        }

        const val TAG = "DlgResetPasswordCode"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            email = it.getString("email")!!
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DlgResetPasswordCodeBinding.inflate(inflater, container, false)

        binding.tvVerificationCodeSentTo.text =
            getString(R.string.enter_verification_code_sent_to, email)

        setObservers()
        setListeners()

        return binding.root
    }

    private fun setObservers() {
        authViewModel.passwordResetCodeVerifyData.observe(viewLifecycleOwner) { response ->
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
                    context?.showToast(getString(R.string.code_verified_successfully), toastType = FancyToast.SUCCESS)
                    response.data?.data?.token?.let {
                        DlgChangePassword.newInstance(it)
                            .show(parentFragmentManager, DlgChangePassword.TAG)
                    }
                    dismiss()
                }
            }
        }
    }

    private fun setListeners() {
        binding.btnVerify.setOnClickListener {
            val code = binding.etVerificationCode.text.toString().trim()

            if (code.isBlank()) {
                binding.etVerificationCodeLayout.error =
                    getString(R.string.enter_verification_code_to_proceed)
                return@setOnClickListener
            } else {
                binding.etVerificationCodeLayout.error = null
            }

            authViewModel.verifyPasswordResetCode(email, code)
        }
    }
}