package com.example.basicscodelab

import androidx.compose.ui.text.input.TextFieldValue

data class NotepadState(
    val textState: TextFieldValue = TextFieldValue(""),
    val textInput: String = "",
    val fontSize: Float = 16f,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val showFontSizeInput: Boolean = false, // State untuk visibilitas input
    val fontSizeInputText: String = "16", // State untuk nilai input text
    val isFontSizeInputValid: Boolean = true // State untuk validasi
)