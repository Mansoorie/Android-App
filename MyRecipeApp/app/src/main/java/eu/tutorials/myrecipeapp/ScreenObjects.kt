package eu.tutorials.myrecipeapp

sealed class ScreenObjects(val route:String)
{
    object RecipeScreen:ScreenObjects("recipescreen")
    object DetailScreen:ScreenObjects("detailscreen")
    object SearchScreen:ScreenObjects("searchscreen")

}
