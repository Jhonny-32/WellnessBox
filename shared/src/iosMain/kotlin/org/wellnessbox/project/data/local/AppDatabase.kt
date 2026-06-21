package org.wellnessbox.project.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual fun createSqlDriver(): SqlDriver =
    NativeSqliteDriver(WellnessDatabase.Schema, "wellness.db")
