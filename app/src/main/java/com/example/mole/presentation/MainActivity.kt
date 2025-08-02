/* While this template provides a good starting point for using Wear Compose, you can always
 * take a look at https://github.com/android/wear-os-samples/tree/main/ComposeStarter to find the
 * most up to date changes to the libraries and their usages.
 */

package com.example.mole.presentation

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import androidx.wear.tooling.preview.devices.WearDevices
import kotlin.random.Random
import com.example.mole.R
import com.example.mole.presentation.theme.MoleTheme

// Enum para representar el estado de cada hoyo
enum class HoleState {
    EMPTY,  // Hoyo vacío
    MOLE,   // Topo
    BOMB    // Bomba
}

class MainActivity : ComponentActivity() {

    private var gameTimer: CountDownTimer? = null
    private var moleTimer: CountDownTimer? = null
    private var slapSound: MediaPlayer? = null
    private var bombSound: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // sonidos
        slapSound = MediaPlayer.create(this, R.raw.slaps)
        bombSound = MediaPlayer.create(this, R.raw.bomd)

        setContent {
            MoleTheme {
                WhackAMoleWearApp(
                    onPlaySound = {
                        slapSound?.start()
                    },
                    onPlayBombSound = {
                        bombSound?.start()

                    },
                    onStartGame = { onTick, onFinish, onMoleTick ->
                        startGame(onTick, onFinish, onMoleTick)
                    },
                    onStopGame = {
                        stopGame()
                    }
                )
            }
        }
    }

    private fun startGame(
        onTick: (Long) -> Unit,
        onFinish: () -> Unit,
        onMoleTick: () -> Unit
    ) {
        // Timer principal del juego (30 segundos)
        gameTimer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                onTick(millisUntilFinished / 1000)
            }

            override fun onFinish() {
                moleTimer?.cancel()
                onFinish()
            }
        }.start()

        // Timer para mostrar topos y bombas (cada 1500ms)
        moleTimer = object : CountDownTimer(30000, 1500) {
            override fun onTick(millisUntilFinished: Long) {
                onMoleTick()
            }

            override fun onFinish() {}
        }.start()
    }

    private fun stopGame() {
        gameTimer?.cancel()
        moleTimer?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        slapSound?.release()
        bombSound?.release()
        slapSound = null
        bombSound = null
        gameTimer?.cancel()
        moleTimer?.cancel()
    }
}

