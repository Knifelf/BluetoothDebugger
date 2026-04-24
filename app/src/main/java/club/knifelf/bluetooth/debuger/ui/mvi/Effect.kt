package club.knifelf.bluetooth.debuger.ui.mvi

/**
 * Sealed class representing one-time side effects that should be handled by the UI layer.
 * Effects are typically used for navigation, showing toasts, or other single-time events.
 */
sealed class Effect {
    // Navigation Effects
    data class NavigateTo(val screenName: String) : Effect()
    data object NavigateBack : Effect()
    
    // UI Effects
    data class ShowToast(val message: String, val duration: Int = 2000) : Effect()
    data class ShowError(val message: String, val throwable: Throwable? = null) : Effect()
    
    // Dialog Effects
    data class ShowConfirmDialog(
        val title: String,
        val message: String,
        val onConfirm: () -> Unit = {},
        val onCancel: () -> Unit = {}
    ) : Effect()
    
    // Permission Effects
    data class RequestPermission(val permission: String) : Effect()
    data class RequestPermissions(val permissions: List<String>) : Effect()
    
    // Bluetooth Effects
    data object EnableBluetooth : Effect()
    data object RequestLocationPermission : Effect()
    
    // Data Effects
    data class ShareData(val data: String) : Effect()
    data object DataCleared : Effect()
    
    // Loading Effects
    data object ShowLoading : Effect()
    data object HideLoading : Effect()
}
