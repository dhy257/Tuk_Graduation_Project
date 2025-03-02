package com.example.frontend.screen

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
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
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.frontend.DynamicTopBar
import com.example.frontend.R
import com.example.frontend.Routes
import com.example.frontend.extrafunc.camerafunc.uploadImageToServer
import com.example.frontend.pretendard
import com.example.frontend.utils.SecurePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
@Composable
fun CameraScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    var hasCameraPermission by remember { mutableStateOf(false) }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            hasCameraPermission = isGranted
        }
    // 앱 실행 시 권한 요청
    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    if (!hasCameraPermission) {
        //권한이 없으면 메시지 표시
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("카메라 권한이 필요합니다.", color = Color.White)
        }
        return
    }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }


    val securePrefs = SecurePreferences.getInstance(context)
    val userId = securePrefs.getLoginInfo().first ?: -1  // 로그인된 유저 ID 가져오기
    // 갤러리에서 이미지 선택하는 런처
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
                navController.navigate("ReciptScreen")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(factory = { ctx ->
            val previewView = androidx.camera.view.PreviewView(ctx).apply {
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

        // 탑바 추가
        DynamicTopBar(navController = navController, currentRoute = "CameraScreen")

        // 하단 버튼 UI
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                //하단 바 맞추기
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 갤러리에서 이미지 불러오기 버튼
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(
                        color = Color(0xFF616161),
                        shape = RoundedCornerShape(size = 10.dp)
                    )
                    .clickable {
                        // 갤러리에서 이미지 불러오기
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

            // 셔터 버튼 (shutter.png 사용)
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

                        coroutineScope.launch(Dispatchers.IO) {
                            val capture = imageCapture
                            val imageUri = takePicture(context, capture)
                            imageUri?.let {
                                uploadImageToServer(context, it, userId.toString()) { responseJson ->
                                    navController.previousBackStackEntry?.savedStateHandle?.set("receiptData", responseJson)
                                    navController.navigate("ReciptScreen")
                                }
                            }
                        }

                    }
            )

            // 촬영된 이미지 확인 버튼
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .clickable {
                            navController.navigate(Routes.ReciptScreen)
                        },
                ){
                    Image(
                        modifier = Modifier.size(70.dp), // 아이콘 크기 조정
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


//카메라로 촬영한 사진을 저장하는 함수
fun takePicture(context: Context, imageCapture: ImageCapture?): Uri? {
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_${System.currentTimeMillis()}.jpg")
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpg")
    }

    val resolver = context.contentResolver
    val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

    imageUri?.let {
        val outputOptions = ImageCapture.OutputFileOptions.Builder(resolver, it, contentValues).build()
        imageCapture?.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    Log.d("CameraScreen", "사진 저장 완료: $imageUri")
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("CameraScreen", "사진 촬영 실패: ${exception.message}", exception)
                }
            }
        )
    }
    return imageUri
}


@Preview(showBackground = true)
@Composable
fun CameraScreenPreview() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // 뒤로가기 버튼
        DynamicTopBar(navController = rememberNavController(), currentRoute = "CamerScreen")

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
                    .clickable {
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
                ){
                    Image(
                        modifier = Modifier.size(70.dp), // 아이콘 크기 조정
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