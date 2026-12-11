package com.ngntd.dynamicisland

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.ngntd.dynamicisland.ui.theme.Typography as AppTypography
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

class IslandOverlayHost(
    private val service: AccessibilityService,
    private val windowManager: WindowManager,
    private val stateFlow: StateFlow<IslandState> = IslandController.state,
    private val onEvent: (IslandEvent) -> Unit = IslandController::onEvent
) {
    private lateinit var composeView: ComposeView
    private lateinit var lifecycleOwner: MyLifecycleOwner
    private var params: WindowManager.LayoutParams? = null
    private var idleHideJob: Job? = null
    private val overlayVisibility = MutableStateFlow(false)

    fun show() {
        IslandController.init(service.applicationContext)
        overlayVisibility.value = true
        val savedPosition = IslandController.position.value
        params = createParams(savedPosition.x, savedPosition.y)

        lifecycleOwner = MyLifecycleOwner().apply {
            performRestore(null)
            handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        }

        composeView = ComposeView(service).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setContent {
                MaterialTheme(typography = AppTypography) {
                    DynamicIslandUI(stateFlow, overlayVisibility, onEvent)
                }
            }
        }

        windowManager.addView(composeView, params)
        lifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    @OptIn(FlowPreview::class)
    fun observe(scope: CoroutineScope) {
        scope.launch {
            stateFlow
                .debounce(16L)
                .collectLatest { state ->
                    updateLayoutForState(state, scope)
                }
        }
    }

    fun remove() {
        overlayVisibility.value = false
        idleHideJob?.cancel()
        idleHideJob = null
        if (::composeView.isInitialized && composeView.isAttachedToWindow) {
            windowManager.removeView(composeView)
        }
    }

    private fun updateLayoutForState(state: IslandState, scope: CoroutineScope) {
        val currentParams = params ?: return
        if (!::composeView.isInitialized || !composeView.isAttachedToWindow) return

        when (IslandOverlayVisibilityPolicy.modeFor(state, IslandController.config.value.alwaysShowPill)) {
            IslandOverlayVisibilityMode.DelayThenHide -> {
                overlayVisibility.value = true
                val position = IslandController.position.value
                currentParams.width = WindowManager.LayoutParams.WRAP_CONTENT
                currentParams.height = WindowManager.LayoutParams.WRAP_CONTENT
                currentParams.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                currentParams.alpha = 1f
                currentParams.x = position.x
                currentParams.y = position.y
                currentParams.flags = currentParams.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                windowManager.updateViewLayout(composeView, currentParams)
                scheduleIdleHide(scope)
                return
            }
            IslandOverlayVisibilityMode.FullScreen -> {
                overlayVisibility.value = true
                idleHideJob?.cancel()
                idleHideJob = null
                currentParams.width = WindowManager.LayoutParams.MATCH_PARENT
                currentParams.height = WindowManager.LayoutParams.MATCH_PARENT
                currentParams.gravity = Gravity.CENTER
                currentParams.alpha = 1f
                currentParams.x = 0
                currentParams.y = 0
                currentParams.flags = currentParams.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            }
            IslandOverlayVisibilityMode.VisibleAtPosition -> {
                overlayVisibility.value = true
                idleHideJob?.cancel()
                idleHideJob = null
                val position = IslandController.position.value
                currentParams.width = WindowManager.LayoutParams.WRAP_CONTENT
                currentParams.height = WindowManager.LayoutParams.WRAP_CONTENT
                currentParams.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                currentParams.alpha = 1f
                currentParams.x = position.x
                currentParams.y = position.y
                currentParams.flags = currentParams.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            }
        }

        windowManager.updateViewLayout(composeView, currentParams)
    }

    private fun scheduleIdleHide(scope: CoroutineScope) {
        idleHideJob?.cancel()
        idleHideJob = scope.launch {
            delay(IslandOverlayVisibilityPolicy.IDLE_HIDE_ANIMATION_DELAY_MS)

            val latestParams = params ?: return@launch
            val latestConfig = IslandController.config.value
            val shouldHide = stateFlow.value is IslandState.Idle && !latestConfig.alwaysShowPill
            if (!shouldHide || !::composeView.isInitialized || !composeView.isAttachedToWindow) return@launch

            latestParams.width = 0
            latestParams.height = 0
            latestParams.alpha = 0f
            latestParams.flags = latestParams.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            windowManager.updateViewLayout(composeView, latestParams)
            overlayVisibility.value = false
        }
    }

    private fun createParams(x: Int, y: Int): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            this.x = x
            this.y = y
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
}
