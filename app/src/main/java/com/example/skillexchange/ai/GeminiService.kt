package com.example.skillexchange.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class GeminiService(apiKey: String) {
    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    suspend fun generateBio(skill: String): String {
        if (skill.isBlank()) return "Please add some skills first to generate a bio!"
        val prompt = "Generate a professional 2-sentence bio for a technician who is a $skill. Make it simple, friendly, and trustworthy for a village community."
        return try {
            val response = model.generateContent(prompt)
            response.text?.trim() ?: "I am a skilled $skill ready to help the community."
        } catch (e: Exception) {
            "Error generating bio. Please try again later."
        }
    }

    suspend fun getSmartSuggestions(skillOffered: String): String {
        if (skillOffered.isBlank()) return ""
        val prompt = "A neighbor is offering $skillOffered. Suggest 3 other common village skills they might want in exchange (e.g. Electrician, Plumber). Format as a short comma separated list."
        return try {
            val response = model.generateContent(prompt)
            response.text?.trim() ?: "Electrician, Plumber, Carpenter"
        } catch (e: Exception) {
            "Could not get suggestions."
        }
    }

    suspend fun chatAssistant(query: String): String {
        if (query.isBlank()) return "How can I help you today?"
        val prompt = "You are a helpful village community assistant for a Skill-Exchange app. Answer this query simply and briefly: $query"
        return try {
            val response = model.generateContent(prompt)
            response.text?.trim() ?: "I am here to help you trade skills with your neighbors!"
        } catch (e: Exception) {
            "Sorry, I am having trouble connecting. Please try again."
        }
    }
}
