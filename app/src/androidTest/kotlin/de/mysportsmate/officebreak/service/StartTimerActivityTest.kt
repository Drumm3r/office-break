package de.mysportsmate.officebreak.service

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleCallback
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import de.mysportsmate.officebreak.MainActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class StartTimerActivityTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val timerStateHolder = TimerStateHolder.instance

    private var mainActivity: Activity? = null
    private val stateOnAppStart = ArrayBlockingQueue<TimerState>(1)
    private val lifecycleCallback = ActivityLifecycleCallback { activity, stage ->
        if (activity is MainActivity && stage == Stage.PRE_ON_CREATE) {
            mainActivity = activity
            stateOnAppStart.offer(timerStateHolder.state.value)
        }
    }

    @Before
    fun setUp() {
        instrumentation.runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance().addLifecycleCallback(lifecycleCallback)
        }
    }

    @After
    fun tearDown() {
        // Resetting before the service is in the foreground would crash the process.
        runBlocking {
            withTimeoutOrNull(TIMEOUT_MILLIS) { timerStateHolder.state.first { it is TimerState.Running } }
        }
        DefaultTimerServiceController(context).resetTimer()
        instrumentation.runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance().removeLifecycleCallback(lifecycleCallback)
            mainActivity?.finish()
        }
        instrumentation.waitForIdleSync()
    }

    @Test
    fun opensTheAppWithTheTimerAlreadyRunning() {
        timerStateHolder.update(TimerState.Expired)

        context.startActivity(
            Intent(context, StartTimerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )

        val state = stateOnAppStart.poll(TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
        assertTrue("State when the app opened: $state", state is TimerState.Running)
    }

    private companion object {
        const val TIMEOUT_MILLIS = 10_000L
    }
}
