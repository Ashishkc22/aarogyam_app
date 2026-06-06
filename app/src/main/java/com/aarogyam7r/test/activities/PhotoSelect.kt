package com.aarogyam7r.test.activities

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.recyclerview.widget.LinearLayoutManager
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.GridViewImagesListAdapter
import com.aarogyam7r.test.adapters.RecentImageListAdapter
import com.aarogyam7r.test.databinding.ActivityPhotoSelectBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.utils.showErrorToast
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.hbisoft.pickit.PickiT
import com.hbisoft.pickit.PickiTCallbacks
import com.otaliastudios.cameraview.CameraListener
import com.otaliastudios.cameraview.PictureResult
import com.otaliastudios.cameraview.VideoResult
import com.otaliastudios.cameraview.controls.Facing
import com.otaliastudios.cameraview.controls.Flash
import com.otaliastudios.cameraview.controls.Mode
import com.yalantis.ucrop.UCrop
import java.io.File


class PhotoSelect : BaseActivity(), PickiTCallbacks {
    private lateinit var binding: ActivityPhotoSelectBinding
    var pickiT: PickiT? = null
    var recentImagesList: ArrayList<String?> = ArrayList()
    var lastTimePickedImage = ""
    var selectedImageOutputUri: String = ""
    var which: String = ""
    var isFirstPick: Boolean = true

