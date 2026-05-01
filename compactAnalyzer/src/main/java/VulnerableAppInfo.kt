// Data class representing a vulnerable application  
data class VulnerableAppInfo(
    val packageName: String,
    val appName: String,
    val exportedActivities: List<String>,
    val exportedServices: List<String>,
    val exportedReceivers: List<String>
) 