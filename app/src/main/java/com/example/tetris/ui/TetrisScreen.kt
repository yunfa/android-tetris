package com.example.tetris.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tetris.R
import com.example.tetris.viewmodel.TetrisViewModel

/**
 * Tetris游戏主屏幕
 */
@Composable
fun TetrisScreen(
    viewModel: TetrisViewModel = viewModel()
) {
    val gameState by viewModel.gameState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 标题
        Text(
            text = "TETRIS",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // 游戏信息面板
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 分数
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.score, gameState.score),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.level, gameState.level),
                            fontSize = 16.sp
                        )
                    }
                }

                // 下一个方块
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "下一个",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        NextTetrominoView(
                            tetromino = gameState.nextTetromino,
                            modifier = Modifier.size(100.dp)
                        )
                    }
                }

                // 控制按钮
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { viewModel.togglePause() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    enabled = !gameState.isGameOver
                ) {
                    Text(
                        text = if (gameState.isPaused) {
                            stringResource(R.string.resume)
                        } else {
                            stringResource(R.string.pause)
                        }
                    )
                }

                Button(
                    onClick = { viewModel.startNewGame() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Text(text = stringResource(R.string.new_game))
                }
            }

            // 游戏棋盘
            Box(
                modifier = Modifier
                    .weight(2f)
                    .padding(8.dp)
            ) {
                GameBoardView(
                    board = gameState.board,
                    currentTetromino = gameState.currentTetromino,
                    currentX = gameState.currentX,
                    currentY = gameState.currentY,
                    modifier = Modifier.fillMaxWidth()
                )

                // 游戏结束遮罩
                if (gameState.isGameOver) {
                    Card(
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = stringResource(R.string.game_over),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                }
            }
        }

        // 游戏控制按钮
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { viewModel.moveLeft() },
                enabled = !gameState.isGameOver && !gameState.isPaused,
                modifier = Modifier.size(80.dp)
            ) {
                Text(text = "◀", fontSize = 24.sp)
            }

            Button(
                onClick = { viewModel.rotate() },
                enabled = !gameState.isGameOver && !gameState.isPaused,
                modifier = Modifier.size(80.dp)
            ) {
                Text(text = "↻", fontSize = 24.sp)
            }

            Button(
                onClick = { viewModel.moveRight() },
                enabled = !gameState.isGameOver && !gameState.isPaused,
                modifier = Modifier.size(80.dp)
            ) {
                Text(text = "▶", fontSize = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { viewModel.moveDown() },
                enabled = !gameState.isGameOver && !gameState.isPaused,
                modifier = Modifier.size(80.dp)
            ) {
                Text(text = "▼", fontSize = 24.sp)
            }

            Button(
                onClick = { viewModel.drop() },
                enabled = !gameState.isGameOver && !gameState.isPaused,
                modifier = Modifier.size(80.dp)
            ) {
                Text(text = "⬇", fontSize = 24.sp)
            }
        }
    }
}
