package com.example.frontend.extrafunc.camerafunc

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.frontend.api.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.InputStream

//서버로 이미지 업로드하는 함수 (Retrofit 사용)
fun uploadImageToServer(context: Context, imageUri: Uri, userId: String, onSuccess: (String) -> Unit) {
    val contentResolver = context.contentResolver
    val inputStream: InputStream? = contentResolver.openInputStream(imageUri)
    if (inputStream == null) {
        Log.e("Upload", "이미지 파일을 읽을 수 없음.")
        return
    }

    val requestBody = inputStream.readBytes().toRequestBody("image/jpeg".toMediaTypeOrNull())
    val filePart = MultipartBody.Part.createFormData("file", "receipt.jpg", requestBody)
    val userIdPart = userId.toRequestBody("text/plain".toMediaTypeOrNull())

    RetrofitClient.instance.uploadReceipt(filePart, userIdPart).enqueue(object :
        Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            if (response.isSuccessful) {
                val responseString = response.body()?.string() ?: ""
                Log.d("Upload", "서버 응답 성공: $responseString")
                onSuccess(responseString)
            } else {
                Log.e("Upload", "서버 응답 오류: ${response.code()}")
            }
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            Log.e("Upload", "네트워크 오류: ${t.message}")
        }
    })
}