    override fun onBackPressed() {
        backPressed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()
        lastTimePickedImage = intent.getStringExtra("lastTimePickedImage") ?: ""

        pickiT = PickiT(this, this, this)

        if (intent.hasExtra("hideAadhaarStructure")) {
            binding.ivAadhaarStructure.visibility = View.GONE
        } else {
            binding.ivAadhaarStructure.visibility = View.VISIBLE
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permis =
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VIDEO)
            if (ContextCompat.checkSelfPermission(
                    this@PhotoSelect,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                recentImagesDataCall()
            } else {
                ActivityCompat.requestPermissions(this@PhotoSelect, permis, 1001)
            }
        } else {
            val permis = arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
            if (ContextCompat.checkSelfPermission(
                    this@PhotoSelect,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                recentImagesDataCall()
            } else {
                ActivityCompat.requestPermissions(this@PhotoSelect, permis, 1001)
            }
        }

        if (intent.hasExtra("isFirstPick")) {
            isFirstPick = false
        }

        binding.cameraView.visibility = View.VISIBLE

        binding.cameraView.setLifecycleOwner(this)

        binding.closeBtn.setOnClickListener {
            backPressed()
        }

        binding.flipCamera.setOnClickListener { v ->
            if (binding.cameraView.facing === Facing.BACK) {
                binding.cameraView.facing = Facing.FRONT
            } else {
                binding.cameraView.facing = Facing.BACK
            }
        }

        binding.flashBtn.setOnClickListener { v ->
            if (binding.flashBtn.contentDescription.toString().equals("off")) {
                binding.cameraView.flash = Flash.TORCH
                binding.flashBtn.contentDescription = "on"
                binding.flashBtn.setImageDrawable(resources.getDrawable(R.drawable.baseline_flash_on_24))
            } else {
                binding.cameraView.flash = Flash.OFF
                binding.flashBtn.contentDescription = "off"
                binding.flashBtn.setImageDrawable(resources.getDrawable(R.drawable.baseline_flash_off_24))
            }
        }

        binding.takePhotoBtn.setOnClickListener { v ->
            binding.cameraView.mode = Mode.PICTURE
            binding.takePhotoImageView.setImageDrawable(
                AppCompatResources.getDrawable(
                    this@PhotoSelect,
                    R.drawable.photo_taken_btn
                )
            )
            binding.cameraView.takePicture()
        }

        binding.cameraView.addCameraListener(object : CameraListener() {
            override fun onPictureShutter() {
            }

            override fun onPictureTaken(result: PictureResult) {
                binding.takePhotoImageView.setImageDrawable(
                    AppCompatResources.getDrawable(
                        this@PhotoSelect,
                        R.drawable.take_photo_btn
                    )
                )
                result.toBitmap { bitmap ->
                    if (bitmap != null) {
                        which = "new"
                        val uri =
                            Common.getImageUri(
                                this@PhotoSelect,
                                rotateBitmap(bitmap)
                            ).toUri()
                        pickiT!!.getPath(uri, Build.VERSION.SDK_INT)
                    } else {
                        showErrorToast()
                    }
                }
            }

            override fun onVideoTaken(result: VideoResult) {
                // A Video was taken!
            }

            override fun onVideoRecordingStart() {
            }

            override fun onVideoRecordingEnd() {
            }
        })

        binding.selectVideoBtn.setOnClickListener { v ->
            openStoryVideosPhotoDialog()
        }
    }

    private fun rotateBitmap(bitmap: Bitmap): Bitmap {
        try {
            val matrix = Matrix()
            matrix.postRotate(-90F)
            val rotated = Bitmap.createBitmap(
                bitmap, 0, 0,
                bitmap.getWidth(), bitmap.getHeight(),
                matrix, true
            )
            return rotated
        } catch (e: Exception) {
            return bitmap
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1001 -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    recentImagesDataCall()
                } else {
                    Toast.makeText(this@PhotoSelect, "Permissions are required", Toast.LENGTH_SHORT)
                        .show()
                    finish()
                }
            }
        }
    }

    private fun backPressed() {
        finish()
    }

    private fun openStoryVideosPhotoDialog() {
        val bottomSheetDialog = BottomSheetDialog(this@PhotoSelect)
        bottomSheetDialog.setContentView(R.layout.bottom_videos_photos_dlg)
        bottomSheetDialog.setCancelable(false)

        val photosGridView = bottomSheetDialog.findViewById<GridView>(R.id.photosGridView)
        val photosLayout = bottomSheetDialog.findViewById<LinearLayout>(R.id.photosLayout)
        val closeBtn = bottomSheetDialog.findViewById<ImageView>(R.id.closeBtn)

        imagesDataCall(photosGridView)

        closeBtn!!.setOnClickListener { v: View? ->
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun imagesDataCall(photosGridView: GridView?) {
        val imagesList = getAllShownImagesPath(this@PhotoSelect)
        imagesList.reverse()
        photosGridView!!.adapter =
            GridViewImagesListAdapter(
                this@PhotoSelect, imagesList
            ) { position, v, _ ->
                when (v.id) {
                    R.id.imageView -> cropImage(imagesList[position])
                }
            }
    }

    private fun recentImagesDataCall() {
        val imagesList = getAllShownImagesPath(this@PhotoSelect)
        imagesList.reverse()
        for (i in imagesList.indices) {
            if (i < 50) {
                recentImagesList.add(imagesList[i])
            }
        }
        val layoutManager =
            LinearLayoutManager(this@PhotoSelect, LinearLayoutManager.HORIZONTAL, false)
        val recentImageListAdapter = RecentImageListAdapter(
            this@PhotoSelect, recentImagesList
        ) { position, _, _ -> cropImage(recentImagesList[position]) }

        binding.recentsRecyclerView.layoutManager = layoutManager
        binding.recentsRecyclerView.adapter = recentImageListAdapter
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UCrop.REQUEST_CROP && resultCode == RESULT_OK) {
            val resultUri = UCrop.getOutput(data!!)
            which = "crop"
            if (isFirstPick) {
                val intent = Intent(this@PhotoSelect, AddCard::class.java)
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

    private fun getAllShownImagesPath(activity: Activity): ArrayList<String?> {
        val cursor: Cursor?
        val listOfAllImages = ArrayList<String?>()
        var absolutePathOfImage: String? = null
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.MediaColumns.DATA,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        )

        cursor = activity.contentResolver.query(
            uri, projection, null,
            null, null
        )

        val column_index_data = cursor!!.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
        cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
        while (cursor.moveToNext()) {
            absolutePathOfImage = cursor.getString(column_index_data)

            listOfAllImages.add(absolutePathOfImage)
        }
        return listOfAllImages
    }

    private fun cropImage(path: String?) {
        selectedImageOutputUri = if (lastTimePickedImage.isBlank()) {
            getExternalFilesDir(System.currentTimeMillis().toString()).toString() + "/" + System.currentTimeMillis() + ".png"
        } else {
            File(lastTimePickedImage).parent!! + "/" + System.currentTimeMillis() + ".png"
        }
        if (intent.hasExtra("type")) {
            val file2 = File(selectedImageOutputUri)
            val file = File(path)
            UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                .withAspectRatio(1.8f, 2f)
                .start(this)
        } else if (intent.hasExtra("profileCrop")) {
            val file2 = File(selectedImageOutputUri)
            val file = File(path)
            UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                .withAspectRatio(1.5f, 2f)
                .start(this)
        } else {
            val file2 = File(selectedImageOutputUri)
            val file = File(path)
            UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                .withAspectRatio(3f, 2f)
                .start(this)
        }
    }

    override fun PickiTonUriReturned() {
    }

    override fun PickiTonStartListener() {
    }

    override fun PickiTonProgressUpdate(progress: Int) {
    }

    override fun PickiTonCompleteListener(
        path: String,
        wasDriveFile: Boolean,
        wasUnknownProvider: Boolean,
        wasSuccessful: Boolean,
        Reason: String,
    ) {
        if (wasSuccessful) {
            cropImage(path)
        } else {
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show()
        }
    }

    override fun PickiTonMultipleCompleteListener(
        paths: ArrayList<String>,
        wasSuccessful: Boolean,
        Reason: String,
    ) {
    }
}