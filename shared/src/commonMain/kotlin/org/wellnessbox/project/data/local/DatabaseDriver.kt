package org.wellnessbox.project.data.local

import app.cash.sqldelight.db.SqlDriver

expect fun createSqlDriver(): SqlDriver

val wellnessDatabase: WellnessDatabase by lazy {
    WellnessDatabase(createSqlDriver())
}
