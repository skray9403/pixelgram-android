package com.pixelgram.app.update

import com.pixelgram.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class UpdateCheckResult(
    val currentVersionCode: Int,
    val currentVersionName: String,
    val latestRunNumber: Int,
    val latestCommitTitle: String,
    val runUrl: String,
    val hasUpdate: Boolean,
    val error: String? = null
)

object AppUpdater {
    private const val RUNS_API =
        "https://api.github.com/repos/skray9403/pixelgram-android/actions/runs?status=success&per_page=1"

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(RUNS_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "pixelGram-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return@withContext UpdateCheckResult(
                    BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE, "", "https://github.com/skray9403/pixelgram-android/actions",
                    false, "HTTP $code"
                )
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val runs = json.optJSONArray("workflow_runs")
            if (runs == null || runs.length() == 0) {
                return@withContext UpdateCheckResult(
                    BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE, "No builds found",
                    "https://github.com/skray9403/pixelgram-android/actions", false
                )
            }
            val first = runs.getJSONObject(0)
            val runNum = first.optInt("run_number", BuildConfig.VERSION_CODE)
            val title = first.optString("display_title", "Latest CI build")
            val htmlUrl = first.optString("html_url", "https://github.com/skray9403/pixelgram-android/actions")
            UpdateCheckResult(
                currentVersionCode = BuildConfig.VERSION_CODE,
                currentVersionName = BuildConfig.VERSION_NAME,
                latestRunNumber = runNum,
                latestCommitTitle = title,
                runUrl = htmlUrl,
                hasUpdate = runNum > BuildConfig.VERSION_CODE
            )
        } catch (t: Throwable) {
            UpdateCheckResult(
                BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE, "",
                "https://github.com/skray9403/pixelgram-android/actions",
                false, t.message ?: "Network error"
            )
        }
    }
}
