package com.example.texteditor.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.texteditor.R
import com.example.texteditor.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val text by viewModel.text.collectAsState()
    val fileName by viewModel.fileName.collectAsState()

    val openLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { viewModel.openFile(it) }
    }

    val saveAsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        uri?.let { viewModel.saveFileAs(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = fileName ?: stringResource(id = R.string.app_name))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { openLauncher.launch(arrayOf("text/plain")) }) {
                        Icon(
                            Icons.Default.FolderOpen,
                            contentDescription = stringResource(id = R.string.action_open)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (fileName != null) {
                                viewModel.quickSave()
                            } else {
                                saveAsLauncher.launch("document.txt")
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Save,
                            contentDescription = stringResource(id = R.string.action_save)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { viewModel.onTextChanged(it) },
                modifier = Modifier.fillMaxSize(),
                label = { Text(stringResource(id = R.string.label_file_content)) },
                placeholder = { Text(stringResource(id = R.string.hint_enter_text)) },
                textStyle = MaterialTheme.typography.bodyLarge
            )
        }
    }
}