package com.example.walk_a_living.data

import android.content.Context
import org.json.JSONArray

object ServicesRepository {

    fun loadServices(context: Context): List<ServiceItem> {
        return try {
            val jsonString = context.assets.open("services.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<ServiceItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val active = obj.optBoolean("active", true)
                if (active) {
                    list.add(
                        ServiceItem(
                            code = obj.getString("code"),
                            name = obj.getString("name"),
                            unit = obj.getString("unit"),
                            pointsPerUnit = obj.getInt("pointsPerUnit"),
                            dailyLimitPerPerson = obj.getInt("dailyLimitPerPerson"),
                            active = active
                        )
                    )
                }
            }
            list
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
