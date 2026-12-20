package com.thatsn4n.toolsboxz.repository
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.thatsn4n.toolsboxz.model.Settings
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import org.json.JSONArray
private val Context.store by preferencesDataStore(name = "settings")
class SettingsRepository(private val context: Context) {
    private val mode = stringPreferencesKey("mode"); private val lang = stringPreferencesKey("language"); private val accent = stringPreferencesKey("accent")
    private val fav = stringSetPreferencesKey("favorites"); private val recent = stringPreferencesKey("recent")
    val settings = context.store.data.map { p -> Settings(p[mode] ?: "system", p[lang] ?: "id", p[accent] ?: "blue", p[fav] ?: emptySet(), (p[recent] ?: "").split(",").filter { it.isNotEmpty() }) }
    suspend fun setMode(v: String) { require(v in listOf("system","dark","light")); context.store.edit { it[mode] = v } }
    suspend fun setLanguage(v: String) { require(v in listOf("id","en")); context.store.edit { it[lang] = v } }
    suspend fun setAccent(v: String) { require(v in listOf("blue","purple","teal")); context.store.edit { it[accent] = v } }
    suspend fun toggleFavorite(id: String) { context.store.edit { p -> val s = p[fav] ?: emptySet(); p[fav] = if (id in s) s - id else s + id } }
    suspend fun visit(id: String) { context.store.edit { p -> val old = (p[recent] ?: "").split(",").filter { it.isNotEmpty() && it != id }; p[recent] = (listOf(id) + old).take(10).joinToString(",") } }
    suspend fun backup(): String {
        val p = context.store.data.firstValue()
        return JSONObject().put("version", 1).put("mode", p[mode] ?: "system").put("language", p[lang] ?: "id").put("accent", p[accent] ?: "blue").put("favorites", JSONArray((p[fav] ?: emptySet()).toList())).put("recent", p[recent] ?: "").toString()
    }
    suspend fun restore(json: String, validIds: Set<String>) {
        val o = JSONObject(json); require(o.getInt("version") == 1)
        val m = o.getString("mode"); val l = o.getString("language"); val a = o.getString("accent")
        require(m in listOf("system","dark","light") && l in listOf("id","en") && a in listOf("blue","purple","teal"))
        val arr = o.getJSONArray("favorites"); val f = (0 until arr.length()).map { arr.getString(it) }.filter { it in validIds }.toSet()
        val r = o.optString("recent", "").split(",").filter { it in validIds }.distinct().take(10)
        context.store.edit { it[mode] = m; it[lang] = l; it[accent] = a; it[fav] = f; it[recent] = r.joinToString(",") }
    }
}
private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.firstValue(): T = this.first()
