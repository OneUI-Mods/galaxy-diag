package dev.ryuya.galaxydiag

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.util.concurrent.Future

internal class MainViewModel(application: Application) : AndroidViewModel(application) {
    data class State(
        val support: DeviceSupport.State,
        val checkingSupport: Boolean = false,
        val operation: String? = null,
        val result: RootRunner.Result? = null,
        val launchNsg: Boolean = false,
    )

    enum class DialogRequest {
        ABOUT, APPEARANCE, DISABLE, DETAILS, NSG_MISSING, NSG_UNAVAILABLE,
    }

    private val context = application.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val updates = MutableLiveData(State(DeviceSupport.quickCheck()))
    val state: LiveData<State> = updates
    private var current: State
        get() = checkNotNull(updates.value)
        set(value) { updates.value = value }

    var pendingDialog: DialogRequest? = null
    private var started = false
    private var cleared = false
    private var work: Future<*>? = null

    fun start(freshLaunch: Boolean) {
        if (started) return
        started = true
        when (current.support) {
            DeviceSupport.State.UNSUPPORTED -> return
            DeviceSupport.State.UNKNOWN -> checkSupport(0, freshLaunch)
            DeviceSupport.State.SUPPORTED -> ready(freshLaunch)
        }
    }

    fun retrySupport() {
        if (current.support == DeviceSupport.State.UNKNOWN && !current.checkingSupport) {
            checkSupport(0, true)
        }
    }

    private fun checkSupport(attempt: Int, applyWhenReady: Boolean) {
        current = current.copy(checkingSupport = true)
        work = RootRunner.executor.submit {
            val support = CommandOutput.unlessCancelled { DeviceSupport.resolve() }
            handler.post {
                if (cleared) return@post
                when {
                    support == DeviceSupport.State.SUPPORTED -> ready(applyWhenReady)
                    support == DeviceSupport.State.UNKNOWN && DiagProtocol.shouldRetry(attempt, true) ->
                        handler.postDelayed({ checkSupport(attempt + 1, applyWhenReady) }, 1_000)
                    else -> current = State(support ?: DeviceSupport.State.UNKNOWN)
                }
            }
        }
    }

    private fun ready(applyWhenReady: Boolean) {
        current = State(DeviceSupport.State.SUPPORTED, result = RootRunner.saved(context))
        if (applyWhenReady) operate("enable")
    }

    fun operate(operation: String, launchNsg: Boolean = false) {
        if (current.support != DeviceSupport.State.SUPPORTED || current.operation != null) return
        current = current.copy(operation = operation, launchNsg = launchNsg)
        work = RootRunner.executor.submit {
            val result = CommandOutput.unlessCancelled {
                RootRunner.run(context, operation, launchNsg)
            }
            handler.post {
                if (cleared) return@post
                if (result != null) RootRunner.save(context, result)
                current = current.copy(
                    operation = null,
                    result = result ?: current.result,
                    launchNsg = launchNsg && result?.canLaunchNsg == true,
                )
            }
        }
    }

    // 再生成や再開時に同じ起動要求を再送しないよう、起動前に消費する。
    fun consumeLaunch(): Boolean {
        if (current.operation != null || !current.launchNsg) return false
        current = current.copy(launchNsg = false)
        return true
    }

    override fun onCleared() {
        cleared = true
        handler.removeCallbacksAndMessages(null)
        work?.cancel(true)
        super.onCleared()
    }
}
