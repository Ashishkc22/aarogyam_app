package com.aarogyam7r.test.dialogs.location

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.aarogyam7r.test.R
import com.aarogyam7r.test.databinding.DlgLocationSetNewBinding
import com.aarogyam7r.test.fragments.location.LocationSetFragment
import com.aarogyam7r.test.models.address.MyLocation

class OneTimeLocationDialog : DialogFragment() {

    private lateinit var binding: DlgLocationSetNewBinding
    private var initialMyLocation: MyLocation? = null
    private var oneTimeLocationSelectedListener: OneTimeLocationSelectedListener? = null

    interface OneTimeLocationSelectedListener {
        fun onOneTimeLocationSelected(myLocation: MyLocation)
    }

    companion object {
        @JvmStatic
        fun newInstance(myLocation: MyLocation?) =
            OneTimeLocationDialog().apply {
                arguments = Bundle().apply {
                    putSerializable("myLocation", myLocation)
                }
            }

        const val TAG = "LocationSetFragment"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            initialMyLocation = it.getSerializable("myLocation") as MyLocation?
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OneTimeLocationSelectedListener) {
            oneTimeLocationSelectedListener = context
        }
    }

    override fun onStart() {
        super.onStart()
        val dialog = getDialog()
        if (dialog != null) {
            val width = ViewGroup.LayoutParams.MATCH_PARENT
            val height = ViewGroup.LayoutParams.WRAP_CONTENT
            dialog.window!!.setLayout(width, height)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        binding = DlgLocationSetNewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.closeBtn.setOnClickListener {
            dismiss()
        }

        childFragmentManager.setFragmentResultListener(LocationSetFragment.TAG, viewLifecycleOwner) { _, bundle ->
            val myLocation = bundle.getSerializable("myLocation") as MyLocation
            oneTimeLocationSelectedListener?.onOneTimeLocationSelected(myLocation)
            dismiss()
        }

        childFragmentManager.beginTransaction()
            .replace(R.id.fragContainer, LocationSetFragment.newInstance(false, initialMyLocation))
            .commit()
    }
}