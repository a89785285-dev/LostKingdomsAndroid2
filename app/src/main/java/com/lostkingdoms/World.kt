package com.lostkingdoms
enum class Kingdom(val displayName: String) {
    FOREST("مملكة الغابات"), DESERT("مملكة الرمال"), ICE("مملكة الجليد"),
    FIRE("مملكة النار"), SEA("مملكة البحار"), SKY("مملكة السماء"),
    FORGOTTEN("المملكة المنسية")
}
data class WorldState(
    val unlockedKingdoms: MutableSet<Kingdom> = mutableSetOf(Kingdom.FOREST),
    var discoveredLocations: MutableSet<String> = mutableSetOf()
)
