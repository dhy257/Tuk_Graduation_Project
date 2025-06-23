package com.example.frontend.api

import com.example.frontend.model.AnalysisCategoryDetailResponse
import com.example.frontend.model.AnalysisSummaryResponse
import com.example.frontend.model.CartAddRequest
import com.example.frontend.model.CartItem
import com.example.frontend.model.DirectAddRequest
import com.example.frontend.model.FridgeItem
import com.example.frontend.model.LoginRequest
import com.example.frontend.model.RecommendedIngredientsResponse
import com.example.frontend.model.RecommendedWastedIngredientsResponse
import com.example.frontend.model.RegisterRequest
import com.example.frontend.model.SaveReceiptRequest
import com.example.frontend.model.TrendReasonResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

//// 아이템 상태 변경 요청 데이터 클래스
data class UpdateItemStatusRequest(
    val itemId: Int,
    val userId: Int,  // ← 요거 추가
    val status: String
)

interface ApiService {
    @POST("api/user/register")
    fun registerUser(@Body request: RegisterRequest): Call<ResponseBody>
    //fun registerUser(@Body request: RegisterRequest): Call<RegisterResponse>

    @POST("api/user/login")
    fun loginUser(@Body request: LoginRequest): Call<ResponseBody>
    //fun loginUser(@Body request: LoginRequest): Call<LoginResponse>

    @GET("item/storage")
    fun getFridgeItems(@Query("userId") userId: Int): Call<List<FridgeItem>>

    @PUT("/item/status")
    fun updateItemStatus(@Body request: UpdateItemStatusRequest): Call<FridgeItem>

    @POST("/item/direct-add")
    fun directAddItems(@Body request: DirectAddRequest): Call<Void>


    @Multipart
    @POST("receipt/upload?file")
    fun uploadReceipt(
        @Part file: MultipartBody.Part,
        @Part("userId") userId: RequestBody
    ): Call<ResponseBody>

    @POST("/item/save")
    fun saveReceiptItems(@Body request: SaveReceiptRequest): Call<List<FridgeItem>>

    // 장바구니 아이템 추가
    @POST("/api/cart")
    fun addCartItem(@Body request: CartAddRequest): Call<Void>

    // 장바구니 아이템 조회 (유저 ID 기준)
    @GET("/api/cart/{userId}")
    fun getCartItems(@Path("userId") userId: Int): Call<List<CartItem>>

    // 장바구니 아이템 삭제 (아이템 ID 기준)
    @DELETE("/api/cart/item/{itemId}")
    fun deleteCartItem(@Path("itemId") itemId: Int): Call<Void>

    // 장바구니 전체 삭제 (유저 ID 기준)
    @DELETE("/api/cart/{userId}")
    fun clearCart(@Path("userId") userId: Int): Call<Void>

    // 분석 요약 점수 (총점 + 카테고리 점수들)
    @GET("/analysis/summary")
    fun getUserSummary(
        @Query("user_id") userId: Int
    ): Call<AnalysisSummaryResponse>

    @GET("/analysis/category")
    fun getCategoryDetail(
        @Query("user_id") userId: Int,
        @Query("category") categoryName: String //
    ): Call<AnalysisCategoryDetailResponse>


    // 추천 시스템 아이템(사용)
    @GET("/api/recommend/item/{userId}")
    fun getRecommendedItems(
        @Path("userId") userId: Int
    ): Call<RecommendedIngredientsResponse>

    // 추천 시스템 아이템(낭비)
    @GET("/api/recommend/wasted/{userId}")
    fun getRecommendedWastedItems(
        @Path("userId") userId: Int
    ): Call<RecommendedWastedIngredientsResponse>

    // 증가율
    @GET("/api/trend/reason")
    fun getTrendReason(
        @Query("ingredient") ingredientName: String
    ): Call<TrendReasonResponse>

    //캘린더
    // 특정 월에 유통기한 만료 재료가 있는 날짜 조회
    @GET("/item/expiring-dates")
    fun getExpiringDates(
        @Query("year") year: Int,
        @Query("month") month: Int,
        @Query("userId") userId: Int  //반드시 @Query 붙여야 함
    ): Call<List<String>>

    // 특정 날짜의 만료 재료 상세 조회
    @GET("/item/expiring")
    fun getExpiringItems(
        @Query("date") date: String
    ): Call<List<FridgeItem>>

}