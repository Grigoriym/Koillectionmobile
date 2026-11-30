package com.grappim.koillectionmobile.core.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.grappim.koillectionmobile.strings.RString
import com.grappim.koillectionmobile.strings.generated.resources.lost_create_new
import com.grappim.koillectionmobile.strings.generated.resources.lost_create_text
import com.grappim.koillectionmobile.strings.generated.resources.lost_create_title
import com.grappim.koillectionmobile.strings.generated.resources.lost_create_use
import org.jetbrains.compose.resources.stringResource

/**
 * The question of a retry after a create whose answer was lost (M14.18): an object named [name]
 * is on the server, and it may be the one the failed save made. Shown while [name] is set.
 */
@Composable
fun LostCreateDialog(name: String?, onUse: () -> Unit, onCreateNew: () -> Unit, onDismiss: () -> Unit) {
    if (name == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(RString.lost_create_title)) },
        text = { Text(stringResource(RString.lost_create_text, name)) },
        confirmButton = { TextButton(onClick = onUse) { Text(stringResource(RString.lost_create_use)) } },
        dismissButton = { TextButton(onClick = onCreateNew) { Text(stringResource(RString.lost_create_new)) } }
    )
}
