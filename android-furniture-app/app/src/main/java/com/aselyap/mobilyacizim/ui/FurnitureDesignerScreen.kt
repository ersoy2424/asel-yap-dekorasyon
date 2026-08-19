package com.aselyap.mobilyacizim.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class FurnitureItem(
    val id: Int,
    val name: String,
    val color: Color,
    val widthPx: Float,
    val heightPx: Float,
    var topLeft: Offset
)

@Composable
fun FurnitureDesignerScreen() {
    val items = remember { mutableStateListOf<FurnitureItem>() }
    var selectedId by remember { androidx.compose.runtime.mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F6F3))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Mobilya Çizim (Android MVP)", fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                items += FurnitureItem(
                    id = items.size + 1,
                    name = "Dolap",
                    color = Color(0xFF9C7B5B),
                    widthPx = 200f,
                    heightPx = 120f,
                    topLeft = Offset(40f, 40f)
                )
            }) { Text("+ Dolap") }

            Button(onClick = {
                items += FurnitureItem(
                    id = items.size + 1,
                    name = "Masa",
                    color = Color(0xFF5F7A61),
                    widthPx = 160f,
                    heightPx = 90f,
                    topLeft = Offset(60f, 200f)
                )
            }) { Text("+ Masa") }
        }

        Text(
            text = "Sürükle-bırak: Mobilyaları oda planında taşıyabilirsiniz.",
            color = Color.DarkGray
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .pointerInput(items, selectedId) {
                    detectDragGestures(
                        onDragStart = { start ->
                            selectedId = items.lastOrNull { item ->
                                start.x in item.topLeft.x..(item.topLeft.x + item.widthPx) &&
                                    start.y in item.topLeft.y..(item.topLeft.y + item.heightPx)
                            }?.id
                        },
                        onDragEnd = { selectedId = null },
                        onDragCancel = { selectedId = null },
                        onDrag = { _, dragAmount ->
                            val idx = items.indexOfFirst { it.id == selectedId }
                            if (idx >= 0) {
                                val current = items[idx]
                                items[idx] = current.copy(
                                    topLeft = Offset(
                                        x = current.topLeft.x + dragAmount.x,
                                        y = current.topLeft.y + dragAmount.y
                                    )
                                )
                            }
                        }
                    )
                }
        ) {
            drawRect(
                color = Color(0xFFE8E5DE),
                topLeft = Offset(0f, 0f),
                size = size
            )

            items.forEach { item ->
                drawRect(
                    color = item.color,
                    topLeft = item.topLeft,
                    size = androidx.compose.ui.geometry.Size(item.widthPx, item.heightPx)
                )
                drawRect(
                    color = Color.Black.copy(alpha = 0.25f),
                    topLeft = item.topLeft,
                    size = androidx.compose.ui.geometry.Size(item.widthPx, item.heightPx),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )
                drawContext.canvas.nativeCanvas.drawText(
                    item.name,
                    item.topLeft.x + 16f,
                    item.topLeft.y + 40f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 34f
                        isFakeBoldText = true
                    }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.width(140.dp).height(46.dp),
                onClick = { items.clear() }
            ) { Text("Planı Temizle") }
        }
    }
}
