package org.wellnessbox.project.data.local

import app.cash.sqldelight.db.SqlDriver

actual fun createSqlDriver(): SqlDriver =
    throw UnsupportedOperationException("SQLite not supported on JS")
