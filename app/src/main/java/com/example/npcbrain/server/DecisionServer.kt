package com.example.npcbrain.server

import com.example.npcbrain.data.NPCDecision
import com.example.npcbrain.data.NPCState
import com.example.npcbrain.npc.NPCBrain
import com.google.gson.Gson
import fi.iki.elonen.NanoHTTPD
import java.util.HashMap

class DecisionServer(
    port: Int,
    private val brain: NPCBrain,
    private val onDecisionMade: (NPCState, NPCDecision) -> Unit
) : NanoHTTPD(port) {

    private val gson = Gson()

    override fun serve(session: IHTTPSession): Response {
        if (session.method == Method.POST && session.uri == "/decide") {
            return try {
                val map = HashMap<String, String>()
                session.parseBody(map)
                val postData = map["postData"]
                val state = gson.fromJson(postData, NPCState::class.java)
                
                val decision = brain.decide(state)
                
                onDecisionMade(state, decision)
                
                newFixedLengthResponse(Response.Status.OK, "application/json", gson.toJson(decision))
            } catch (e: Exception) {
                newFixedLengthResponse(Response.Status.INTERNAL_ERROR, "text/plain", "Error: ${e.message}")
            }
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "Not Found")
    }
}
