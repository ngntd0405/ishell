package com.ngntd.dynamicisland

import android.content.ClipboardManager
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal data class IslandClipboardMonitorState(
    val lastClipText: String = "",
    val isFirstRun: Boolean = true
)

internal object IslandClipboardEventReducer {
    private val webUrlRegex = Regex("^(https?://)?([\\w-]+\\.)+[\\w-]{2,}(:\\d+)?(/\\S*)?$", RegexOption.IGNORE_CASE)

    fun reduce(
        text: String,
        state: IslandClipboardMonitorState
    ): Pair<IslandClipboardMonitorState, IslandEvent.OnClipboardChanged?> {
        if (text.isBlank() || text == state.lastClipText) return state to null

        if (state.isFirstRun) {
            return state.copy(lastClipText = text, isFirstRun = false) to null
        }

        val type = classify(text)
        return state.copy(lastClipText = text) to IslandEvent.OnClipboardChanged(text, type)
    }

    fun classify(text: String): ClipType {
        return when {
            webUrlRegex.matches(text) -> ClipType.LINK
            text.replace(" ", "").replace("-", "").replace(".", "")
                .all { it.isDigit() || it == '+' } && text.length > 8 -> ClipType.PHONE
            else -> ClipType.TEXT
        }
    }
}

internal class IslandClipboardMonitor(
    context: Context,
    private val monitorContext: IslandMonitorContext = IslandMonitorContext.android()
) : IslandMonitor {
    private val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var state = IslandClipboardMonitorState()

    private val listener = ClipboardManager.OnPrimaryClipChangedListener {
        scope.launch {
            delay(200)
            checkClipboard()
        }
    }

    override fun start() {
        clipboardManager.addPrimaryClipChangedListener(listener)
    }

    override fun stop() {
        try {
            clipboardManager.removePrimaryClipChangedListener(listener)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Clipboard monitor stop failed: ${e.message}", e)
        } finally {
            scope.cancel()
        }
    }

    fun resetLastClip() {
        state = state.copy(lastClipText = "")
    }

    private fun checkClipboard() {
        try {
            if (!clipboardManager.hasPrimaryClip()) return

            val clipData = clipboardManager.primaryClip ?: return
            if (clipData.itemCount <= 0) return

            val text = clipData.getItemAt(0).text?.toString() ?: ""
            val (nextState, event) = IslandClipboardEventReducer.reduce(text, state)
            state = nextState
            if (event != null) monitorContext.dispatchEvent(event)
        } catch (e: Exception) {
            monitorContext.logger.error("DI_ERROR", "Clipboard check failed: ${e.message}", e)
        }
    }
}
