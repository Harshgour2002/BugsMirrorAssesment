package com.example.compactanalyzerapplication

import RiskGaugeView
import VulnerableAppInfo
import android.R.color.white
import android.os.Bundle
import android.provider.CalendarContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
@Composable
fun MainScreen(viewModel: MainViewModel) {

    val state by viewModel.state.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var resultList by remember { mutableStateOf<List<VulnerableAppInfo>>(emptyList()) }
    var score by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        AndroidView(
            factory = { context -> RiskGaugeView(context) },
            update = { it.setScore(score) },
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE0E0E0),
                contentColor = Color.Black
            ),

            onClick = {
            isLoading = true
            viewModel.scan()
        }){
            Text("Start Scan")
        }

        if (isLoading) {
            CircularProgressIndicator()
        }

        if (!isLoading && resultList.isEmpty()) {
            Text("No vulnerable apps found")
        }

        LazyColumn {
            items(resultList) { app ->
                Text(
                    text = buildString {
                        append(app.appName)
                        append("\n• Activities: ${app.exportedActivities.size}")
                        append("\n• Services: ${app.exportedServices.size}")
                        append("\n• Receivers: ${app.exportedReceivers.size}")
                    },
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }

    // 🔥 OBSERVE FLOW
    LaunchedEffect(state) {
        state?.onSuccess { list ->
            isLoading = false
            resultList = list
            score = viewModel.getRiskScore(list)
        }
    }
}