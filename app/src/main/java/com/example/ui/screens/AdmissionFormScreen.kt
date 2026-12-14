package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdmissionApplication
import com.example.data.InstituteCatalog
import com.example.data.UiState
import com.example.data.VerifiedInstituteInfo
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.BlissMonoLabelStyle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.WhatsAppGreen
import com.example.util.IntentActions
import com.example.viewmodel.AdmissionFormState
import com.example.viewmodel.AdmissionFormViewModel

@Composable
fun AdmissionFormScreen(
    viewModel: AdmissionFormViewModel,
    isSignedIn: Boolean,
    savedApplicationsState: UiState<List<AdmissionApplication>>?,
    configuredWhatsAppDigits: String,
    onSubmitToCloud: (AdmissionApplication, (Result<String>) -> Unit) -> Unit,
    onWithdrawApplication: (String) -> Unit,
    onNavigateToPortalSignIn: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                SectionHeader(
                    eyebrow = "Online Admission Enquiry",
                    title = "Apply to Bliss Academy",
                    subtitle = "Complete the 4-step admission form below with instant validation. Your application can be synced to your Google account and shared directly on WhatsApp."
                )
            }

            if (state.submittedApplication != null) {
                item {
                    SubmissionReceiptCard(
                        application = state.submittedApplication!!,
                        cloudSaved = state.cloudSaved,
                        onSendWhatsApp = {
                            val summary = viewModel.buildWhatsAppSummary(state.submittedApplication!!)
                            IntentActions.openWhatsAppChat(context, summary, configuredWhatsAppDigits)
                        },
                        onCallNow = {
                            if (!IntentActions.dialBlissAcademy(context)) {
                                onShowMessage("Call ${VerifiedInstituteInfo.PHONE_DISPLAY}")
                            }
                        },
                        onStartNew = { viewModel.resetForm() }
                    )
                }
            } else {
                item {
                    StepProgressHeader(
                        currentStep = state.currentStep,
                        onStepClick = { target ->
                            if (target < state.currentStep) {
                                viewModel.goToStep(target)
                            }
                        }
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AnimatedContent(
                                targetState = state.currentStep,
                                transitionSpec = {
                                    if (targetState > initialState) {
                                        (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                            (slideOutHorizontally { -it / 4 } + fadeOut())
                                    } else {
                                        (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                            (slideOutHorizontally { it / 4 } + fadeOut())
                                    }
                                },
                                label = "admission_step_transition"
                            ) { step ->
                                when (step) {
                                    1 -> StepOneStudentDetails(state, viewModel::updateField)
                                    2 -> StepTwoCoursePreferences(state, viewModel::updateField)
                                    3 -> StepThreeGuardianAddress(state, viewModel::updateField)
                                    else -> StepFourReviewSubmit(
                                        state = state,
                                        isSignedIn = isSignedIn,
                                        onToggleDeclaration = viewModel::setDeclarationAccepted,
                                        onEditStep = viewModel::goToStep,
                                        onOpenSignIn = onNavigateToPortalSignIn
                                    )
                                }
                            }

                            if (!state.submissionError.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = state.submissionError!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (state.currentStep > 1) {
                                    OutlinedButton(
                                        onClick = { viewModel.goBack() },
                                        enabled = !state.isSubmitting,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("admission_back_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Back")
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (state.currentStep < 4) {
                                            viewModel.validateAndNext()
                                        } else {
                                            val validApp = viewModel.validateAllForSubmission()
                                            if (validApp != null) {
                                                if (isSignedIn) {
                                                    viewModel.setSubmitting(true)
                                                    onSubmitToCloud(validApp) { result ->
                                                        result.onSuccess {
                                                            viewModel.markSubmissionSuccess(validApp, savedToCloud = true)
                                                            onShowMessage("Application ${validApp.referenceCode} submitted & synced!")
                                                        }.onFailure { err ->
                                                            viewModel.markSubmissionError(
                                                                err.localizedMessage ?: "Cloud save failed. Please try again."
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    viewModel.markSubmissionSuccess(validApp, savedToCloud = false)
                                                    onShowMessage("Application ${validApp.referenceCode} prepared! Send on WhatsApp or call us.")
                                                }
                                            }
                                        }
                                    },
                                    enabled = !state.isSubmitting,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag(if (state.currentStep < 4) "admission_next_button" else "admission_submit_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (state.currentStep == 4) ChampagneGold else AcademicNavy,
                                        contentColor = if (state.currentStep == 4) AcademicNavy else CrispWhite
                                    )
                                ) {
                                    if (state.isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = AcademicNavy,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("Submitting...")
                                    } else if (state.currentStep < 4) {
                                        Text("Continue to Step ${state.currentStep + 1}")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Submit Application")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Saved Cloud Applications Tracker for Signed-In Students
            if (isSignedIn && savedApplicationsState != null) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    SectionHeader(
                        eyebrow = "My Cloud Applications",
                        title = "Submitted Applications"
                    )
                }
                when (savedApplicationsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            Text(
                                text = savedApplicationsState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    is UiState.Success -> {
                        if (savedApplicationsState.data.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No cloud-saved admission applications yet. Submit the form above to track your application status here.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(savedApplicationsState.data, key = { it.id }) { app ->
                                SavedApplicationCard(
                                    app = app,
                                    onWithdraw = { onWithdrawApplication(app.id) }
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StepProgressHeader(
    currentStep: Int,
    onStepClick: (Int) -> Unit
) {
    val labels = listOf("Student", "Course", "Guardian", "Review")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val stepNum = index + 1
            val isActive = stepNum == currentStep
            val isDone = stepNum < currentStep
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = isDone) { onStepClick(stepNum) },
                shape = RoundedCornerShape(14.dp),
                color = when {
                    isActive -> AcademicNavy
                    isDone -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                border = if (isActive) BorderStroke(1.5.dp, ChampagneGold) else null
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isActive -> ChampagneGold
                                    isDone -> VerifiedEmerald
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Completed",
                                tint = CrispWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = "$stepNum",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isActive) AcademicNavy else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) CrispWhite else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun StepOneStudentDetails(
    state: AdmissionFormState,
    onUpdate: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Step 1 of 4 — Student Profile",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        ValidatedField(
            label = "Student Full Name *",
            value = state.studentName,
            onValueChange = { onUpdate("studentName", it) },
            error = state.fieldErrors["studentName"],
            testTag = "admission_student_name_input"
        )
        ValidatedField(
            label = "Date of Birth or Age *",
            placeholder = "e.g., 14 Aug 2010 or 16 yrs",
            value = state.dob,
            onValueChange = { onUpdate("dob", it) },
            error = state.fieldErrors["dob"],
            testTag = "admission_dob_input"
        )
        ValidatedField(
            label = "Student Mobile Number (10 digits) *",
            value = state.studentPhone,
            onValueChange = { onUpdate("studentPhone", it) },
            error = state.fieldErrors["studentPhone"],
            keyboardType = KeyboardType.Phone,
            testTag = "admission_student_phone_input"
        )
        ValidatedField(
            label = "Email Address *",
            value = state.email,
            onValueChange = { onUpdate("email", it) },
            error = state.fieldErrors["email"],
            keyboardType = KeyboardType.Email,
            testTag = "admission_email_input"
        )
        ValidatedField(
            label = "Current School / College (Optional)",
            value = state.currentSchool,
            onValueChange = { onUpdate("currentSchool", it) },
            error = null,
            testTag = "admission_school_input"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepTwoCoursePreferences(
    state: AdmissionFormState,
    onUpdate: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Step 2 of 4 — Academic & Course Selection",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Select Desired Program *",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        InstituteCatalog.defaultCourses.forEach { course ->
            val selected = state.courseName == course.title
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onUpdate("courseName", course.title) }
                    .testTag("select_course_${course.id}"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onUpdate("courseName", course.title) }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = course.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = course.levelTag,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        state.fieldErrors["courseName"]?.let { err ->
            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        ValidatedField(
            label = "Current Class / Standard / Stream *",
            placeholder = "e.g., Standard 10, Class 12 Science, FY B.Com",
            value = state.currentClass,
            onValueChange = { onUpdate("currentClass", it) },
            error = state.fieldErrors["currentClass"],
            testTag = "admission_class_input"
        )

        Text(
            text = "Preferred Batch Timing *",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InstituteCatalog.batchOptions.forEach { batch ->
                FilterChip(
                    selected = state.preferredBatch == batch,
                    onClick = { onUpdate("preferredBatch", batch) },
                    label = { Text(batch) }
                )
            }
        }

        ValidatedField(
            label = "Academic Goals or Questions (Optional)",
            placeholder = "Target exams, subjects needing extra focus, etc.",
            value = state.goals,
            onValueChange = { onUpdate("goals", it) },
            error = null,
            singleLine = false,
            testTag = "admission_goals_input"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepThreeGuardianAddress(
    state: AdmissionFormState,
    onUpdate: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Step 3 of 4 — Parent / Guardian & Address",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        ValidatedField(
            label = "Parent / Guardian Full Name *",
            value = state.guardianName,
            onValueChange = { onUpdate("guardianName", it) },
            error = state.fieldErrors["guardianName"],
            testTag = "admission_guardian_name_input"
        )
        ValidatedField(
            label = "Guardian Phone Number (10 digits) *",
            value = state.guardianPhone,
            onValueChange = { onUpdate("guardianPhone", it) },
            error = state.fieldErrors["guardianPhone"],
            keyboardType = KeyboardType.Phone,
            testTag = "admission_guardian_phone_input"
        )
        ValidatedField(
            label = "Residential Area & City *",
            placeholder = "e.g., Near Reliance Mall, Junagadh, Gujarat",
            value = state.address,
            onValueChange = { onUpdate("address", it) },
            error = state.fieldErrors["address"],
            singleLine = false,
            testTag = "admission_address_input"
        )
        Text(
            text = "How did you hear about Bliss Academy?",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InstituteCatalog.referralOptions.forEach { option ->
                FilterChip(
                    selected = state.referralSource == option,
                    onClick = { onUpdate("referralSource", option) },
                    label = { Text(option) }
                )
            }
        }
    }
}

@Composable
private fun StepFourReviewSubmit(
    state: AdmissionFormState,
    isSignedIn: Boolean,
    onToggleDeclaration: (Boolean) -> Unit,
    onEditStep: (Int) -> Unit,
    onOpenSignIn: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Step 4 of 4 — Review & Confirm",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        ReviewGroupCard(
            title = "Student Profile",
            rows = listOf(
                "Name" to state.studentName,
                "DOB / Age" to state.dob,
                "Phone" to state.studentPhone,
                "Email" to state.email,
                "School" to state.currentSchool.ifBlank { "Not specified" }
            ),
            onEdit = { onEditStep(1) }
        )
        ReviewGroupCard(
            title = "Course & Batch",
            rows = listOf(
                "Program" to state.courseName,
                "Class / Level" to state.currentClass,
                "Batch" to state.preferredBatch,
                "Goals" to state.goals.ifBlank { "None added" }
            ),
            onEdit = { onEditStep(2) }
        )
        ReviewGroupCard(
            title = "Guardian & Location",
            rows = listOf(
                "Guardian" to state.guardianName,
                "Guardian Phone" to state.guardianPhone,
                "Address" to state.address,
                "Source" to state.referralSource
            ),
            onEdit = { onEditStep(3) }
        )

        if (!isSignedIn) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Tip: Sign in with Google to save & track this application in your Student Portal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenSignIn) {
                        Text("Sign In")
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onToggleDeclaration(!state.declarationAccepted) }
                .padding(vertical = 4.dp)
                .testTag("admission_declaration_checkbox"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.declarationAccepted,
                onCheckedChange = onToggleDeclaration
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "I confirm that the details entered above are accurate and authorize Bliss Academy to contact us regarding admission.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        state.fieldErrors["declaration"]?.let { err ->
            Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ReviewGroupCard(
    title: String,
    rows: List<Pair<String, String>>,
    onEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit $title", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
            }
            rows.forEach { (k, v) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = k,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = v,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ValidatedField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    testTag: String,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            isError = !error.isNullOrBlank(),
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 2,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun SubmissionReceiptCard(
    application: AdmissionApplication,
    cloudSaved: Boolean,
    onSendWhatsApp: () -> Unit,
    onCallNow: () -> Unit,
    onStartNew: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, VerifiedEmerald)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Application Submitted",
                tint = VerifiedEmerald,
                modifier = Modifier.size(52.dp)
            )
            Text(
                text = "Admission Application Ready!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AcademicNavy
            ) {
                Text(
                    text = "REF: ${application.referenceCode}",
                    style = BlissMonoLabelStyle.copy(fontWeight = FontWeight.Bold),
                    color = ChampagneGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            if (cloudSaved) {
                GoldPillBadge(text = "Synced to Student Account", icon = Icons.Filled.CloudDone)
            }
            Text(
                text = "Applicant: ${application.studentName}\nProgram: ${application.courseName}\nBatch: ${application.preferredBatch}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onSendWhatsApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("receipt_send_whatsapp_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                    contentColor = CrispWhite
                )
            ) {
                Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Details via WhatsApp")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCallNow,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Office")
                }
                OutlinedButton(
                    onClick = onStartNew,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("receipt_new_application_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Form")
                }
            }
        }
    }
}

@Composable
private fun SavedApplicationCard(
    app: AdmissionApplication,
    onWithdraw: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.referenceCode,
                    style = BlissMonoLabelStyle.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                GoldPillBadge(text = app.status)
            }
            Text(
                text = "${app.studentName} · ${app.currentClass}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${app.courseName} (${app.preferredBatch})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (app.status == "Submitted" || app.status == "Under Review") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onWithdraw) {
                        Text("Withdraw Application", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
