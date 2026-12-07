package com.nexus.omega

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val Bg = Color(0xFF090D12)
private val Panel = Color(0xFF121B24)
private val Lime = Color(0xFFB8FF4D)
private val Cyan = Color(0xFF4DEBFF)
private val Muted = Color(0xFF9CB0BF)
private val White = Color(0xFFEAF4FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engine = CommandEngine(this)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
                    NexusApp(engine)
                }
            }
        }
    }
}

data class CommandResult(
    val command: String,
    val status: String,
    val output: String,
    val time: String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
)

class CommandEngine(private val context: Context) {
    private val history = mutableListOf<CommandResult>()

    fun commands(): List<String> = listOf(
        "help", "capabilities list", "diagnostics system",
        "battery status", "memory status", "history"
    )

    fun run(raw: String): CommandResult {
        val normalized = raw.trim().lowercase().replace(Regex("\\s+"), " ")
        val result = when (normalized) {
            "help" -> CommandResult(raw, "READY", commands().joinToString("\n"))
            "capabilities list" -> CommandResult(
                raw, "READY",
                "AVAILABLE\\n• battery status — consulta Android pública\\n• memory status — consulta de memória do processo/sistema\\n• diagnostics system — versão e estado básico\\n\\nNOT IMPLEMENTED\\n• Shizuku bridge\\n• alteração de configurações\\n• shell privilegiado\\n• automação persistente"
            )
            "diagnostics system" -> CommandResult(
                raw, "READY",
                "NEXUS OMEGA X / CYBORG SYSTEM\\nAndroid: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\\nDispositivo: ${Build.MANUFACTURER} ${Build.MODEL}\\nApp: 1.0.0 scaffold\\nExecutor shell: DISABLED\\nShizuku: NOT INTEGRATED\\nResultado: diagnóstico básico concluído."
            )
            "battery status" -> battery()
            "memory status" -> memory()
            "history" -> CommandResult(raw, "READY", if (history.isEmpty()) "Nenhum comando nesta sessão." else history.takeLast(20).joinToString("\n") { "[${it.time}] ${it.status} · ${it.command}" })
            else -> CommandResult(raw, "BLOCKED", "Comando não reconhecido ou não implementado. Nada foi executado. Digite `help` para ver a lista permitida.")
        }
        if (normalized != "history") history.add(result)
        return result
    }

    private fun battery(): CommandResult {
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val percent = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val value = if (percent in 0..100) "$percent%" else "indisponível"
        return CommandResult("battery status", "READY", "Bateria: $value\\nFonte: Android BatteryManager\\nEste comando apenas consulta; não altera carregamento ou desempenho.")
    }

    private fun memory(): CommandResult {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        val total = info.totalMem / (1024L * 1024L)
        val avail = info.availMem / (1024L * 1024L)
        return CommandResult("memory status", "READY", "Memória total reportada: ${total} MB\\nDisponível reportada: ${avail} MB\\nBaixa memória: ${info.lowMemory}\\nLeitura fornecida pelo Android; não modifica nem libera RAM à força.")
    }
}

