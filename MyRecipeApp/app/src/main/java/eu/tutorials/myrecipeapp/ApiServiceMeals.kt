package eu.tutorials.myrecipeapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

private val retrofitMeal = Retrofit.Builder().baseUrl("https://www.themealdb.com/api/json/v1/1/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()

val recipeMeal: ApiServiceMeals = retrofitMeal.create(ApiServiceMeals::class.java)

interface ApiServiceMeals{
    @GET("search.php")
    suspend fun getMeals(
        @Query("s") mealname : String
    ):MealsResponse


}
