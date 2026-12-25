package ir.hoorivazheh.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GamePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PersistedGameState {
        val raw = prefs.getString(KEY_STATE, null) ?: return PersistedGameState()
        return try {
            val json = JSONObject(raw)
            val coins = json.optInt("coins", GameConstants.INITIAL_COINS).coerceAtLeast(0)
            val currentLevel = json.optInt("currentLevel", 1).coerceIn(1, Chapters.TOTAL_LEVELS)

            val completedArr = json.optJSONArray("completedLevels")
            val completed = HashSet<Int>()
            if (completedArr != null) {
                for (i in 0 until completedArr.length()) {
                    val lvl = completedArr.optInt(i, -1)
                    if (lvl in 1..Chapters.TOTAL_LEVELS) {
                        completed.add(lvl)
                    }
                }
            }

            val activeMap = HashMap<Int, LevelProgressEntry>()
            val activeObj = json.optJSONObject("activeProgress")
            if (activeObj != null) {
                val keys = activeObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val lvl = key.toIntOrNull() ?: continue
                    val entryObj = activeObj.optJSONObject(key) ?: continue
                    activeMap[lvl] = LevelProgressEntry(
                        foundWords = entryObj.optJSONArray("foundWords").toStringSet(),
                        revealedCells = entryObj.optJSONArray("revealedCells").toStringSet(),
                        bonusWordsFound = entryObj.optJSONArray("bonusWordsFound").toStringSet(),
                    )
                }
            }

            val settingsObj = json.optJSONObject("settings")
            val settings = GameSettings(
                sound = settingsObj?.optBoolean("sound", true) ?: true,
                vibration = settingsObj?.optBoolean("vibration", true) ?: true,
                reducedMotion = settingsObj?.optBoolean("reducedMotion", false) ?: false,
            )

            PersistedGameState(
                coins = coins,
                currentLevel = currentLevel,
                completedLevels = completed,
                activeProgress = activeMap,
                settings = settings,
            )
        } catch (_: Exception) {
            PersistedGameState()
        }
    }

    fun save(state: PersistedGameState) {
        try {
            val json = JSONObject()
            json.put("coins", state.coins)
            json.put("currentLevel", state.currentLevel)

            val completedArr = JSONArray()
            state.completedLevels.sorted().forEach { completedArr.put(it) }
            json.put("completedLevels", completedArr)

            val activeObj = JSONObject()
            state.activeProgress.forEach { (lvl, entry) ->
                val entryObj = JSONObject()
                entryObj.put("foundWords", JSONArray(entry.foundWords.toList()))
                entryObj.put("revealedCells", JSONArray(entry.revealedCells.toList()))
                entryObj.put("bonusWordsFound", JSONArray(entry.bonusWordsFound.toList()))
                activeObj.put(lvl.toString(), entryObj)
            }
            json.put("activeProgress", activeObj)

            val settingsObj = JSONObject()
            settingsObj.put("sound", state.settings.sound)
            settingsObj.put("vibration", state.settings.vibration)
            settingsObj.put("reducedMotion", state.settings.reducedMotion)
            json.put("settings", settingsObj)

            prefs.edit().putString(KEY_STATE, json.toString()).apply()
        } catch (_: Exception) {
            // Silently ignore write failures
        }
    }

    fun reset() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        val set = HashSet<String>(length())
        for (i in 0 until length()) {
            val value = optString(i)
            if (value.isNotEmpty()) set.add(value)
        }
        return set
    }

    companion object {
        private const val PREFS_NAME = "hoorivazheh_prefs_v1"
        private const val KEY_STATE = "game_state_json"
    }
}
