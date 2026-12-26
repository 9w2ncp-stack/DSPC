package com.smarttuning.dsp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

@Composable
fun CarTopView(
    selectedChannel: Int,
    onSelect: (Int) -> Unit,
    labels: List<String>,
    speakerPositions: List<Offset>,
    onSpeakerPositionChange: (Int, Offset) -> Unit,
    driverPosition: Offset,
    onDriverPositionChange: (Offset) -> Unit,
    dragDriver: Boolean,
    onDragDriverChange: (Boolean) -> Unit
) {
    val canvasSize = remember { mutableStateOf(IntSize.Zero) }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF343940))) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("PETA KABIN • SERET MARKER SPEAKER & DRIVER",
                color = Color.White, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (1..2).forEach { channel ->
                    FilterChip(selected = selectedChannel == channel, onClick = { onSelect(channel) },
                        label = { Text(labels.getOrElse(channel - 1) { "CH$channel" }, color = Color.White) },
                        colors = FilterChipDefaults.filterChipColors(labelColor = Color.White, selectedLabelColor = Color.White, selectedContainerColor = Color(0xFF12617A), containerColor = Color(0xFF424B54)))
                }
            }
            Canvas(
                Modifier.fillMaxWidth().height(300.dp).padding(horizontal = 12.dp)
                    .onSizeChanged { canvasSize.value = it }
                    .pointerInput(selectedChannel, dragDriver, canvasSize.value) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val w = canvasSize.value.width.toFloat().coerceAtLeast(1f)
                            val h = canvasSize.value.height.toFloat().coerceAtLeast(1f)
                            val point = Offset((change.position.x / w).coerceIn(0.04f, 0.96f),
                                (change.position.y / h).coerceIn(0.03f, 0.97f))
                            if (dragDriver) onDriverPositionChange(point)
                            else onSpeakerPositionChange(selectedChannel - 1, point)
                        }
                    }
            ) {
                val carWidth = size.width * 0.48f
                val carHeight = size.height * 0.94f
                val left = (size.width - carWidth) / 2f
                val top = (size.height - carHeight) / 2f
                drawRoundRect(Color(0xFFB8C4CC), Offset(left, top), Size(carWidth, carHeight), CornerRadius(48f, 48f))
                drawRoundRect(Color(0xFF20B8E8), Offset(left, top), Size(carWidth, carHeight), CornerRadius(48f, 48f), style = Stroke(3f))
                drawRoundRect(Color(0xFF263746), Offset(left + carWidth * .14f, top + carHeight * .13f), Size(carWidth * .72f, carHeight * .27f), CornerRadius(24f, 24f))
                drawRoundRect(Color(0xFF8EA4B4), Offset(left + carWidth * .14f, top + carHeight * .13f), Size(carWidth * .72f, carHeight * .27f), CornerRadius(24f, 24f), style = Stroke(2f))
                drawRoundRect(Color(0xFF263746), Offset(left + carWidth * .14f, top + carHeight * .59f), Size(carWidth * .72f, carHeight * .25f), CornerRadius(20f, 20f))
                drawRoundRect(Color(0xFF8EA4B4), Offset(left + carWidth * .14f, top + carHeight * .59f), Size(carWidth * .72f, carHeight * .25f), CornerRadius(20f, 20f), style = Stroke(2f))
                drawRoundRect(Color(0xFF657987), Offset(left + carWidth * .16f, top + carHeight * .43f), Size(carWidth * .68f, carHeight * .13f), CornerRadius(12f, 12f))
                listOf(.22f to .22f, .78f to .22f, .22f to .66f, .78f to .66f).forEach { (x,y) ->
                    drawRoundRect(Color(0xFF19242D), Offset(left - carWidth * .07f + carWidth * (x-.22f), top + carHeight * y), Size(carWidth * .12f, carHeight * .17f), CornerRadius(8f,8f))
                }
                drawLine(Color(0xFF20B8E8), Offset(left + carWidth * .5f, top + carHeight * .04f), Offset(left + carWidth * .5f, top + carHeight * .94f), 2f)
                speakerPositions.forEachIndexed { index, p ->
                    val center = Offset(p.x * size.width, p.y * size.height)
                    drawCircle(if (index == selectedChannel - 1 && !dragDriver) Color(0xFFFFC857) else Color(0xFF20B8E8), 13f, center)
                    drawCircle(Color.White, 4f, center)
                }
                val driver = Offset(driverPosition.x * size.width, driverPosition.y * size.height)
                drawCircle(if (dragDriver) Color(0xFFFFC857) else Color(0xFF42D6A4), 16f, driver)
                drawCircle(Color(0xFF15232B), 7f, driver)
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onDragDriverChange(false) }, modifier = Modifier.weight(1f)) { Text("GERAK SPEAKER CH$selectedChannel") }
                Button(onClick = { onDragDriverChange(true) }, modifier = Modifier.weight(1f)) { Text("GERAK DRIVER") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (3..4).forEach { channel -> FilterChip(selected = selectedChannel == channel, onClick = { onSelect(channel) }, label = { Text(labels.getOrElse(channel - 1) { "CH$channel" }) }) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (5..8).forEach { channel -> FilterChip(selected = selectedChannel == channel, onClick = { onSelect(channel) }, label = { Text(labels.getOrElse(channel - 1) { "CH$channel" }) }) }
            }
            Text(if (dragDriver) "SERET marker hijau/kuning untuk ubah posisi DRIVER." else "SERET marker CH$selectedChannel untuk ubah lokasi speaker. Posisi boleh diletakkan di mana-mana dalam peta.",
                color = Color(0xFF9EABB6), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp))
        }
    }
}
