package com.example.texteditor

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.texteditor.ui.screen.MainScreen
import com.example.texteditor.ui.theme.TextEditorTheme
import com.example.texteditor.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TextEditorTheme {
                MainScreen(viewModel = viewModel)
            }
        }

        // Обработка файла, переданного из другого приложения
        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let { uri ->
                viewModel.openFile(uri)
            }
        }
    }
}