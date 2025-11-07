package com.curso.simpledrawapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.curso.simpledrawapp.ui.theme.SimpleDrawAppTheme
import com.curso.simpledrawapp.ui.theme.Pink80
import androidx.compose.ui.Alignment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimpleDrawAppTheme {
                DrawScreen()
            }
        }
    }
}

@Composable
fun DrawScreen() {
    var paths = remember { mutableStateListOf<PathData>() }
    var currentPath = remember { mutableStateOf<PathData?>(null) }
    var brushColor by remember { mutableStateOf(Color.Blue) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 🎨 Lienzo
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F0F0))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPath.value = PathData(mutableListOf(offset))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            currentPath.value?.points?.add(change.position)
                            currentPath.value?.let { paths.add(it.copy(color = brushColor)) }
                        },
                        onDragEnd = {
                            //currentPath.value?.let { paths.add(it.copy(color = brushColor)) }
                            currentPath.value = null
                        }
                    )
                }
        ) {
            paths.forEach { pathData ->
                drawPath(pathData.toPath(), color = pathData.color, style = Stroke(width = 6f))
            }
            currentPath.value?.let {
                drawPath(it.toPath(), color = brushColor, style = Stroke(width = 6f))
            }
        }

        // 🎨 Selector de color
        ColorPicker(
            selectedColor = brushColor,
            onColorSelected = { brushColor = it },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp) // 🔹 más separación del borde
                .navigationBarsPadding() // 🔹 Añadido
        )

        // 🧹 Botón de borrar todo
        FloatingActionButton(
            onClick = { paths.clear() },
            containerColor = Color.Red,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 100.dp) // 🔹 mismo padding que ColorPicker
                .navigationBarsPadding() // 🔹 Añadido
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Borrar todo", tint = Color.White)
        }

    }
}

@Composable
fun ColorPicker(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    // 🔹 Primera fila de colores
    val firstRowColors = listOf(
        Color.Black,
        Color.Red,
        Color.Green,
        Color.Blue,
        Color.Yellow
    )

    // 🔹 Segunda fila de colores
    val secondRowColors = listOf(
        Color.Magenta,
        Color.Cyan,
        Color(0xFFF64E89),
        Color(0xFF4C2204),
        Color(0xFF673AB7)
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp) // espacio entre filas
    ) {
        // 🔹 Primera fila
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            firstRowColors.forEach { color ->
                ColorCircle(color, selectedColor, onColorSelected)
            }
        }

        // 🔹 Segunda fila
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            secondRowColors.forEach { color ->
                ColorCircle(color, selectedColor, onColorSelected)
            }
        }
    }
}

// 🔹 Composable para el círculo de color
@Composable
fun ColorCircle(color: Color, selectedColor: Color, onColorSelected: (Color) -> Unit) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(color, shape = CircleShape)
            .border(
                width = if (color == selectedColor) 3.dp else 1.dp,
                color = if (color == selectedColor) Color.DarkGray else Color.LightGray,
                shape = CircleShape
            )
            .clickable { onColorSelected(color) }
    )
}



data class PathData(
    val points: MutableList<Offset>,
    val color: Color = Color.Black
) {
    fun toPath(): Path {
        val path = Path()
        if (points.isNotEmpty()) {
            path.moveTo(points.first().x, points.first().y)
            for (point in points.drop(1)) {
                path.lineTo(point.x, point.y)
            }
        }
        return path
    }
}




@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SimpleDrawAppTheme {
        Greeting("zzzzzzz")
    }
}

