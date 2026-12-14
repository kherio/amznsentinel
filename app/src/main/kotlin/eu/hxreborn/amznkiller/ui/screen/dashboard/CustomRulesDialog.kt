package eu.hxreborn.amznkiller.ui.screen.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import eu.hxreborn.amznkiller.R
import eu.hxreborn.amznkiller.selectors.SelectorSanitizer
import android.R as AndroidR

/** The lines of [text] that are meant as rules, comments and blanks left out. */
internal fun ruleLines(text: String): List<String> = text.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("!") }

@Composable
internal fun CustomRulesDialog(
    currentRules: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(currentRules) }
    val lines = ruleLines(text)
    val ignored = lines - SelectorSanitizer.sanitize(lines.asSequence()).toSet()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.custom_rules_title)) },
        text = {
            Column {
                Text(stringResource(R.string.custom_rules_help))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5,
                    maxLines = 10,
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    placeholder = { Text("#some_ad_feature_div") },
                    isError = ignored.isNotEmpty(),
                    supportingText =
                        if (ignored.isEmpty()) {
                            null
                        } else {
                            { Text(stringResource(R.string.custom_rules_ignored, ignored.joinToString("\n"))) }
                        },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(text.trim()) }) {
                Text(stringResource(R.string.settings_selector_url_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(AndroidR.string.cancel)) }
        },
    )
}
