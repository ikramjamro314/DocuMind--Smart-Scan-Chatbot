package com.example.documind.data.local.DAO

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.documind.data.local.model.Document
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Upsert
     fun saveDoc(doc: Document)
    @Query("DELETE FROM Documents WHERE id = :id")
    suspend fun deleteDoc(id:Int)
    @Query("SELECT * FROM Documents WHERE ownerProfileId = :profileId")
    fun getAllDoc(profileId:String): Flow<List<Document>>

    @Query("SELECT COUNT(*) FROM Documents WHERE ownerProfileId = :profileId")
    fun getDocCount(profileId:String):Flow<Int>

}