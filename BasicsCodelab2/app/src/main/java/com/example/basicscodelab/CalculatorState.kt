package com.example.basicscodelab

data class CalculatorState(
    val expression: String = "0",
    val result: String? = null,
    val isResultDisplayed: Boolean = false
)