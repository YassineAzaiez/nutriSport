package com.example.adminpanel.fakes

import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import dev.gitlive.firebase.firestore.CollectionReference
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.Query
import dev.gitlive.firebase.firestore.QuerySnapshot
import dev.gitlive.firebase.firestore.WriteBatch
import kotlinx.coroutines.awaitCancellation
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

/** An empty Firestore for the calls the admin data source makes. Queries are not applied. */
class FakeFireBaseService : FireBaseServiceApi {

    /** When true, a call suspends until its caller is cancelled, as a slow request does. */
    var hangs = false

    /** When set, every call throws it. */
    var failure: Exception? = null

    private suspend fun request() {
        if (hangs) awaitCancellation()
        failure?.let { throw it }
    }

    override suspend fun <T : Any> add(kFireStoreKey: String, data: T, strategy: SerializationStrategy<T>) = request()

    override suspend fun <T : Any> update(
        id: String,
        kFireStoreKey: String,
        data: T,
        strategy: SerializationStrategy<T>
    ) = request()

    override suspend fun remove(id: String, kFireStoreKey: String) = request()

    override suspend fun <T> get(id: String, kFireStoreKey: String, strategy: DeserializationStrategy<T>): T? {
        request()
        return null
    }

    override suspend fun <T> getAllInCollection(
        path: String,
        strategy: DeserializationStrategy<T>,
        applyActionOnCollection: (suspend (CollectionReference) -> Query)?
    ): List<T> {
        request()
        return emptyList()
    }

    override suspend fun setBatch(id: String, kFireStoreKey: String, data: Map<String, Any>, forceMerge: Boolean) =
        unused()

    override suspend fun genericBatch(action: suspend (WriteBatch, FirebaseFirestore) -> WriteBatch) = unused()

    override suspend fun <T : Any> create(
        kFireStoreKey: String,
        data: T,
        id: String,
        strategy: SerializationStrategy<T>
    ) = unused()

    override suspend fun fireStoreGetCollection(kFireStoreKey: String): QuerySnapshot = unused()

    override suspend fun getAllInCollectionGroup(
        path: String,
        applyActionOnCollection: (suspend (Query) -> Query)?
    ): List<Map<String, Any>> = unused()

    override suspend fun getCollectionCount(
        path: String,
        applyActionOnCollection: (suspend (CollectionReference) -> Query)?
    ): Int = unused()

    override suspend fun getCollectionGroupCount(
        path: String,
        applyActionOnCollection: (suspend (Query) -> Query)?
    ): Int = unused()

    private fun unused(): Nothing = error("The admin data source does not call this")
}
