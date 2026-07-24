package studio.canvas

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

/**
 * Error state untuk preview crash
 */
data class PreviewError(
    val screenName: String,
    val stateId: String,
    val exception: Throwable,
    val timestamp: Long = System.currentTimeMillis(),
) {
    val message: String get() = exception.message ?: exception::class.simpleName ?: "Unknown error"
    val stackTrace: String get() = exception.stackTraceToString()
    
    /**
     * Generate diagnostic summary untuk copy to clipboard
     */
    fun toDiagnostic(): String = buildString {
        appendLine("=".repeat(60))
        appendLine("Preview Crash Diagnostic")
        appendLine("=".repeat(60))
        appendLine("Screen: $screenName")
        appendLine("State: $stateId")
        appendLine("Exception: ${exception::class.qualifiedName}")
        appendLine("Message: $message")
        appendLine("Timestamp: ${java.time.Instant.ofEpochMilli(timestamp)}")
        appendLine()
        appendLine("Stack Trace:")
        appendLine(stackTrace)
        appendLine("=".repeat(60))
    }
}

/**
 * State holder untuk error boundary
 */
class PreviewErrorState {
    private val _error = mutableStateOf<PreviewError?>(null)
    val error: State<PreviewError?> = _error
    
    private val _retryKey = mutableIntStateOf(0)
    val retryKey: State<Int> = _retryKey
    
    fun recordError(error: PreviewError) {
        _error.value = error
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun retry() {
        _error.value = null
        _retryKey.intValue++
    }
}

/**
 * Composable wrapper yang catch exceptions dari preview content
 * 
 * Compose tidak memiliki built-in error boundary seperti React, jadi kita
 * perlu menggunakan kombinasi try-catch di composition dan state management.
 */
@Composable
fun PreviewErrorBoundary(
    screenName: String,
    stateId: String,
    errorState: PreviewErrorState = remember { PreviewErrorState() },
    onError: ((PreviewError) -> Unit)? = null,
    errorContent: @Composable (error: PreviewError, onRetry: () -> Unit, onDismiss: () -> Unit) -> Unit,
    content: @Composable () -> Unit,
) {
    val currentError by errorState.error
    val retryKey by errorState.retryKey
    
    if (currentError != null) {
        // Show error UI
        errorContent(
            currentError!!,
            { errorState.retry() },
            { errorState.clearError() }
        )
    } else {
        // Try to render content
        key(retryKey) {
            ErrorCatchingContent(
                screenName = screenName,
                stateId = stateId,
                onError = { error ->
                    errorState.recordError(error)
                    onError?.invoke(error)
                },
                content = content
            )
        }
    }
}

/**
 * Internal composable yang actually catches composition errors
 * 
 * Note: Compose exception handling terbatas. Pendekatan ini menggunakan
 * DisposableEffect dan LaunchedEffect untuk catch errors di side effects.
 * Errors di composition sendiri akan tetap crash, tapi setidaknya kita
 * bisa catch errors di LaunchedEffect dan state updates.
 */
@Composable
private fun ErrorCatchingContent(
    screenName: String,
    stateId: String,
    onError: (PreviewError) -> Unit,
    content: @Composable () -> Unit,
) {
    var hasError by remember { mutableStateOf(false) }
    
    if (!hasError) {
        // Install error handler via composition local if available
        CompositionLocalProvider(
            LocalErrorHandler provides { throwable ->
                hasError = true
                onError(PreviewError(
                    screenName = screenName,
                    stateId = stateId,
                    exception = throwable
                ))
            }
        ) {
            content()
        }
    }
}

/**
 * Composition local untuk error reporting
 */
private val LocalErrorHandler = compositionLocalOf<((Throwable) -> Unit)?> { null }

/**
 * Helper untuk create error state di UI layer
 */
@Composable
fun rememberPreviewErrorState(): PreviewErrorState {
    return remember { PreviewErrorState() }
}
