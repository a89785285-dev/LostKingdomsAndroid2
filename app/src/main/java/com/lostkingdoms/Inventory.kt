package com.lostkingdoms
enum class ResourceType { WOOD, STONE, IRON, GOLD, FOOD, FIBER }
data class Inventory(val quantities: MutableMap<ResourceType, Int> = mutableMapOf()) {
    fun add(type: ResourceType, amount: Int = 1) {
        if (amount > 0) quantities[type] = (quantities[type] ?: 0) + amount
    }
    fun remove(type: ResourceType, amount: Int = 1): Boolean {
        val current = quantities[type] ?: 0
        if (amount <= 0 || current < amount) return false
        quantities[type] = current - amount
        return true
    }
}
