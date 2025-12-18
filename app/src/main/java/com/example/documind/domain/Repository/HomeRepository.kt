package com.example.documind.domain.Repository

import android.app.Activity
import android.content.IntentSender
import android.net.Uri
import com.example.documind.data.local.model.Document
import com.example.documind.domain.Model.PdfPage
import kotlinx.coroutines.flow.Flow

interface HomeRepository {
    suspend fun scanDocument(activity: Activity): Result<IntentSender>
    suspend fun extractTextFromScannedDoc(imageUri: Uri,onProgress:(Int) -> Unit,docName: String,profileId: String): Result<String>
    suspend fun handleChat(documentText: String, question:String): Result<String>
    suspend fun deleteDoc(id:Int)
    fun getCount(profileId: String): Flow<Int>
    fun getAllDoc(profileId:String): Flow<List<Document>>
    fun extractPagesFromPdf(fileUri: Uri): Flow<List<PdfPage>>
}