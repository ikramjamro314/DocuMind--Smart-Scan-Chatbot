package com.example.documind.data.local.Repository

import com.example.documind.data.local.DAO.DocumentDao
import com.example.documind.data.local.model.Document
import javax.inject.Inject

class DocumentRepository @Inject constructor(
    private val docDao: DocumentDao
) {
     fun saveDoc(doc: Document) = docDao.saveDoc(doc)
    suspend fun deleteDoc(id: Int) = docDao.deleteDoc(id)
    fun getAllDoc(profileId:String) = docDao.getAllDoc(profileId)
    fun getCount(profileId:String) = docDao.getDocCount(profileId)

}