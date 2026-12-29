package com.example.texteditor.data

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Репозиторий для работы с файлами через ContentResolver (SAF).
 * Отвечает за чтение и запись текстовых данных по URI.
 */
class FileRepository(private val contentResolver: ContentResolver) {

    /**
     * Читает текстовое содержимое файла по заданному URI.
     * @return текст файла или null в случае ошибки.
     */
    suspend fun readTextFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    reader.readText()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Записывает текст в файл по заданному URI (перезаписывает содержимое).
     * @return true в случае успеха, иначе false.
     */
    suspend fun writeTextToUri(uri: Uri, text: String): Boolean = withContext(Dispatchers.IO) {
        try {
            contentResolver.openOutputStream(uri, "wt")?.use { outputStream ->
                outputStream.write(text.toByteArray())
                true
            } ?: false
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}