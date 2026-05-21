package com.example.npcbrain.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class NPCState(
    @SerializedName("id") val id: String,
    @SerializedName("type") val type: String,
    @SerializedName("health") val health: Int,
    @SerializedName("energy") val energy: Int,
    @SerializedName("nearby_enemies") val nearbyEnemies: Int,
    @SerializedName("is_daylight") val isDaylight: Boolean
)

data class NPCDecision(
    @SerializedName("id") val id: String,
    @SerializedName("action") val action: String,
    @SerializedName("target") val target: String? = null,
    @SerializedName("priority") val priority: Int
)

@Entity(tableName = "npc_logs")
data class NPCLog(
    @PrimaryKey(autoGenerate = true) val logId: Long = 0,
    val npcId: String,
    val timestamp: Long,
    val stateJson: String,
    val decisionJson: String
)
