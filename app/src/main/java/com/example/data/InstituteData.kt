package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Verified Google Maps business facts for Bliss Academy.
 * Never invent phone numbers, teacher names, results, reviews, or achievements.
 */
object VerifiedInstituteInfo {
    const val NAME = "Bliss Academy"
    const val CATEGORY = "Educational institution"
    const val RATING = 4.3f
    const val REVIEW_COUNT = 132
    const val PHONE_DISPLAY = "0285 267 0215"
    const val PHONE_DIAL = "02852670215"
    const val ADDRESS = "Saffron complex, 2nd floor, near reliance mall, Gujarat 362001"
    const val CITY_REGION = "Junagadh, Gujarat 362001"
    const val MAPS_QUERY = "Bliss Academy, Saffron complex, 2nd floor, near reliance mall, Gujarat 362001"
    const val DEFAULT_OPENING_HOURS_PLACEHOLDER = "Opening hours not yet listed on Google Maps — Tap Edit to configure"
    const val DEFAULT_WHATSAPP_PLACEHOLDER_NOTE = "Tap to message via WhatsApp or set institute WhatsApp mobile number"
}

data class VerifiedReview(
    val id: String,
    val quote: String,
    val sourceLabel: String = "Verified Google Review"
)

data class CourseSlot(
    val id: String,
    val title: String,
    val levelTag: String,
    val description: String,
    val subjects: List<String>,
    val schedulePlaceholder: String,
    val isEditablePlaceholder: Boolean = true
)

data class FacultySlot(
    val id: String,
    val roleLabel: String,
    val namePlaceholder: String,
    val subjectAreaPlaceholder: String,
    val credentialsPlaceholder: String
)

data class InstituteFeature(
    val id: String,
    val title: String,
    val description: String
)

data class GalleryItem(
    val id: String,
    val title: String,
    val caption: String,
    @DrawableRes val imageRes: Int,
    val isPlaceholderPhoto: Boolean = true
)

object InstituteCatalog {
    // Verbatim reviews extracted exclusively from the provided Google Maps listing.
    val verifiedReviews = listOf(
        VerifiedReview(
            id = "rev_1",
            quote = "Highest results in whole district of Junagadh. Amicable environment. Excellent teachers."
        ),
        VerifiedReview(
            id = "rev_2",
            quote = "One of the best …. If you are ambitious and want something best to learn with …."
        ),
        VerifiedReview(
            id = "rev_3",
            quote = "Best Institute"
        )
    )

    // Clearly labeled editable placeholders since specific course names were not provided in the listing.
    val defaultCourses = listOf(
        CourseSlot(
            id = "course_foundation",
            title = "Foundation Academic Program [Editable]",
            levelTag = "Class / Grade Placeholder",
            description = "Structured classroom coaching focused on core conceptual clarity, weekly tests, and guided doubt resolution. Customize subjects and batch details for Bliss Academy.",
            subjects = listOf("Subject Slot 1", "Subject Slot 2", "Subject Slot 3"),
            schedulePlaceholder = "Batch Timings: [Add Morning / Evening Hours]"
        ),
        CourseSlot(
            id = "course_board",
            title = "Board Examination Coaching [Editable]",
            levelTag = "Secondary / Higher Secondary Placeholder",
            description = "Comprehensive syllabus mastery with organized printed study materials, regular test series, and personalized performance feedback.",
            subjects = listOf("Core Subject A", "Core Subject B", "Test Series"),
            schedulePlaceholder = "Batch Timings: [Add Schedule Details]"
        ),
        CourseSlot(
            id = "course_entrance",
            title = "Competitive & Entrance Prep [Editable]",
            levelTag = "Target Exam Placeholder",
            description = "Focused problem-solving practice, time-management drills, and dedicated mentoring for ambitious learners aiming for top results.",
            subjects = listOf("Problem Solving", "Mock Tests", "Doubt Clinic"),
            schedulePlaceholder = "Batch Timings: [Add Weekend / Weekday Slots]"
        ),
        CourseSlot(
            id = "course_special",
            title = "Special Doubt & Revision Batch [Editable]",
            levelTag = "Short-Term / Revision Placeholder",
            description = "Small-group revision sessions targeting weak chapters, past paper practice, and exam writing precision.",
            subjects = listOf("Chapter Revision", "Practice Papers", "1-on-1 Mentoring"),
            schedulePlaceholder = "Batch Timings: [Add Custom Timing]"
        )
    )

