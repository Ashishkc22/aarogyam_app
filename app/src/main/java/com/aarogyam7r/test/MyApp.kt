package com.aarogyam7r.test

import android.app.Application
import com.aarogyam7r.test.network.OkhttpHelper
import dagger.hilt.android.HiltAndroidApp
import io.paperdb.Paper

@HiltAndroidApp
class MyApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Paper.init(this)
        OkhttpHelper.init(this)
    }

}
