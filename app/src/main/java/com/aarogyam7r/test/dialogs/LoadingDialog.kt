package com.aarogyam7r.test.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import com.aarogyam7r.test.R

class LoadingDialog(
    context: Context
): Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dlg_loading)
        window?.setBackgroundDrawableResource(R.color.transparent)
        setCancelable(false)
    }
}