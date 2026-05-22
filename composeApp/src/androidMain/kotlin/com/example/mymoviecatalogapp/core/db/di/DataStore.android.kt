package com.example.mymoviecatalogapp.data.db.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

actual fun createDataStore(): DataStore<Preferences> {
    val context: Context = org.koin.mp.KoinPlatform.getKoin().get()

    return PreferenceDataStoreFactory.createWithPath(
        produceFile = {
            context.filesDir.resolve(DATASTORE_FILE_NAME).absolutePath.toPath()
        }
    )
}