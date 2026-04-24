package club.knifelf.bluetooth.debuger.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class ErrorDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun errorDialog_displays_error_message() {
        val testError = BleError(
            type = ErrorType.ConnectionFailed,
            message = "Failed to connect to device",
            recoveryAction = "Check device is powered on",
            retryable = true
        )

        composeTestRule.setContent {
            ErrorDialog(
                error = testError,
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithText("Failed to connect to device").assertExists()
    }

    @Test
    fun errorDialog_shows_retry_button_when_retryable() {
        var retryClicked = false
        val testError = BleError(
            type = ErrorType.TimeoutError,
            message = "Operation timed out",
            retryable = true
        )

        composeTestRule.setContent {
            ErrorDialog(
                error = testError,
                onDismiss = {},
                onRetry = { retryClicked = true }
            )
        }

        composeTestRule.onNodeWithText("Retry").performClick()
        assert(retryClicked)
    }

    @Test
    fun errorDialog_shows_dismiss_button() {
        var dismissCalled = false
        val testError = BleError(
            type = ErrorType.UnknownError,
            message = "An error occurred"
        )

        composeTestRule.setContent {
            ErrorDialog(
                error = testError,
                onDismiss = { dismissCalled = true }
            )
        }

        composeTestRule.onNodeWithText("Dismiss").performClick()
        assert(dismissCalled)
    }

    @Test
    fun errorBanner_displays_error_message() {
        val testError = BleError(
            type = ErrorType.WriteFailed,
            message = "Failed to write value"
        )

        composeTestRule.setContent {
            ErrorBanner(
                error = testError,
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithText("Failed to write value").assertExists()
    }

    @Test
    fun errorBanner_shows_recovery_action_when_provided() {
        val testError = BleError(
            type = ErrorType.ReadFailed,
            message = "Failed to read characteristic",
            recoveryAction = "Try reconnecting to device"
        )

        composeTestRule.setContent {
            ErrorBanner(
                error = testError,
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithText("Try reconnecting to device").assertExists()
    }

    @Test
    fun errorDialog_permission_denied_not_retryable() {
        val testError = BleError(
            type = ErrorType.PermissionDenied,
            message = "Location permission required",
            retryable = false
        )

        composeTestRule.setContent {
            ErrorDialog(
                error = testError,
                onDismiss = {}
            )
        }

        // Should not show retry button
        composeTestRule.onNodeWithText("Retry").assertDoesNotExist()
    }
}
