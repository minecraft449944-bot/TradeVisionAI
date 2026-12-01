package com.tradevision.ai.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tradevision.ai.TradeVisionApplication
import com.tradevision.ai.image.ImageProcessor
import com.tradevision.ai.util.readClipboardImageUri
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface HomeEvent {
    data class OpenAnalysis(val imageId: String) : HomeEvent
}

/** Handles gallery, camera, clipboard and system share-intent image sources. */
class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as TradeVisionApplication).container

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        // Images shared while the app was closed are waiting in the conflated channel.
        viewModelScope.launch {
            container.incomingImages.receiveAsFlow().collect { uri -> processUri(uri) }
        }
    }

    fun processUri(uri: Uri, fromCamera: Boolean = false) {
        viewModelScope.launch {
            val bitmap = if (fromCamera) {
                val path = container.imageStore.pathFromCameraUri(uri)
                if (path == null) {
                    _messages.trySend("Camera image could not be read.")
                    return@launch
                }
                ImageProcessor.decodePreview(path, maxDimension = 2400)
            } else {
                ImageProcessor.decodeSource(getApplication(), uri)
            }

            if (bitmap == null) {
                _messages.trySend("That image could not be opened. Try a different screenshot.")
                return@launch
            }

            val imageId = container.imageStore.save(bitmap)
            bitmap.recycle()
            _events.trySend(HomeEvent.OpenAnalysis(imageId))
        }
    }

    fun processClipboard() {
        val uri = getApplication<Application>().readClipboardImageUri()
        if (uri == null) {
            _messages.trySend("No image in clipboard. Share a chart from your trading app, or upload one.")
        } else {
            processUri(uri)
        }
    }

    fun prepareCameraUri(): Uri = container.imageStore.newCameraUri()

    fun notify(message: String) = _messages.trySend(message)
}
