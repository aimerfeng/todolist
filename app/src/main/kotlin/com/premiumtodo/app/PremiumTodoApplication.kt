package com.premiumtodo.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Premium Todo App.
 * Annotated with @HiltAndroidApp to enable Hilt dependency injection.
 */
@HiltAndroidApp
class PremiumTodoApplication : Application()
