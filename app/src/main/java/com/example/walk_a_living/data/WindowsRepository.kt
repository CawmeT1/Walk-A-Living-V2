package com.example.walk_a_living.data

import android.content.Context
import org.json.JSONArray

object WindowsRepository {

    fun loadApplicationWindows(context: Context): List<ApplicationWindow> {
        return try {
            val jsonString = context.assets.open("windows.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<ApplicationWindow>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val typeStr = obj.optString("type", WindowType.INSTITUTION.name)
                val type = try { WindowType.valueOf(typeStr) } catch (e: Exception) { WindowType.INSTITUTION }
                list.add(
                    ApplicationWindow(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        title = obj.getString("title"),
                        type = type,
                        institutionOrEmployer = obj.getString("institutionOrEmployer"),
                        startDate = obj.getLong("startDate"),
                        closingDate = obj.getLong("closingDate"),
                        description = obj.optString("description", "")
                    )
                )
            }
            if (list.isEmpty()) DEFAULT_APPLICATION_WINDOWS else list
        } catch (e: Exception) {
            e.printStackTrace()
            DEFAULT_APPLICATION_WINDOWS
        }
    }
}
