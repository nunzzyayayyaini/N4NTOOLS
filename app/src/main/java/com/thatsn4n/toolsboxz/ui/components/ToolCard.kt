package com.thatsn4n.toolsboxz.ui.components
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thatsn4n.toolsboxz.model.Tool
fun categoryIcon(c: String): ImageVector = when(c) {
    "Image" -> Icons.Default.Image; "PDF" -> Icons.Default.PictureAsPdf; "QR" -> Icons.Default.QrCode; "Daily" -> Icons.Default.Calculate; "Text" -> Icons.Default.TextFields; "Productivity" -> Icons.Default.CheckCircle; "Device" -> Icons.Default.PhoneAndroid; else -> Icons.Default.Folder
}
@Composable fun ToolCard(t: Tool, english: Boolean, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().height(112.dp).clickable(onClick=onClick), shape=RoundedCornerShape(18.dp), colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement=Arrangement.SpaceBetween) {
            Icon(categoryIcon(t.category), null, tint=MaterialTheme.colorScheme.primary, modifier=Modifier.size(25.dp))
            Text(t.name(english), style=MaterialTheme.typography.labelLarge, maxLines=2, overflow=TextOverflow.Ellipsis)
        }
    }
}
