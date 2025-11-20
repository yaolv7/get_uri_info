package com.example.get_uri_info

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream


/** GetUriInfoPlugin */
class GetUriInfoPlugin : FlutterPlugin, MethodCallHandler {
  /// The MethodChannel that will the communication between Flutter and native Android
  ///
  /// This local reference serves to register the plugin with the Flutter Engine and unregister it
  /// when the Flutter Engine is detached from the Activity
  private lateinit var channel: MethodChannel
  private lateinit var applicationContext: Context
  private lateinit var contentResolver: ContentResolver
  private lateinit var pluginScope: CoroutineScope

  override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
    applicationContext = flutterPluginBinding.getApplicationContext()
    contentResolver = applicationContext.contentResolver
    pluginScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    channel = MethodChannel(flutterPluginBinding.binaryMessenger, "get_uri_info")
    channel.setMethodCallHandler(this)
  }

  override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {

    if (call.method == "getUriInfo") {
      val uri = call.argument<String?>("uri")
      // 如果targetPath不为空，复制uri的文件到指定目录下
      val targetPath = call.argument<String?>("targetPath")

      Log.i("TAG", "线程${Thread.currentThread().name} -- onMethodCall: $uri ---- $targetPath")

      val fileInfo = mutableMapOf<String, Any?>()
      var displayName: String? = null
      Uri.parse(uri)?.let { returnUri ->
        fileInfo["mimeType"] = contentResolver.getType(returnUri)
        Log.i("TAG", "onMethodCall: --- URi获取到了 =  $returnUri")

        val cursor = contentResolver.query(returnUri, null, null, null, null)
        if (cursor != null) {
          Log.i("TAG", "onMethodCall: ---cursor获取到了 cursor.count = ${cursor.count}")

          if (cursor.moveToFirst()) {
            val displayNameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            displayName = if (!cursor.isNull(displayNameIndex)) {
              cursor.getString(displayNameIndex)
            } else {
              null
            }
            fileInfo["filename"] = displayName

            val sizeIndex: Int = cursor.getColumnIndex(OpenableColumns.SIZE)
            fileInfo["size"] = if (!cursor.isNull(sizeIndex)) {
              cursor.getString(sizeIndex).toLongOrNull()
            } else {
              null
            }
          }
          cursor.close()

          if (targetPath.isNullOrEmpty() || displayName.isNullOrEmpty()) {
            result.success(
              fileInfo
            )
          } else {
            val targetFileDir = File(targetPath)
            if (!targetFileDir.exists()) {
              targetFileDir.mkdirs()
            }

            val targetFile = File(targetFileDir, displayName)

            if (targetFile.exists()) {
              fileInfo["copyToPath"] = targetFile.absolutePath
              result.success(
                fileInfo
              )
            } else {
              pluginScope.launch(Dispatchers.IO) {
                copyFileToCache(returnUri, targetFile.absolutePath)
                if (targetFile.exists()) {
                  fileInfo["copyToPath"] = targetFile.absolutePath
                }

                withContext(Dispatchers.Main) {
                  result.success(
                    fileInfo
                  )
                }
              }
            }
          }
        } else {
          result.success(
            fileInfo
          )
          Log.e("TAG", "onMethodCall: 获取不到cursor")
        }
      }
    } else {
      result.notImplemented()
    }
  }

  override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    pluginScope.cancel()
    channel.setMethodCallHandler(null)
  }

  private fun copyFileToCache(uri: Uri, path: String?) {
    var inputStream: InputStream? = null
    var outputStream: OutputStream? = null
    try {
      inputStream = contentResolver.openInputStream(uri)

      if (inputStream != null && !path.isNullOrEmpty()) {
        outputStream = FileOutputStream(File(path))
        val buffer = ByteArray(8192)
        var bytesRead: Int
        var totalBytes: Long = 0

        while ((inputStream.read(buffer).also { bytesRead = it }) != -1) {
          outputStream.write(buffer, 0, bytesRead)
          totalBytes += bytesRead.toLong()
        }

        outputStream.flush()
      }

    } finally {
      inputStream?.close()
      outputStream?.close()
    }
  }
}
