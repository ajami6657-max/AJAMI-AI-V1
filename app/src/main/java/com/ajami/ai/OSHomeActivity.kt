package com.ajami.ai

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class OsApp(val label: String, val packageName: String)

class OSHomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        setContent { AjamiOsHome() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AjamiOsHome() {
    val context = LocalContext.current
    val pm = context.packageManager
    var clock by remember { mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))) }
    var query by remember { mutableStateOf("") }
    var showControlCenter by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf<List<OsApp>>(emptyList()) }
    var appError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            clock = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
            delay(15_000)
        }
    }

    LaunchedEffect(Unit) {
        runCatching {
            pm.getInstalledApplications(0)
                .asSequence()
                .filter { it.packageName != context.packageName }
                .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
                .map { OsApp(pm.getApplicationLabel(it).toString(), it.packageName) }
                .sortedBy { it.label.lowercase(Locale.ROOT) }
                .toList()
        }.onSuccess { apps = it }
            .onFailure { appError = "فهرست برنامه‌ها در دسترس نیست." }
    }

    val visibleApps = apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    val darkText = Color.White
    val glass = Color(0xB8202945)
    val gradient = Brush.verticalGradient(
        listOf(Color(0xFF101A38), Color(0xFF25204B), Color(0xFF111827))
    )

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFB9C9FF), surface = Color(0xFF202A45))) {
        Box(
            modifier = Modifier.fillMaxSize().background(gradient)
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 10.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AJAMI OS", color = darkText, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("سه‌شنبه، صفحه اصلی", color = Color(0xFFB9C2D8), fontSize = 12.sp)
                    }
                    Surface(
                        color = Color(0xCC050914),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.clickable { showControlCenter = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(Modifier.size(7.dp).background(Color(0xFF6EE7B7), CircleShape))
                            Text(clock, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text("•••", color = Color(0xFFB9C2D8), fontSize = 12.sp)
                        }
                    }
                }

                Surface(
                    color = Color(0xD9081024),
                    shape = RoundedCornerShape(30.dp),
                    modifier = Modifier.fillMaxWidth().clickable { showControlCenter = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("سلام! خوش آمدی", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                            Text("هوشمند، روان و در اختیار تو", color = Color(0xFFB9C2D8), fontSize = 12.sp)
                        }
                        Surface(color = Color(0xFF293A66), shape = CircleShape) {
                            Text("AJ", modifier = Modifier.padding(13.dp), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("جست‌وجوی برنامه‌ها", color = Color(0xFF9BA8C5)) },
                    leadingIcon = { Text("⌕", color = Color.White, fontSize = 24.sp) },
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8EA7FF),
                        unfocusedBorderColor = Color(0x557F91B8),
                        cursorColor = Color.White
                    )
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("برنامه‌ها", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.weight(1f))
                    Text("${visibleApps.size} برنامه", color = Color(0xFFADB8D0), fontSize = 11.sp)
                }

                if (appError != null) {
                    Text(appError!!, color = Color(0xFFFFB4AB), fontSize = 13.sp)
                } else if (apps.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFB9C9FF))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(visibleApps, key = { it.packageName }) { app ->
                            OsAppTile(app = app) {
                                val launch = pm.getLaunchIntentForPackage(app.packageName)
                                if (launch != null) context.startActivity(launch)
                            }
                        }
                    }
                }

                Surface(
                    color = glass,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockItem("🤖", "AJAMI AI") {
                            context.startActivity(Intent(context, MainActivity::class.java))
                        }
                        DockItem("⚙️", "تنظیمات") {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                        DockItem("📷", "دوربین") {
                            runCatching { context.startActivity(Intent("android.media.action.IMAGE_CAPTURE")) }
                        }
                        DockItem("▦", "کنترل") { showControlCenter = true }
                    }
                }
            }

            if (showControlCenter) {
                ModalBottomSheet(
                    onDismissRequest = { showControlCenter = false },
                    containerColor = Color(0xFF18233D),
                    contentColor = Color.White
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("مرکز کنترل AJAMI", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("میان‌برهای تنظیمات دستگاه", color = Color(0xFFB9C2D8), fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SettingTile("شبکه و اینترنت", "🌐", Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                            }
                            SettingTile("بلوتوث", "ᛒ", Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            SettingTile("نمایشگر", "☼", Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
                            }
                            SettingTile("باتری", "▰", Modifier.weight(1f)) {
                                context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
                            }
                        }
                        SettingTile("همه تنظیمات", "⚙", Modifier.fillMaxWidth()) {
                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                        }
                        Text(
                            "برای امنیت، کلیدهای این بخش تنظیمات واقعی اندروید را باز می‌کنند؛ تغییرات سیستمی بدون مجوز ویژه انجام نمی‌شود.",
                            color = Color(0xFFADB8D0),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OsAppTile(app: OsApp, onClick: () -> Unit) {
    val glyphs = listOf("✦", "◈", "●", "✧", "◉", "▣", "⌘", "✿")
    val glyph = glyphs[(app.packageName.hashCode().and(Int.MAX_VALUE)) % glyphs.size]
    val tileColors = listOf(
        Color(0xFF5266A8), Color(0xFF3B7E85), Color(0xFF765A9F),
        Color(0xFF9B6B50), Color(0xFF4E729C), Color(0xFF806C9C)
    )
    val tileColor = tileColors[(app.packageName.hashCode().and(Int.MAX_VALUE)) % tileColors.size]
    Column(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(color = tileColor, shape = RoundedCornerShape(19.dp), modifier = Modifier.size(55.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(glyph, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Light)
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            app.label,
            color = Color.White,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 12.sp
        )
    }
}

@Composable
private fun DockItem(symbol: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(symbol, fontSize = 24.sp)
        Text(label, color = Color.White, fontSize = 9.sp)
    }
}

@Composable
private fun SettingTile(title: String, symbol: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = Color(0xFF293858),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(symbol, fontSize = 23.sp)
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
    }
}
