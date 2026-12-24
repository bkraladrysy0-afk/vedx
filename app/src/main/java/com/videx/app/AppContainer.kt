package com.videx.app

import android.content.Context
import com.videx.app.data.local.AccountPreferences
import com.videx.app.data.local.VidexDatabase
import com.videx.app.data.repository.AccountRepository
import com.videx.app.data.repository.ProjectRepository
import com.videx.app.video.VidexWorkScheduler

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val accountPreferences = AccountPreferences(appContext)
    val database = VidexDatabase.getInstance(appContext)

    val accountRepository = AccountRepository(
        context = appContext,
        preferences = accountPreferences
    )

    val projectRepository = ProjectRepository(dao = database.videxDao())
    val workScheduler = VidexWorkScheduler(appContext)
}
