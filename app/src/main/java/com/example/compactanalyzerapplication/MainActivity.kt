package com.example.compactanalyzerapplication

import RiskGaugeView
import VulnerableAppInfo
import android.R.color.white
import android.os.Bundle
import android.provider.CalendarContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Icon // Correct for Material 3
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.compactanalyzerapplication.ui.theme.CompactAnalyzerApplicationTheme
import componentAnalyzer
import componentAnalyzerImpl

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel
    private lateinit var analyzer: componentAnalyzer


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        analyzer = componentAnalyzerImpl(this)
        viewModel = MainViewModel(analyzer)
        enableEdgeToEdge()
        setContent {
            CompactAnalyzerApplicationTheme {
                MainScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var resultList by remember { mutableStateOf<List<VulnerableAppInfo>>(emptyList()) }
    var score by remember { mutableStateOf(0) }

    val skyBlue = Color(0xFF0288D1)
    val sunnyYellow = Color(0xFFFFD54F)
    val softBackground = Color(0xFFF7F9FA)
    val deepText = Color(0xFF1A1C1E) // High-contrast dark color for text

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security Insights", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = skyBlue
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(softBackground)
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Safety Score",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.DarkGray, // Darker gray for better readability
                        fontWeight = FontWeight.SemiBold
                    )

                    AndroidView(
                        factory = { context -> RiskGaugeView(context) },
                        update = { it.setScore(score) },
                        modifier = Modifier
                            .size(160.dp)
                            .padding(vertical = 12.dp)
                    )

                    Button(
                        onClick = {
                            isLoading = true
                            resultList = emptyList()
                            viewModel.scan()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp), // Slightly taller for better touch target
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = skyBlue,
                            contentColor = Color.White // Explicit high-contrast content
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Check Device Status",
                                fontSize = 18.sp, // Larger font
                                fontWeight = FontWeight.ExtraBold // Stronger weight
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))

            // 2. Simple Results List
            Box(modifier = Modifier.fillMaxSize()) {
                if (!isLoading && resultList.isEmpty()) {
                    // Friendly Empty State
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(bottom = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            tint = sunnyYellow
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Everything looks great!", color = Color.DarkGray)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(resultList) { app ->
                            AppInsightItem(app)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(state) {
        state?.onSuccess { list ->
            isLoading = false
            resultList = list
            score = viewModel.getRiskScore(list)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppInsightItem(app: VulnerableAppInfo) {
    val activityColor = Color(0xFFE3F2FD)
    val activityText = Color(0xFF1565C0)

    val serviceColor = Color(0xFFFFFDE7)
    val serviceText = Color(0xFFF57F17)

    val receiverColor = Color(0xFFF1F8E9)
    val receiverText = Color(0xFF2E7D32)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(16.dp), // Slightly tighter corners for smaller text
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp), // Balanced padding for smaller text
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = app.appName,
                // Reduced from headlineSmall to titleMedium
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (app.exportedActivities.isNotEmpty()) {
                    ComponentBadge("Activities", app.exportedActivities.size, activityColor, activityText)
                }
                if (app.exportedServices.isNotEmpty()) {
                    ComponentBadge("Services", app.exportedServices.size, serviceColor, serviceText)
                }
                if (app.exportedReceivers.isNotEmpty()) {
                    ComponentBadge("Receivers", app.exportedReceivers.size, receiverColor, receiverText)
                }
            }
        }
    }
}

@Composable
fun ComponentBadge(label: String, count: Int, containerColor: Color, contentColor: Color) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp) // Slightly smaller radius
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), // Slimmer vertical padding
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$count",
                // Reduced to bodyMedium
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                // Reduced to labelMedium for a clean, compact look
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = contentColor
            )
        }
    }
}