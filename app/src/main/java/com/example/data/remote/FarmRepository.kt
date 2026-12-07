package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.BatchHealthStatus
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.data.model.LedgerCategory
import com.example.data.model.LedgerEntry
import com.example.data.model.LedgerEntryType
import com.example.data.model.UserProfile
import com.example.data.model.YieldLog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.google.firebase.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FarmRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireSignedInUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireSignedInUid(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeBatches(userId: String): Flow<List<FarmBatch>> = flow {
        val uid = requireSignedInUid(userId)
        val path = "users/$uid/batches"
        emitAll(
            db.collection("users").document(uid).collection("batches")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FarmBatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeYields(userId: String): Flow<List<YieldLog>> = flow {
        val uid = requireSignedInUid(userId)
        val path = "users/$uid/yields"
        emitAll(
            db.collection("users").document(uid).collection("yields")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(YieldLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLedger(userId: String): Flow<List<LedgerEntry>> = flow {
        val uid = requireSignedInUid(userId)
        val path = "users/$uid/ledger"
        emitAll(
            db.collection("users").document(uid).collection("ledger")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LedgerEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureDefaultProfile(userId: String, displayName: String?): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeOwner = displayName?.trim()?.takeIf { it.length >= 2 }?.take(60) ?: "DAVE Farmer"
                val payload = mapOf(
                    "userId" to uid,
                    "farmName" to "DAVE Integrated Farm",
                    "ownerName" to safeOwner,
                    "location" to "Malaysia",
                    "language" to AppLanguage.EN.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        farmName: String,
        ownerName: String,
        location: String,
        language: AppLanguage
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireSignedInUid(userId)
            val cleanFarm = farmName.trim()
            val cleanOwner = ownerName.trim()
            val cleanLocation = location.trim()
            require(cleanFarm.length in 2..60) { "Farm name must be 2 to 60 characters" }
            require(cleanOwner.length in 2..60) { "Owner name must be 2 to 60 characters" }
            require(cleanLocation.length in 1..60) { "Location must be 1 to 60 characters" }

            val docRef = db.collection("users").document(uid)
            docRef.update(
                mapOf(
                    "farmName" to cleanFarm,
                    "ownerName" to cleanOwner,
                    "location" to cleanLocation,
                    "language" to language.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addBatch(
        userId: String,
        name: String,
        category: FarmCategory,
        quantity: Long,
        unit: String,
        healthStatus: BatchHealthStatus = BatchHealthStatus.HEALTHY,
        notes: String? = null
    ): Result<Unit> {
        var docPath = "users/$userId/batches"
        return try {
            val uid = requireSignedInUid(userId)
            val cleanName = name.trim()
            val cleanUnit = unit.trim()
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            require(cleanName.length in 2..60) { "Batch name must be 2 to 60 characters" }
            require(quantity in 1L..1_000_000L) { "Quantity must be between 1 and 1,000,000" }
            require(cleanUnit.length in 1..20) { "Unit must be 1 to 20 characters" }

            val docRef = db.collection("users").document(uid).collection("batches").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("name", cleanName)
                put("category", category.name)
                put("quantity", quantity)
                put("unit", cleanUnit)
                put("healthStatus", healthStatus.name)
                if (cleanNotes != null) put("notes", cleanNotes)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBatch(
        userId: String,
        batchId: String,
        name: String,
        category: FarmCategory,
        quantity: Long,
        unit: String,
        healthStatus: BatchHealthStatus,
        notes: String?
    ): Result<Unit> {
        val docPath = "users/$userId/batches/$batchId"
        return try {
            val uid = requireSignedInUid(userId)
            require(batchId.isNotBlank()) { "Batch ID cannot be blank" }
            val cleanName = name.trim()
            val cleanUnit = unit.trim()
            val cleanNotes = notes?.trim()?.take(200) ?: ""
            require(cleanName.length in 2..60) { "Batch name must be 2 to 60 characters" }
            require(quantity in 1L..1_000_000L) { "Quantity must be between 1 and 1,000,000" }
            require(cleanUnit.length in 1..20) { "Unit must be 1 to 20 characters" }

            db.collection("users").document(uid).collection("batches").document(batchId)
                .update(
                    mapOf(
                        "name" to cleanName,
                        "category" to category.name,
                        "quantity" to quantity,
                        "unit" to cleanUnit,
                        "healthStatus" to healthStatus.name,
                        "notes" to cleanNotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBatch(userId: String, batchId: String): Result<Unit> {
        val docPath = "users/$userId/batches/$batchId"
        return try {
            val uid = requireSignedInUid(userId)
            require(batchId.isNotBlank()) { "Batch ID cannot be blank" }
            db.collection("users").document(uid).collection("batches").document(batchId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addYield(
        userId: String,
        batchId: String,
        batchName: String,
        category: FarmCategory,
        amount: Double,
        unit: String,
        notes: String? = null
    ): Result<Unit> {
        var docPath = "users/$userId/yields"
        return try {
            val uid = requireSignedInUid(userId)
            val cleanBatchId = batchId.trim().ifEmpty { "GENERAL" }.take(128)
            val cleanBatchName = batchName.trim().take(60)
            val cleanUnit = unit.trim().take(20)
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            require(cleanBatchName.isNotEmpty()) { "Batch name is required" }
            require(amount > 0.0 && amount <= 1_000_000.0) { "Amount must be greater than 0 and up to 1,000,000" }
            require(cleanUnit.isNotEmpty()) { "Unit is required" }

            val docRef = db.collection("users").document(uid).collection("yields").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("batchId", cleanBatchId)
                put("batchName", cleanBatchName)
                put("category", category.name)
                put("amount", amount)
                put("unit", cleanUnit)
                if (cleanNotes != null) put("notes", cleanNotes)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteYield(userId: String, yieldId: String): Result<Unit> {
        val docPath = "users/$userId/yields/$yieldId"
        return try {
            val uid = requireSignedInUid(userId)
            require(yieldId.isNotBlank()) { "Yield ID cannot be blank" }
            db.collection("users").document(uid).collection("yields").document(yieldId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addLedgerEntry(
        userId: String,
        title: String,
        entryType: LedgerEntryType,
        category: LedgerCategory,
        amountMYR: Double,
        partyName: String? = null,
        notes: String? = null
    ): Result<Unit> {
        var docPath = "users/$userId/ledger"
        return try {
            val uid = requireSignedInUid(userId)
            val cleanTitle = title.trim()
            val cleanParty = partyName?.trim()?.takeIf { it.isNotEmpty() }?.take(60)
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            require(cleanTitle.length in 2..80) { "Title must be 2 to 80 characters" }
            require(amountMYR > 0.0 && amountMYR <= 10_000_000.0) { "Amount must be > 0 and <= 10,000,000" }

            val docRef = db.collection("users").document(uid).collection("ledger").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("title", cleanTitle)
                put("entryType", entryType.name)
                put("category", category.name)
                put("amountMYR", amountMYR)
                if (cleanParty != null) put("partyName", cleanParty)
                if (cleanNotes != null) put("notes", cleanNotes)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteLedgerEntry(userId: String, entryId: String): Result<Unit> {
        val docPath = "users/$userId/ledger/$entryId"
        return try {
            val uid = requireSignedInUid(userId)
            require(entryId.isNotBlank()) { "Ledger ID cannot be blank" }
            db.collection("users").document(uid).collection("ledger").document(entryId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStarterFarmData(userId: String): Result<Unit> {
        val docPath = "users/$userId/batches"
        return try {
            val uid = requireSignedInUid(userId)
            val batchRef = db.collection("users").document(uid).collection("batches")
            val existing = batchRef.limit(1).get().await()
            if (!existing.isEmpty) {
                return Result.success(Unit)
            }

            val dairyDoc = batchRef.document()
            val aquaDoc = batchRef.document()
            val poultryDoc = batchRef.document()

            val yieldRef = db.collection("users").document(uid).collection("yields")
            val ledgerRef = db.collection("users").document(uid).collection("ledger")

            val writeBatch = db.batch()
            writeBatch.set(
                dairyDoc,
                mapOf(
                    "userId" to uid,
                    "name" to "Dairy Shed A (Friesian)",
                    "category" to FarmCategory.DAIRY.name,
                    "quantity" to 18L,
                    "unit" to "Cows",
                    "healthStatus" to BatchHealthStatus.HEALTHY.name,
                    "notes" to "Morning & evening milking schedule",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            writeBatch.set(
                aquaDoc,
                mapOf(
                    "userId" to uid,
                    "name" to "Tilapia Pond 01",
                    "category" to FarmCategory.AQUACULTURE.name,
                    "quantity" to 1200L,
                    "unit" to "Fish",
                    "healthStatus" to BatchHealthStatus.HEALTHY.name,
                    "notes" to "Aerator active 6h daily",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            writeBatch.set(
                poultryDoc,
                mapOf(
                    "userId" to uid,
                    "name" to "Layer Coop B",
                    "category" to FarmCategory.POULTRY.name,
                    "quantity" to 350L,
                    "unit" to "Hens",
                    "healthStatus" to BatchHealthStatus.ATTENTION.name,
                    "notes" to "Vitamin booster scheduled",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            writeBatch.set(
                yieldRef.document(),
                mapOf(
                    "userId" to uid,
                    "batchId" to dairyDoc.id,
                    "batchName" to "Dairy Shed A (Friesian)",
                    "category" to FarmCategory.DAIRY.name,
                    "amount" to 145.0,
                    "unit" to "Liters",
                    "notes" to "Chilled morning milk collection",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            writeBatch.set(
                yieldRef.document(),
                mapOf(
                    "userId" to uid,
                    "batchId" to poultryDoc.id,
                    "batchName" to "Layer Coop B",
                    "category" to FarmCategory.POULTRY.name,
                    "amount" to 290.0,
                    "unit" to "Eggs",
                    "notes" to "Grade A tray collection",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            writeBatch.set(
                ledgerRef.document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Fresh Milk Wholesale Sale",
                    "entryType" to LedgerEntryType.INCOME.name,
                    "category" to LedgerCategory.DAIRY.name,
                    "amountMYR" to 520.0,
                    "partyName" to "Klang Valley Dairy Co-op",
                    "notes" to "145L batch pickup",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            writeBatch.set(
                ledgerRef.document(),
                mapOf(
                    "userId" to uid,
                    "title" to "Cattle & Poultry Feed Bags",
                    "entryType" to LedgerEntryType.EXPENSE.name,
                    "category" to LedgerCategory.FEED.name,
                    "amountMYR" to 185.0,
                    "partyName" to "AgroFeed Supply",
                    "notes" to "10 bags corn & silage mix",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            writeBatch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
