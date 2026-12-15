package com.louisai.robot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF080D18)
private val Panel = Color(0xFF111B2B)
private val Cyan = Color(0xFF43D9F5)
private val Muted = Color(0xFF8EA5B9)
private val White = Color(0xFFEAF7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LouisApp() }
    }
}

enum class Page(val label: String) { HOME("Home"), CHAT("AI Chat"), DRIVE("Controller"), SETTINGS("Settings") }

@Composable
fun LouisApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var connected by remember { mutableStateOf(false) }
    var connection by remember { mutableStateOf("Bluetooth") }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Cyan, onPrimary = Bg,
        onBackground = White, onSurface = White
    )) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Color(0xFF0D1522), tonalElevation = 0.dp) {
                Page.values().forEach { item ->
                    val icon = when(item) {
                        Page.HOME -> Icons.Default.Home
                        Page.CHAT -> Icons.Default.Forum
                        Page.DRIVE -> Icons.Default.Gamepad
                        Page.SETTINGS -> Icons.Default.Settings
                    }
                    NavigationBarItem(
                        selected = page == item, onClick = { page = item },
                        icon = { Icon(icon, null) }, label = { Text(item.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cyan, selectedTextColor = Cyan,
                            indicatorColor = Color(0xFF173447), unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when(page) {
                    Page.HOME -> HomeScreen(connected, connection) { page = Page.DRIVE }
                    Page.CHAT -> ChatScreen()
                    Page.DRIVE -> DriveScreen(connection, connected) { command ->
                        // UI prototype: serial transport will be connected in the next hardware phase.
                    }
                    Page.SETTINGS -> SettingsScreen(connection, connected,
                        onConnection = { connection = it },
                        onConnect = { connected = !connected })
                }
            }
        }
    }
}

@Composable
fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(title, color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun HomeScreen(connected: Boolean, connection: String, onDrive: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg)) {
        Header("LOUIS AI", "YOUR DIY ROBOT COMPANION")
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RobotFace()
                Spacer(Modifier.height(24.dp))
                Text("Halo! Aku Louis.", color = White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                Text("Siap menemani dan menjelajah bersamamu.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (connected) Color(0xFF4ADE80) else Color(0xFFFFB454)))
                    Spacer(Modifier.width(8.dp))
                    Text(if (connected) "Robot terhubung · $connection" else "Robot belum terhubung", color = Muted, fontSize = 12.sp)
                }
                Spacer(Modifier.height(22.dp))
                Button(onClick = onDrive, colors = ButtonDefaults.buttonColors(containerColor = Cyan)) {
                    Icon(Icons.Default.Gamepad, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mulai kendalikan robot", color = Bg)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickCard("AI Assistant", "Ajak Louis bicara", Icons.Default.AutoAwesome, Modifier.weight(1f))
            QuickCard("Robot Control", "Kendali mobil RC", Icons.Default.DirectionsCar, Modifier.weight(1f))
        }
    }
}

@Composable
fun RobotFace() {
    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(2600)
            blink = true
            kotlinx.coroutines.delay(160)
            blink = false
        }
    }
    Box(
        Modifier.size(238.dp).clip(RoundedCornerShape(54.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF162C43), Color(0xFF0B1423))))
            .border(1.dp, Cyan.copy(alpha = .55f), RoundedCornerShape(54.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                Eye(blink)
                Eye(blink)
            }
            Spacer(Modifier.height(28.dp))
            Box(Modifier.width(54.dp).height(5.dp).clip(CircleShape).background(Cyan.copy(alpha = .85f)))
        }
        Text("LOUIS", Modifier.align(Alignment.BottomCenter).padding(bottom = 15.dp), color = Muted, fontSize = 10.sp, letterSpacing = 4.sp)
    }
}

@Composable
fun Eye(blink: Boolean) {
    Box(Modifier.width(48.dp).height(if (blink) 4.dp else 62.dp)
        .clip(RoundedCornerShape(30.dp))
        .background(if (blink) Brush.verticalGradient(listOf(Cyan, Cyan)) else Brush.verticalGradient(listOf(Color(0xFF9AF3FF), Cyan, Color(0xFF1599C7)))))
}

