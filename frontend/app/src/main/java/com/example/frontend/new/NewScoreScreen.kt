package com.example.frontend.new

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.api.RetrofitClient
import com.example.frontend.model.AnalysisSummaryResponse
import com.example.frontend.screen.fetchAnalysisSummary
import com.example.frontend.screen.getColorForCategory
import com.example.frontend.util.SecurePreferences
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
@Composable
fun NewScoreScreen(navController: NavController) {
    val context = LocalContext.current
    val securePrefs = remember { SecurePreferences.getInstance(context) }
    val userId = securePrefs.getLoginInfo().first ?: -1

    var totalScore by remember { mutableStateOf(0.0) }
    var categoryScores by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    LaunchedEffect(userId) {
        if (userId != -1) {
            fetchAnalysisSummary(userId) { total, categories ->
                totalScore = total
                categoryScores = categories
            }
        }
    }

    Scaffold(
        topBar = { NewTopBar(title = "소비 분석", navController = navController) },
        bottomBar = { NewBottomNav(navController) },
        containerColor = Color(0xFFF2F6FD)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // 총 소비 점수 카드
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "총 소비 점수",
                        fontSize = 16.sp,
                        color = Color(0xFF1045A1),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    ScoreCircleSimple(score = totalScore)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "냉장고의 재료를 소비할수록 점수가 높아집니다",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
            }

            if (categoryScores.isEmpty()) {
                Text(
                    "카테고리 별 점수가 없습니다.",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(categoryScores.entries.toList()) { (category, score) ->
                        CategoryScoreCard(category = category, score = score, navController = navController)
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreCircleSimple(score: Double, modifier: Modifier = Modifier) {
    val ratio = (score / 100f).coerceIn(0.0, 1.0)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(120.dp)
    ) {
        CircularProgressIndicator(
            progress = { ratio.toFloat() },
            strokeWidth = 10.dp,
            color = Color(0xFFFFC107),
            trackColor = Color(0xFFE0E0E0),
            modifier = Modifier.fillMaxSize()
        )
        Text(
            "${score.toInt()}점",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFC107)
        )
    }
}

@Composable
fun CategoryScoreCard(category: String, score: Double, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable { navController.navigate("NewDetailScreen/$category") },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = category,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = (score.toFloat() / 100f).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth(),
                color = getColorForCategory(category),
                trackColor = Color(0xFFE0E0E0)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${score.toInt()}점",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = getColorForCategory(category)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewNewScoreScreen() {
    NewScoreScreen(navController = rememberNavController())
}

@Preview(showBackground = true)
@Composable
fun PreviewScoreCircleSimple() {
    ScoreCircleSimple(score = 75.0)
}
