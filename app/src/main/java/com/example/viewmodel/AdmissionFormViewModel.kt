package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.AdmissionApplication
import com.example.data.InstituteCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import kotlin.random.Random

data class AdmissionFormState(
    val currentStep: Int = 1,
    val studentName: String = "",
    val dob: String = "",
    val studentPhone: String = "",
    val email: String = "",
    val currentSchool: String = "",
    val courseName: String = InstituteCatalog.defaultCourses.first().title,
    val currentClass: String = "",
    val preferredBatch: String = InstituteCatalog.batchOptions.first(),
    val goals: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val address: String = "",
    val referralSource: String = InstituteCatalog.referralOptions.first(),
    val declarationAccepted: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submittedApplication: AdmissionApplication? = null,
    val cloudSaved: Boolean = false,
    val submissionError: String? = null
)

class AdmissionFormViewModel : ViewModel() {
    private val _state = MutableStateFlow(AdmissionFormState())
    val state: StateFlow<AdmissionFormState> = _state.asStateFlow()

    fun preselectCourse(courseTitle: String) {
        _state.update {
            it.copy(
                courseName = courseTitle,
                submittedApplication = null,
                submissionError = null
            )
        }
    }

    fun updateField(key: String, value: String) {
        _state.update { current ->
            val updated = when (key) {
                "studentName" -> current.copy(studentName = value)
                "dob" -> current.copy(dob = value)
                "studentPhone" -> current.copy(studentPhone = value.filter { it.isDigit() }.take(10))
                "email" -> current.copy(email = value)
                "currentSchool" -> current.copy(currentSchool = value)
                "courseName" -> current.copy(courseName = value)
                "currentClass" -> current.copy(currentClass = value)
                "preferredBatch" -> current.copy(preferredBatch = value)
                "goals" -> current.copy(goals = value)
                "guardianName" -> current.copy(guardianName = value)
                "guardianPhone" -> current.copy(guardianPhone = value.filter { it.isDigit() }.take(10))
                "address" -> current.copy(address = value)
                "referralSource" -> current.copy(referralSource = value)
                else -> current
            }
            updated.copy(
                fieldErrors = updated.fieldErrors - key,
                submissionError = null
            )
        }
    }

    fun setDeclarationAccepted(accepted: Boolean) {
        _state.update {
            it.copy(
                declarationAccepted = accepted,
                fieldErrors = it.fieldErrors - "declaration"
            )
        }
    }

    fun goToStep(step: Int) {
        if (step in 1..4) {
            _state.update { it.copy(currentStep = step, submissionError = null) }
        }
    }

    fun goBack() {
        _state.update {
            if (it.currentStep > 1) it.copy(currentStep = it.currentStep - 1, submissionError = null)
            else it
        }
    }

    fun validateAndNext(): Boolean {
        val current = _state.value
        val errors = validateStep(current.currentStep, current)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors) }
            return false
        }
        if (current.currentStep < 4) {
            _state.update { it.copy(currentStep = it.currentStep + 1, fieldErrors = emptyMap()) }
        }
        return true
    }

    fun validateAllForSubmission(): AdmissionApplication? {
        val current = _state.value
        val step1Errors = validateStep(1, current)
        val step2Errors = validateStep(2, current)
        val step3Errors = validateStep(3, current)
        val step4Errors = validateStep(4, current)
        val allErrors = step1Errors + step2Errors + step3Errors + step4Errors

        if (allErrors.isNotEmpty()) {
            val firstBrokenStep = when {
                step1Errors.isNotEmpty() -> 1
                step2Errors.isNotEmpty() -> 2
                step3Errors.isNotEmpty() -> 3
                else -> 4
            }
            _state.update {
                it.copy(
                    currentStep = firstBrokenStep,
                    fieldErrors = allErrors
                )
            }
            return null
        }

        val year = Calendar.getInstance().get(Calendar.YEAR)
        val randomNum = Random.nextInt(1000, 9999)
        return AdmissionApplication(
            referenceCode = "BLISS-$year-$randomNum",
            studentName = current.studentName.trim(),
            dob = current.dob.trim(),
            studentPhone = current.studentPhone.trim(),
            email = current.email.trim(),
            currentSchool = current.currentSchool.trim(),
            courseName = current.courseName.trim(),
            currentClass = current.currentClass.trim(),
            preferredBatch = current.preferredBatch,
            goals = current.goals.trim(),
            guardianName = current.guardianName.trim(),
            guardianPhone = current.guardianPhone.trim(),
            address = current.address.trim(),
            referralSource = current.referralSource,
            status = "Submitted"
        )
    }

    fun setSubmitting(submitting: Boolean) {
        _state.update { it.copy(isSubmitting = submitting, submissionError = null) }
    }

    fun markSubmissionSuccess(application: AdmissionApplication, savedToCloud: Boolean) {
        _state.update {
            it.copy(
                isSubmitting = false,
                submittedApplication = application,
                cloudSaved = savedToCloud,
                submissionError = null
            )
        }
    }

    fun markSubmissionError(message: String) {
        _state.update { it.copy(isSubmitting = false, submissionError = message) }
    }

    fun resetForm() {
        _state.value = AdmissionFormState()
    }

    fun buildWhatsAppSummary(app: AdmissionApplication): String {
        return buildString {
            appendLine("Hello Bliss Academy, I have submitted an Online Admission Enquiry:")
            appendLine("Ref ID: ${app.referenceCode}")
            appendLine("Student: ${app.studentName} (${app.dob})")
            appendLine("Student Phone: ${app.studentPhone}")
            appendLine("Email: ${app.email}")
            appendLine("Course: ${app.courseName}")
            appendLine("Class/Level: ${app.currentClass}")
            appendLine("Preferred Batch: ${app.preferredBatch}")
            appendLine("Guardian: ${app.guardianName} (${app.guardianPhone})")
            appendLine("Address: ${app.address}")
            if (app.goals.isNotBlank()) {
                appendLine("Goals: ${app.goals}")
            }
        }
    }

    private fun validateStep(step: Int, s: AdmissionFormState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        when (step) {
            1 -> {
                if (s.studentName.trim().length < 2) {
                    errors["studentName"] = "Enter the student's full name (at least 2 characters)."
                }
                if (s.dob.trim().isEmpty()) {
                    errors["dob"] = "Enter date of birth or age (e.g., 15 Aug 2010 or 16 yrs)."
                }
                if (!PHONE_REGEX.matches(s.studentPhone.trim())) {
                    errors["studentPhone"] = "Enter a valid 10-digit mobile number."
                }
                if (!EMAIL_REGEX.matches(s.email.trim())) {
                    errors["email"] = "Enter a valid email address."
                }
            }
            2 -> {
                if (s.courseName.trim().length < 2) {
                    errors["courseName"] = "Select a course or program."
                }
                if (s.currentClass.trim().isEmpty()) {
                    errors["currentClass"] = "Enter current class, standard, or degree level."
                }
            }
            3 -> {
                if (s.guardianName.trim().length < 2) {
                    errors["guardianName"] = "Enter parent or guardian full name."
                }
                if (!PHONE_REGEX.matches(s.guardianPhone.trim())) {
                    errors["guardianPhone"] = "Enter a valid 10-digit guardian phone number."
                }
                if (s.address.trim().length < 3) {
                    errors["address"] = "Enter residential area and city."
                }
            }
            4 -> {
                if (!s.declarationAccepted) {
                    errors["declaration"] = "Please confirm that the entered details are accurate."
                }
            }
        }
        return errors
    }

    companion object {
        private val PHONE_REGEX = Regex("^[0-9]{10}$")
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
