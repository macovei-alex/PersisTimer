package com.macoveialex.persistimer.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

object ImportManager {
  private const val DATABASE_NAME = "interval_db"
  private const val FILES_PREFIX = "files/"
  private const val NO_DATA_PREFIX = "no_data_files/"
  private const val LEGACY_NO_DATA_PREFIX = "no_backup/"
  private const val DATABASE_PREFIX = "databases/"

  suspend fun importFromZip(context: Context, zipUri: Uri) = withContext(Dispatchers.IO) {
    IntervalDatabase.closeInstance()

    clearDirectoryContents(context.filesDir)
    clearDirectoryContents(context.noBackupFilesDir)
    clearDatabaseFiles(context)

    context.contentResolver.openInputStream(zipUri).use { inputStream ->
      requireNotNull(inputStream) { "Could not open selected export file" }

      ZipInputStream(BufferedInputStream(inputStream)).use { zipInput ->
        var entry = zipInput.nextEntry
        while (entry != null) {
          if (!entry.isDirectory) {
            when {
              entry.name.startsWith(FILES_PREFIX) -> {
                val relativePath = entry.name.removePrefix(FILES_PREFIX)
                writeZipEntrySafely(zipInput, context.filesDir, relativePath)
              }

              entry.name.startsWith(NO_DATA_PREFIX) -> {
                val relativePath = entry.name.removePrefix(NO_DATA_PREFIX)
                writeZipEntrySafely(zipInput, context.noBackupFilesDir, relativePath)
              }

              entry.name.startsWith(LEGACY_NO_DATA_PREFIX) -> {
                val relativePath = entry.name.removePrefix(LEGACY_NO_DATA_PREFIX)
                writeZipEntrySafely(zipInput, context.noBackupFilesDir, relativePath)
              }

              entry.name.startsWith(DATABASE_PREFIX) -> {
                val relativePath = entry.name.removePrefix(DATABASE_PREFIX)
                val dbRoot = context.getDatabasePath(DATABASE_NAME).parentFile
                requireNotNull(dbRoot) { "Database directory is unavailable" }
                writeZipEntrySafely(zipInput, dbRoot, relativePath)
              }
            }
          }
          zipInput.closeEntry()
          entry = zipInput.nextEntry
        }
      }
    }
  }

  private fun clearDirectoryContents(directory: File) {
    if (!directory.exists()) {
      directory.mkdirs()
      return
    }

    directory.listFiles()?.forEach { child ->
      child.deleteRecursively()
    }
  }

  private fun clearDatabaseFiles(context: Context) {
    context.deleteDatabase(DATABASE_NAME)
    val dbFile = context.getDatabasePath(DATABASE_NAME)
    File(dbFile.absolutePath + "-wal").delete()
    File(dbFile.absolutePath + "-shm").delete()
    File(dbFile.absolutePath + "-journal").delete()
  }

  private fun writeZipEntrySafely(zipInput: ZipInputStream, rootDir: File, relativePath: String) {
    if (relativePath.isBlank()) return

    val destination = File(rootDir, relativePath)
    val canonicalRoot = rootDir.canonicalFile
    val canonicalDestination = destination.canonicalFile
    require(canonicalDestination.path.startsWith(canonicalRoot.path + File.separator)) {
      "Blocked unsafe archive path: $relativePath"
    }

    canonicalDestination.parentFile?.mkdirs()
    FileOutputStream(canonicalDestination).use { output ->
      zipInput.copyTo(output)
    }
  }
}