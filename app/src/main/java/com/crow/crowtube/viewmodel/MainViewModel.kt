package com.crow.crowtube.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class DownloadItem(
    val id: String = "",
    val url: String = "",
    val title: String = "",
    val progress: Float = 0f,
    val status: DownloadStatus = DownloadStatus.IDLE,
    val filePath: String = ""
)

enum class DownloadStatus {
    IDLE, DOWNLOADING, COMPLETED, FAILED
}

class MainViewModel : ViewModel() {
    private val _downloads = MutableStateFlow<List<DownloadItem>>(emptyList())
    val downloads: StateFlow<List<DownloadItem>> = _downloads.asStateFlow()

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun updateUrl(url: String) {
        _urlInput.value = url
        _errorMessage.value = null
    }

    fun startDownload(url: String, outputDir: File) {
        if (url.isBlank()) {
            _errorMessage.value = "الرجاء إدخال رابط الفيديو"
            return
        }

        val downloadId = System.currentTimeMillis().toString()
        val item = DownloadItem(
            id = downloadId,
            url = url,
            title = "فيديو ${downloadId.takeLast(4)}",
            status = DownloadStatus.IDLE
        )

        _downloads.value = _downloads.value + item
        _isLoading.value = true

        viewModelScope.launch {
            try {
                updateDownloadStatus(downloadId, DownloadStatus.DOWNLOADING)

                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    throw Exception("فشل الاتصال: ${response.code}")
                }

                val body = response.body ?: throw Exception("محتوى فارغ")
                val fileName = "crowtube_${downloadId.takeLast(6)}.mp4"
                val file = File(outputDir, fileName)

                body.byteStream().use { input ->
                    FileOutputStream(file).use { output ->
                        val buffer = ByteArray(8192)
                        var bytesRead: Int
                        val totalBytes = body.contentLength()
                        var downloadedBytes = 0L

                        while (input.read(buffer).also { bytesRead = it } != -1) {
                            output.write(buffer, 0, bytesRead)
                            downloadedBytes += bytesRead
                            if (totalBytes > 0) {
                                val progress = downloadedBytes.toFloat() / totalBytes
                                updateDownloadProgress(downloadId, progress)
                            }
                        }
                    }
                }

                updateDownloadStatus(downloadId, DownloadStatus.COMPLETED, file.absolutePath)
            } catch (e: Exception) {
                updateDownloadStatus(downloadId, DownloadStatus.FAILED)
                _errorMessage.value = "خطأ: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearHistory() {
        _downloads.value = emptyList()
    }

    private fun updateDownloadStatus(id: String, status: DownloadStatus, filePath: String = "") {
        _downloads.value = _downloads.value.map {
            if (it.id == id) it.copy(status = status, filePath = filePath) else it
        }
    }

    private fun updateDownloadProgress(id: String, progress: Float) {
        _downloads.value = _downloads.value.map {
            if (it.id == id) it.copy(progress = progress) else it
        }
    }
}