package com.example.myrpc

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Template(
    val name: String,
    val appId: String,
    val largeImage: String = "",
    val smallImage: String = "",
    val details: String = "",
    val state: String = ""
)

val defaultTemplates = listOf(
    Template("Minecraft", "APP_ID_MINECRAFT", "mc_large", "", "Survival", "In the Overworld"),
    Template("Fortnite", "APP_ID_FORTNITE", "fn_large", "", "Battle Royale", "Squad"),
)

class TemplateStore(ctx: Context) {
    private val p = ctx.getSharedPreferences("templates", Context.MODE_PRIVATE)

    fun load(): List<Template> {
        val s = p.getString("list", null) ?: return emptyList()
        val a = JSONArray(s)
        return List(a.length()) {
            val o = a.getJSONObject(it)
            Template(o.getString("name"), o.getString("appId"), o.optString("large"),
                o.optString("small"), o.optString("details"), o.optString("state"))
        }
    }

    fun save(list: List<Template>) {
        val a = JSONArray()
        list.forEach {
            a.put(JSONObject().put("name", it.name).put("appId", it.appId)
                .put("large", it.largeImage).put("small", it.smallImage)
                .put("details", it.details).put("state", it.state))
        }
        p.edit().putString("list", a.toString()).apply()
    }
}
