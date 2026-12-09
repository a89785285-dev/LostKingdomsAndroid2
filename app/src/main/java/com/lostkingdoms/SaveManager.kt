package com.lostkingdoms
import android.content.Context
/** Basic local save foundation. Versioned structured saves will be added with gameplay systems. */
class SaveManager(context: Context) {
    private val preferences = context.getSharedPreferences("lost_kingdoms_save", Context.MODE_PRIVATE)
    fun savePlayer(player: Player) {
        preferences.edit().putFloat("player_x", player.x).putFloat("player_y", player.y)
            .putFloat("player_z", player.z).putInt("player_level", player.level)
            .putInt("player_xp", player.experience).apply()
    }
    fun loadPlayer(): Player = Player(
        x = preferences.getFloat("player_x", 0f), y = preferences.getFloat("player_y", 0f),
        z = preferences.getFloat("player_z", 0f), level = preferences.getInt("player_level", 1),
        experience = preferences.getInt("player_xp", 0)
    )
}
