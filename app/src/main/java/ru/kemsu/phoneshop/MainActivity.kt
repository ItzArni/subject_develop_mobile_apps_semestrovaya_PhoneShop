package ru.kemsu.phoneshop

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import ru.kemsu.phoneshop.data.*
import ru.kemsu.phoneshop.ui.*

class ShopApp : Application() {
    val repository by lazy {
        val db = Room.databaseBuilder(this, ShopDatabase::class.java, "shop.db").build()
        val json = Json { ignoreUnknownKeys = true }
        val api = Retrofit.Builder().baseUrl("https://dummyjson.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build().create(ShopApi::class.java)
        ShopRepository(db, api)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model = viewModel {
                ShopViewModel((application as ShopApp).repository, createSavedStateHandle())
            }
            Shop(model)
        }
    }
}
