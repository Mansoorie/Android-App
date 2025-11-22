package eu.tutorials.myrecipeapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter



@Composable
fun ThirdScreen(meals: Meals)
{
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally )
    {
        Text(meals.strMeal, textAlign = TextAlign.Center, fontSize = 30.sp, fontWeight = FontWeight.Bold)

        Image(
            painter = rememberAsyncImagePainter(meals.strMealThumb),
            contentDescription = null,
            modifier = Modifier
                .wrapContentSize()
                .aspectRatio(1f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Country - ${meals.strArea}",fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Category - ${meals.strCategory}",fontWeight = FontWeight.Bold)


        Text("Procedure", fontSize = 25.sp)
        Text(meals.strInstructions ,
            textAlign = TextAlign.Justify ,
            modifier = Modifier.verticalScroll(rememberScrollState()))

    }
}



