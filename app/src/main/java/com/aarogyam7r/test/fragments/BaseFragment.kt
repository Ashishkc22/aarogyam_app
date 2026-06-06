package com.aarogyam7r.test.fragments

import androidx.fragment.app.Fragment
import com.aarogyam7r.test.activities.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
abstract class BaseFragment : Fragment() {

    fun showLoadingDialog() {
        (activity as? BaseActivity)?.showLoadingDialog()
    }

    fun closeLoadingDialog() {
        (activity as? BaseActivity)?.closeLoadingDialog()
    }
}