package com.aarogyam7r.test.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.aarogyam7r.test.R
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.helpers.Const
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.network.OkhttpHelper.getClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

class MainActivity : BaseActivity() {
    var context: Context? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (UserDetails.getUid() != null) {
            startActivity(Intent(this@MainActivity, Home::class.java))
            finish()
        } else {
            startActivity(Intent(this@MainActivity, Login::class.java))
            finish()
        }

        context = this

        //        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if (UserDetails.getUid(context) != null) {
////                    validateLogin();
//                    startActivity(new Intent(MainActivity.this, Home.class));
//                    finish();
//                } else {
//                    startActivity(new Intent(MainActivity.this, Login.class));
//                    finish();
//                }
//            }
//        }, 1500);
    }

    private fun validateLogin() {
        Thread {
            val postParam = JSONObject()
            try {
                postParam.put("token", UserDetails.getUserToken())
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            val request: Request = Request.Builder()
                .url(Const.getUserData + "?token=" + UserDetails.getUserToken())
                .build()

            val call = getClient().newCall(request)
            val response1: Response
            try {
                response1 = call.execute()
                val responseCode = response1.networkResponse!!.code
                Common.closeLoading()
                if (responseCode == 200) {
                    val jsonObject = JSONObject(response1.body!!.string())
                    if (jsonObject.getString("status") == "failed") {
                        Toast.makeText(
                            context,
                            "Something went wrong, restart app",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (jsonObject.getString("status") == "success") {
                        runOnUiThread {
                            try {
                                startActivity(Intent(this@MainActivity, Home::class.java))
                                //                                    String deviceId = jsonObject.getJSONObject("data").getString("device_id");
//                                    if (Common.getDeviceId(MainActivity.this).equals(deviceId)) {
//                                        startActivity(new Intent(MainActivity.this, Home.class));
//                                    } else {
//                                        UserDetails.logoutUser(getApplicationContext());
//                                        Toast.makeText(context, "Your account was login in another device, login again", Toast.LENGTH_LONG).show();
//                                        startActivity(new Intent(MainActivity.this, Login.class));
//                                    }
                                finish()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Something went wrong, restart app",
                                    Toast.LENGTH_SHORT
                                ).show()
                                e.printStackTrace()
                            }
                        }
                    }
                }
            } catch (e: IOException) {
                Toast.makeText(context, "Something went wrong, restart app", Toast.LENGTH_SHORT)
                    .show()
                e.printStackTrace()
            } catch (e: JSONException) {
                Toast.makeText(context, "Something went wrong, restart app", Toast.LENGTH_SHORT)
                    .show()
                e.printStackTrace()
            }
        }.start()
    }
}