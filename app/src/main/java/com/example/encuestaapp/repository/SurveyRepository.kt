package com.example.encuestaapp.repository

import com.example.encuestaapp.model.SurveyResponse
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SurveyRepository {
    private val db = FirebaseFirestore.getInstance()
    private val surveyCollection = db.collection("encuestas")

    suspend fun saveSurvey(survey: SurveyResponse): Boolean {
        return try {
            val documentReference = surveyCollection.document()
            val surveyWithId = survey.copy(id = documentReference.id)
            documentReference.set(surveyWithId).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getAllSurveys(): List<SurveyResponse> {
        return try {
            surveyCollection.get().await().toObjects(SurveyResponse::class.java)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}