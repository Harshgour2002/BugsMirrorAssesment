import kotlinx.coroutines.flow.Flow

interface componentAnalyzer {
    fun scanVulnerableComponents(): Flow<Result<List<VulnerableAppInfo>>>
    fun calculateRiskScore(apps: List<VulnerableAppInfo>) : Int
}