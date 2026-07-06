package com.example.data.service

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val apiKey: String
        get() = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val key = apiKey
        if (key.isEmpty() || key == "MY_GEMINI_API_KEY" || key == "GEMINI_API_KEY") {
            Log.e("GeminiService", "API Key is missing or default placeholder! Please set GEMINI_API_KEY in the Secrets panel.")
            return@withContext "⚠️ **API Key Not Configured**\n\nPlease add your `GEMINI_API_KEY` in the AI Studio Secrets panel.\n\nHere is a simulated response based on your query:\n\n*\"Great choice of subject! StudyMate AI is ready to help you plan your study sessions, summarize notes, and test your knowledge. Once you add your Gemini API key in the AI Studio settings, I will generate dynamic, personalized study plans, step-by-step explanations, and interactive quizzes for you!\"*"
        }

        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$key"
            
            val requestJson = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            requestJson.put("contents", contentsArray)

            // System instruction if provided
            if (systemInstruction != null) {
                val configObj = JSONObject()
                val systemInstructionObj = JSONObject()
                val siPartsArray = JSONArray()
                val siPartObj = JSONObject()
                siPartObj.put("text", systemInstruction)
                siPartsArray.put(siPartObj)
                systemInstructionObj.put("parts", siPartsArray)
                requestJson.put("systemInstruction", systemInstructionObj)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestJson.toString().toRequestBody(mediaType)
            
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e("GeminiService", "API Error: ${response.code} - $errBody")
                    return@withContext "Error: Failed to connect to Gemini API (Code ${response.code})."
                }

                val resBody = response.body?.string() ?: return@withContext "Error: Empty response from AI service."
                val jsonResponse = JSONObject(resBody)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "No text generated.")
                        }
                    }
                }
                return@withContext "Error: Unexpected response format from AI service."
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Exception in generateContent", e)
            return@withContext "Connection Error: Unable to reach Gemini API. ${e.localizedMessage ?: "Please check your network."}"
        }
    }

    /**
     * Helper to summarize notes or uploaded texts.
     */
    suspend fun summarizeText(text: String): String {
        val prompt = "Please provide a concise, high-quality, and readable summary of the following document/text. Use headings, bullet points, and highlight key definitions or equations:\n\n$text"
        return generateContent(prompt, "You are an expert academic advisor and study tutor. Summarize and organize information for students.")
    }

    /**
     * Helper to explain a concept step-by-step.
     */
    suspend fun explainConcept(concept: String): String {
        val prompt = "Explain the following academic concept step-by-step with clear examples. If it's a science or math topic, break down formulas. If it's programming, provide structured explanations:\n\n$concept"
        return generateContent(prompt, "You are StudyMate AI, a friendly and extremely knowledgeable tutor. Explain concepts simple, clear, and step-by-step.")
    }

    /**
     * Helper to generate a study plan.
     */
    suspend fun generateStudyPlan(topic: String, days: Int = 7): String {
        val prompt = "Create a detailed study plan for '$topic' spanning $days days. Include specific study sub-topics for each day, estimated duration, and practical exercises or review questions."
        return generateContent(prompt, "You are a professional academic planner. Create structured, realistic, and effective student schedules.")
    }

    /**
     * Helper to generate a quiz from notes.
     */
    suspend fun generateQuizFromText(text: String): String {
        val prompt = """
            Based on the following content, generate a quiz with exactly 5 questions.
            Provide your response ONLY in the following strict JSON format:
            [
              {
                "question": "Question text...",
                "type": "MCQ", 
                "options": ["Option A", "Option B", "Option C", "Option D"],
                "answer": "Option A"
              },
              {
                "question": "This statement is true or false...",
                "type": "TRUE_FALSE",
                "options": ["True", "False"],
                "answer": "True"
              },
              {
                "question": "Fill in the blank: StudyMate AI is [blank].",
                "type": "FILL_IN",
                "options": ["awesome", "helpful", "fun"],
                "answer": "helpful"
              }
            ]
            
            Do not wrap it in markdown code blocks. Just return the raw JSON array.
            
            Content:
            $text
        """.trimIndent()
        
        return generateContent(prompt, "You are a quiz generation engine. You always output valid raw JSON array containing questions.")
    }
}
