package com.example.firstapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.firstapp.ui.theme.FirstAppTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirstAppTheme {
                // A surface container using the 'background' color from the theme
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    UnitConverter()
                }
            }
        }
    }
}

@Composable
fun UnitConverter() {

    var inputValue by remember { mutableStateOf("") }
    var outputValue by remember { mutableStateOf("") }
    var inputUnit by remember { mutableStateOf("Meter") }
    var outputUnit by remember { mutableStateOf("Meter") }
    var inputExpanded by remember { mutableStateOf(false) }
    var outputExpanded by remember { mutableStateOf(false) }
    val conversionFactor = remember { mutableStateOf(1.00) }
    val oConversionFactor = remember { mutableStateOf(1.00) }

    fun Converter()
    {
       val inputDouble = inputValue.toDoubleOrNull() ?: 0.0
       val result = (inputDouble* conversionFactor.value *100/oConversionFactor.value).roundToInt()/ 100.0
       outputValue = result.toString()
    }

    Column(
        modifier=Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Unit Converter",style = MaterialTheme.typography.headlineMedium, color = Color.Black, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = inputValue,
            onValueChange = {
                inputValue=it
                Converter() },
            label = {Text("Enter Value")}
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row {
            Box()
            {
                //Input Button
                Button(onClick = { inputExpanded=true })
                {
                    Text(text=inputUnit)
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "")
                }
                DropdownMenu(expanded = inputExpanded, onDismissRequest = { inputExpanded=false })
                {
                    DropdownMenuItem(
                        text = { Text("Centimeter") },
                        onClick = {
                            inputExpanded=false
                            inputUnit="Centimeter"
                            conversionFactor.value=0.01
                            Converter()
                        })
                    DropdownMenuItem(
                        text = { Text("Meter") },
                        onClick = {
                            inputExpanded=false
                            inputUnit="Meter"
                            conversionFactor.value=1.0
                            Converter()
                        })
                    DropdownMenuItem(
                        text = { Text("Feet") },
                        onClick = {
                            inputExpanded=false
                            inputUnit="Feet"
                            conversionFactor.value=0.3048
                            Converter()
                        })

                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Box()
            {
                //Output Button
                Button(onClick = { outputExpanded=true })
                {
                    Text(text=outputUnit)
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "")
                }
                DropdownMenu(expanded = outputExpanded, onDismissRequest = { outputExpanded=false })
                {
                    DropdownMenuItem(
                        text = { Text("Centimeter") },
                        onClick = {
                            outputExpanded=false
                            outputUnit="Centimeter"
                            oConversionFactor.value=0.01
                            Converter()

                        })
                    DropdownMenuItem(
                        text = { Text("Meter") },
                        onClick = {
                            outputExpanded=false
                            outputUnit="Meter"
                            oConversionFactor.value=1.00
                            Converter()
                        })
                    DropdownMenuItem(
                        text = { Text("Feet") },
                        onClick = {
                            outputExpanded=false
                            outputUnit="Feet"
                            oConversionFactor.value=0.3048
                            Converter()
                        })

                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Result $outputValue $outputUnit", style = MaterialTheme.typography.headlineSmall)
    }

}



@Preview(showBackground = true)
@Composable
fun UnitConverterPreview() {
    UnitConverter()
}