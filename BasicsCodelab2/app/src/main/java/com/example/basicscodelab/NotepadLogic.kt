package com.example.basicscodelab
import android.content.Context
import android.util.Log
import androidx.compose.ui.text.input.TextFieldValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.R.attr.text
import androidx.compose.ui.text.TextRange
import java.io.File
import kotlin.math.roundToInt

class NotepadViewModel{
    private val FILENAME = "notepad_content.txt"
    private val TAG = "NotepadViewModel"
    // Menggunakan NotepadState yang diperbarui
    private val _state = MutableStateFlow(NotepadState())
    val state = _state.asStateFlow()

    fun onNewNoteClicked() {
        _state.update {
            it.copy(textState = TextFieldValue(""))
        }
        Log.d(TAG, "New note created (text state cleared). Need to call save from UI.")
    }

    fun onTextChanged(newValue: TextFieldValue){
        _state.update { it.copy(textState = newValue) }
    }

    fun onBoldToggled() {
        _state.update { it.copy(isBold = !it.isBold) }
    }

    fun onItalicToggled() {
        _state.update { it.copy(isItalic = !it.isItalic) }
    }


    fun getSelectedText(): String {
        val textValue = _state.value.textState
        val selection = textValue.selection
        return if (selection.collapsed) {
            ""
        } else {
            textValue.text.substring(selection.start, selection.end)
        }
    }

    fun performCut(): String {
        val textValue = _state.value.textState
        val selection = textValue.selection
        if (selection.collapsed) return ""

        val selectedText = textValue.text.substring(selection.start, selection.end)

        // Buat teks baru tanpa teks terseleksi
        val newText = textValue.text.removeRange(selection.start, selection.end)

        // Update state: pindahkan kursor ke awal seleksi
        _state.update {
            it.copy(textState = TextFieldValue(
                text = newText,
                // ✨ PERBAIKAN: Gunakan TextRange(offset)
                // Ini membuat TextRange baru di mana start = end = selection.start, sehingga kursor 'collapsed'.
                selection = TextRange(selection.start)
            ))
        }
        return selectedText
    }

    fun performPaste(clipboardText: String) {
        val textValue = _state.value.textState
        val selection = textValue.selection

        // Dapatkan teks sebelum dan sesudah seleksi/kursor
        val before = textValue.text.substring(0, selection.min)
        val after = textValue.text.substring(selection.max, textValue.text.length)

        // Gabungkan
        val newText = before + clipboardText + after

        // Atur posisi kursor baru (setelah teks yang dipaste)
        val newCursorPosition = selection.min + clipboardText.length

        // Update state
        _state.update {
            it.copy(textState = TextFieldValue(
                text = newText,
                selection = TextRange(newCursorPosition)
            ))
        }
    }

    // --- Logic baru untuk Font Size Input ---

    fun onToggleFontSizeInput() {
        _state.update {
            val isCurrentlyVisible = it.showFontSizeInput
            // Saat menutup, pastikan input text direset ke ukuran font saat ini (valid)
            // Saat membuka, pastikan input text diatur ke ukuran font saat ini
            val newText = if (isCurrentlyVisible) it.fontSize.roundToInt().toString() else it.fontSize.roundToInt().toString()
            it.copy(
                showFontSizeInput = !isCurrentlyVisible,
                fontSizeInputText = newText,
                isFontSizeInputValid = true // Reset validasi saat toggle
            )
        }
    }

    fun onFontSizeInputTextChanged(newValue: String) {
        // Hanya izinkan input numerik
        if (newValue.all { it.isDigit() } || newValue.isEmpty()) {
            val isValid = newValue.toIntOrNull()?.let { size ->
                size >= 8 && size <= 40
            } ?: (newValue.isEmpty() || newValue == "0") // Anggap 0/kosong tidak valid, kecuali kita mau membiarkan kosong

            _state.update {
                it.copy(
                    fontSizeInputText = newValue,
                    // Tetapkan validitas: harus berupa angka dalam rentang, atau jika kosong
                    isFontSizeInputValid = newValue.isEmpty() || (newValue.toIntOrNull()?.let { size ->
                        size >= 8 && size <= 40
                    } ?: false)
                )
            }
        }
    }

    fun onApplyFontSize() {
        val newSize = _state.value.fontSizeInputText.toFloatOrNull()
        val isValidRange = newSize != null && newSize >= 8f && newSize <= 40f

        if (isValidRange) {
            _state.update {
                it.copy(
                    fontSize = newSize!!, // Aman karena sudah divalidasi
                    showFontSizeInput = false, // Tutup setelah apply
                    isFontSizeInputValid = true // Pastikan valid
                )
            }
        } else {
            // Opsional: Atur ulang input ke nilai saat ini jika tidak valid dan tutup
            _state.update {
                it.copy(
                    fontSizeInputText = it.fontSize.roundToInt().toString(),
                    isFontSizeInputValid = false // Tandai sebagai tidak valid
                )
            }
        }
    }

    /**
     * Menyimpan konten notepad ke file di penyimpanan internal aplikasi.
     * @param context Context aplikasi untuk mengakses sistem file.
     * @param fileName Nama file untuk menyimpan teks.
     */
    fun onSaveClicked(context: Context, fileName: String = "notepad_content.txt") {
        val textToSave = _state.value.textState.text
        try {
            // Membuat objek File di direktori file internal
            val file = File(context.filesDir, fileName)
            // Menulis teks ke file
            file.writeText(textToSave)
            // Anda dapat menambahkan logika logging atau Toast di sini jika diperlukan
            println("Text saved successfully to: ${file.absolutePath}")
        } catch (e: Exception) {
            // Menangani kesalahan I/O
            e.printStackTrace()
            println("Error saving file: ${e.message}")
        }
    }

    /**
     * Memuat konten notepad dari file di penyimpanan internal aplikasi.
     * Ini juga berguna saat aplikasi pertama kali dimuat.
     * @param context Context aplikasi untuk mengakses sistem file.
     * @param fileName Nama file untuk memuat teks.
     */
    fun loadContent(context: Context, fileName: String = "notepad_content.txt") {
        try {
            val file = File(context.filesDir, FILENAME)
            if (file.exists()) {
                val loadedText = file.readText()
                _state.update { it.copy(textState = TextFieldValue(loadedText)) }
                println("Text loaded successfully.")
            } else {
                println("File not found, starting with empty content.")
            }
        } catch (e: Exception) {
            e.printStackTrace()
            println("Error loading file: ${e.message}")
        }
    }
}