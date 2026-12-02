package de.tho.compose.sudoku

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
