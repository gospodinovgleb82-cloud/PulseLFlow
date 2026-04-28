package com.example.pulseflow.util

import android.content.Context
import android.util.Log
import com.example.pulseflow.data.model.DefaultDataModel
import com.google.gson.Gson
import com.google.gson.GsonBuilder

object JsonDataLoader {

    private val gson: Gson = GsonBuilder().create()

    fun loadDefaultData(context: Context): DefaultDataModel {
        return try {
            val jsonString = context.assets
                .open("default_data.json")
                .bufferedReader()
                .use { it.readText() }

            val data = gson.fromJson(jsonString, DefaultDataModel::class.java)
            Log.d("JsonDataLoader", "Successfully loaded ${data.tracks.size} tracks")
            data
        } catch (e: Exception) {
            Log.e("JsonDataLoader", "Error loading default data", e)
            DefaultDataModel()
        }
    }
}
