package com.smarttuning.dsp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.sp

@Composable
fun CarTopView(
    selectedChannel: Int,
    onSelect: (Int) -> Unit,
    labels: List<String>,
    distanceLabels: List<String>,
    unitLabel: String,
    speakerPositions: List<Offset>,
    onSpeakerPositionChange: (Int, Offset) -> Unit,
    driverPosition: Offset,
    onDriverPositionChange: (Offset) -> Unit,
    dragDriver: Boolean,
    onDragDriverChange: (Boolean) -> Unit
) {
    val canvasSize = remember { mutableStateOf(IntSize.Zero) }
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF343940))) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("DELAY • PETA KABIN", color = Color.White, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (1..2).forEach { ch -> ChannelReadout(ch, selectedChannel, labels, distanceLabels, unitLabel, onSelect, androidx.compose.ui.text.style.TextAlign.Start) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Column(Modifier.width(58.dp), verticalArrangement = Arrangement.spacedBy(42.dp)) {
                    listOf(3, 5).forEach { ChannelReadout(it, selectedChannel, labels, distanceLabels, unitLabel, onSelect, androidx.compose.ui.text.style.TextAlign.Start) }
                }
                Canvas(Modifier.weight(1f).height(390.dp).onSizeChanged { canvasSize.value = it }
                    .pointerInput(selectedChannel, dragDriver, canvasSize.value) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val w = canvasSize.value.width.toFloat().coerceAtLeast(1f)
                            val h = canvasSize.value.height.toFloat().coerceAtLeast(1f)
                            val p = Offset((change.position.x / w).coerceIn(0.04f, 0.96f), (change.position.y / h).coerceIn(0.03f, 0.97f))
                            if (dragDriver) onDriverPositionChange(p) else onSpeakerPositionChange(selectedChannel - 1, p)
                        }
                    }) {
                    val cw = size.width * 0.78f; val ch = size.height * 0.96f
                    val left = (size.width - cw) / 2f; val top = (size.height - ch) / 2f
                    drawRoundRect(Color(0xFF20262D), Offset(left, top), Size(cw, ch), CornerRadius(68f, 68f))
                    drawRoundRect(Color(0xFFE2E7EA), Offset(left, top), Size(cw, ch), CornerRadius(68f, 68f), style = Stroke(3f))
                    drawRoundRect(Color(0xFF354653), Offset(left + cw*.15f, top + ch*.14f), Size(cw*.70f, ch*.25f), CornerRadius(25f,25f))
                    drawRoundRect(Color(0xFF8797A1), Offset(left + cw*.15f, top + ch*.14f), Size(cw*.70f, ch*.25f), CornerRadius(25f,25f), style = Stroke(2f))
                    drawRoundRect(Color(0xFF354653), Offset(left + cw*.15f, top + ch*.60f), Size(cw*.70f, ch*.24f), CornerRadius(22f,22f))
                    drawRoundRect(Color(0xFF8797A1), Offset(left + cw*.15f, top + ch*.60f), Size(cw*.70f, ch*.24f), CornerRadius(22f,22f), style = Stroke(2f))
                    drawRoundRect(Color(0xFF657987), Offset(left + cw*.17f, top + ch*.43f), Size(cw*.66f, ch*.13f), CornerRadius(12f,12f))
                    drawLine(Color(0xFF20B8E8), Offset(left + cw*.5f, top + ch*.04f), Offset(left + cw*.5f, top + ch*.95f), 1.5f)
                    speakerPositions.forEachIndexed { i, p ->
                        val center = Offset(left + p.x*cw, top + p.y*ch)
                        drawCircle(if (i == selectedChannel-1 && !dragDriver) Color(0xFFFFC857) else Color(0xFF20B8E8), 10f, center)
                        drawCircle(Color.White, 3.5f, center)
                    }
                    val driver = Offset(left + driverPosition.x*cw, top + driverPosition.y*ch)
                    drawCircle(if (dragDriver) Color(0xFFFFC857) else Color(0xFF42D6A4), 13f, driver)
                    drawCircle(Color(0xFF15232B), 5f, driver)
                }
                Column(Modifier.width(58.dp), verticalArrangement = Arrangement.spacedBy(42.dp)) {
                    listOf(4, 6).forEach { ChannelReadout(it, selectedChannel, labels, distanceLabels, unitLabel, onSelect, androidx.compose.ui.text.style.TextAlign.End) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (7..8).forEach { ChannelReadout(it, selectedChannel, labels, distanceLabels, unitLabel, onSelect, androidx.compose.ui.text.style.TextAlign.Center) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onDragDriverChange(false) }, modifier = Modifier.weight(1f)) { Text("GERAK SPEAKER CH$selectedChannel", fontSize = 11.sp) }
                Button(onClick = { onDragDriverChange(true) }, modifier = Modifier.weight(1f)) { Text("GERAK DRIVER", fontSize = 11.sp) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                (1..8).forEach { ch -> FilterChip(selected = selectedChannel == ch, onClick = { onSelect(ch) }, label = { Text("CH$ch") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF12617A), selectedLabelColor = Color.White, labelColor = Color.White, containerColor = Color(0xFF424B54))) }
            }
            Text(if (dragDriver) "Seret titik hijau untuk ubah kedudukan pemandu." else "Seret marker channel terpilih pada peta kereta. Pilih channel melalui butang CH1–CH8.", color = Color(0xFF9EABB6))
        }
    }
}

@Composable
private fun ChannelReadout(channel: Int, selected: Int, labels: List<String>, distances: List<String>, unit: String, onSelect: (Int) -> Unit, align: androidx.compose.ui.text.style.TextAlign) {
    Column(horizontalAlignment = when (align) { androidx.compose.ui.text.style.TextAlign.End -> androidx.compose.ui.Alignment.End; androidx.compose.ui.text.style.TextAlign.Center -> androidx.compose.ui.Alignment.CenterHorizontally; else -> androidx.compose.ui.Alignment.Start }) {
        Text(labels.getOrElse(channel-1) { "CH$channel" }, color = if (selected == channel) Color(0xFF20B8E8) else Color(0xFFBFC8CE), fontSize = 11.sp)
        Text(distances.getOrElse(channel-1) { "0.0" } + " " + unit, color = if (selected == channel) Color(0xFF20B8E8) else Color.White, fontSize = 12.sp)
        Text("◖))", color = if (selected == channel) Color(0xFF20B8E8) else Color(0xFF8B9299), fontSize = 15.sp)
        FilterChip(selected = selected == channel, onClick = { onSelect(channel) }, label = { Text("CH$channel", fontSize = 10.sp) })
    }
}
