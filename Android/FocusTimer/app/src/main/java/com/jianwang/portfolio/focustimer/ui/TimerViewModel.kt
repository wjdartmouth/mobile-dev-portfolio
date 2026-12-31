package com.jianwang.portfolio.focustimer.ui

import android.app.Application
import android.content.Context
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jianwang.portfolio.focustimer.FocusTimerApp
import com.jianwang.portfolio.focustimer.data.FocusSession
import com.jianwang.portfolio.focustimer.data.TimerPhase
import com.jianwang.portfolio.focustimer.data.TimerSettings
import com.jianwang.portfolio.focustimer.data.TimerSessionStore
import com.jianwang.portfolio.focustimer.domain.TimerInstant
import com.jianwang.portfolio.focustimer.domain.TimerSession
import com.jianwang.portfolio.focustimer.domain.TimerMath
import com.jianwang.portfolio.focustimer.service.SessionAlarm
import com.jianwang.portfolio.focustimer.widget.FocusTimerWidget
import java.util.Calendar
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimerUiState(
    val initialized: Boolean = false,
    val phase: TimerPhase = TimerPhase.FOCUS,
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val completedFocusCount: Int = 0,
    val settings: TimerSettings = TimerSettings()
) {
    val progress: Float
        get() = if (totalSeconds == 0) 0f else 1f - remainingSeconds.toFloat() / totalSeconds
    val timeDisplay: String
        get() = TimerMath.clockDisplay(remainingSeconds)
}

class TimerViewModel(app: Application) : AndroidViewModel(app) {
    private val focusApp = app as FocusTimerApp
    private val db = focusApp.database
    private val settingsRepo = focusApp.settingsRepository

    private val _ui = MutableStateFlow(TimerUiState())
    val ui: StateFlow<TimerUiState> = _ui.asStateFlow()

    val history = db.sessions().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val store = TimerSessionStore(app)
    private lateinit var session: TimerSession
    private var tickJob: Job? = null
    private var active = false

    private fun now() = TimerInstant(SystemClock.elapsedRealtime(), System.currentTimeMillis())

    init {
        viewModelScope.launch {
            store.drainHistory(db.sessions())
            val counts = db.sessions().observeFocusCountToday(startOfDayMillis())
            val count = counts.first()
            val settings = settingsRepo.settings.first()
            val instant = now()
            session = store.load()?.let { TimerSession(it, instant) }
                ?: TimerSession(TimerPhase.FOCUS, secondsFor(TimerPhase.FOCUS, settings), count)
            _ui.value = TimerUiState(settings = settings, completedFocusCount = count)
            reconcile(instant, recovering = true)

            launch {
                counts.collect { _ui.value = _ui.value.copy(completedFocusCount = it) }
            }
            settingsRepo.settings.collect { updated ->
                _ui.value = _ui.value.copy(settings = updated)
                val seconds = secondsFor(session.phase, updated)
                if (session.idle && seconds != session.totalSeconds) {
                    session.reset(seconds)
                    commit(now())
                }
            }
        }
    }

    fun setActive(value: Boolean) {
        active = value
        if (!::session.isInitialized) return
        if (value) reconcile(now(), recovering = true)
        else store.save(session.snapshot(now()))
    }

    fun toggle() {
        val instant = now()
        if (expired(instant)) return finish(instant, recovering = true)
        if (session.running) session.pause(instant) else session.start(instant)
        commit(instant)
    }

    fun reset() {
        val instant = now()
        if (expired(instant)) return finish(instant, recovering = true)
        session.reset(secondsFor(session.phase, _ui.value.settings))
        commit(instant)
    }

    fun skip() {
        val instant = now()
        finish(instant, recovering = expired(instant))
    }

    fun updateSettings(transform: (TimerSettings) -> TimerSettings) {
        viewModelScope.launch { settingsRepo.update(transform) }
    }

    private fun expired(instant: TimerInstant) = session.running && session.secondsLeft(instant) == 0

    private fun reconcile(instant: TimerInstant, recovering: Boolean) {
        if (expired(instant)) {
            finish(instant, recovering)
        } else if (recovering) {
            commit(instant)
        } else {
            val seconds = session.secondsLeft(instant)
            _ui.value = _ui.value.copy(remainingSeconds = seconds)
            if (seconds % 5 == 0) publishWidget()
        }
    }

    private fun commit(instant: TimerInstant, completed: FocusSession? = null) {
        tickJob?.cancel()
        val snapshot = session.snapshot(instant)
        store.save(snapshot, completed)
        SessionAlarm.reconcile(getApplication(), snapshot)
        _ui.value = _ui.value.copy(
            initialized = true,
            phase = session.phase,
            totalSeconds = session.totalSeconds,
            remainingSeconds = session.secondsLeft(instant),
            isRunning = session.running
        )
        publishWidget()
        if (!session.running) return
        tickJob = viewModelScope.launch {
            while (true) {
                delay(session.delayMillis(now(), _ui.value.remainingSeconds))
                reconcile(now(), recovering = false)
            }
        }
    }

    private fun finish(instant: TimerInstant, recovering: Boolean) {
        val completed = expired(instant)
        val settings = _ui.value.settings
        val phase = session.phase
        val previous = session.snapshot(instant)
        val record = FocusSession(
            sessionId = previous.id,
            phase = phase.name,
            plannedSeconds = session.totalSeconds,
            completedSeconds = session.totalSeconds - session.secondsLeft(instant),
            completedAt = session.completionMillis(instant),
            wasCompleted = completed && phase == TimerPhase.FOCUS
        )
        session.advance(
            instant, settings.sessionsUntilLongBreak, { secondsFor(it, settings) },
            autoStart = completed && settings.autoStartNext,
            recovering = recovering || !active
        )
        commit(instant, record)
        // The ticker has just been cancelled. Persist history in a sibling job.
        viewModelScope.launch { store.drainHistory(db.sessions()) }
        if (completed && !recovering) {
            SessionAlarm.deliver(getApplication(), previous)
            if (settings.hapticsEnabled) vibrate()
        }
    }

    private fun secondsFor(phase: TimerPhase, settings: TimerSettings): Int =
        TimerMath.secondsFor(phase, settings.focusMinutes, settings.shortBreakMinutes, settings.longBreakMinutes)

    private fun vibrate() {
        val ctx = getApplication<Application>()
        val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val vm = ctx.getSystemService(VibratorManager::class.java)
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun publishWidget() {
        viewModelScope.launch {
            FocusTimerWidget().updateAll(getApplication())
        }
    }

    private fun startOfDayMillis(): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
}
