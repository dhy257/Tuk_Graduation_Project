package com.example.frontend.new

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.api.RetrofitClient
import com.example.frontend.extrafunc.camerafunc.uploadImageToServer
import com.example.frontend.pretendard
import com.example.frontend.utils.SecurePreferences
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.File

@Composable
fun NewCameraScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    var hasCameraPermission by remember { mutableStateOf(false) }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            hasCameraPermission = isGranted
        }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (!hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("카메라 권한이 필요합니다.", color = Color.White)
        }
        return
    }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            if (userId == -1) {
                Log.e("CameraScreen", "❌ 유저 ID가 없습니다.")
                return@let
            }

            uploadImageToServer(context, it, userId.toString()) { responseJson ->
                navController.currentBackStackEntry?.savedStateHandle?.set("receiptData", responseJson)
                navController.navigate("NewReceiptScreen")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

            cameraProviderFuture.addListener({
                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                val preview = androidx.camera.core.Preview.Builder().build()
                val imageCaptureBuilder = ImageCapture.Builder().build()
                imageCapture = imageCaptureBuilder

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCaptureBuilder
                    )
                    preview.surfaceProvider = previewView.surfaceProvider
                    Log.d("CameraScreen", "CameraX 초기화 완료")
                } catch (e: Exception) {
                    Log.e("CameraScreen", "CameraX 초기화 실패: ${e.message}", e)
                }
            }, ContextCompat.getMainExecutor(context))

            previewView
        }, modifier = Modifier.fillMaxSize())

        DynamicTopBar(navController = navController, currentRoute = "NewCameraScreen")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(color = Color(0xFF616161), shape = RoundedCornerShape(10.dp))
                    .clickable {
                        galleryLauncher.launch("image/*")
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "이미지 불러오기",
                    fontSize = 10.sp,
                    fontFamily = pretendard,
                    fontWeight = FontWeight(500),
                    color = Color.Black
                )
            }

            Image(
                painter = painterResource(id = R.drawable.shutter),
                contentDescription = "셔터 버튼",
                modifier = Modifier
                    .size(80.dp)
                    .clickable {
                        if (userId == -1) {
                            Log.e("CameraScreen", "❌ 유저 ID가 없습니다.")
                            return@clickable
                        }

                        takePictureAndUpload(
                            context, imageCapture, userId.toString(),
                            onSuccess = { responseJson ->
                                navController.currentBackStackEntry?.savedStateHandle?.set("receiptData", responseJson)
                                navController.navigate("NewReceiptScreen")
                            },
                            onError = { errorMessage ->
                                Log.e("CameraScreen", "❌ 업로드 실패: $errorMessage")
                            }
                        )
                    }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .clickable {
                            navController.navigate(Routes.NewReceiptScreen)
                        }
                ) {
                    Image(
                        modifier = Modifier.size(70.dp),
                        painter = painterResource(R.drawable.receipt_icon),
                        contentDescription = "영수증 보기 아이콘"
                    )
                }

                Text(
                    text = "영수증 보기",
                    fontSize = 10.sp,
                    fontFamily = pretendard,
                    fontWeight = FontWeight(500),
                    color = Color.Black
                )
            }
        }
    }
}

fun takePictureAndUpload(
    context: Context,
    imageCapture: ImageCapture?,
    userId: String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    imageCapture?.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                try {
                    val bitmap = imageProxyToBitmap(image)
                    image.close()

                    // Resize and compress
                    val resized = Bitmap.createScaledBitmap(bitmap, 800, 800, true)
                    val outputStream = ByteArrayOutputStream()
                    resized.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                    val compressedBytes = outputStream.toByteArray()

                    val requestBody = compressedBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                    val filePart = MultipartBody.Part.createFormData("file", "receipt.jpg", requestBody)
                    val userIdPart = userId.toRequestBody("text/plain".toMediaTypeOrNull())

                    RetrofitClient.instance.uploadReceipt(filePart, userIdPart)
                        .enqueue(object : Callback<ResponseBody> {
                            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                                if (response.isSuccessful) {
                                    val bodyStr = response.body()?.string() ?: ""
                                    Log.d("Upload", "✅ 서버 응답 성공: $bodyStr")
                                    onSuccess(bodyStr)
                                } else {
                                    Log.e("Upload", "❌ 서버 응답 오류: ${response.code()}")
                                    onError("서버 오류: ${response.code()}")
                                }
                            }

                            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                Log.e("Upload", "❌ 네트워크 오류: ${t.message}")
                                onError("네트워크 오류")
                            }
                        })
                } catch (e: Exception) {
                    image.close()
                    Log.e("Upload", "❌ 처리 중 오류 발생", e)
                    onError("처리 오류: ${e.message}")
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraScreen", "❌ 사진 캡처 실패: ${exception.message}", exception)
                onError("캡처 실패: ${exception.message}")
            }
        }
    )
}

fun imageProxyToBitmap(image: ImageProxy): Bitmap {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}


@Preview(showBackground = true)
@Composable
fun CameraScreenPreview() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        DynamicTopBar(navController = rememberNavController(), currentRoute = "NewCameraScreen")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color.Gray, RoundedCornerShape(10.dp))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "이미지 불러오기",
                    fontSize = 10.sp,
                    fontFamily = pretendard,
                    fontWeight = FontWeight(500),
                    color = Color.Black
                )
            }

            Image(
                painter = painterResource(R.drawable.shutter),
                contentDescription = "셔터 버튼",
                modifier = Modifier
                    .size(80.dp)
                    .clickable { }
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .clickable { },
                ) {
                    Image(
                        modifier = Modifier.size(70.dp),
                        painter = painterResource(R.drawable.receipt_icon),
                        contentDescription = "영수증 보기 아이콘"
                    )
                }

                Text(
                    text = "영수증 보기",
                    fontSize = 10.sp,
                    fontFamily = pretendard,
                    fontWeight = FontWeight(500),
                    color = Color.Black
                )
            }
        }
    }
}
