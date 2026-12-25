package dev.ryuya.galaxydiag

import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/** 処理をバックグラウンドで順番に実行し、待機中のスレッドを一定時間後に解放する。 */
internal object BackgroundExecutors {
    fun serial(
        name: String,
        daemon: Boolean = false,
        idleMillis: Long = 30_000,
    ): ThreadPoolExecutor =
        ThreadPoolExecutor(
                1,
                1,
                idleMillis,
                TimeUnit.MILLISECONDS,
                LinkedBlockingQueue<Runnable>(),
                { task -> Thread(task, name).apply { isDaemon = daemon } },
            )
            .apply { allowCoreThreadTimeOut(true) }
}
