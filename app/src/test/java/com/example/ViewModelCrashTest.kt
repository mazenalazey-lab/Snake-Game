package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.viewmodel.GameViewModel
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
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
