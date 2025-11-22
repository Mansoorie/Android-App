package eu.tutorials.myrecipeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun RecipeApp(navController: NavHostController) {
    val recipeViewModel: MainViewModel = viewModel()
    val viewstate by recipeViewModel.categoriesState
    val mealState by recipeViewModel.mealState

    NavHost(navController = navController, startDestination = ScreenObjects.RecipeScreen.route) {
        composable(route = ScreenObjects.RecipeScreen.route) {
            RecipeScreen(viewstate = viewstate, navigateToDetail = {
                navController.currentBackStackEntry?.savedStateHandle?.set("cat", it)
                navController.navigate(ScreenObjects.DetailScreen.route)
            }, navigateToSearch = { query ->
                recipeViewModel.fetchMeals(query)
                navController.navigate(ScreenObjects.SearchScreen.route)
            })
        }
        composable(route = ScreenObjects.DetailScreen.route) {
            val category = navController.previousBackStackEntry?.savedStateHandle?.get<Category>("cat") ?: Category("", "", "", "")
            SecondScreen(category = category)
        }
        composable(route = ScreenObjects.SearchScreen.route) {
            ThirdScreen(meals = mealState.list.firstOrNull() ?: Meals("", "", "", "", "", "",
                "", "", "", "", "", "", "",
                "", "", "", "", "", "", "",
                "", "", "", "", "", "",
                "", "", "", "", "", "", "",
                "", "", "", "","","","","","" +
                        "","","","","","","","",
                "","","",""))

        }
    }
}
