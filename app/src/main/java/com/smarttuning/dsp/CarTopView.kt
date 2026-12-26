package com.smarttuning.dsp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CarTopView(
    selectedChannel: Int,
    onSelect: (Int) -> Unit,
    labels: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF343940))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "PETA KABIN • PILIH CHANNEL",
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (1..2).forEach { channel ->
                    FilterChip(
                        selected = selectedChannel == channel,
                        onClick = { onSelect(channel) },
                        label = { Text(labels.getOrElse(channel - 1) { "CH$channel" }, color = Color.White) },
                        colors = FilterChipDefaults.filterChipColors(labelColor = Color.White, selectedLabelColor = Color.White, selectedContainerColor = Color(0xFF12617A), containerColor = Color(0xFF424B54))
                    )
                }
            }
            Canvas(Modifier.fillMaxWidth().height(210.dp)) {
                val carWidth = size.width * 0.48f
                val carHeight = size.height * 0.94f
                val left = (size.width - carWidth) / 2f
                val top = (size.height - carHeight) / 2f
                drawRoundRect(
                    color = Color(0xFFB8C4CC),
                    topLeft = Offset(left, top),
                    size = Size(carWidth, carHeight),
                    cornerRadius = CornerRadius(48f, 48f)
                )
                drawRoundRect(
                    color = Color(0xFF263746),
                    topLeft = Offset(left + carWidth * 0.14f, top + carHeight * 0.13f),
                    size = Size(carWidth * 0.72f, carHeight * 0.27f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = Color(0xFF263746),
                    topLeft = Offset(left + carWidth * 0.14f, top + carHeight * 0.59f),
                    size = Size(carWidth * 0.72f, carHeight * 0.25f),
                    cornerRadius = CornerRadius(20f, 20f)
                )
                drawRoundRect(
                    color = Color(0xFF657987),
                    topLeft = Offset(left + carWidth * 0.16f, top + carHeight * 0.43f),
                    size = Size(carWidth * 0.68f, carHeight * 0.13f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawRoundRect(
                    color = Color(0xFF19242D),
                    topLeft = Offset(left - carWidth * 0.07f, top + carHeight * 0.22f),
                    size = Size(carWidth * 0.12f, carHeight * 0.17f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFF19242D),
                    topLeft = Offset(left + carWidth * 0.95f, top + carHeight * 0.22f),
                    size = Size(carWidth * 0.12f, carHeight * 0.17f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFF19242D),
                    topLeft = Offset(left - carWidth * 0.07f, top + carHeight * 0.65f),
                    size = Size(carWidth * 0.12f, carHeight * 0.17f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color(0xFF19242D),
                    topLeft = Offset(left + carWidth * 0.95f, top + carHeight * 0.65f),
                    size = Size(carWidth * 0.12f, carHeight * 0.17f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawLine(Color(0xFF42D6A4), Offset(left + carWidth * 0.5f, top + carHeight * 0.42f),
                    Offset(left + carWidth * 0.5f, top + carHeight * 0.57f), 3f)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (3..4).forEach { channel ->
                    FilterChip(
                        selected = selectedChannel == channel,
                        onClick = { onSelect(channel) },
                        label = { Text(labels.getOrElse(channel - 1) { "CH$channel" }) }
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (5..8).forEach { channel ->
                    FilterChip(
                        selected = selectedChannel == channel,
                        onClick = { onSelect(channel) },
                        label = { Text(labels.getOrElse(channel - 1) { "CH$channel" }) }
                    )
                }
            }
            Text(
                "Depan kereta di bahagian atas • Belakang / boot di bahagian bawah",
                color = Color.LightGray,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
