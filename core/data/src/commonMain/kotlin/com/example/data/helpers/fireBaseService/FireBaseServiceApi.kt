package com.example.data.helpers.fireBaseService

import dev.gitlive.firebase.firestore.CollectionReference
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.Query
import dev.gitlive.firebase.firestore.QuerySnapshot
import dev.gitlive.firebase.firestore.WriteBatch
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

interface FireBaseServiceApi {

    suspend fun setBatch(
        id: String,
        kFireStoreKey: String,
        data: Map<String, Any>,
        forceMerge: Boolean = false,
    )

    suspend fun <T : Any> update(
        id: String,
        kFireStoreKey: String,
         data: T,
        strategy: SerializationStrategy<T>,
    )

    suspend fun remove(
        id: String,
        kFireStoreKey: String,
    )

    suspend fun genericBatch(
        action: suspend (WriteBatch, FirebaseFirestore) -> WriteBatch,
    )

    suspend fun <T : Any> create(
        kFireStoreKey: String,
        data: T,
        id: String,
        strategy: SerializationStrategy<T>,
    )

    suspend fun <T : Any> add(
        kFireStoreKey: String,
        data: T,
        strategy: SerializationStrategy<T>,
    )



    suspend fun <T> get(
        id: String,
        kFireStoreKey: String,
        strategy: DeserializationStrategy<T>,
    ): T?

    suspend fun fireStoreGetCollection(
        kFireStoreKey: String,
    ): QuerySnapshot

    suspend fun  <T> getAllInCollection(
        path: String,
        strategy: DeserializationStrategy<T>,
        applyActionOnCollection: (suspend (CollectionReference) -> Query)? = null,
    ): List<T>

    suspend fun getAllInCollectionGroup(
        path: String,
        applyActionOnCollection: (suspend (Query) -> Query)? = null,
    ): List<Map<String, Any>>

    suspend fun getCollectionCount(
        path: String,
        applyActionOnCollection: (suspend (CollectionReference) -> Query)? = null,
    ): Int

    suspend fun getCollectionGroupCount(
        path: String,
        applyActionOnCollection: (suspend (Query) -> Query)? = null,
    ): Int
}
