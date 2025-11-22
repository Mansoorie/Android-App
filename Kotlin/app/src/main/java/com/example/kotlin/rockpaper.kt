package com.example.kotlin

fun main()
{
    val person = Bank("Katariya",1000)

    println("${person.name} have money ${person.amount}")
    person.deposit(200)
    person.deposit(200)
    person.with(200)
    person.trans()
    println("${person.name} have money ${person.amount}")
}
