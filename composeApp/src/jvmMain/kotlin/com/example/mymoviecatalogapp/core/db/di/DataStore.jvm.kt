package com.example.mymoviecatalogapp.data.db.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

actual fun createDataStore(): DataStore<Preferences> {
    return PreferenceDataStoreFactory.createWithPath(
        produceFile = {
            val homeDir = System.getProperty("user.home")
            "$homeDir/.mymovieapp/$DATASTORE_FILE_NAME".toPath()
        }
    )
}