@Composable
private fun NexusApp(engine: CommandEngine) {
    var selected by remember { mutableStateOf(0) }
    var input by remember { mutableStateOf("") }
    var latest by remember {
        mutableStateOf(CommandResult("system ready", "READY", "Núcleo local inicializado. Digite `help` para consultar os comandos disponíveis."))
    }
    var history by remember { mutableStateOf(listOf(latest)) }

    fun execute(command: String) {
        if (command.isBlank()) return
        val result = engine.run(command)
        latest = result
        history = (history + result).takeLast(100)
        input = ""
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("NEXUS OMEGA X", color = Lime, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text("CYBORG SYSTEM  /  LOCAL CORE", color = Muted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }
            Text("● ONLINE", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (selected) {
                0 -> HomeScreen(latest, onRun = { execute(it) })
                1 -> ConsoleScreen(input, { input = it }, ::execute, latest)
                2 -> SystemScreen(onRun = { execute(it) }, latest)
                else -> HistoryScreen(history)
            }
        }
        Spacer(Modifier.height(10.dp))
        NavigationBar(containerColor = Panel, contentColor = Lime) {
            val labels = listOf("Início", "Console", "Sistema", "Histórico")
            val icons = listOf("⌂", ">_", "◈", "≡")
            labels.forEachIndexed { index, label ->
                NavigationBarItem(
                    selected = selected == index,
                    onClick = { selected = index },
                    icon = { Text(icons[index], color = if (selected == index) Lime else Muted, fontWeight = FontWeight.Bold) },
                    label = { Text(label, fontSize = 10.sp) }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(result: CommandResult, onRun: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.nexus_cover),
            contentDescription = "Arte de capa NEXUS OMEGA X CYBORG SYSTEM",
            modifier = Modifier.fillMaxWidth().height(190.dp),
            contentScale = ContentScale.Crop
        )
        PanelCard("INTELLIGENCE CORE", "Motor local de comandos tipados. Nenhum shell arbitrário é executado.") {
            Text("CAPABILITIES  •  VERIFIED-FIRST", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Consultas Android disponíveis; operações privilegiadas permanecem bloqueadas até a integração real.", color = White, fontSize = 13.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickCard("DIAGNÓSTICO", "diagnostics system", onRun, Modifier.weight(1f))
            QuickCard("BATERIA", "battery status", onRun, Modifier.weight(1f))
        }
        PanelCard("ÚLTIMO RESULTADO", result.status) {
            Text(result.output, color = White, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun ConsoleScreen(
    input: String,
    onInput: (String) -> Unit,
    onRun: (String) -> Unit,
    result: CommandResult
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("COMMAND STUDIO", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        PanelCard("ENTRADA", "Lista permitida") {
            BasicTextField(
                value = input,
                onValueChange = onInput,
                modifier = Modifier.fillMaxWidth().background(Color(0xFF080B0F), RoundedCornerShape(8.dp)).padding(12.dp),
                textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 14.sp, fontFamily = FontFamily.Monospace),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Lime),
                decorationBox = { inner ->
                    if (input.isEmpty()) Text("help", color = Muted, fontFamily = FontFamily.Monospace)
                    inner()
                }
            )
            Spacer(Modifier.height(10.dp))
            Button(onClick = { onRun(input) }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Bg)) {
                Text("VALIDAR / EXECUTAR", fontWeight = FontWeight.Bold)
            }
            Text("Comandos: help · capabilities list · diagnostics system · battery status · memory status · history", color = Muted, fontSize = 10.sp)
        }
        PanelCard("RESULTADO · ${result.status}", result.time) {
            Text(result.output, color = White, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun SystemScreen(onRun: (String) -> Unit, result: CommandResult) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("SYSTEM EXPLORER", color = Cyan, fontWeight = FontWeight.Bold)
        QuickCard("Diagnóstico do sistema", "diagnostics system", onRun, Modifier.fillMaxWidth())
        QuickCard("Estado da bateria", "battery status", onRun, Modifier.fillMaxWidth())
        QuickCard("Memória", "memory status", onRun, Modifier.fillMaxWidth())
        QuickCard("Capacidades reais", "capabilities list", onRun, Modifier.fillMaxWidth())
        PanelCard("SAÍDA", result.status) {
            Text(result.output, color = White, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun HistoryScreen(history: List<CommandResult>) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("VERIFIED HISTORY · SESSION", color = Cyan, fontWeight = FontWeight.Bold)
        Text("Histórico temporário: é apagado quando o processo reinicia nesta versão inicial.", color = Muted, fontSize = 11.sp)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(history.reversed()) { item ->
                PanelCard("${item.time} · ${item.status}", item.command) {
                    Text(item.output, color = White, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun QuickCard(title: String, command: String, onRun: (String) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Panel, shape = RoundedCornerShape(12.dp), onClick = { onRun(command) }) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text(command, color = Lime, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PanelCard(title: String, subtitle: String, content: @Composable () -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Lime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}
