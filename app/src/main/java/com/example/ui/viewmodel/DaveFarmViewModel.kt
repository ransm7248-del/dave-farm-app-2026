package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.BatchHealthStatus
import com.example.data.model.FarmBatch
import com.example.data.model.FarmCategory
import com.example.data.model.FarmMetricsSummary
import com.example.data.model.LedgerCategory
import com.example.data.model.LedgerEntry
import com.example.data.model.LedgerEntryType
import com.example.data.model.UserProfile
import com.example.data.model.YieldLog
import com.example.data.model.computeFarmMetrics
import com.example.data.remote.FarmRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FarmTab {
    HOME,
    BATCHES,
    YIELD,
    LEDGER,
    ME
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class DaveFarmViewModel(
    private val repository: FarmRepository,
    private val currentUserId: String,
    private val ownerDisplayName: String? = null
) : ViewModel() {

    private val _activeTab = MutableStateFlow(FarmTab.HOME)
    val activeTab: StateFlow<FarmTab> = _activeTab.asStateFlow()

    private val _selectedBatchCategory = MutableStateFlow<FarmCategory?>(null)
    val selectedBatchCategory: StateFlow<FarmCategory?> = _selectedBatchCategory.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(AppLanguage.EN)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfile(currentUserId, ownerDisplayName)
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { profile ->
            if (profile != null) {
                _selectedLanguage.value = profile.resolvedLanguage()
            }
            UiState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load farm profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val batchesState: StateFlow<UiState<List<FarmBatch>>> = repository.observeBatches(currentUserId)
        .map<List<FarmBatch>, UiState<List<FarmBatch>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing batches", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load farm batches"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val yieldsState: StateFlow<UiState<List<YieldLog>>> = repository.observeYields(currentUserId)
        .map<List<YieldLog>, UiState<List<YieldLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing yields", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load production logs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val ledgerState: StateFlow<UiState<List<LedgerEntry>>> = repository.observeLedger(currentUserId)
        .map<List<LedgerEntry>, UiState<List<LedgerEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing ledger", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load farm ledger"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val metricsSummary: StateFlow<FarmMetricsSummary> = combine(
        batchesState,
        yieldsState,
        ledgerState
    ) { bState, yState, lState ->
        val batches = (bState as? UiState.Success)?.data.orEmpty()
        val yields = (yState as? UiState.Success)?.data.orEmpty()
        val ledger = (lState as? UiState.Success)?.data.orEmpty()
        computeFarmMetrics(batches, yields, ledger)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FarmMetricsSummary()
    )

    fun selectTab(tab: FarmTab) {
        _activeTab.value = tab
    }

    fun openBatchesWithFilter(category: FarmCategory?) {
        _selectedBatchCategory.value = category
        _activeTab.value = FarmTab.BATCHES
    }

    fun setBatchCategoryFilter(category: FarmCategory?) {
        _selectedBatchCategory.value = category
    }

    fun toggleLanguage() {
        val next = if (_selectedLanguage.value == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
        _selectedLanguage.value = next
        val currentProfile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateProfile(
                userId = currentUserId,
                farmName = currentProfile.farmName,
                ownerName = currentProfile.ownerName,
                location = currentProfile.location,
                language = next
            )
        }
    }

    fun updateProfileDetails(
        farmName: String,
        ownerName: String,
        location: String,
        language: AppLanguage,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.updateProfile(
                userId = currentUserId,
                farmName = farmName,
                ownerName = ownerName,
                location = location,
                language = language
            )
            _isMutating.value = false
            result.fold(
                onSuccess = {
                    _selectedLanguage.value = language
                    _toastMessage.tryEmit(
                        if (language == AppLanguage.BN) "প্রোফাইল আপডেট হয়েছে" else "Farm profile updated"
                    )
                    onComplete()
                },
                onFailure = { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "Update failed")
                }
            )
        }
    }

    fun addBatch(
        name: String,
        category: FarmCategory,
        quantity: Long,
        unit: String,
        healthStatus: BatchHealthStatus,
        notes: String?,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addBatch(
                userId = currentUserId,
                name = name,
                category = category,
                quantity = quantity,
                unit = unit,
                healthStatus = healthStatus,
                notes = notes
            )
            _isMutating.value = false
            result.fold(
                onSuccess = {
                    _toastMessage.tryEmit(
                        if (_selectedLanguage.value == AppLanguage.BN) "ব্যাচ যোগ হয়েছে" else "Batch added"
                    )
                    onComplete()
                },
                onFailure = { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "Failed to add batch")
                }
            )
        }
    }

    fun updateBatchStatus(batch: FarmBatch, newStatus: BatchHealthStatus) {
        viewModelScope.launch {
            val result = repository.updateBatch(
                userId = currentUserId,
                batchId = batch.id,
                name = batch.name,
                category = batch.resolvedCategory(),
                quantity = batch.quantity,
                unit = batch.unit,
                healthStatus = newStatus,
                notes = batch.notes
            )
            result.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Failed to update status")
            }
        }
    }

    fun deleteBatch(batchId: String) {
        viewModelScope.launch {
            val result = repository.deleteBatch(currentUserId, batchId)
            result.onSuccess {
                _toastMessage.tryEmit(
                    if (_selectedLanguage.value == AppLanguage.BN) "ব্যাচ মুছে ফেলা হয়েছে" else "Batch removed"
                )
            }.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Failed to delete batch")
            }
        }
    }

    fun addYield(
        batchId: String,
        batchName: String,
        category: FarmCategory,
        amount: Double,
        unit: String,
        notes: String?,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addYield(
                userId = currentUserId,
                batchId = batchId,
                batchName = batchName,
                category = category,
                amount = amount,
                unit = unit,
                notes = notes
            )
            _isMutating.value = false
            result.fold(
                onSuccess = {
                    _toastMessage.tryEmit(
                        if (_selectedLanguage.value == AppLanguage.BN) "উৎপাদন সংরক্ষিত হয়েছে" else "Yield logged"
                    )
                    onComplete()
                },
                onFailure = { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "Failed to log yield")
                }
            )
        }
    }

    fun deleteYield(yieldId: String) {
        viewModelScope.launch {
            val result = repository.deleteYield(currentUserId, yieldId)
            result.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Failed to delete yield record")
            }
        }
    }

    fun addLedgerEntry(
        title: String,
        entryType: LedgerEntryType,
        category: LedgerCategory,
        amountMYR: Double,
        partyName: String?,
        notes: String?,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addLedgerEntry(
                userId = currentUserId,
                title = title,
                entryType = entryType,
                category = category,
                amountMYR = amountMYR,
                partyName = partyName,
                notes = notes
            )
            _isMutating.value = false
            result.fold(
                onSuccess = {
                    _toastMessage.tryEmit(
                        if (_selectedLanguage.value == AppLanguage.BN) "হিসাব সংরক্ষিত হয়েছে" else "Ledger entry saved"
                    )
                    onComplete()
                },
                onFailure = { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "Failed to save ledger entry")
                }
            )
        }
    }

    fun deleteLedgerEntry(entryId: String) {
        viewModelScope.launch {
            val result = repository.deleteLedgerEntry(currentUserId, entryId)
            result.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Failed to delete ledger entry")
            }
        }
    }

    fun seedStarterData() {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.seedStarterFarmData(currentUserId)
            _isMutating.value = false
            result.fold(
                onSuccess = {
                    _toastMessage.tryEmit(
                        if (_selectedLanguage.value == AppLanguage.BN) {
                            "নমুনা খামার তথ্য যোগ হয়েছে"
                        } else {
                            "Starter farm records added"
                        }
                    )
                },
                onFailure = { e ->
                    _toastMessage.tryEmit(e.localizedMessage ?: "Failed to add starter records")
                }
            )
        }
    }

    private companion object {
        const val TAG = "DaveFarmVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