    // Strictly placeholder faculty cards — zero invented teacher names!
    val defaultFaculty = listOf(
        FacultySlot(
            id = "fac_1",
            roleLabel = "Senior Faculty Lead [Editable]",
            namePlaceholder = "[Faculty Member Name]",
            subjectAreaPlaceholder = "Department / Subject: [Add Subject Specialization]",
            credentialsPlaceholder = "Experience & Qualifications: [Add verified teacher details]"
        ),
        FacultySlot(
            id = "fac_2",
            roleLabel = "Subject Mentor [Editable]",
            namePlaceholder = "[Faculty Member Name]",
            subjectAreaPlaceholder = "Department / Subject: [Add Subject Specialization]",
            credentialsPlaceholder = "Experience & Qualifications: [Add verified teacher details]"
        ),
        FacultySlot(
            id = "fac_3",
            roleLabel = "Doubt-Solving & Test Coordinator [Editable]",
            namePlaceholder = "[Faculty Member Name]",
            subjectAreaPlaceholder = "Department / Subject: [Add Subject Specialization]",
            credentialsPlaceholder = "Experience & Qualifications: [Add verified teacher details]"
        )
    )

    val features = listOf(
        InstituteFeature(
            id = "feat_teachers",
            title = "Praised Teaching Quality",
            description = "Highlighted by Google reviewers for an amicable environment and excellent teachers."
        ),
        InstituteFeature(
            id = "feat_attention",
            title = "Personal Attention",
            description = "Individual student guidance so every learner's strengths and gaps are tracked."
        ),
        InstituteFeature(
            id = "feat_tests",
            title = "Regular Tests",
            description = "Consistent chapter-wise and full-syllabus assessments to build exam confidence."
        ),
        InstituteFeature(
            id = "feat_doubts",
            title = "Doubt-Solving Support",
            description = "Dedicated sessions to resolve tough concepts before moving ahead."
        ),
        InstituteFeature(
            id = "feat_materials",
            title = "Study Materials",
            description = "Structured revision sheets, practice sets, and organized notes."
        ),
        InstituteFeature(
            id = "feat_focus",
            title = "Student-Focused Learning",
            description = "Supportive, ambitious classroom culture centered on measurable progress."
        )
    )

    val gallery = listOf(
        GalleryItem(
            id = "gal_1",
            title = "Interactive Classrooms",
            caption = "Representative classroom illustration — replace with actual Bliss Academy campus photos.",
            imageRes = R.drawable.img_gallery_classroom_1797240221333
        ),
        GalleryItem(
            id = "gal_2",
            title = "Doubt-Solving & Mentoring",
            caption = "Representative mentoring visual — small-group conceptual discussion space.",
            imageRes = R.drawable.img_gallery_mentorship_1797240218870
        ),
        GalleryItem(
            id = "gal_3",
            title = "Study Materials & Library",
            caption = "Representative study room visual — organized reference books and revision guides.",
            imageRes = R.drawable.img_gallery_library_1797240220001
        ),
        GalleryItem(
            id = "gal_4",
            title = "Academic Study Hall",
            caption = "Representative campus visual — inspiring sunlit academic environment.",
            imageRes = R.drawable.img_hero_campus_1797240219956
        )
    )

    val batchOptions = listOf(
        "Morning Batch",
        "Afternoon Batch",
        "Evening Batch",
        "Flexible / Any Batch"
    )

    val referralOptions = listOf(
        "Google Maps / Search",
        "Friend or Student Referral",
        "Parent Recommendation",
        "Local Signage near Reliance Mall",
        "Other"
    )
}
