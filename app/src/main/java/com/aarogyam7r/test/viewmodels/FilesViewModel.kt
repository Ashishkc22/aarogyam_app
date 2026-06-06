package com.aarogyam7r.test.viewmodels

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aarogyam7r.test.models.files.UploadedFile
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.repository.FilesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class FilesViewModel @Inject constructor(private val repository: FilesRepository) : ViewModel() {

    val fileUploadData: LiveData<ApiResponse<UploadedFile>>
        get() = repository.fileUploadData

    fun uploadFile(file: File, context: Context? = null, compress: Boolean = false) {
        viewModelScope.launch {
            repository.uploadFile(file, context, compress)
        }
    }
}