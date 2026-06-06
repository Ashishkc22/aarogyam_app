package com.aarogyam7r.test.dialogs

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.DlgChangePasswordBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.AuthViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.shashank.sony.fancytoastlib.FancyToast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DlgChangePassword : BottomSheetDialogFragment() {

    private lateinit var binding: DlgChangePasswordBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var token = ""

    companion object {
        @JvmStatic
        fun newInstance(token: String) = DlgChangePassword().apply {
            arguments = Bundle().apply {
                putString("token", token)
            }
        }

        const val TAG = "DlgChangePassword"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false

        arguments?.let {
            token = it.getString("token")!!
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DlgChangePasswordBinding.inflate(inflater, container, false)

        setObservers()
        setListeners()

        return binding.root
    }

    private fun setObservers() {
        authViewModel.passwordChangeData.observe(viewLifecycleOwner) { response ->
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
                    dismiss()
                }
            }
        }
    }

    private fun setListeners() {
        binding.btnChangePassword.setOnClickListener {
            val password = binding.etPassword.text.toString().trim()
            val confPassword = binding.etConfirmPassword.text.toString().trim()

            if (password.length < 8) {
                context?.showToast(getString(R.string.password_should_be_at_least_8_digits_long))
                return@setOnClickListener
            }

            if (password != confPassword) {
                context?.showToast(getString(R.string.confirm_password_do_not_match))
                return@setOnClickListener
            }

            authViewModel.changePassword(password, token)
        }

        binding.btnClose.setOnClickListener {
            dismiss()
        }
    }
}