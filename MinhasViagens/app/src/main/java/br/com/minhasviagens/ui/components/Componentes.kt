package br.com.minhasviagens.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import br.com.minhasviagens.data.StatusViagem

/** Borda padrão dos cards: fina e discreta, sem sombra. */
@Composable
fun bordaCard() = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

/** Etiqueta pequena com o status da viagem. */
@Composable
fun StatusTag(status: StatusViagem, modifier: Modifier = Modifier) {
    val cores = MaterialTheme.colorScheme
    val corPonto = when (status) {
        StatusViagem.PLANEJADA -> cores.onSurfaceVariant
        StatusViagem.CONFIRMADA -> cores.tertiary
        StatusViagem.CONCLUIDA -> cores.outline
    }
    Row(
        modifier = modifier
            .border(1.dp, cores.outlineVariant, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(corPonto, CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = status.rotulo,
            style = MaterialTheme.typography.labelMedium,
            color = cores.onSurface
        )
    }
}

/** Ícone + texto em linha, usado para metadados (datas, orçamento...). */
@Composable
fun Metadado(
    icone: ImageVector,
    texto: String,
    modifier: Modifier = Modifier,
    cor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = cor)
    }
}

/** Título de seção em caixa alta, pequeno e espaçado. */
@Composable
fun TituloSecao(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
