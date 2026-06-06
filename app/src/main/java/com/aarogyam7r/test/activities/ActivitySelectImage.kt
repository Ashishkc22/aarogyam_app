package com.aarogyam7r.test.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import com.aarogyam7r.test.databinding.ActivitySelectImageBinding
import com.hbisoft.pickit.PickiT
import com.hbisoft.pickit.PickiTCallbacks
import com.yalantis.ucrop.UCrop
import java.io.File

class ActivitySelectImage : BaseActivity(), PickiTCallbacks {

    private lateinit var binding: ActivitySelectImageBinding
    private lateinit var pickIt: PickiT
    var selectedImageOutputUri = ""
    var which = ""
    var isFirstPick = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectImageBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()

        pickIt = PickiT(this, this, this)

        if (intent.hasExtra("isFirstPick")) {
            isFirstPick = false
        }
//
//        val options = Options().apply {
//            ratio = Ratio.RATIO_AUTO
//            count = 1
//            spanCount = 4
//            isFrontFacing = false
//            mode = Mode.Picture
//            flash = Flash.Auto
//        }
//
//        addPixToActivity(R.id.container, options) {
//            if (it.status == PixEventCallback.Status.SUCCESS) {
//                which = "pick"
//                pickIt.getPath(it.data[0], Build.VERSION.SDK_INT)
//            } else if (it.status == PixEventCallback.Status.BACK_PRESSED) {
//                finish()
//            }
//        }

    }

    override fun PickiTonUriReturned() {

    }

    override fun PickiTonStartListener() {

    }

    override fun PickiTonProgressUpdate(progress: Int) {

    }

    override fun PickiTonCompleteListener(
        path: String?,
        wasDriveFile: Boolean,
        wasUnknownProvider: Boolean,
        wasSuccessful: Boolean,
        Reason: String?,
    ) {
        if (wasSuccessful) {
            if (which == "pick") {
                if (intent.hasExtra("type")) {
                    selectedImageOutputUri =
                        getExternalFilesDir(null).toString() + "/" + System.currentTimeMillis() + ".png"
                    val file2 = File(selectedImageOutputUri)
                    val file = File(path)
                    UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                        .withAspectRatio(2f, 2f)
                        .start(this)
                } else {
                    selectedImageOutputUri =
                        getExternalFilesDir(null).toString() + "/" + System.currentTimeMillis() + ".png"
                    val file2 = File(selectedImageOutputUri)
                    val file = File(path)
                    UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                        .withAspectRatio(3f, 2f)
                        .start(this)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UCrop.REQUEST_CROP && resultCode == RESULT_OK) {
            val resultUri = UCrop.getOutput(data!!)
            which = "crop"
            if (isFirstPick) {
                val intent = Intent(this@ActivitySelectImage, AddCard::class.java)
                intent.putExtra("path", resultUri.toString())
                setResult(400, intent)
                startActivity(intent)
                finish()
            } else {
                val intent = Intent()
                intent.putExtra("path", resultUri.toString())
                setResult(400, intent)
                finish()
            }
        }
    }

    override fun PickiTonMultipleCompleteListener(
        paths: ArrayList<String>?,
        wasSuccessful: Boolean,
        Reason: String?,
    ) {

    }

}