package com.cointrend.presentation.ui.coindetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cointrend.domain.features.pricealerts.models.PriceAlert
import com.cointrend.presentation.theme.StocksDarkPrimaryText
import com.cointrend.presentation.theme.StocksDarkSecondaryText
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun PriceAlertDialog(
    coinName: String,
    currencyCode: String,
    currentPrice: String,
    existingAlert: PriceAlert?,
    errorMessage: String?,
    showNotificationsDisabledWarning: Boolean,
    onSave: (upperThreshold: String, lowerThreshold: String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit
) {
    // Thresholds of an alert set in another currency are meaningless in the current one, so they are not prefilled.
    val prefill = existingAlert?.takeIf { it.currency.name == currencyCode }
    var upper by remember { mutableStateOf(prefill?.upperThreshold.toInputText()) }
    var lower by remember { mutableStateOf(prefill?.lowerThreshold.toInputText()) }

    val textButtonColors = ButtonDefaults.textButtonColors(contentColor = StocksDarkPrimaryText)
    val textSelectionColors = TextSelectionColors(
        handleColor = StocksDarkPrimaryText,
        backgroundColor = StocksDarkPrimaryText.copy(alpha = 0.4f)
    )

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = StocksDarkPrimaryText,
        unfocusedTextColor = StocksDarkPrimaryText,
        focusedBorderColor = StocksDarkPrimaryText,
        unfocusedBorderColor = StocksDarkSecondaryText,
        focusedLabelColor = StocksDarkPrimaryText,
        unfocusedLabelColor = StocksDarkSecondaryText,
        cursorColor = StocksDarkPrimaryText,
        selectionColors = textSelectionColors
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "$coinName price alert") },
        text = {
            Column {
                Text(
                    text = "Get notified when the price rises above or falls below a value. " +
                            "Prices are checked periodically in the background, so notifications are not instantaneous. " +
                            "Leave a field empty to ignore it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StocksDarkSecondaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (currentPrice.isNotBlank()) {
                    Text(
                        text = "Current price: $currentPrice",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StocksDarkPrimaryText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    value = upper,
                    onValueChange = { upper = it },
                    label = { Text("Rises above ($currencyCode)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors,
                    value = lower,
                    onValueChange = { lower = it },
                    label = { Text("Falls below ($currencyCode)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }

                if (showNotificationsDisabledWarning) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Notifications are disabled for CoinTrend. Enable them in the system settings to receive alerts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(upper, lower) }, colors = textButtonColors) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (existingAlert != null) {
                    TextButton(onClick = onRemove, colors = textButtonColors) { Text("Remove") }
                }
                TextButton(onClick = onDismiss, colors = textButtonColors) { Text("Cancel") }
            }
        }
    )
}

private fun Double?.toInputText(): String {
    if (this == null) return ""

    return DecimalFormat("0.########", DecimalFormatSymbols(Locale.US)).format(this)
}
