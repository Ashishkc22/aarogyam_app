package com.aarogyam7r.test.repository

sealed class ApiResponse<T>(val data: T? = null, val errorMessage: String = "") {

    class Loading<T> : ApiResponse<T>()
    class Success<T>(data: T?) : ApiResponse<T>(data = data)
    class Error<T>(errorMessage: String) : ApiResponse<T>(errorMessage = errorMessage)
}

interface ApiResponseCallback<T> {
    fun onUpdate(response: ApiResponse<T>)
}
