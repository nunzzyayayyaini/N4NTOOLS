package com.thatsn4n.toolsboxz.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.thatsn4n.toolsboxz.model.Settings
@Composable fun ToolsTheme(s: Settings, content: @Composable () -> Unit) {
    val dark = when(s.mode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
    val accent = when(s.accent) { "purple" -> Color(0xFF9B87FF); "teal" -> Color(0xFF27C9BE); else -> Color(0xFF438AFF) }
    val colors = if(dark) darkColorScheme(primary=accent, background=Color(0xFF101827), surface=Color(0xFF192438), surfaceVariant=Color(0xFF24334B), onPrimary=Color(0xFF07152B))
    else lightColorScheme(primary=when(s.accent) { "purple" -> Color(0xFF6544C0); "teal" -> Color(0xFF007F78); else -> Color(0xFF185AC4) }, background=Color(0xFFF2F5FB), surface=Color.White)
    MaterialTheme(colorScheme=colors, content=content)
}
