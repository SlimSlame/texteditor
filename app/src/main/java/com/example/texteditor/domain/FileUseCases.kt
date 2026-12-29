package com.example.texteditor.domain

import android.net.Uri
import com.example.texteditor.data.FileRepository

/**
 * Use-case для открытия (чтения) файла.
 */
class ReadFileUseCase(private val repository: FileRepository) {
    suspend operator fun invoke(uri: Uri): String? {
        return repository.readTextFromUri(uri)
    }
}

/**
 * Use-case для сохранения (записи) файла.
 */
class SaveFileUseCase(private val repository: FileRepository) {
    suspend operator fun invoke(uri: Uri, text: String): Boolean {
        return repository.writeTextToUri(uri, text)
    }
}