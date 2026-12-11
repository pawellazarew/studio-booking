package io.github.pawellazarew.okno

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ServicesScreen(hasBooking: Boolean, select: (Service) -> Unit, openBooking: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(21.dp)
    ) {
        Hero()
        if (hasBooking) {
            OutlinedButton(onClick = openBooking, modifier = Modifier.fillMaxWidth()) {
                Text("Открыть мою запись")
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Выберите услугу", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Service.entries.forEach { service -> ServiceRow(service) { select(service) } }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
            Text(
                "Демозапись · данные хранятся на устройстве",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun Hero() {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(colors.primaryContainer)
            .padding(22.dp)
    ) {
        Column(
            Modifier.align(Alignment.TopEnd).padding(end = 4.dp).rotate(-11f),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            repeat(4) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    repeat(4) { col ->
                        val opacity = if (row == 1 && col == 2) 0.26f else 0.08f
                        Box(Modifier.size(18.dp).background(colors.primary.copy(alpha = opacity), RoundedCornerShape(5.dp)))
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(
                Modifier.size(50.dp).background(colors.surface, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = null, tint = colors.primary)
            }
            Text("Окно", Modifier.semantics { heading() }, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text("Запись в студию маникюра", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ServiceRow(service: Service, open: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = open,
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(46.dp).background(colors.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (service) {
                    Service.Manicure -> Icons.Filled.FavoriteBorder
                    Service.Pedicure -> Icons.Filled.Star
                    Service.Design -> Icons.Filled.Edit
                }
                Icon(icon, contentDescription = null, tint = colors.primary)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(service.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(service.detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Text("${service.minutes} мин · ${service.formattedPrice}", color = colors.primary, style = MaterialTheme.typography.labelLarge)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.primary)
        }
    }
}
