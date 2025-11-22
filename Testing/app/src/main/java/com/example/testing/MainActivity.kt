package com.example.testing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.testing.ui.theme.TestingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TestingTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    myapp()
                }
            }
        }
    }
}

@Composable

fun myapp()
{
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination ="first" )
    {
        composable(route = "first")
        {
            First()
            {
                name->
                navController.navigate("second/$name")
            }
        }
        composable(route = "second/{name}")
        {
            val name = it.arguments?.getString("name")?:"NO"
            Second(name) {
                navController.navigate("first")
            }
        }
    }

}