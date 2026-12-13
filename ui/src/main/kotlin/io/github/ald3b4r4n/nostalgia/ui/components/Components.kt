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
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ald3b4r4n.nostalgia.ui.Platform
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
fun Emblem(size: Dp, modifier: Modifier = Modifier, laurel: Boolean = false) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        if (laurel) {
            // Coroa de louros: dois ramos dourados em arco, do pé às laterais do escudo.
            val leaf = Brush.linearGradient(listOf(Brand.GoldLight, Brand.GoldDark))
            for (side in listOf(-1f, 1f)) {
                // O caule: um arco fino do pé até a lateral.
                val stem = Path()
                for (i in 0..20) {
                    val a = Math.toRadians((165.0 - 125.0 * i / 20.0) * side)
                    val x = w / 2f + (kotlin.math.sin(a) * w * 0.44f).toFloat()
                    val y = h * 0.52f - (kotlin.math.cos(a) * w * 0.44f).toFloat()
                    if (i == 0) stem.moveTo(x, y) else stem.lineTo(x, y)
                }
                drawPath(stem, Brand.GoldDark, style = Stroke(w * 0.012f))
                // As folhas, aos pares, apontando para cima ao longo do caule.
                for (i in 0 until 8) {
                    val deg = (160.0 - 15.5 * i) * side
                    val a = Math.toRadians(deg)
                    val cx = w / 2f + (kotlin.math.sin(a) * w * 0.44f).toFloat()
                    val cy = h * 0.52f - (kotlin.math.cos(a) * w * 0.44f).toFloat()
                    val lw = w * 0.11f
                    val lh = w * 0.035f
                    for (out in listOf(1f, -1f)) {
                        val tilt = (-deg + 90.0 * side + 35.0 * out * side).toFloat()
                        val off = Offset(cx + out * w * 0.025f * kotlin.math.cos(a).toFloat() * side, cy + out * w * 0.025f * kotlin.math.sin(a).toFloat())
                        rotate(tilt, off) {
                            drawOval(leaf, Offset(off.x - lw / 2, off.y - lh / 2), Size(lw, lh))
                        }
                    }
                }
            }
        }
        scale(if (laurel) 0.8f else 1f, Offset(w / 2f, h / 2f)) {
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
}

/** Medalhão dourado com um ícone, para os cartões sem ilustração. */
@Composable
fun GoldMedallion(icon: ImageVector, size: Dp) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF26407A), Color(0xFF0E1530))))
            .border(2.dp, Brand.gold, CircleShape)
            .padding(4.dp)
            .border(1.dp, Brand.Gold.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = Brand.Gold, modifier = Modifier.size(size * 0.5f)) }
}

/** Botão principal dourado, com moldura e brilho, como os do jogo. */
@Composable
fun GoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    subtitle: String? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val alpha = if (enabled) 1f else 0.45f
    Box(
        modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Brand.GoldLight, Brand.Gold, Brand.GoldDark)), alpha = alpha)
            .border(2.dp, Brush.verticalGradient(listOf(Color(0xFFFFF1C4), Color(0xFF6B4A12))), shape)
            .padding(3.dp)
            .border(1.dp, Color(0xFF7A5414).copy(alpha = 0.7f * alpha), RoundedCornerShape(9.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 26.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(icon, null, tint = Color(0xFF2A1C00).copy(alpha = alpha), modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
            }
            Column {
                Text(
                    text,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF2A1C00).copy(alpha = alpha),
                )
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF4A3305).copy(alpha = alpha))
                }
            }
        }
    }
}

/** Botão secundário com contorno dourado. */
@Composable
fun GoldOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(Color(0xFF0B1020).copy(alpha = 0.55f))
            .border(1.5.dp, Brand.gold, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = Brand.GoldLight.copy(alpha = alpha), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.titleSmall, color = Brand.GoldLight.copy(alpha = alpha))
    }
}

/**
 * O atalho de partida rápida: um ladrilho escuro de bordas azuis e um raio num
 * medalhão, bem diferente do botão dourado "Jogar", com o mapa e a dificuldade
 * escolhidos na segunda linha.
 */
@Composable
fun QuickPlayTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector,
) {
    val shape = RoundedCornerShape(12.dp)
    val alpha = if (enabled) 1f else 0.45f
    Row(
        modifier
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Color(0xFF1B2C5C), Color(0xFF0D1631))), alpha = 0.92f * alpha)
            .border(1.5.dp, Brush.verticalGradient(listOf(Color(0xFF7FA6FF), Color(0xFF2E4A8F))), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF3B5FC0), Color(0xFF16244F))))
                .border(1.5.dp, Color(0xFF9DBBFF).copy(alpha = alpha), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = Color(0xFFFFE08A).copy(alpha = alpha), modifier = Modifier.size(22.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f, fill = false)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = alpha))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB9C9F2).copy(alpha = alpha),
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Uma ilustração do launcher (assets no Android, recursos no Windows), lembrada entre recomposições. */
@Composable
fun rememberArt(name: String): ImageBitmap? {
    val platform = LocalPlatform.current
    return remember(name) { platform?.imageResource(name) }
}

val LocalPlatform = staticCompositionLocalOf<Platform?> { null }
