package org.wellnessbox.project.data.local

import android.app.Activity
import android.app.Application
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import java.lang.ref.WeakReference

object AppContext {
    lateinit var app: Application

    // Referencia débil a la Activity visible; la necesita Credential Manager para
    // mostrar el selector de cuentas de Google. WeakReference evita fugas de memoria.
    var activity: WeakReference<Activity>? = null
}

actual fun createSqlDriver(): SqlDriver =
    AndroidSqliteDriver(WellnessDatabase.Schema, AppContext.app, "wellness.db")
