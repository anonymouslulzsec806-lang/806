package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TerminalLine
import com.example.model.TerminalLineKind
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalShowgirlColors
import com.example.viewmodel.ShowgirlUiState

private val QUICK_COMMANDS = listOf(
    "wifi off",
    "ifconfig",
    "radios",
    "uname -a",
    "id",
    "sysinfo",
    "ls",
    "help",
)

@Composable
fun TerminalScreen(
    uiState: ShowgirlUiState,
    onRefreshWireless: () -> Unit,
    onShutDownWireless: () -> Unit,
    onOpenAirplane: () -> Unit,
    onSelectSession: (Int) -> Unit,
    onClearTerminal: () -> Unit,
    onInputChange: (String) -> Unit,
    onSubmitInput: () -> Unit,
    onRunQuickCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stageColors = LocalShowgirlColors.current
    val wireless = uiState.wirelessStatus
    val activeSession = uiState.activeTerminalSession
    val lines = activeSession?.lines.orEmpty()
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size, activeSession?.id) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.lastIndex)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Wireless Interface Control Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (wireless.isWifiConnected || wireless.isWifiEnabled) {
                        stageColors.spotlightMint.copy(alpha = 0.55f)
                    } else {
                        stageColors.cabaretRuby.copy(alpha = 0.6f)
                    },
                ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = if (wireless.isWifiEnabled) {
                                    stageColors.spotlightMint.copy(alpha = 0.16f)
                                } else {
                                    stageColors.cabaretRuby.copy(alpha = 0.2f)
                                },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (wireless.isWifiEnabled) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                                        contentDescription = null,
                                        tint = if (wireless.isWifiEnabled) stageColors.spotlightMint else stageColors.cabaretRuby,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "WIRELESS INTERFACE CONTROL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = stageColors.marqueeGold,
                                )
                                Text(
                                    text = wireless.activeTransportSummary,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = stageColors.champagneCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        IconButton(
                            onClick = onRefreshWireless,
                            modifier = Modifier.testTag("refresh_interfaces_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh wireless interfaces",
                                tint = stageColors.spotlightMint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    if (wireless.interfaces.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            wireless.interfaces.take(5).forEach { iface ->
                                val addr = iface.addresses.firstOrNull()?.substringAfter(' ')
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (iface.isUp) stageColors.spotlightMint.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Text(
                                        text = buildString {
                                            append(iface.name)
                                            append(if (iface.isUp) " UP" else " DOWN")
                                            if (addr != null) append(" • $addr")
                                        },
                                        style = TextStyle(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                        ),
                                        color = if (iface.isUp) stageColors.spotlightMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onShutDownWireless,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = stageColors.cabaretRuby,
                                contentColor = stageColors.champagneCream,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("shutdown_wireless_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PowerSettingsNew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Shut Down Wi-Fi",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenAirplane,
                            border = BorderStroke(1.dp, stageColors.tangerine),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = stageColors.tangerine,
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("airplane_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AirplanemodeActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "All Radios",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Terminal 2 Console Window
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = MaterialTheme.shapes.large,
                color = stageColors.velvetDeep,
                border = BorderStroke(1.5.dp, stageColors.spotlightMint.copy(alpha = 0.45f)),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Terminal Header with TTY1 / Terminal 2 Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Terminal,
                                contentDescription = null,
                                tint = stageColors.spotlightMint,
                                modifier = Modifier.size(18.dp),
                            )
                            uiState.terminalSessions.forEach { session ->
                                val selected = session.id == uiState.activeTerminalId
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectSession(session.id) },
                                    label = {
                                        Text(
                                            text = session.name,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = stageColors.spotlightMint,
                                        selectedLabelColor = stageColors.velvetDeep,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("tty_chip_${session.id}"),
                                )
                            }
                        }

                        IconButton(
                            onClick = onClearTerminal,
                            modifier = Modifier.testTag("terminal_clear_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Clear terminal output",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    // Scrollable Monospace Buffer
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items(lines, key = { it.id }) { item ->
                            TerminalOutputRow(line = item)
                        }
                    }

                    // Quick Command Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f))
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QUICK_COMMANDS.forEach { cmd ->
                            AssistChip(
                                onClick = { onRunQuickCommand(cmd) },
                                label = {
                                    Text(
                                        text = cmd,
                                        style = TextStyle(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                        ),
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = stageColors.marqueeGold,
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("quick_cmd_${cmd.replace(" ", "_")}"),
                            )
                        }
                    }

                    // Command Input Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = uiState.terminalInput,
                            onValueChange = onInputChange,
                            placeholder = {
                                Text(
                                    text = "tty${uiState.activeTerminalId}$ enter command...",
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                    ),
                                )
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 13.sp,
                                color = stageColors.champagneCream,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { onSubmitInput() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = stageColors.spotlightMint,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                cursorColor = stageColors.tangerine,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("terminal_input"),
                        )

                        IconButton(
                            onClick = onSubmitInput,
                            enabled = !uiState.isCommandRunning && uiState.terminalInput.isNotBlank(),
                            modifier = Modifier.testTag("terminal_send_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Execute command",
                                tint = if (uiState.terminalInput.isNotBlank()) {
                                    stageColors.spotlightMint
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalOutputRow(line: TerminalLine) {
    val stageColors = LocalShowgirlColors.current
    val textColor = when (line.kind) {
        TerminalLineKind.PROMPT -> stageColors.spotlightMint
        TerminalLineKind.SUCCESS -> stageColors.marqueeGold
        TerminalLineKind.WARNING -> stageColors.tangerine
        TerminalLineKind.ERROR -> stageColors.cabaretRuby
        TerminalLineKind.OUTPUT -> stageColors.champagneCream
    }
    Text(
        text = line.text,
        style = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontWeight = if (line.kind == TerminalLineKind.PROMPT) FontWeight.Bold else FontWeight.Normal,
        ),
        color = textColor,
    )
}
