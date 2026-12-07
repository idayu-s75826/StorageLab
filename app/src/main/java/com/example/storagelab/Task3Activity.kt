
package com.example.storagelab

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask3Binding
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class Task3Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask3Binding

    // STEP 1: Photo Picker
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            b.ivPreview.setImageURI(uri)
            show("Picked: $uri")
        } else {
            show("No image picked")
        }
    }

    // STEP 2: Save document using SAF
    private val createDoc = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write("Receipt #001\nTotal: RM25.00\n".toByteArray())
            }
            show("Saved: $it")
        }
    }

    // STEP 2: Open document using SAF
    private val openDoc = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val text = contentResolver.openInputStream(it)
                ?.bufferedReader()?.use { reader -> reader.readText() }

            show(text ?: "Could not be read")
        }
    }

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask3Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 1: Pick Image
        b.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // STEP 2: Save Document
        b.btnSaveDoc.setOnClickListener {
            createDoc.launch("receipt.txt")
        }

        // STEP 2: Open Document
        b.btnOpenDoc.setOnClickListener {
            openDoc.launch(arrayOf("text/plain"))
        }

        // STEP 3: Save Image to Gallery
        b.btnSaveMedia.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveBitmapToPictures()
            } else {
                show("Requires Android 10 or higher")
            }
        }

        // STEP 4: List Images
        b.btnQueryMedia.setOnClickListener {
            queryImages()
        }

        // STEP 5: Request Image Permission
        b.btnPermission.setOnClickListener {
            requestImagePermission()
        }
    }

    // STEP 3: Create and save a cyan image
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveBitmapToPictures() {

        val bmp = Bitmap.createBitmap(
            400, 400, Bitmap.Config.ARGB_8888
        )

        Canvas(bmp).drawColor(Color.CYAN)

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "task3_${System.currentTimeMillis()}.png"
            )
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/StorageLab"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        if (uri == null) {
            show("Failed to create MediaStore entry")
            return
        }

        contentResolver.openOutputStream(uri)?.use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)

        contentResolver.update(uri, values, null, null)

        show("Saved: $uri")

    }

    // STEP 4: Query images from MediaStore
    private fun queryImages() {

        val projection = arrayOf(
            MediaStore.Images.Media.DISPLAY_NAME
        )

        val cursor = contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC"
        )

        cursor?.use {

            val nameColumn = it.getColumnIndexOrThrow(
                MediaStore.Images.Media.DISPLAY_NAME
            )

            var count = 0

            show("Images found:")

            while (it.moveToNext()) {

                val name = it.getString(nameColumn)
                count++

                if (count <= 5) {
                    show("$count. $name")
                }
            }

            show("Total images: $count")
        } ?: show("Unable to query images.")
    }


    // STEP 5: Request image permission
    private fun requestImagePermission() {

        if (Build.VERSION.SDK_INT >= 33) {

            val permission = android.Manifest.permission.READ_MEDIA_IMAGES

            if (ContextCompat.checkSelfPermission(
                    this,
                    permission
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                show("Image permission already granted")

            } else {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(permission),
                    100
                )
            }

        } else {
            show("READ_MEDIA_IMAGES is only required on Android 13 and above")
        }
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (requestCode == 100) {

            if (grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            ) {
                show("Image permission granted")
            } else {
                show("Image permission denied or limited")
            }
        }
    }

}
