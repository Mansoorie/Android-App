package com.example.shoppinglist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


data class Shopping(val id:Int , var name:String, var qty:Int, var isEditing:Boolean =false)
{}

@Composable
fun ShoppingListApp()
{
    var sItems by remember { mutableStateOf(listOf<Shopping>()) }
    var showDialog by remember { mutableStateOf(false)}
    var iname by remember { mutableStateOf("")}
    var iqty by remember { mutableStateOf("")}
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center
    )
    {
        Button(
            onClick = {showDialog=true},
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        {
            Text("ADD ITEM")
        }
        LazyColumn(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp))
        {
            items(sItems) // sitems is list of Shopping data class
            {
                item ->
                if(item.isEditing)
                {
                    ListEditor(item = item, onEditComplete ={
                        editedName,editedQuantity ->
                        sItems = sItems.map{ it.copy(isEditing = false)}
                        val newItem = sItems.find{it.id==item.id}

                        newItem?.let{
                            it.name = editedName
                            it.qty= editedQuantity
                        }
                    } )
                }
                else
                {
                    ListShower(item = item,
                        onEditClick = {
                        //To Find out which item from list we are editing as a result we set its isediting true
                            sItems=sItems.map{it.copy(isEditing = it.id==item.id)} // it shows iteration of map
                    }, onDeleteClick ={
                            sItems = sItems - item
                    } )
                }

            }
        }
        if(showDialog)
        {
            AlertDialog(
                onDismissRequest = {showDialog = false},
                confirmButton = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween ) 
                                {
                                    Button(onClick = {
                                        if(iname.isNotBlank())
                                        {
                                            val newItem = Shopping(
                                                id= sItems.size +1,
                                                name = iname,
                                                qty = iqty.toInt()
                                                )
                                            sItems += newItem
                                            showDialog=false
                                            iname =""
                                            iqty=""
                                        }
                                    }) {
                                        Text("Add")
                                    }
                                    Button(onClick = { showDialog=false}) {
                                        Text("Cancel")
                                    }
                                    
                                }
                                },
                title = {Text(text = "Add Shopping Item")},
                text = {
                    Column {
                        OutlinedTextField(
                            value = iname,
                            onValueChange ={iname=it},
                            label = {Text("Name")},

                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )

                        OutlinedTextField(
                            value = iqty,
                            onValueChange ={iqty=it},
                            singleLine = true,
                            label = {Text("Quantity")},
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )
                    }
                }
                )
        }
    }
}

@Composable
fun ListShower(
    item:Shopping,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
)
{
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .border(
                border = BorderStroke(2.dp, Color(0xFFA9B8C3)),
                shape = RoundedCornerShape(20)
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    )
    {
        Text(item.name, modifier = Modifier.padding(8.dp),fontSize = 20.sp)
        Text("Qty: ${item.qty}", modifier = Modifier.padding(8.dp),fontSize = 20.sp)
        Row(
            modifier = Modifier.padding(8.dp)
            )
        {
            IconButton(onClick = onEditClick ) {
                Icon(imageVector = Icons.Default.Edit , contentDescription = null)
            }
            IconButton(onClick = onDeleteClick ) {
                Icon(imageVector = Icons.Default.Delete , contentDescription = null)
            }
        }
    }
}


@Composable
fun ListEditor(item:Shopping ,onEditComplete:(String,Int) -> Unit )
{
    var isEditing by remember{ mutableStateOf(item.isEditing) }
    var editedName by remember{ mutableStateOf(item.name) }
    var editedQuantity by remember{ mutableStateOf(item.qty.toString()) }
    
    Row (modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .background(Color.White))
    {
        Column()
        {
            BasicTextField(
                value = editedName,
                onValueChange = {editedName=it},
                singleLine = true,
                modifier = Modifier
                    .padding(8.dp)
                    .wrapContentSize() )
            BasicTextField(
                value = editedQuantity,
                onValueChange = {editedQuantity=it},
                singleLine = true,
                modifier = Modifier
                    .padding(8.dp)
                    .wrapContentSize() )

        }
        Button(onClick = {
            isEditing = false
            onEditComplete(editedName , editedQuantity.toIntOrNull() ?:1)
        } )
        {
            Text("SAVE")
        }
    }
}