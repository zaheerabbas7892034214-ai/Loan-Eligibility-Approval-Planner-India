package com.zaheer.loaneligibility

sealed class Screen(val route: String) {
    object Input : Screen("input")
    object Result : Screen("result")
}
