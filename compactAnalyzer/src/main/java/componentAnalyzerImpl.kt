import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.Collections.emptyList
import kotlin.math.min

class componentAnalyzerImpl(private val context: Context) : componentAnalyzer {

    override fun scanVulnerableComponents(): Flow<Result<List<VulnerableAppInfo>>> = flow {
        emit(Result.success(emptyList())) // loading

        val result = mutableListOf<VulnerableAppInfo>()

        val pm = context.packageManager

        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        apps.forEach { app ->

            // skip system apps
            if ((app.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@forEach

            try {
                val packageInfo = pm.getPackageInfo(
                    app.packageName,
                    PackageManager.GET_ACTIVITIES or
                            PackageManager.GET_SERVICES or
                            PackageManager.GET_RECEIVERS
                )

                val activities = packageInfo.activities
                    ?.filter { it.exported && it.permission == null }
                    ?.map { it.name } ?: emptyList()

                val services = packageInfo.services
                    ?.filter { it.exported && it.permission == null }
                    ?.map { it.name } ?: emptyList()

                val receivers = packageInfo.receivers
                    ?.filter { it.exported && it.permission == null }
                    ?.map { it.name } ?: emptyList()

                if (activities.isNotEmpty() || services.isNotEmpty() || receivers.isNotEmpty()) {
                    result.add(
                        VulnerableAppInfo(
                            packageName = app.packageName,
                            appName = pm.getApplicationLabel(app).toString(),
                            exportedActivities = activities,
                            exportedServices = services,
                            exportedReceivers = receivers
                        )
                    )
                }

            } catch (e: Exception) {
                print("Exception occurred ${e.message.toString()}")
            }
        }

        emit(Result.success(result))

    }.flowOn(Dispatchers.IO)

    override fun calculateRiskScore(apps: List<VulnerableAppInfo>): Int {
        val totalIssues = apps.sumOf {
            it.exportedActivities.size +
                    it.exportedServices.size +
                    it.exportedReceivers.size
        }

        return min(100, totalIssues * 5)
    }
}