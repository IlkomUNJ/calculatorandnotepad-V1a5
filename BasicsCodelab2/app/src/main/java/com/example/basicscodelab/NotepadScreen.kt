package com.example.basicscodelab

import android.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.basicscodelab.ui.theme.BasicsCodelabTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.modifier.ModifierLocalProvider
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.text.TextStyle
import android.R.attr.text
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.material.icons.filled.FormatBold // Added import
import androidx.compose.material.icons.filled.FormatItalic // Added import
import androidx.compose.runtime.LaunchedEffect

@OptIn(ExperimentalMaterial3Api::class)
object NotepadScreen {
    @Composable
    fun SetupLayout(navController: NavController) {

        val viewModel = remember { NotepadViewModel() }
        val state by viewModel.state.collectAsState()
        val clipboardManager = LocalClipboardManager.current
        val context = LocalContext.current

        LaunchedEffect(Unit) {
            viewModel.loadContent(context)
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.White
        ) {
            Box(modifier = Modifier.fillMaxSize()){
                Scaffold(
                    topBar = {
                        TopAppBar(
                            colors = topAppBarColors(
                                containerColor = Color(0xFF1E88E5),
                                titleContentColor = Color.White,
                            ),
                            title = { Text("Notepad") },
                            actions = {
                                BackButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .padding(8.dp)
                                )
                            }
                        )
                    },
                    bottomBar = {
                        BottomAppBar (
                            containerColor = Color(0xFF1E88E5),
                            actions = {
                                IconButton(onClick = {
                                    viewModel.onNewNoteClicked()
                                    viewModel.onSaveClicked(context)
                                }) {
                                    Icon(
                                        Icons.Filled.CreateNewFolder,
                                        contentDescription = "New Note",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.onSaveClicked(context)
                                }) {
                                    Icon(
                                        Icons.Filled.Save,
                                        contentDescription = "Save",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    val cutText = viewModel.performCut()
                                    clipboardManager.setText(AnnotatedString(cutText))
                                }) {
                                    Icon(
                                        Icons.Filled.ContentCut,
                                        contentDescription = "Cut",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    val selectedText = viewModel.getSelectedText()
                                    clipboardManager.setText(AnnotatedString(selectedText))
                                }) {
                                    Icon(
                                        Icons.Filled.ContentCopy,
                                        contentDescription = "Copy",
                                        tint = Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    val clipboardText = clipboardManager.getText()?.text ?: ""
                                    viewModel.performPaste(clipboardText)
                                }) {
                                    Icon(
                                        Icons.Filled.ContentPaste,
                                        contentDescription = "Paste",
                                        tint = Color.White
                                    )
                                }
                                // Ubah pemanggilan state lokal menjadi ViewModel function
                                IconButton(onClick = {
                                    viewModel.onToggleFontSizeInput()
                                }) {
                                    Icon(
                                        Icons.Filled.FormatSize,
                                        contentDescription = "Font Size",
                                        tint = if (state.showFontSizeInput) Color(0xFFFFEB3B) else Color.White // Tambahkan indikasi aktif
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.onBoldToggled()
                                }) {
                                    Icon(
                                        Icons.Filled.FormatBold,
                                        contentDescription = "Toggle Bold",
                                        tint = if (state.isBold) Color(0xFFFFEB3B) else Color.White
                                    )
                                }
                                IconButton(onClick = {
                                    viewModel.onItalicToggled()
                                }) {
                                    Icon(
                                        Icons.Filled.FormatItalic,
                                        contentDescription = "Toggle Italic",
                                        tint = if (state.isItalic) Color(0xFFFFEB3B) else Color.White
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Column (modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .padding(0.dp) ) {
                        // Gunakan state.showFontSizeInput dari ViewModel
                        if (state.showFontSizeInput) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFE3F2FD)) // Warna latar biru muda
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedTextField(
                                    // Gunakan state.fontSizeInputText
                                    value = state.fontSizeInputText,
                                    // Panggil fungsi ViewModel untuk onValueChange
                                    onValueChange = { newValue ->
                                        viewModel.onFontSizeInputTextChanged(newValue)
                                    },
                                    label = { Text("Ukuran Font (8-40)") },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    textStyle = TextStyle(color = Color.Black),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF1E88E5),
                                        unfocusedBorderColor = Color.Gray,
                                        // Tambahkan indikasi error
                                        errorBorderColor = if (!state.isFontSizeInputValid && state.fontSizeInputText.isNotEmpty()) Color.Red else Color.Gray
                                    )
                                )

                                Button(
                                    // Panggil fungsi ViewModel untuk Apply
                                    onClick = {
                                        viewModel.onApplyFontSize()
                                    },
                                    // Nonaktifkan tombol jika input tidak valid atau kosong
                                    enabled = state.isFontSizeInputValid && state.fontSizeInputText.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50), // Hijau
                                        contentColor = Color.White,
                                        disabledContainerColor = Color.Gray
                                    ),
                                    modifier = Modifier.height(56.dp) // Sesuaikan tinggi dengan TextField
                                ) {
                                    Text("Apply")
                                }
                            }
                        }

                        // --- Font Family Dropdown Menu Section (REMOVED) ---
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.dp)
                        ) {}

                        TextField(
                            value = state.textState,
                            onValueChange = {
                                viewModel.onTextChanged(it)
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            textStyle = TextStyle(
                                color = Color.Black,
                                // Menerapkan ukuran font dari state
                                fontSize = state.fontSize.sp,
                                // Menerapkan Bold/Normal berdasarkan state
                                fontWeight = if (state.isBold) FontWeight.Bold else FontWeight.Normal,
                                // Menerapkan Italic/Normal berdasarkan state
                                fontStyle = if (state.isItalic) FontStyle.Italic else FontStyle.Normal
                            ),
                            modifier = Modifier.fillMaxWidth().fillMaxSize() // Use fillMaxSize for text area
                        )
                    }
                }

            }
        }
    }
}

@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedButton(
        onClick = onClick,
        modifier = modifier
            .width(60.dp)
            .height(36.dp),
        shape = RectangleShape,
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = Color.Black,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = "Back", color = Color.White)
    }
}


@Preview(showBackground = true, name = "Notepad Screen Preview")
@Composable
fun NotepadScreenPreview() {
    // NavController palsu diperlukan karena SetupLayout membutuhkannya
    // Gunakan rememberNavController() atau dummy NavController
    val dummyNavController = rememberNavController()

    BasicsCodelabTheme {
        // Panggil fungsi Composable utama Anda di sini
        NotepadScreen.SetupLayout(navController = dummyNavController)
    }
}