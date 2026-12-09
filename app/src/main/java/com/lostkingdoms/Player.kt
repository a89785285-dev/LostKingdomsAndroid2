package com.lostkingdoms
data class Player(
    var x: Float = 0f, var y: Float = 0f, var z: Float = 0f,
    var level: Int = 1, var experience: Int = 0,
    var health: Int = 100, var energy: Int = 100
)
