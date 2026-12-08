package com.example.data.helpers.fireBaseService

import dev.gitlive.firebase.firestore.CollectionReference
import dev.gitlive.firebase.firestore.FirebaseFirestore
import dev.gitlive.firebase.firestore.Query
import dev.gitlive.firebase.firestore.QuerySnapshot
import dev.gitlive.firebase.firestore.WriteBatch
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy

internal class FireBaseApiServiceImp(private val firestoreDBInstance: FirebaseFirestore) : FireBaseServiceApi {

    override suspend fun setBatch(
        id: String,
        kFireStoreKey: String,
        data: Map<String, Any>,
        forceMerge: Boolean
    ): Unit = runFirestoreCatching("set a document", kFireStoreKey, "id:$id , data: $data") {
        val batch = firestoreDBInstance.batch()
        val document = firestoreDBInstance.collection(kFireStoreKey).document(id)

        if (forceMerge) {
            batch.set(document, data, merge = true)
        } else {
            batch.set(document, data)
        }
        batch.commit()
    }

    override suspend fun <T : Any> update(
        id: String,
        kFireStoreKey: String,
        data: T,
        strategy: SerializationStrategy<T>
    ): Unit = runFirestoreCatching("update a document", kFireStoreKey, "id:$id , data: $data") {
        val document = firestoreDBInstance.collection(kFireStoreKey).document(id)
        document.update(strategy = strategy, data = data) { encodeDefaults = false }
    }

    override suspend fun remove(id: String, kFireStoreKey: String): Unit =
        runFirestoreCatching("delete a document", kFireStoreKey, "id:$id") {
            firestoreDBInstance.collection(kFireStoreKey).document(id).delete()
        }

    override suspend fun genericBatch(action: suspend (WriteBatch, FirebaseFirestore) -> WriteBatch): Unit =
        runFirestoreCatching("run a batch") {
            val batch = action(firestoreDBInstance.batch(), firestoreDBInstance)
            batch.commit()
        }

    override suspend fun <T : Any> create(
        kFireStoreKey: String,
        data: T, // the object, not a Map
        id: String,
        strategy: SerializationStrategy<T>
    ) = runFirestoreCatching("create a document", kFireStoreKey, "id:$id, data:$data") {
        val document = firestoreDBInstance.collection(kFireStoreKey).document(id)

        if (!document.get().exists) {
            document.set(strategy = strategy, data = data)
        }
    }

    override suspend fun <T : Any> add(kFireStoreKey: String, data: T, strategy: SerializationStrategy<T>) =
        runFirestoreCatching("add a document", kFireStoreKey, "data: $data") {
            val docRef = firestoreDBInstance.collection(kFireStoreKey).add(strategy = strategy, data = data) {
                encodeDefaults =
                    false
            }
            val id = docRef.id
            docRef.set(mapOf("id" to id), merge = true)
        }

    override suspend fun <T> get(id: String, kFireStoreKey: String, strategy: DeserializationStrategy<T>): T? =
        runFirestoreCatching("get a document", kFireStoreKey, "id: $id") {
            val doc = firestoreDBInstance.collection(kFireStoreKey).document(id).get()
            if (!doc.exists) return@runFirestoreCatching null
            doc.data(strategy)
        }

    override suspend fun fireStoreGetCollection(kFireStoreKey: String): QuerySnapshot =
        runFirestoreCatching("get a collection", kFireStoreKey) {
            firestoreDBInstance.collection(kFireStoreKey).get()
        }

    override suspend fun <T> getAllInCollection(
        path: String,
        strategy: DeserializationStrategy<T>,
        applyActionOnCollection: (suspend (CollectionReference) -> Query)?
    ): List<T> = runFirestoreCatching("get all documents", path) {
        val collection = firestoreDBInstance.collection(path)
        val query = applyActionOnCollection?.invoke(collection) ?: collection
        query.get().documents.map { it.data(strategy) }
    }

    override suspend fun getAllInCollectionGroup(
        path: String,
        applyActionOnCollection: (suspend (Query) -> Query)?
    ): List<Map<String, Any>> = runFirestoreCatching("get all documents (collection group)", path) {
        val collectionGroup = firestoreDBInstance.collectionGroup(path)
        val query = applyActionOnCollection?.invoke(collectionGroup) ?: collectionGroup
        query.get().documents.mapNotNull { it.data() }
    }

    override suspend fun getCollectionCount(
        path: String,
        applyActionOnCollection: (suspend (CollectionReference) -> Query)?
    ): Int = runFirestoreCatching("count a collection", path) {
        val collection = firestoreDBInstance.collection(path)
        val query: Query = applyActionOnCollection?.invoke(collection) ?: collection
        query.get().documents.size
    }

    override suspend fun getCollectionGroupCount(
        path: String,
        applyActionOnCollection: (suspend (Query) -> Query)?
    ): Int = runFirestoreCatching("count a collection group", path) {
        val collectionGroup = firestoreDBInstance.collectionGroup(path)
        val query: Query = applyActionOnCollection?.invoke(collectionGroup) ?: collectionGroup
        query.get().documents.size
    }

    // Firestore failures have no common type, so everything except cancellation is wrapped.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun <T> runFirestoreCatching(
        operation: String,
        kFireStoreKey: String? = null,
        dataDetails: String? = null,
        block: suspend () -> T
    ): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (error: Exception) {
        val errorString = error.toString() + " " + (error.message ?: "")
        val code = when {
            errorString.contains("NOT_FOUND", ignoreCase = true) -> FirestoreExceptionCode.NOT_FOUND
            errorString.contains("PERMISSION_DENIED", ignoreCase = true) -> FirestoreExceptionCode.PERMISSION_DENIED
            errorString.contains("UNAVAILABLE", ignoreCase = true) -> FirestoreExceptionCode.UNAVAILABLE
            else -> FirestoreExceptionCode.UNKNOWN
        }
        throw FirestoreApiException(
            message = "Failed to $operation: ",
            devDetails = error.toString(),
            dataDetails = dataDetails,
            kFireStoreKey = kFireStoreKey,
            code = code,
            cause = error
        )
    }
}
