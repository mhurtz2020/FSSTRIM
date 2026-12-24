package com.draco.mfstrim.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.draco.mfstrim.R

@Composable
fun PermissionSection(
    requestingRoot: Boolean,
    onGrantWithRoot: () -> Unit,
    onMessage: (Int) -> Unit,
) {
    val context = LocalContext.current
    val command = stringResource(R.string.permission_command, context.packageName)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = stringResource(R.string.permission_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(stringResource(R.string.permission_message))
        Card(modifier = Modifier.fillMaxWidth()) {
            SelectionContainer {
                Text(
                    text = command,
                    modifier = Modifier.padding(16.dp),
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
        Button(
            onClick = {
                copyToClipboard(context, command)
                // Android 13 and later show their own confirmation.
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) onMessage(R.string.copied)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.copy_command))
        }
        OutlinedButton(
            onClick = onGrantWithRoot,
            enabled = !requestingRoot,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.grant_root))
        }
        Text(
            text = stringResource(R.string.permission_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.permission_waiting),
            style = MaterialTheme.typography.labelMedium,
        )
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("ADB command", text))
}
