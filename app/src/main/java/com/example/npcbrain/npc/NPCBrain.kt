package com.example.npcbrain.npc

import com.example.npcbrain.data.NPCDecision
import com.example.npcbrain.data.NPCState

class NPCBrain {
    fun decide(state: NPCState): NPCDecision {
        return when {
            state.health < 20 -> NPCDecision(state.id, "RETREAT", priority = 10)
            state.nearbyEnemies > 0 -> NPCDecision(state.id, "ATTACK", "closest_enemy", priority = 8)
            state.energy < 30 -> NPCDecision(state.id, "REST", priority = 5)
            !state.isDaylight && state.type == "VILLAGER" -> NPCDecision(state.id, "SLEEP", priority = 7)
            else -> NPCDecision(state.id, "WANDER", priority = 1)
        }
    }
}
