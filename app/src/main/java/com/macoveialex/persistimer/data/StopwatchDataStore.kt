package com.macoveialex.persistimer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

object StringSerializer : Serializer<String> {
  override val defaultValue: String = "[]"

  override suspend fun readFrom(input: InputStream): String {
    return input.readBytes().decodeToString()
  }

  override suspend fun writeTo(t: String, output: OutputStream) {
    output.write(t.encodeToByteArray())
  }
}

val Context.stopwatchDataStore: DataStore<String> by dataStore(
  fileName = "stopwatches.json",
  serializer = StringSerializer
)

object StopwatchDataStore {
  suspend fun load(context: Context): String? {
    return try {
      withContext(Dispatchers.IO) {
        context.stopwatchDataStore.data.firstOrNull()
      }
    } catch (e: Exception) {
      e.printStackTrace()
      null
    }
  }

  suspend fun save(context: Context, json: String) {
    withContext(Dispatchers.IO) {
      context.stopwatchDataStore.updateData { json }
    }
  }
}
