package com.example.mymoviecatalogapp.data.db.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

expect fun createDataStore(): DataStore<Preferences>

const val DATASTORE_FILE_NAME = "auth.preferences_pb"