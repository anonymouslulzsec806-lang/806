package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import com.example.model.NetworkInterfaceInfo
import com.example.model.TerminalLineKind
import com.example.model.WirelessStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.net.Inet4Address

sealed interface TerminalSystemAction {
    data object OpenWirelessPanel : TerminalSystemAction
    data object OpenAirplaneSettings : TerminalSystemAction
}

data class ShellOutputLine(
    val text: String,
    val kind: TerminalLineKind,
)

data class ShellExecutionResult(
    val lines: List<ShellOutputLine>,
    val updatedWorkingDir: String,
    val clearBuffer: Boolean = false,
    val systemAction: TerminalSystemAction? = null,
)

object WirelessAndShellManager {

    fun inspectWirelessStatus(context: Context): WirelessStatus {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

        val isWifiEnabled = runCatching { wifi?.isWifiEnabled == true }.getOrDefault(false)
        val isAirplane = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        }.getOrDefault(false)

        var isWifiConnected = false
        var isCellularConnected = false
        var hasTransport = false
        val activeTransports = mutableListOf<String>()

        if (cm != null) {
            runCatching {
                val activeNetwork = cm.activeNetwork
                val caps = cm.getNetworkCapabilities(activeNetwork)
                if (caps != null) {
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        isWifiConnected = true
                        hasTransport = true
                        activeTransports += "Wi-Fi"
                    }
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                        isCellularConnected = true
                        hasTransport = true
                        activeTransports += "Cellular"
                    }
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                        hasTransport = true
                        activeTransports += "Ethernet"
                    }
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                        activeTransports += "VPN"
                    }
                }
            }
        }

        val interfaces = inspectLinkInterfaces(cm, isWifiEnabled, isWifiConnected, isCellularConnected)
        val summary = when {
            isAirplane && !hasTransport -> "Airplane Mode • All Radios Off"
            activeTransports.isNotEmpty() -> activeTransports.joinToString(" + ") + " Active"
            isWifiEnabled -> "Wi-Fi Enabled (No Link)"
            else -> "Wireless Interfaces Offline"
        }

        return WirelessStatus(
            isWifiEnabled = isWifiEnabled,
            isWifiConnected = isWifiConnected,
            isCellularConnected = isCellularConnected,
            isAirplaneMode = isAirplane,
            activeTransportSummary = summary,
            interfaces = interfaces,
        )
    }

    private fun inspectLinkInterfaces(
        cm: ConnectivityManager?,
        isWifiEnabled: Boolean,
        isWifiConnected: Boolean,
        isCellularConnected: Boolean,
    ): List<NetworkInterfaceInfo> {
        val list = mutableListOf<NetworkInterfaceInfo>()
        if (cm != null) {
            runCatching {
                val active = cm.activeNetwork
                val lp = if (active != null) cm.getLinkProperties(active) else null
                if (lp != null) {
                    val ifaceName = lp.interfaceName ?: when {
                        isWifiConnected -> "wlan0"
                        isCellularConnected -> "rmnet0"
                        else -> "net0"
                    }
                    val addrs = lp.linkAddresses.mapNotNull { la ->
                        val host = la.address.hostAddress?.substringBefore('%') ?: return@mapNotNull null
                        val prefix = if (la.address is Inet4Address) "IPv4" else "IPv6"
                        "$prefix $host/${la.prefixLength}"
                    }
                    val mtuValue = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) lp.mtu else 1500
                    list += NetworkInterfaceInfo(
                        name = ifaceName,
                        isUp = true,
                        mtu = mtuValue,
                        addresses = addrs,
                    )
                }
            }
        }
        if (list.none { it.name.startsWith("wlan") }) {
            list += NetworkInterfaceInfo(
                name = "wlan0",
                isUp = isWifiEnabled && isWifiConnected,
                mtu = if (isWifiConnected) 1500 else 0,
                addresses = emptyList(),
            )
        }
        return list
    }

    @Suppress("DEPRECATION")
    fun tryDirectWifiShutdown(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return false
        }
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return false
        return runCatching { wifi.setWifiEnabled(false) }.getOrDefault(false)
    }

    fun buildWirelessPanelIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
    }

    fun buildFallbackWifiSettingsIntent(): Intent = Intent(Settings.ACTION_WIFI_SETTINGS)

    fun buildAirplaneSettingsIntent(): Intent = Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)

    fun buildWirelessSettingsIntent(): Intent = Intent(Settings.ACTION_WIRELESS_SETTINGS)

    suspend fun executeCommand(
        context: Context,
        rawCommand: String,
        currentWorkingDir: String,
    ): ShellExecutionResult {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) {
            return ShellExecutionResult(emptyList(), currentWorkingDir)
        }

        val lower = trimmed.lowercase()
        val status = inspectWirelessStatus(context)

        return when {
            lower == "clear" || lower == "cls" -> {
                ShellExecutionResult(
                    lines = emptyList(),
                    updatedWorkingDir = currentWorkingDir,
                    clearBuffer = true,
                )
            }

            lower == "help" || lower == "?" -> {
                ShellExecutionResult(
                    lines = listOf(
                        ShellOutputLine("Terminal 2 — Available Commands:", TerminalLineKind.SUCCESS),
                        ShellOutputLine("  wifi off / wlan down   Shut down Wi-Fi wireless interface", TerminalLineKind.OUTPUT),
                        ShellOutputLine("  radios / airplane      Open Airplane & radio shutoff settings", TerminalLineKind.OUTPUT),
                        ShellOutputLine("  ifconfig / ip addr     Inspect live OS network interfaces", TerminalLineKind.OUTPUT),
                        ShellOutputLine("  sysinfo                Show Android build, ABI, and RAM telemetry", TerminalLineKind.OUTPUT),
                        ShellOutputLine("  pwd / cd <dir>         Show or change working directory", TerminalLineKind.OUTPUT),
                        ShellOutputLine("  clear                  Clear active terminal buffer", TerminalLineKind.OUTPUT),
                        ShellOutputLine("  <any shell cmd>        Execute via /system/bin/sh (sandboxed)", TerminalLineKind.OUTPUT),
                    ),
                    updatedWorkingDir = currentWorkingDir,
                )
            }

            lower == "pwd" -> {
                ShellExecutionResult(
                    lines = listOf(ShellOutputLine(currentWorkingDir, TerminalLineKind.OUTPUT)),
                    updatedWorkingDir = currentWorkingDir,
                )
            }

            lower == "cd" || lower.startsWith("cd ") -> {
                val targetArg = trimmed.removePrefix("cd").trim()
                val targetDir = when {
                    targetArg.isEmpty() || targetArg == "~" -> context.filesDir
                    targetArg.startsWith("/") -> File(targetArg)
                    else -> File(currentWorkingDir, targetArg).canonicalFile
                }
                if (targetDir.exists() && targetDir.isDirectory) {
                    ShellExecutionResult(
                        lines = listOf(ShellOutputLine("cwd -> ${targetDir.absolutePath}", TerminalLineKind.SUCCESS)),
                        updatedWorkingDir = targetDir.absolutePath,
                    )
                } else {
                    ShellExecutionResult(
                        lines = listOf(ShellOutputLine("cd: $targetArg: No such directory", TerminalLineKind.ERROR)),
                        updatedWorkingDir = currentWorkingDir,
                    )
                }
            }

            lower == "wifi off" ||
                lower == "wlan down" ||
                lower == "wlan0 down" ||
                lower == "ifconfig wlan0 down" ||
                lower == "ip link set wlan0 down" ||
                lower == "svc wifi disable" -> {
                val directDisabled = tryDirectWifiShutdown(context)
                if (directDisabled) {
                    ShellExecutionResult(
                        lines = listOf(
                            ShellOutputLine("[RF] WifiManager.setWifiEnabled(false) -> accepted by OS.", TerminalLineKind.SUCCESS),
                            ShellOutputLine("[RF] Wireless interface shut down.", TerminalLineKind.SUCCESS),
                        ),
                        updatedWorkingDir = currentWorkingDir,
                    )
                } else {
                    val sdkNote = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) restricts silent Wi-Fi toggling to system/root UIDs."
                    } else {
                        "Direct Wi-Fi shutoff requires system confirmation on this device."
                    }
                    ShellExecutionResult(
                        lines = listOf(
                            ShellOutputLine("[RF] $sdkNote", TerminalLineKind.WARNING),
                            ShellOutputLine("[RF] Launching Android Internet Connectivity Panel to toggle Wi-Fi OFF...", TerminalLineKind.SUCCESS),
                        ),
                        updatedWorkingDir = currentWorkingDir,
                        systemAction = TerminalSystemAction.OpenWirelessPanel,
                    )
                }
            }

            lower == "radios" || lower == "airplane" || lower == "radio off" -> {
                ShellExecutionResult(
                    lines = listOf(
                        ShellOutputLine("[RF] Opening Android Airplane / Wireless Radio settings...", TerminalLineKind.WARNING),
                    ),
                    updatedWorkingDir = currentWorkingDir,
                    systemAction = TerminalSystemAction.OpenAirplaneSettings,
                )
            }

            lower == "ifconfig" || lower == "ip addr" || lower == "ip a" || lower == "netstat" -> {
                val out = mutableListOf<ShellOutputLine>()
                out += ShellOutputLine("Status: ${status.activeTransportSummary}", TerminalLineKind.SUCCESS)
                out += ShellOutputLine(
                    "Wi-Fi Enabled: ${status.isWifiEnabled} | Wi-Fi Link: ${status.isWifiConnected} | Cellular: ${status.isCellularConnected} | Airplane: ${status.isAirplaneMode}",
                    TerminalLineKind.OUTPUT,
                )
                if (status.interfaces.isEmpty()) {
                    out += ShellOutputLine("No network interfaces visible in current sandbox.", TerminalLineKind.WARNING)
                } else {
                    status.interfaces.forEach { iface ->
                        val stateLabel = if (iface.isUp) "UP" else "DOWN"
                        out += ShellOutputLine(
                            "${iface.name}: flags=<$stateLabel> mtu ${iface.mtu}",
                            if (iface.isUp) TerminalLineKind.SUCCESS else TerminalLineKind.OUTPUT,
                        )
                        if (iface.addresses.isEmpty()) {
                            out += ShellOutputLine("    (no assigned address)", TerminalLineKind.OUTPUT)
                        } else {
                            iface.addresses.forEach { addr ->
                                out += ShellOutputLine("    $addr", TerminalLineKind.OUTPUT)
                            }
                        }
                    }
                }
                ShellExecutionResult(out, currentWorkingDir)
            }

            lower == "sysinfo" -> {
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                val memInfo = ActivityManager.MemoryInfo()
                am?.getMemoryInfo(memInfo)
                val availMb = memInfo.availMem / (1024 * 1024)
                val totalMb = memInfo.totalMem / (1024 * 1024)
                ShellExecutionResult(
                    lines = listOf(
                        ShellOutputLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}", TerminalLineKind.SUCCESS),
                        ShellOutputLine("OS: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", TerminalLineKind.OUTPUT),
                        ShellOutputLine("ABI: ${Build.SUPPORTED_ABIS.joinToString(", ")}", TerminalLineKind.OUTPUT),
                        ShellOutputLine("Memory: ${availMb}MB free / ${totalMb}MB total", TerminalLineKind.OUTPUT),
                        ShellOutputLine("Wireless: ${status.activeTransportSummary}", TerminalLineKind.OUTPUT),
                    ),
                    updatedWorkingDir = currentWorkingDir,
                )
            }

            else -> runSandboxedShell(trimmed, currentWorkingDir)
        }
    }

    private suspend fun runSandboxedShell(
        command: String,
        workingDir: String,
    ): ShellExecutionResult = withContext(Dispatchers.IO) {
        val dirFile = File(workingDir).takeIf { it.exists() && it.isDirectory } ?: File("/")
        val outputLines = mutableListOf<ShellOutputLine>()
        var process: Process? = null
        try {
            val completed = withTimeoutOrNull(8_000L) {
                val pb = ProcessBuilder("/system/bin/sh", "-c", command)
                    .directory(dirFile)
                    .redirectErrorStream(true)
                process = pb.start()
                val rawLines = process!!.inputStream.bufferedReader().use { reader ->
                    reader.readLines()
                }
                val exitCode = process!!.waitFor()
                val capped = rawLines.take(200)
                capped.forEach { line ->
                    outputLines += ShellOutputLine(line, TerminalLineKind.OUTPUT)
                }
                if (rawLines.size > 200) {
                    outputLines += ShellOutputLine("... (${rawLines.size - 200} more lines truncated)", TerminalLineKind.WARNING)
                }
                if (exitCode != 0) {
                    outputLines += ShellOutputLine("[exit $exitCode]", TerminalLineKind.ERROR)
                } else if (outputLines.isEmpty()) {
                    outputLines += ShellOutputLine("[ok • exit 0]", TerminalLineKind.SUCCESS)
                }
                true
            }
            if (completed == null) {
                process?.destroy()
                outputLines += ShellOutputLine("Command timed out after 8s.", TerminalLineKind.ERROR)
            }
        } catch (t: Throwable) {
            outputLines += ShellOutputLine("Shell error: ${t.message ?: t::class.java.simpleName}", TerminalLineKind.ERROR)
        } finally {
            runCatching { process?.destroy() }
        }
        ShellExecutionResult(outputLines, workingDir)
    }
}
