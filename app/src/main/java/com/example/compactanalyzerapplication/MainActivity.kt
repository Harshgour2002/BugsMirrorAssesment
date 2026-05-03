package com.example.compactanalyzerapplication

import RiskGaugeView
import VulnerableAppInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Icon // Correct for Material 3
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.VerticalAlignmentLine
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Security Insights", fontWeight = FontWeight.Bold)
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            //Gauge
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
            AndroidView(
                factory = { context -> RiskGaugeView(context) },
                update = { it.setScore(score) },
                modifier = Modifier
                    .width(250.dp)
                    .height(200.dp)
            )
        }

            Spacer(modifier = Modifier.height(16.dp))

            //Button
            Button(
                onClick = {
                    isLoading = true
                    resultList = emptyList()
                    viewModel.scan()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Start Scan")
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Loading
            if (isLoading) {
                CircularProgressIndicator()
            }

            Spacer(modifier = Modifier.height(16.dp))

            //Results
            LazyColumn {
                items(resultList) { app ->
                    ExpandableAppItem(app)
                }
            }
        }
    }

    //Observe Flow (IMPORTANT FIX)
    LaunchedEffect(state) {
        state?.let { result ->
            isLoading = true

            result.onSuccess { list ->
                isLoading = false
                resultList = list
                score = viewModel.getRiskScore(list)
            }
        }
    }
}

@Composable
fun ExpandableAppItem(app: VulnerableAppInfo) {

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {

        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(12.dp)
        ) {

            //App Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
            Text(
                text = app.appName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
                Icon(
                    imageVector = if (expanded)
                        Icons.Default.KeyboardArrowUp
                    else
                        Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            //Counts

                Text(
                    text = "Activities: ${app.exportedActivities.size}, " +
                            "Services: ${app.exportedServices.size}, " +
                            "Receivers: ${app.exportedReceivers.size}"
                )


                if (expanded) {

                    Spacer(modifier = Modifier.height(8.dp))

                    // Activities
                    if (app.exportedActivities.isNotEmpty()) {
                        Text("Activities:", fontWeight = FontWeight.SemiBold)
                        app.exportedActivities.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    // Services
                    if (app.exportedServices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Services:", fontWeight = FontWeight.SemiBold)
                        app.exportedServices.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    // Receivers
                    if (app.exportedReceivers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Receivers:", fontWeight = FontWeight.SemiBold)
                        app.exportedReceivers.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

        }
    }
}