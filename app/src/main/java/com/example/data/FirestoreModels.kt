package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class AdmissionApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val referenceCode: String = "",
    val studentName: String = "",
    val dob: String = "",
    val studentPhone: String = "",
    val email: String = "",
    val currentSchool: String = "",
    val courseName: String = "",
    val currentClass: String = "",
    val preferredBatch: String = "Morning Batch",
    val goals: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val address: String = "",
    val referralSource: String = "Google Maps / Search",
    val status: String = "Submitted",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestSchedule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val examDateLabel: String = "",
    val timeSlot: String = "",
    val syllabus: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val chapter: String = "",
    val contentBody: String = "",
    val fileTag: String = "Revision Sheet",
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val testName: String = "",
    val scoreObtained: Double = 0.0,
    val maxScore: Double = 100.0,
    val dateLabel: String = "",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val percentage: Float
        get() = if (maxScore > 0.0) ((scoreObtained / maxScore) * 100.0).toFloat().coerceIn(0f, 100f) else 0f
}

/**
 * Editable starter templates students can optionally load into their personal portal
 * to explore test schedules, downloadable study notes, and progress charts immediately.
 */
object PortalStarterTemplates {
    val sampleTests = listOf(
        TestSchedule(
            title = "Weekly Concept Assessment [Template]",
            subject = "Mathematics",
            examDateLabel = "Next Saturday",
            timeSlot = "09:00 AM - 10:30 AM",
            syllabus = "Editable template: Algebra fundamentals, quadratic equations, and practice problems.",
            completed = false
        ),
        TestSchedule(
            title = "Chapter Unit Test [Template]",
            subject = "Science",
            examDateLabel = "Next Wednesday",
            timeSlot = "04:00 PM - 05:15 PM",
            syllabus = "Editable template: Laws of motion, chemical reactions, and diagram labeling.",
            completed = false
        ),
        TestSchedule(
            title = "Monthly Cumulative Review [Template]",
            subject = "English",
            examDateLabel = "Last Week",
            timeSlot = "10:00 AM - 11:30 AM",
            syllabus = "Editable template: Comprehension passages, grammar precision, and essay structure.",
            completed = true
        )
    )

    val sampleNotes = listOf(
        StudyNote(
            title = "Core Formula & Identity Revision Sheet [Template]",
            subject = "Mathematics",
            chapter = "Unit 1 - Core Formulas",
            fileTag = "Formula Bank",
            bookmarked = true,
            contentBody = """
                BLISS ACADEMY — PERSONAL STUDY NOTE TEMPLATE
                Location: Saffron Complex, 2nd Floor, near Reliance Mall, Junagadh
                Contact: 0285 267 0215
                --------------------------------------------------
                Subject: Mathematics (Editable Template)
                Topic: Quick Formula Checklist

                1. Quadratic Formula:
                   x = (-b ± √(b² - 4ac)) / 2a
                   Discriminant D = b² - 4ac

                2. Algebraic Identities:
                   (a + b)² = a² + 2ab + b²
                   (a - b)² = a² - 2ab + b²
                   a² - b² = (a + b)(a - b)

                3. Revision Strategy:
                   - Practice 10 timed questions daily
                   - Flag tough steps for Bliss Academy doubt-solving sessions
                   - Review error log before every weekly test
            """.trimIndent()
        ),
        StudyNote(
            title = "Key Concepts & Definitions Guide [Template]",
            subject = "Science",
            chapter = "Unit 2 - Mechanics & Matter",
            fileTag = "Revision Sheet",
            bookmarked = false,
            contentBody = """
                BLISS ACADEMY — PERSONAL STUDY NOTE TEMPLATE
                Location: Saffron Complex, 2nd Floor, near Reliance Mall, Junagadh
                Contact: 0285 267 0215
                --------------------------------------------------
                Subject: Science (Editable Template)
                Topic: High-Yield Definitions & Exam Tips

                1. Structured Answering:
                   - State the core law or principle clearly first
                   - Include labeled neat diagrams wherever applicable
                   - Write SI units on every numerical final answer

                2. Pre-Test Checklist:
                   - Re-read textbook summary boxes
                   - Practice balanced equations and derivations
                   - Bring unresolved doubts to the next class
            """.trimIndent()
        ),
        StudyNote(
            title = "Exam Writing & Time-Management Blueprint [Template]",
            subject = "General",
            chapter = "Exam Strategy",
            fileTag = "Practice Set",
            bookmarked = false,
            contentBody = """
                BLISS ACADEMY — STUDY STRATEGY TEMPLATE
                Location: Saffron Complex, 2nd Floor, near Reliance Mall, Junagadh
                Contact: 0285 267 0215
                --------------------------------------------------
                1. First 10 Minutes: Read the full paper calmly and prioritize sure-shot questions.
                2. Pacing Rule: Allocate time strictly proportional to marks per section.
                3. Final 15 Minutes: Verify calculations, units, question numbering, and neat underlines.
            """.trimIndent()
        )
    )

    val sampleProgress = listOf(
        ProgressRecord(
            subject = "Mathematics",
            testName = "Unit Test 1 [Template]",
            scoreObtained = 41.0,
            maxScore = 50.0,
            dateLabel = "Week 1",
            remarks = "Good speed; review quadratic word problems."
        ),
        ProgressRecord(
            subject = "Science",
            testName = "Unit Test 2 [Template]",
            scoreObtained = 44.0,
            maxScore = 50.0,
            dateLabel = "Week 2",
            remarks = "Clear diagrams and strong conceptual accuracy."
        ),
        ProgressRecord(
            subject = "English",
            testName = "Grammar Assessment [Template]",
            scoreObtained = 46.0,
            maxScore = 50.0,
            dateLabel = "Week 3",
            remarks = "Consistent improvement in structured writing."
        ),
        ProgressRecord(
            subject = "Mathematics",
            testName = "Monthly Mock [Template]",
            scoreObtained = 88.0,
            maxScore = 100.0,
            dateLabel = "Week 4",
            remarks = "Strong progress after doubt-solving revision."
        )
    )
}
