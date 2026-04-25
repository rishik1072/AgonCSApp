package com.agon.app.presentation.terminal

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.agon.app.data.terminal.TerminalCommandProcessor
import com.agon.app.data.terminal.TerminalLine
import com.agon.app.presentation.theme.HackerBackground
import com.agon.app.presentation.theme.HackerPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalScreen() {
    val ctx = LocalContext.current
    val processor = remember { TerminalCommandProcessor(ctx) }
    var input by remember { mutableStateOf("") }
    val lines = remember { mutableStateListOf<TerminalLine>() }
    val scope = rememberCoroutineScope()
    val hasLoc = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val hasWifi = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_WIFI_STATE) ==
        PackageManager.PERMISSION_GRANTED
    val t = rememberInfiniteTransition(label = "c")
    val alpha by t.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(450),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "blink",
    )
    val prompt = "user@agon:~# "

    fun submit() {
        val cmd = input.trim()
        if (cmd.isEmpty()) return
        lines.add(TerminalLine("$prompt$cmd", isMeta = true))
        input = ""
        scope.launch {
            val out = processor.process(cmd, hasLoc, hasWifi)
            lines.addAll(out)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Console") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(HackerBackground)
                .padding(12.dp),
        ) {
            Text(
                "Commands: scan network · check ports · analyze wifi · help",
                color = HackerPrimary.copy(0.8f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            LazyColumn(Modifier.weight(1f, fill = true)) {
                items(lines.size, key = { it }) { i ->
                    val line = lines[i]
                    val c = when {
                        line.isError -> MaterialTheme.colorScheme.error
                        line.isMeta -> HackerPrimary.copy(0.9f)
                        else -> HackerPrimary
                    }
                    Text(
                        line.text,
                        color = c,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 1.dp),
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text(prompt, color = HackerPrimary, style = MaterialTheme.typography.bodySmall)
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = TextStyle(
                        color = HackerPrimary,
                        fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
                    ),
                    cursorBrush = SolidColor(HackerPrimary.copy(alpha = alpha)),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { submit() },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .background(HackerBackground),
                )
            }
        }
    }
}