@Composable
fun WhackAMoleWearApp(
    onPlaySound: () -> Unit = {},
    onPlayBombSound: () -> Unit = {},
    onStartGame: (onTick: (Long) -> Unit, onFinish: () -> Unit, onMoleTick: () -> Unit) -> Unit = { _, _, _ -> },
    onStopGame: () -> Unit = {}
) {
    val context = LocalContext.current

    // Estados del juego
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableLongStateOf(30) }
    var gameStarted by remember { mutableStateOf(false) }
    var gameEnded by remember { mutableStateOf(false) }
    var gameOverReason by remember { mutableStateOf("") } // Razón del game over
    var buttonStates by remember { mutableStateOf(List(9) { HoleState.EMPTY }) }


    // Función para mostrar topo y bombas
    fun showMoleAndBombs() {
        // Limpiar todos los hoyos
        buttonStates = List(9) { HoleState.EMPTY }

        // Generar posiciones aleatorias únicas
        val availablePositions = (0..8).toMutableList()
        val positions = mutableListOf<Int>()


        repeat(3) {
            if (availablePositions.isNotEmpty()) {
                val randomIndex = Random.nextInt(availablePositions.size)
                positions.add(availablePositions.removeAt(randomIndex))
            }
        }

        // Asignar estados a las posiciones seleccionadas
        if (positions.size >= 3) {
            val newStates = buttonStates.toMutableList()
            newStates[positions[0]] = HoleState.MOLE  // Primera posición: topo
            newStates[positions[1]] = HoleState.BOMB  // Segunda posición: bomba
            newStates[positions[2]] = HoleState.BOMB  // Tercera posición: bomba
            buttonStates = newStates
        }
    }

    // Función para verificar golpe
    fun checkHit(index: Int) {
        if (!gameStarted) return

        when (buttonStates[index]) {
            HoleState.MOLE -> {
                // Golpeó al topo - suma puntos
                onPlaySound()
                score++
                val newStates = buttonStates.toMutableList()
                newStates[index] = HoleState.EMPTY
                buttonStates = newStates
            }
            HoleState.BOMB -> {
                // Golpeó una bomba - game over
                onPlayBombSound()
                onStopGame()
                gameStarted = false
                gameEnded = true
                gameOverReason = "¡Bomba!"
                // Limpiar todos los hoyos
                buttonStates = List(9) { HoleState.EMPTY }
            }
            HoleState.EMPTY -> {
                // Golpeó un hoyo vacío - no pasa nada
            }
        }
    }

    // Función para iniciar juego
    fun startGame() {
        score = 0
        timeLeft = 30
        gameStarted = true
        gameEnded = false
        gameOverReason = ""
        buttonStates = List(9) { HoleState.EMPTY }

        onStartGame(
            { time -> timeLeft = time },
            {
                gameStarted = false
                gameEnded = true
                gameOverReason = "Tiempo agotado"
                // Limpiar todos los hoyos
                buttonStates = List(9) { HoleState.EMPTY }
            },
            { showMoleAndBombs() }
        )
    }

    // Función para reiniciar juego
    fun resetGame() {
        onStopGame()
        gameEnded = false
        gameOverReason = ""
        startGame()
    }

    // UI optimizada para WearOS
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = MaterialTheme.colors.background
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.grass),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        if (gameEnded){
            Column (
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()

            ){
                Text(
                    text = "Game Over",
                    color = MaterialTheme.colors.secondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                if (gameOverReason.isNotEmpty()) {
                    Text(
                        text = gameOverReason,
                        color = if (gameOverReason == "¡Bomba!") Color.Red else MaterialTheme.colors.secondaryVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Text(
                    text = "Puntuación: $score",
                    color = MaterialTheme.colors.secondaryVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(
                    onClick = {resetGame()},
                    modifier = Modifier.size(60.dp),
                    colors = ButtonDefaults.primaryButtonColors(MaterialTheme.colors.error)
                ) {
                    Text(
                        "↻",
                        fontSize = 40.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.padding(bottom = 10.dp),
                        color = MaterialTheme.colors.secondaryVariant
                    )
                }
            }
        } else{
            //Layout normal durante el juego
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                // Header con puntuación y tiempo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        text = "S:$score",
                        color = MaterialTheme.colors.secondaryVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "T:$timeLeft",
                        color = MaterialTheme.colors.secondaryVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Botón Start (más pequeño para WearOS)
                if (!gameStarted) {
                    Button(
                        onClick = { startGame() },
                        modifier = Modifier
                            .size(60.dp)
                            .padding(bottom = 8.dp),
                        colors = ButtonDefaults.primaryButtonColors()
                    ) {
                        Text(
                            "GO",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colors.secondaryVariant,
                        )
                    }
                }

                // Grid de botones optimizado para pantalla redonda
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .size(140.dp), // Tamaño reducido para WearOS
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(buttonStates) { index, holeState ->
                        MoleButtonWear(
                            holeState = holeState,
                            onClick = { checkHit(index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoleButtonWear(
    holeState: HoleState,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp) // Tamaño reducido para WearOS
            .clip(CircleShape) // Forma circular para mejor ajuste
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                id = when (holeState) {
                    HoleState.EMPTY -> R.drawable.hole
                    HoleState.MOLE -> R.drawable.topo
                    HoleState.BOMB -> R.drawable.bomb
                }
            ),
            contentDescription = when (holeState) {
                HoleState.EMPTY -> "Hole"
                HoleState.MOLE -> "Mole"
                HoleState.BOMB -> "Bomb"
            },
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

// Preview para WearOS
@Preview(device = WearDevices.SMALL_ROUND, showSystemUi = true)
@Composable
fun WhackAMolePreview() {
    MoleTheme {
        WhackAMoleWearApp()
    }
}
@Preview(device = WearDevices.SQUARE, showSystemUi = true)
@Composable
fun WhackAMoleSquare(){
    MoleTheme {
        WhackAMoleWearApp()
    }
}