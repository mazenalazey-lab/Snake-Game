package com.example

import android.app.Application
import android.content.Context
import java.io.PrintWriter
import java.io.StringWriter

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        
        Thread.setDefaultUncaughtExceptionHandler { thread, exception ->
            try {
                val prefs = getSharedPreferences("crash_prefs", Context.MODE_PRIVATE)
                val sw = StringWriter()
                exception.printStackTrace(PrintWriter(sw))
                val stackTrace = sw.toString()
                
                // We MUST use commit() here to ensure the log is written synchronously before the process dies.
                prefs.edit()
                    .putString("crash_stack_trace", stackTrace)
                    .putString("crash_message", exception.message ?: "No message provided")
                    .putString("crash_class", exception.javaClass.name)
                    .putBoolean("has_crash", true)
                    .commit()
            } catch (e: Exception) {
                // Ignore errors during crash logging, let the real crash happen.
            }
            
            // Pass the exception to the default handler to let Android kill the app naturally.
            defaultHandler?.uncaughtException(thread, exception)
        }
    }
}
