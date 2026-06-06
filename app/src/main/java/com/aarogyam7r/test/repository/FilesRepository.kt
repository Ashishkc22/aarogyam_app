package com.aarogyam7r.test.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.aarogyam7r.test.api.FilesApiService
import com.aarogyam7r.test.models.files.UploadedFile
import com.aarogyam7r.test.utils.ApiUtils
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.ExceptionHandler
import id.zelory.compressor.Compressor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

class FilesRepository @Inject constructor(private val apiService: FilesApiService) {

    val fileUploadData: LiveData<ApiResponse<UploadedFile>>
        get() = fileUploadLiveData

    private val fileUploadLiveData = MutableLiveData<ApiResponse<UploadedFile>>()

    suspend fun uploadFile(file: File, context: Context? = null, compress: Boolean) {
        fileUploadLiveData.postValue(ApiResponse.Loading())
        try {
            val finalFile = if (compress && context != null) {
                Compressor.compress(context, file)
            } else {
                file
            }

            val filePart: MultipartBody.Part = MultipartBody.Part.createFormData(
                "files", System.currentTimeMillis().toString(),
                finalFile.asRequestBody("image/*".toMediaTypeOrNull())
            )

            println(file.absolutePath)
            val result = apiService.uploadFile(filePart)
            println(result)
            if (result.body() != null) {
                fileUploadLiveData.postValue(ApiResponse.Success(result.body()))
            } else {
                fileUploadLiveData.postValue(ApiResponse.Error(ApiUtils.getMessageFromErrorBody(result.errorBody())))
            }
        } catch (e : Exception) {
            e.printStackTrace()
            fileUploadLiveData.postValue(ApiResponse.Error(ExceptionHandler.handleRetrofitException(e)))
        }
    }
}