package com.aarogyam7r.test.api

import com.aarogyam7r.test.models.files.UploadedFile
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Url

interface FilesApiService {

//    @Multipart
//    @POST("/files")
//    suspend fun uploadFile(
//        @Part files: MultipartBody.Part
//    ): Response<UploadedFile>

    @Multipart
    @POST
    suspend fun uploadFile(
        @Part files: MultipartBody.Part,
        @Url url: String = "https://asia-south1-arogyam-super.cloudfunctions.net/files"
    ): Response<UploadedFile>
}