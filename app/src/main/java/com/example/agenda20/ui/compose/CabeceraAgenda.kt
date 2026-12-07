package com.example.agenda20.ui.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.agenda20.ui.theme.MiAgendaTheme

@Composable
fun CabeceraAgenda(
    total: Int,
    ultimoContacto: String = "",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(16.dp)
            .semantics { heading() }
    ) {
        Text(
            text = "Total contactos: $total",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        if (ultimoContacto.isNotBlank()) {
            Text(
                text = "Último añadido: $ultimoContacto",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CabeceraAgendaPreview() {
    MiAgendaTheme {
        CabeceraAgenda(total = 5, ultimoContacto = "Ana García")
    }
}
