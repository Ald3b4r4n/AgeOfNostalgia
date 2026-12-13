package io.github.ald3b4r4n.nostalgia.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.ui.theme.Brand
import io.github.ald3b4r4n.nostalgia.ui.theme.LocalNostalgiaColors

@Composable
fun NostalgiaCard(modifier: Modifier = Modifier, highlight: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalNostalgiaColors.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .clip(shape)
            .background(if (highlight) MaterialTheme.colorScheme.primaryContainer else c.card)
            .border(1.dp, if (highlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else c.cardBorder, shape),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(modifier.padding(top = 8.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 4.dp, height = 18.dp).clip(RoundedCornerShape(2.dp)).background(Brand.gold))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color = MaterialTheme.colorScheme.primary, size: Dp = 42.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.55f)) }
}

@Composable
fun SettingRow(title: String, subtitle: String?, modifier: Modifier = Modifier, trailing: @Composable () -> Unit) {
    Row(modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    SettingRow(title, subtitle) { Switch(checked, onChange) }
}

/** Escolha única entre opções, como fichas que quebram linha (bom no celular e no PC). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceChips(label: String, options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (value, text) ->
                FilterChip(
                    selected = value == selected,
                    onClick = { onSelect(value) },
                    label = { Text(text) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }
    }
}

@Composable
fun GoldProgressBar(progress: Float, modifier: Modifier = Modifier, indeterminate: Boolean = false) {
    val track = LocalNostalgiaColors.current.track
    val shift by rememberInfiniteTransition().animateFloat(
        0f, 1f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
    )
    Box(modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(track)) {
        if (indeterminate) {
            Box(
                Modifier.fillMaxHeight().fillMaxWidth(0.35f).padding(start = 0.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, Brand.Gold, Color.Transparent), startX = shift * 600f - 200f, endX = shift * 600f + 200f)),
            )
        } else {
            Box(Modifier.fillMaxHeight().fillMaxWidth(progress.coerceIn(0f, 1f)).clip(RoundedCornerShape(5.dp)).background(Brand.gold))
        }
    }
}

/**
 * Emblema do Age of Nostalgia: um escudo heráldico com uma torre de castelo e uma coroa.
 * Desenho original, feito com formas simples, igual ao ícone do aplicativo.
 */
@Composable
fun Emblem(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        fun shield(inset: Float) = Path().apply {
            val l = w * 0.14f + inset
            val r = w * 0.86f - inset
            val t = h * 0.10f + inset
            moveTo(l, t)
            lineTo(r, t)
            lineTo(r, h * 0.52f)
            cubicTo(r, h * 0.74f, w * 0.66f, h * 0.86f, w * 0.5f, h * 0.94f - inset)
            cubicTo(w * 0.34f, h * 0.86f, l, h * 0.74f, l, h * 0.52f)
            close()
        }
        drawPath(shield(0f), Brush.linearGradient(listOf(Brand.GoldLight, Brand.GoldDark), Offset(0f, 0f), Offset(w, h)))
        drawPath(shield(w * 0.035f), Brush.verticalGradient(listOf(Brand.Royal, Brand.NightBlue)))
        drawPath(shield(w * 0.035f), Brand.Gold.copy(alpha = 0.5f), style = Stroke(w * 0.008f))
        // Torre com ameias
        val gold = Brush.verticalGradient(listOf(Brand.GoldLight, Brand.Gold, Brand.GoldDark), h * 0.3f, h * 0.8f)
        val tl = w * 0.36f
        val tr = w * 0.64f
        val top = h * 0.40f
        val bottom = h * 0.76f
        drawRect(gold, Offset(tl, top), Size(tr - tl, bottom - top))
        val merlon = (tr - tl) / 5f
        for (i in 0 until 5 step 2) drawRect(gold, Offset(tl + i * merlon, top - h * 0.06f), Size(merlon, h * 0.06f + 1f))
        // Porta em arco
        val door = Path().apply {
            moveTo(w * 0.46f, bottom)
            lineTo(w * 0.46f, h * 0.64f)
            cubicTo(w * 0.46f, h * 0.57f, w * 0.54f, h * 0.57f, w * 0.54f, h * 0.64f)
            lineTo(w * 0.54f, bottom)
            close()
        }
        drawPath(door, Brand.NightBlue)
        // Janela
        drawRect(Brand.NightBlue, Offset(w * 0.485f, h * 0.47f), Size(w * 0.03f, h * 0.06f))
        // Coroa
        val crown = Path().apply {
            val cb = h * 0.30f
            val ct = h * 0.17f
            moveTo(w * 0.38f, cb)
            lineTo(w * 0.36f, ct)
            lineTo(w * 0.44f, h * 0.24f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.56f, h * 0.24f)
            lineTo(w * 0.64f, ct)
            lineTo(w * 0.62f, cb)
            close()
        }
        drawPath(crown, gold)
        drawCircle(Brand.Crimson, w * 0.022f, Offset(w * 0.5f, h * 0.255f))
    }
}
