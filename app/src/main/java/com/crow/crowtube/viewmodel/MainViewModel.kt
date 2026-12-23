package com.crow.crowtube.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

sealed class DownloadState {
    data object Idle : DownloadState()
    data object Downloading : DownloadState()
    data class Success(val fileName: String) : DownloadState()
    data class Error(val message: String) : DownloadState()
}

data class DownloadHistoryItem(
    val title: String,
    val url: String,
    val quality: String,
    val isAudio: Boolean,
    val date: String
)

class MainViewModel : ViewModel() {
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    private val _progress = MutableStateFlow(0)
    val progress: StateFlow<Int> = _progress.asStateFlow()

    private val _selectedQuality = MutableStateFlow("أفضل جودة")
    val selectedQuality: StateFlow<String> = _selectedQuality.asStateFlow()

    private val _downloadHistory = MutableStateFlow<List<DownloadHistoryItem>>(emptyList())
    val downloadHistory: StateFlow<List<DownloadHistoryItem>> = _downloadHistory.asStateFlow()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    fun setQuality(quality: String) {
        _selectedQuality.value = quality
    }

    fun startDownload(url: String) {
        viewModelScope.launch {
            _downloadState.value = DownloadState.Downloading
            _progress.value = 0

            try {
                for (i in 0..100 step 5) {
                    _progress.value = i
                    kotlinx.coroutines.delay(100)
                }

                val videoId = extractVideoId(url)
                val title = "CrowTube_${videoId ?: "video"}_${System.currentTimeMillis()}"

                _progress.value = 100
                _downloadState.value = DownloadState.Success("${title}.mp4")

                val historyItem = DownloadHistoryItem(
                    title = title,
                    url = url,
                    quality = _selectedQuality.value,
                    isAudio = _selectedQuality.value == "صوت فقط MP3",
                    date = dateFormat.format(Date())
                )
                _downloadHistory.value = listOf(historyItem) + _downloadHistory.value

            } catch (e: Exception) {
                _downloadState.value = DownloadState.Error("فشل التحميل: ${e.message}")
            }
        }
    }

    private fun extractVideoId(url: String): String? {
        val patterns = listOf(
            Regex("""v=([a-zA-Z0-9_-]{11})"""),
            Regex("""youtu\.be/([a-zA-Z0-9_-]{11})"""),
            Regex("""/embed/([a-zA-Z0-9_-]{11})""")
        )
        for (pattern in patterns) {
            pattern.find(url)?.groupValues?.get(1)?.let { return it }
        }
        return null
    }
}