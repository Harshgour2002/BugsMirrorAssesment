import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.Collections.emptyList
import kotlin.math.min

class componentAnalyzerImpl(private val context: Context) : componentAnalyzer {

    override fun scanVulnerableComponents(): Flow<Result<List<VulnerableAppInfo>>> = flow {

        // initial loading state
        emit(Result.success(emptyList()))

        val result = mutableListOf<VulnerableAppInfo>()
        val packageManager = context.packageManager

        val installedApps =
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)

        for (app in installedApps) {

            // skip system apps
            val isSystemApp = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystemApp) continue

            try {
                val packageInfo = packageManager.getPackageInfo(
                    app.packageName,
                    PackageManager.GET_ACTIVITIES or
                            PackageManager.GET_SERVICES or
                            PackageManager.GET_RECEIVERS
                )

                val activityList = mutableListOf<String>()
                val serviceList = mutableListOf<String>()
                val receiverList = mutableListOf<String>()

                // Activities
                if (packageInfo.activities != null) {
                    for (activity in packageInfo.activities) {
                        if (activity.exported && activity.permission == null) {
                            activityList.add(activity.name)
                        }
                    }
                }

                // Services
                if (packageInfo.services != null) {
                    for (service in packageInfo.services) {
                        if (service.exported && service.permission == null) {
                            serviceList.add(service.name)
                        }
                    }
                }

                // Receivers
                if (packageInfo.receivers != null) {
                    for (receiver in packageInfo.receivers) {
                        if (receiver.exported && receiver.permission == null) {
                            receiverList.add(receiver.name)
                        }
                    }
                }

                if (activityList.isNotEmpty() ||
                    serviceList.isNotEmpty() ||
                    receiverList.isNotEmpty()
                ) {

                    val appInfo = VulnerableAppInfo(
                        packageName = app.packageName,
                        appName = packageManager.getApplicationLabel(app).toString(),
                        exportedActivities = activityList,
                        exportedServices = serviceList,
                        exportedReceivers = receiverList
                    )

                    result.add(appInfo)

                    emit(Result.success(result.toList()))

                    Log.d(
                        "SCAN",
                        "Found: ${appInfo.appName} -> A:${activityList.size}, S:${serviceList.size}, R:${receiverList.size}"
                    )
                }

            } catch (e: Exception) {
                Log.e("SCAN_ERROR", "Error scanning ${app.packageName}", e)
            }
        }

        emit(Result.success(result.toList()))

        Log.d("SCAN_DONE", "Total vulnerable apps: ${result.size}")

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