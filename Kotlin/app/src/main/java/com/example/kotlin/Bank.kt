package com.example.kotlin

class Bank (
    var name:String ,
    var amount:Int
)
{
    private var transaction = mutableListOf<String>()
    fun deposit(cash:Int)
    {
        amount += cash
        transaction.add(" $$cash Amount deposited")
    }
    fun with(cash:Int)
    {
        amount -= cash
        transaction.add(" $$cash Amount withdrawed")
    }
    fun trans()
    {
        for(i in transaction)
        {
            println(i)
        }
    }
}