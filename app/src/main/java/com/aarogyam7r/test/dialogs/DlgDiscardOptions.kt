package com.aarogyam7r.test.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.setFragmentResult
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.DlgDiscardOptionsBinding
import com.aarogyam7r.test.utils.showToast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DlgDiscardOptions : BottomSheetDialogFragment() {

    private lateinit var binding: DlgDiscardOptionsBinding

    companion object {
        @JvmStatic
        fun newInstance() = DlgDiscardOptions()

        const val TAG = "DlgDiscardOptions"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DlgDiscardOptionsBinding.inflate(inflater, container, false)

        setListeners()

        return binding.root
    }

    private fun setListeners() {
        binding.cbFixOther.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                binding.etDiscardReasonLayout.visibility = View.VISIBLE
            } else {
                binding.etDiscardReasonLayout.visibility = View.GONE
                binding.etDiscardReason.setText("")
            }
        }

        binding.btnDiscard.setOnClickListener {
            val fixPhoto = binding.cbFixPhoto.isChecked
            val fixFHName = binding.cbFixFHName.isChecked
            val fixMobileNo = binding.cbFixMobileNo.isChecked
            val fixOther = binding.cbFixOther.isChecked

            val reason = StringBuilder()

            if (fixPhoto) {
                reason.append(getString(R.string.fix_photo))
                    .append(", ")
            }

            if (fixFHName) {
                reason.append(getString(R.string.fix_f_h_name))
                    .append(", ")
            }

            if (fixMobileNo) {
                reason.append(getString(R.string.fix_mobile_no))
                    .append(", ")
            }

            if (fixOther) {
                val text = binding.etDiscardReason.text.toString().trim()
                if (text.isNotBlank()) {
                    reason.append("Fix $text")
                }
            }

            if (reason.endsWith(", ")) {
                val final = reason.removeSuffix(", ")
                reason.clear()
                reason.append(final)
            }

            if (reason.isBlank()) {
                context?.showToast(getString(R.string.select_at_least_one_reason_to_proceed))
                return@setOnClickListener
            }

            setFragmentResult(TAG, Bundle().apply {
                putString("reason", reason.toString())
                dismiss()
            })
        }
    }
}