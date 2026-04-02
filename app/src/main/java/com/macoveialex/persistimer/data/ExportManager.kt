package com.macoveialex.persistimer.data

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ExportManager {
  private const val DATABASE_NAME = "interval_db"

  data class ExportResult(
    val displayName: String,
    val location: String
  )

  suspend fun createExport(context: Context): ExportResult = withContext(Dispatchers.IO) {
    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    val exportName = "persistimer_export_$timestamp.zip"

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, exportName)
        put(MediaStore.MediaColumns.MIME_TYPE, "application/zip")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
      }

      val collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
      val uri = requireNotNull(context.contentResolver.insert(collection, values)) {
        "Could not create export file in Downloads"
      }

      try {
        context.contentResolver.openOutputStream(uri).use { output ->
          requireNotNull(output) { "Could not open Downloads output stream" }
          writeExportZip(context, output)
        }
      } catch (e: Exception) {
        context.contentResolver.delete(uri, null, null)
        throw e
      }

      return@withContext ExportResult(
        displayName = exportName,
        location = "Downloads"
      )
    }

    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    if (!downloadsDir.exists()) {
      downloadsDir.mkdirs()
    }
    val exportFile = File(downloadsDir, exportName)
    FileOutputStream(exportFile).use { output ->
      writeExportZip(context, output)
    }

    ExportResult(
      displayName = exportName,
      location = exportFile.absolutePath
    )
  }

  private fun writeExportZip(context: Context, outputStream: OutputStream) {
    ZipOutputStream(outputStream).use { zipOutput ->
      addDirectoryToZip(context.filesDir, "files", zipOutput)
      addDirectoryToZip(context.noBackupFilesDir, "no_data_files", zipOutput)

      val dbFile = context.getDatabasePath(DATABASE_NAME)
      addFileIfExists(dbFile, "databases/${dbFile.name}", zipOutput)
      addFileIfExists(File(dbFile.absolutePath + "-wal"), "databases/${dbFile.name}-wal", zipOutput)
      addFileIfExists(File(dbFile.absolutePath + "-shm"), "databases/${dbFile.name}-shm", zipOutput)
      addFileIfExists(File(dbFile.absolutePath + "-journal"), "databases/${dbFile.name}-journal", zipOutput)
    }
  }

  private fun addDirectoryToZip(directory: File, zipPrefix: String, zipOutput: ZipOutputStream) {
    if (!directory.exists()) return

    directory.walkTopDown()
      .filter { it.isFile }
      .forEach { file ->
        val relativePath = file.relativeTo(directory).invariantSeparatorsPath
        addFileIfExists(file, "$zipPrefix/$relativePath", zipOutput)
      }
  }

  private fun addFileIfExists(file: File, zipPath: String, zipOutput: ZipOutputStream) {
    if (!file.exists() || !file.isFile) return

    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    BufferedInputStream(FileInputStream(file)).use { input ->
      zipOutput.putNextEntry(ZipEntry(zipPath))
      var read = input.read(buffer)
      while (read >= 0) {
        if (read > 0) {
          zipOutput.write(buffer, 0, read)
        }
        read = input.read(buffer)
      }
      zipOutput.closeEntry()
    }
  }
}