@Composable
fun QuickCard(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Panel).padding(14.dp)) {
        Icon(icon, null, tint = Cyan)
        Spacer(Modifier.height(10.dp))
        Text(title, color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(desc, color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun ChatScreen() {
    var message by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf("Louis: Halo! Aku Louis. Fitur AI akan dihubungkan pada tahap integrasi Gemini.")) }
    Column(Modifier.fillMaxSize()) {
        Header("AI Assistant", "BICARA DENGAN LOUIS")
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            messages.forEach { line ->
                Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
                    Text(line, Modifier.padding(14.dp), color = White, fontSize = 13.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Tulis pesan...", color = Muted) }, shape = RoundedCornerShape(18.dp), singleLine = true)
            IconButton(onClick = {
                if (message.isNotBlank()) {
                    messages = messages + "Kamu: $message" + "Louis: Chat ini masih mode pratinjau. Gemini akan diintegrasikan berikutnya."
                    message = ""
                }
            }) { Icon(Icons.Default.Send, "Kirim", tint = Cyan) }
        }
    }
}

@Composable
fun DriveScreen(connection: String, connected: Boolean, onCommand: (String) -> Unit) {
    var speed by remember { mutableFloatStateOf(45f) }
    Column(Modifier.fillMaxSize()) {
        Header("Robot Controller", "KENDALI MOBIL RC LOUIS")
        Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Bluetooth, tint = Cyan, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("$connection · ${if (connected) "Terhubung" else "Belum terhubung"}", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ARAH GERAK", color = Muted, fontSize = 10.sp)
                JoystickPad(onCommand)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("AKSI", color = Muted, fontSize = 10.sp)
                ControlButton("TURRET", Icons.Default.RotateRight) { onCommand("TURRET") }
                Spacer(Modifier.height(12.dp))
                ControlButton("STOP", Icons.Default.StopCircle) { onCommand("STOP") }
            }
        }
        Column(Modifier.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Kecepatan", color = White)
                Text("${speed.toInt()}%", color = Cyan, fontWeight = FontWeight.Bold)
            }
            Slider(value = speed, onValueChange = { speed = it }, valueRange = 0f..100f, colors = SliderDefaults.colors(thumbColor = Cyan, activeTrackColor = Cyan))
            Text("Kontrol motor akan aktif setelah koneksi Arduino dikonfigurasi.", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun JoystickPad(onCommand: (String) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ControlButton("MAJU", Icons.Default.KeyboardArrowUp) { onCommand("F") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ControlButton("KIRI", Icons.Default.KeyboardArrowLeft) { onCommand("L") }
            ControlButton("STOP", Icons.Default.Stop) { onCommand("S") }
            ControlButton("KANAN", Icons.Default.KeyboardArrowRight) { onCommand("R") }
        }
        ControlButton("MUNDUR", Icons.Default.KeyboardArrowDown) { onCommand("B") }
    }
}

@Composable
fun ControlButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(Modifier.width(76.dp).clip(RoundedCornerShape(15.dp)).background(Panel)
        .clickable { onClick() }.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(25.dp))
        Text(label, color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsScreen(connection: String, connected: Boolean, onConnection: (String) -> Unit, onConnect: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("Settings", "PENGATURAN LOUIS AI")
        Text("KONEKSI ROBOT", Modifier.padding(horizontal = 20.dp), color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        listOf("Bluetooth", "USB OTG").forEach { option ->
            Row(Modifier.fillMaxWidth().clickable { onConnection(option) }.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(if (option == "Bluetooth") Icons.Default.Bluetooth else Icons.Default.Usb, null, tint = Cyan)
                Spacer(Modifier.width(14.dp))
                Text(option, Modifier.weight(1f), color = White)
                RadioButton(selected = connection == option, onClick = { onConnection(option) })
            }
        }
        HorizontalDivider(color = Panel)
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Status koneksi", color = White)
                Text(if (connected) "Terhubung" else "Belum terhubung", color = Muted, fontSize = 12.sp)
            }
            Button(onClick = onConnect, colors = ButtonDefaults.buttonColors(containerColor = Cyan)) {
                Text(if (connected) "Putuskan" else "Hubungkan", color = Bg)
            }
        }
        HorizontalDivider(color = Panel)
        SettingRow("AI Provider", "Gemini (integrasi tahap berikutnya)")
        SettingRow("Mikrofon & suara", "Belum dikonfigurasi")
        SettingRow("Versi aplikasi", "LOUIS AI 1.0 · Prototype")
        Surface(color = Color(0xFF30251B), shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(16.dp)) {
            Text("Catatan: tombol koneksi saat ini hanya simulasi UI. Belum mengirim data ke Arduino.", Modifier.padding(14.dp), color = Color(0xFFFFD49A), fontSize = 11.sp)
        }
    }
}

@Composable
fun SettingRow(title: String, value: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
        Text(title, color = White, fontWeight = FontWeight.Medium)
        Text(value, color = Muted, fontSize = 11.sp)
    }
}