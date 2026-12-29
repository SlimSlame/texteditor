package com.example.texteditor.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.texteditor.data.FileRepository
import com.example.texteditor.domain.ReadFileUseCase
import com.example.texteditor.domain.SaveFileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FileRepository(application.contentResolver)
    private val readFileUseCase = ReadFileUseCase(repository)
    private val saveFileUseCase = SaveFileUseCase(repository)

    private val _text = MutableStateFlow("")
    val text: StateFlow<String> = _text.asStateFlow()

    private val _fileName = MutableStateFlow<String?>(null)
    val fileName: StateFlow<String?> = _fileName.asStateFlow()

    private var currentUri: Uri? = null

    fun onTextChanged(newText: String) {
        _text.value = newText
    }

    fun openFile(uri: Uri) {
        viewModelScope.launch {
            val content = readFileUseCase(uri)
            if (content != null) {
                _text.value = content
                currentUri = uri
                _fileName.value = getFileName(uri)
            }
        }
    }

    fun saveFileAs(uri: Uri) {
        viewModelScope.launch {
            saveFileUseCase(uri, _text.value)
            currentUri = uri
            _fileName.value = getFileName(uri)
            showToast("Сохранено")
        }
    }

    fun quickSave() {
        val uri = currentUri
        if (uri != null) {
            viewModelScope.launch {
                saveFileUseCase(uri, _text.value)
                showToast("Сохранено")
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
    }

    private fun getFileName(uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = getApplication<Application>().contentResolver.query(
                uri, null, null, null, null
            )
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = cursor.getString(index)
                    }
                }
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }
}