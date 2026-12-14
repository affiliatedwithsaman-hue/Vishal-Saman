package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdmissionApplication
import com.example.data.ProgressRecord
import com.example.data.StudentPortalRepository
import com.example.data.StudyNote
import com.example.data.TestSchedule
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentPortalViewModel(
    private val repository: StudentPortalRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val applicationsState: StateFlow<UiState<List<AdmissionApplication>>> =
        repository.observeApplications(currentUserId)
            .toUiStateFlow("Failed to load admission applications")

    val testSchedulesState: StateFlow<UiState<List<TestSchedule>>> =
        repository.observeTestSchedules(currentUserId)
            .toUiStateFlow("Failed to load test schedules")

    val studyNotesState: StateFlow<UiState<List<StudyNote>>> =
        repository.observeStudyNotes(currentUserId)
            .toUiStateFlow("Failed to load study notes")

    val progressRecordsState: StateFlow<UiState<List<ProgressRecord>>> =
        repository.observeProgressRecords(currentUserId)
            .toUiStateFlow("Failed to load academic progress")

    private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    fun submitApplicationToCloud(
        application: AdmissionApplication,
        onComplete: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.submitAdmissionApplication(application)
            result.onSuccess {
                _events.tryEmit("Application ${application.referenceCode} saved to your account.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not sync application to cloud.")
            }
            onComplete(result)
        }
    }

    fun withdrawApplication(applicationId: String) {
        viewModelScope.launch {
            val result = repository.withdrawApplication(applicationId)
            result.onSuccess {
                _events.tryEmit("Application withdrawn.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Unable to withdraw application.")
            }
        }
    }

    fun addTestSchedule(test: TestSchedule) {
        viewModelScope.launch {
            val result = repository.addTestSchedule(test)
            result.onSuccess {
                _events.tryEmit("Test schedule added.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not add test schedule.")
            }
        }
    }

    fun toggleTestCompletion(testId: String, completed: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleTestCompletion(testId, completed)
            result.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update test status.")
            }
        }
    }

    fun deleteTestSchedule(testId: String) {
        viewModelScope.launch {
            val result = repository.deleteTestSchedule(testId)
            result.onSuccess {
                _events.tryEmit("Test removed from schedule.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete test.")
            }
        }
    }

    fun addStudyNote(note: StudyNote) {
        viewModelScope.launch {
            val result = repository.addStudyNote(note)
            result.onSuccess {
                _events.tryEmit("Study note saved to portal.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save study note.")
            }
        }
    }

    fun toggleNoteBookmark(noteId: String, bookmarked: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleNoteBookmark(noteId, bookmarked)
            result.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not update bookmark.")
            }
        }
    }

    fun deleteStudyNote(noteId: String) {
        viewModelScope.launch {
            val result = repository.deleteStudyNote(noteId)
            result.onSuccess {
                _events.tryEmit("Study note deleted.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete note.")
            }
        }
    }

    fun addProgressRecord(record: ProgressRecord) {
        viewModelScope.launch {
            val result = repository.addProgressRecord(record)
            result.onSuccess {
                _events.tryEmit("Exam score logged to your progress tracker.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not save score.")
            }
        }
    }

    fun deleteProgressRecord(recordId: String) {
        viewModelScope.launch {
            val result = repository.deleteProgressRecord(recordId)
            result.onSuccess {
                _events.tryEmit("Score entry removed.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not delete score entry.")
            }
        }
    }

    fun loadStarterTemplates() {
        viewModelScope.launch {
            val result = repository.seedStarterTemplates()
            result.onSuccess {
                _events.tryEmit("Editable starter templates loaded into your Student Portal.")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Could not load templates.")
            }
        }
    }

    private companion object {
        const val TAG = "StudentPortalVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
