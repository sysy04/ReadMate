package com.example.termproject

//리뷰 쓰는 창

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ReviewActivity : AppCompatActivity() {

    private lateinit var imgBookCover: ImageView
    private lateinit var tvBookTitle: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var edtReviewContent: EditText
    private lateinit var btnSaveReview: Button
    private lateinit var btnCancel: Button
    private lateinit var btnSelectPhoto: Button
    private lateinit var photoContainer: LinearLayout

    private lateinit var bookTitle: String
    private var bookCoverUrl: String? = null
    private lateinit var photoUri: Uri
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var currentPhotoPath: String
    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        when {
            granted -> showImageSelectionDialog()
            shouldShowRequestPermissionRationale(getStoragePermission()) -> showPermissionRationaleDialog()
            else -> showPermissionDeniedDialog()
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        when {
            granted -> openCamera()
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> showPermissionRationaleDialog(isCamera = true)
            else -> showPermissionDeniedDialog(isCamera = true)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review)

        initViews()
        setupIntents()
        loadBookData()
        setupClickListeners()
    }

    private fun initViews() {
        imgBookCover = findViewById(R.id.imgBookCover)
        tvBookTitle = findViewById(R.id.tvDialogBookTitle)
        ratingBar = findViewById(R.id.dialogRatingBar)
        edtReviewContent = findViewById(R.id.edtDialogReviewContent)
        btnSaveReview = findViewById(R.id.btnSaveReview)
        btnCancel = findViewById(R.id.btnCancel)
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto)
        photoContainer = findViewById(R.id.reviewPhotoContainer)
    }

    private fun setupIntents() {
        galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    addPhotoToContainer(uri)
                }
            }
        }

        cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                val photoUri = Uri.fromFile(File(currentPhotoPath))
                addPhotoToContainer(photoUri)
            }
        }
    }

    private fun loadBookData() {
        bookTitle = intent.getStringExtra("bookTitle") ?: "제목 없음"
        bookCoverUrl = intent.getStringExtra("bookCoverUrl")

        tvBookTitle.text = bookTitle

        if (!bookCoverUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(bookCoverUrl)
                .placeholder(R.drawable.photo_placeholder_bg)
                .into(imgBookCover)
        } else {
            imgBookCover.setImageResource(R.drawable.photo_placeholder_bg)
        }
    }

    private fun setupClickListeners() {
        btnSelectPhoto.setOnClickListener {
            checkStoragePermission()
        }

        btnSaveReview.setOnClickListener {
            saveReview()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun getStoragePermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    private fun checkStoragePermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                getStoragePermission()
            ) == PackageManager.PERMISSION_GRANTED -> {
                showImageSelectionDialog()
            }
            shouldShowRequestPermissionRationale(getStoragePermission()) -> {
                showPermissionRationaleDialog()
            }
            else -> {
                storagePermissionLauncher.launch(getStoragePermission())
            }
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showPermissionRationaleDialog(isCamera = true)
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun showPermissionRationaleDialog(isCamera: Boolean = false) {
        AlertDialog.Builder(this)
            .setTitle("권한 필요")
            .setMessage(if (isCamera) "사진을 찍기 위해 카메라 권한이 필요합니다."
            else "사진을 선택하기 위해 저장소 접근 권한이 필요합니다.")
            .setPositiveButton("권한 허용") { _, _ ->
                if (isCamera) {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                } else {
                    storagePermissionLauncher.launch(getStoragePermission())
                }
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun showPermissionDeniedDialog(isCamera: Boolean = false) {
        AlertDialog.Builder(this)
            .setTitle("권한 거부됨")
            .setMessage(if (isCamera) "카메라 권한이 없어 사진을 찍을 수 없습니다. 설정에서 권한을 허용해주세요."
            else "저장소 권한이 없어 사진을 선택할 수 없습니다. 설정에서 권한을 허용해주세요.")
            .setPositiveButton("설정으로 이동") { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun showImageSelectionDialog() {
        val options = arrayOf("카메라", "갤러리", "취소")
        AlertDialog.Builder(this)
            .setTitle("사진 첨부하기")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermission()
                    1 -> openGallery()
                    2 -> { /* 취소 */ }
                }
            }
            .show()
    }

    private fun openGallery() {
        try {
            // 시도 1: 표준 갤러리 인텐트
            val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/jpeg", "image/png", "image/gif"))
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            // 시도 2: 모든 파일 접근 인텐트 (안드로이드 11 이상 대응)
            val allFilesIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*"))
                addCategory(Intent.CATEGORY_OPENABLE)
            }

            // 사용 가능한 인텐트 선택
            val chooserIntent = Intent.createChooser(galleryIntent, "Select Image").apply {
                putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(allFilesIntent))
            }

            galleryLauncher.launch(chooserIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "갤러리를 열 수 없습니다: ${e.message}", Toast.LENGTH_SHORT).show()
            // 대체 방법 시도
            openDownloadsFolderDirectly()
        }
    }

    private fun openDownloadsFolderDirectly() {
        val downloadsUri = Uri.parse("content://media/external/downloads")
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(downloadsUri, "resource/folder")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        }

        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "다운로드 폴더를 열 수 없습니다", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCamera() {
        // 1. 카메라 앱 존재 여부 확인 (Android 11+ 대응)
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (cameraIntent.resolveActivity(packageManager) == null) {
            Toast.makeText(this, "카메라 앱을 찾을 수 없습니다\n기본 카메라 앱을 설치해주세요", Toast.LENGTH_LONG).show()
            return
        }

        // 2. 임시 파일 생성
        val photoFile = try {
            createImageFile().also {
                Log.d("CameraDebug", "임시 파일 생성 성공: ${it.absolutePath}")
            }
        } catch (ex: IOException) {
            Log.e("CameraDebug", "파일 생성 실패", ex)
            Toast.makeText(this, "사진 저장 공간을 준비하지 못했습니다", Toast.LENGTH_SHORT).show()
            return
        }

        // 3. FileProvider URI 생성
        val photoUri = try {
            FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                photoFile
            ).also {
                Log.d("CameraDebug", "FileProvider URI: $it")
            }
        } catch (e: IllegalArgumentException) {
            Log.e("CameraDebug", "FileProvider 오류: ${e.message}")
            Toast.makeText(this, "앱 구성 오류 발생", Toast.LENGTH_SHORT).show()
            return
        }

        // 4. 카메라 실행
        try {
            cameraLauncher.launch(photoUri)
        } catch (e: SecurityException) {
            Log.e("CameraDebug", "권한 오류: ${e.message}")
            Toast.makeText(this, "카메라 권한이 거부되었습니다", Toast.LENGTH_SHORT).show()
        } catch (e: ActivityNotFoundException) {
            Log.e("CameraDebug", "카메라 앱 호출 실패: ${e.message}")
            Toast.makeText(this, "카메라를 시작할 수 없습니다", Toast.LENGTH_LONG).show()
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        ).apply {
            currentPhotoPath = absolutePath
        }
    }

    private fun addPhotoToContainer(uri: Uri) {
        val imageView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(200, 200).apply {
                marginEnd = 16
            }
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        Glide.with(this)
            .load(uri)
            .override(200, 200)
            .centerCrop()
            .into(imageView)
        photoContainer.addView(imageView)
    }

    private fun saveReview() {
        val content = edtReviewContent.text.toString().trim()
        val rating = ratingBar.rating.toInt()

        if (content.isEmpty()) {
            Toast.makeText(this, "리뷰 내용을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("reviews", MODE_PRIVATE)
        with(prefs.edit()) {
            putString("${bookTitle}_content", content)
            putInt("${bookTitle}_rating", rating)
            apply()
        }

        val db = FirebaseFirestore.getInstance()
        val user = FirebaseAuth.getInstance().currentUser
        val userId = user?.uid ?: return

        val reviewData = hashMapOf(
            "content" to content,
            "rating" to rating
        )

        db.collection("reviews")
            .document(userId)
            .collection("books")
            .document(bookTitle)
            .set(reviewData)
            .addOnSuccessListener {
                Toast.makeText(this, "리뷰가 저장되었습니다.", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Firebase 저장 실패: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}