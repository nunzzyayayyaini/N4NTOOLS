package com.thatsn4n.toolsboxz.model
data class Tool(val id: String, val idName: String, val enName: String, val category: String) {
    fun name(english: Boolean) = if (english) enName else idName
}
data class Settings(val mode: String = "system", val language: String = "id", val accent: String = "blue", val favorites: Set<String> = emptySet(), val recent: List<String> = emptyList())
