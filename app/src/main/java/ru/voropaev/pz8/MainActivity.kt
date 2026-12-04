package ru.voropaev.pz8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClockScreen() }
    }
}

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT)
private val dateFormat = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("ru-RU"))

private val light = lightColorScheme(
    primary = Color(0xFF075E54), secondary = Color(0xFF42635C),
    tertiary = Color(0xFF725A20), background = Color(0xFFF0F7F2), surface = Color(0xFFFFFFFF)
)
private val dark = darkColorScheme(
    primary = Color(0xFF8CDBCB), secondary = Color(0xFFB4CCC6),
    tertiary = Color(0xFFF0CD80), background = Color(0xFF101D1A), surface = Color(0xFF1C2A26)
)
private val clockTypography = Typography(
    displayMedium = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 42.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 23.sp)
)

@Composable
private fun ClockScreen() {
    val systemDark = isSystemInDarkTheme()
    var overrideDark by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val darkMode = overrideDark ?: systemDark
    val current by produceState(ZonedDateTime.now()) {
        while (true) {
            value = ZonedDateTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    MaterialTheme(colorScheme = if (darkMode) dark else light, typography = clockTypography) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Местное время", color = MaterialTheme.colorScheme.secondary)
                        Text(current.format(timeFormat), style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.primary, maxLines = 1)
                        Text(current.format(dateFormat), style = MaterialTheme.typography.titleLarge)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Тёмная тема", modifier = Modifier.padding(end = 12.dp))
                    Switch(checked = darkMode, onCheckedChange = { overrideDark = it })
                }
            }
        }
    }
}
