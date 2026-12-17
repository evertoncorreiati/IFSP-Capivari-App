package br.com.minhasviagens.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.minhasviagens.Datas
import br.com.minhasviagens.ViagemViewModel
import br.com.minhasviagens.data.StatusViagem
import br.com.minhasviagens.data.Viagem
import br.com.minhasviagens.ui.components.Metadado
import br.com.minhasviagens.ui.components.StatusTag
import br.com.minhasviagens.ui.components.bordaCard

/** Tela 1: lista de viagens com destaque para a próxima e filtro por status. */
@Composable
fun ListaScreen(
    viewModel: ViagemViewModel,
    aoAdicionar: () -> Unit,
    aoAbrir: (Long) -> Unit
) {
    val estado by viewModel.listaUiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = aoAdicionar,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Nova viagem")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(Modifier.padding(bottom = 8.dp)) {
                    Text("Minhas Viagens", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = when (estado.totalCadastradas) {
                            0 -> "Nenhuma viagem cadastrada"
                            1 -> "1 viagem cadastrada"
                            else -> "${estado.totalCadastradas} viagens cadastradas"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            estado.proxima?.let { proxima ->
                item { ProximaViagemCard(proxima, aoClicar = { aoAbrir(proxima.id) }) }
            }

            if (estado.totalCadastradas > 0) {
                item { FiltroStatus(estado.filtro, viewModel::selecionarFiltro) }
            }

            if (estado.viagens.isEmpty()) {
                item { EstadoVazio(semCadastro = estado.totalCadastradas == 0) }
            } else {
                items(estado.viagens, key = { it.id }) { viagem ->
                    ViagemCard(viagem, aoClicar = { aoAbrir(viagem.id) })
                }
            }
        }
    }
}

@Composable
private fun ProximaViagemCard(viagem: Viagem, aoClicar: () -> Unit) {
    val hoje = Datas.hoje()
    val faltam = Datas.diasEntre(hoje, viagem.dataIda)
    val emAndamento = hoje >= viagem.dataIda

    Card(
        onClick = aoClicar,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(Modifier.padding(24.dp)) {
            Text(
                text = "PRÓXIMA VIAGEM",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        viagem.destino,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (viagem.local.isNotBlank()) {
                        Text(
                            viagem.local,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (emAndamento) "Agora" else faltam.toString(),
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = when {
                            emAndamento -> "em andamento"
                            faltam == 1L -> "dia"
                            else -> "dias"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))
            Spacer(Modifier.height(12.dp))
            Metadado(
                icone = Icons.Outlined.CalendarToday,
                texto = Datas.periodo(viagem.dataIda, viagem.dataVolta),
                cor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun FiltroStatus(selecionado: StatusViagem?, aoSelecionar: (StatusViagem?) -> Unit) {
    val opcoes = listOf<Pair<StatusViagem?, String>>(
        null to "Todas",
        StatusViagem.PLANEJADA to "Planejadas",
        StatusViagem.CONFIRMADA to "Confirmadas",
        StatusViagem.CONCLUIDA to "Concluídas"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opcoes.forEach { (status, rotulo) ->
            FilterChip(
                selected = selecionado == status,
                onClick = { aoSelecionar(status) },
                label = { Text(rotulo) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.Transparent,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
private fun ViagemCard(viagem: Viagem, aoClicar: () -> Unit) {
    Card(
        onClick = aoClicar,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = bordaCard()
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        viagem.destino,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (viagem.local.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Metadado(Icons.Outlined.Place, viagem.local)
                    }
                }
                StatusTag(viagem.status)
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Metadado(Icons.Outlined.CalendarToday, Datas.periodo(viagem.dataIda, viagem.dataVolta))
                if (viagem.status != StatusViagem.CONCLUIDA) {
                    Text(
                        Datas.contagem(viagem.dataIda, viagem.dataVolta),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoVazio(semCadastro: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.FlightTakeoff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (semCadastro) "Sua lista está vazia" else "Nenhuma viagem com este status",
            style = MaterialTheme.typography.titleMedium
        )
        if (semCadastro) {
            Spacer(Modifier.height(4.dp))
            Text(
                "Toque em + para cadastrar sua primeira viagem.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
