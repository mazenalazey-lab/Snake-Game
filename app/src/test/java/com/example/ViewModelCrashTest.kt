package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.viewmodel.GameViewModel
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ViewModelCrashTest {

    @Test
    fun testStartGameAndTick() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GameViewModel(application)
        viewModel.startGame()
        viewModel.resumeGame()
        Thread.sleep(1000)
    }
}
