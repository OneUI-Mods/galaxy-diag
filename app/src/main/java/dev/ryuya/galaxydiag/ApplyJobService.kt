package dev.ryuya.galaxydiag

import android.app.job.JobParameters
import android.app.job.JobService
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Future

class ApplyJobService : JobService() {
    private var work: Future<*>? = null
    private var active: JobParameters? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onStartJob(params: JobParameters): Boolean {
        if (DeviceSupport.quickCheck() == DeviceSupport.State.UNSUPPORTED) return false
        val context = applicationContext
        if (!RootRunner.prefs(context).getBoolean("auto_boot", true)) return false
        active = params
        work = RootRunner.executor.submit {
            val outcome = CommandOutput.unlessCancelled {
                val support = DeviceSupport.resolve()
                val result =
                    if (support == DeviceSupport.State.SUPPORTED &&
                        RootRunner.prefs(context).getBoolean("auto_boot", true)
                    ) RootRunner.run(context, "enable") else null
                support to result
            }
            handler.post {
                // 停止済み、または次のジョブが開始済みなら遅れて届いた完了を破棄する。
                if (active !== params) return@post
                active = null
                work = null
                val enabled = RootRunner.prefs(context).getBoolean("auto_boot", true)
                val result = outcome?.second
                if (enabled && result != null) RootRunner.save(context, result)
                jobFinished(params, false)
                val attempt = params.extras.getInt("attempt", 0)
                val retry = outcome?.first == DeviceSupport.State.UNKNOWN || result?.canLaunchNsg == false
                if (retry && DiagProtocol.shouldRetry(attempt, enabled)) {
                    BootReceiver.schedule(context, attempt + 1)
                }
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        active = null
        work?.cancel(true)
        work = null
        return false
    }
}
