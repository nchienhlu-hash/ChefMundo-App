package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.ChefMundoRepository
import com.example.ui.ChefMundoAppContent
import com.example.ui.ChefMundoViewModel
import com.example.ui.ChefMundoViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize local Room database
        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "chefmundo_local_db"
        )
        .fallbackToDestructiveMigration()
        .build()

        // Create repository
        val repository = ChefMundoRepository(
            favoriteDao = database.favoriteDao(),
            shoppingDao = database.shoppingDao(),
            recipeNoteDao = database.recipeNoteDao()
        )

        // Initialize ViewModel
        val viewModelFactory = ChefMundoViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[ChefMundoViewModel::class.java]

        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                ChefMundoAppContent(viewModel = viewModel)
            }
        }
    }
}
