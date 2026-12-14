package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.VerifiedInstituteInfo
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.BlissMonoLabelStyle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WhatsAppGreen
import com.example.util.BlissHtmlExporter
import com.example.util.IntentActions

@Composable
fun ContactScreen(
    openingHoursText: String,
    whatsAppDigits: String,
    onUpdateOpeningHours: (String) -> Unit,
    onUpdateWhatsAppDigits: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var showHoursDialog by remember { mutableStateOf(false) }
    var showWhatsAppConfigDialog by remember { mutableStateOf(false) }

    // Quick Contact Form state
    var senderName by remember { mutableStateOf("") }
    var senderPhone by remember { mutableStateOf("") }
    var messageBody by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var sentSuccess by remember { mutableStateOf(false) }

    // Zero-permission SAF CreateDocument launcher for exporting standalone index.html
    val exportHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) {
            try {
                val htmlContent = BlissHtmlExporter.generateSingleFileHtml(
                    openingHours = openingHoursText,
                    whatsAppDigits = whatsAppDigits
                )
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(htmlContent.toByteArray(Charsets.UTF_8))
                }
                onShowMessage("Saved complete index.html website file.")
            } catch (e: Exception) {
                onShowMessage("Could not save HTML file: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }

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
                    eyebrow = "Visit or Reach Us",
                    title = "Contact Bliss Academy",
                    subtitle = "Verified contact details and campus location in Junagadh, Gujarat."
                )
            }

            // Verified Phone & Quick Actions Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AcademicNavy)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "VERIFIED OFFICE LANDLINE",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = VerifiedInstituteInfo.PHONE_DISPLAY,
                            style = BlissMonoLabelStyle.copy(
                                fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                                lineHeight = MaterialTheme.typography.headlineMedium.lineHeight
                            ),
                            color = CrispWhite
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionTile(
                                label = "Call Now",
                                icon = Icons.Filled.Call,
                                containerColor = ChampagneGold,
                                contentColor = AcademicNavy,
                                testTag = "contact_call_now_button",
                                onClick = {
                                    if (!IntentActions.dialBlissAcademy(context)) {
                                        onShowMessage("Dial ${VerifiedInstituteInfo.PHONE_DISPLAY}")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionTile(
                                label = "WhatsApp",
                                icon = Icons.Filled.Chat,
                                containerColor = WhatsAppGreen,
                                contentColor = CrispWhite,
                                testTag = "contact_whatsapp_button",
                                onClick = {
                                    IntentActions.openWhatsAppChat(
                                        context = context,
                                        message = "Hello Bliss Academy, I have an enquiry.",
                                        configuredWhatsAppDigits = whatsAppDigits
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (whatsAppDigits.isBlank()) {
                                    VerifiedInstituteInfo.DEFAULT_WHATSAPP_PLACEHOLDER_NOTE
                                } else {
                                    "Configured WhatsApp: +91 $whatsAppDigits"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CrispWhite.copy(alpha = 0.8f),
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { showWhatsAppConfigDialog = true },
                                modifier = Modifier.testTag("edit_whatsapp_number_button")
                            ) {
                                Text("Set Number", color = ChampagneGold)
                            }
                        }
                    }
                }
            }

            // Address & Directions Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Campus Location",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Campus Address",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = VerifiedInstituteInfo.ADDRESS,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                if (!IntentActions.openDirectionsInMaps(context)) {
                                    onShowMessage("Maps unavailable. Address: ${VerifiedInstituteInfo.ADDRESS}")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("contact_get_directions_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalNavy,
                                contentColor = CrispWhite
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Directions,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Get Directions on Google Maps")
                        }
                    }
                }
            }

            // Editable Business Hours Placeholder Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = "Opening Hours",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Opening Hours",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = openingHoursText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showHoursDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_opening_hours_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Opening Hours"
                            )
                        }
                    }
                }
            }

            // Quick Contact Enquiry Form
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Quick Contact Form",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Have a question about timings, batches, or fees? Send us a direct enquiry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = senderName,
                            onValueChange = { senderName = it; formError = null; sentSuccess = false },
                            label = { Text("Your Name *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_name_input")
                        )
                        OutlinedTextField(
                            value = senderPhone,
                            onValueChange = {
                                senderPhone = it.filter { ch -> ch.isDigit() }.take(10)
                                formError = null
                                sentSuccess = false
                            },
                            label = { Text("10-Digit Phone Number *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_phone_input")
                        )
                        OutlinedTextField(
                            value = messageBody,
                            onValueChange = { messageBody = it; formError = null; sentSuccess = false },
                            label = { Text("Your Message or Question *") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_message_input")
                        )
                        if (!formError.isNullOrBlank()) {
                            Text(
                                text = formError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (sentSuccess) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Enquiry prepared! You can also call ${VerifiedInstituteInfo.PHONE_DISPLAY} for immediate assistance.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        Button(
                            onClick = {
                                when {
                                    senderName.trim().length < 2 -> formError = "Please enter your name."
                                    senderPhone.length != 10 -> formError = "Please enter a valid 10-digit phone number."
                                    messageBody.trim().length < 5 -> formError = "Please write a short message."
                                    else -> {
                                        val msg = "Bliss Academy Contact Enquiry\nName: ${senderName.trim()}\nPhone: $senderPhone\nMessage: ${messageBody.trim()}"
                                        sentSuccess = true
                                        IntentActions.openWhatsAppChat(context, msg, whatsAppDigits)
                                        onShowMessage("Enquiry ready to send via WhatsApp.")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("contact_send_enquiry_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcademicNavy,
                                contentColor = CrispWhite
                            )
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Enquiry via WhatsApp")
                        }
                    }
                }
            }

            // Optional Single-File index.html Website Export Tool
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldPillBadge(text = "Web Brochure Export", icon = Icons.Filled.Code)
                        Text(
                            text = "Export Standalone Responsive index.html",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Save or share a complete single-file HTML/CSS/JS Bliss Academy website with your verified details, multi-step admission form, and student portal layout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { exportHtmlLauncher.launch("bliss_academy_index.html") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_index_html_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Save index.html")
                            }
                            OutlinedButton(
                                onClick = {
                                    val html = BlissHtmlExporter.generateSingleFileHtml(
                                        openingHours = openingHoursText,
                                        whatsAppDigits = whatsAppDigits
                                    )
                                    IntentActions.sharePlainText(
                                        context = context,
                                        subject = "Bliss Academy index.html",
                                        body = html
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("share_index_html_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Share Code")
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showHoursDialog) {
        var draftHours by remember(openingHoursText) { mutableStateOf(openingHoursText) }
        AlertDialog(
            onDismissRequest = { showHoursDialog = false },
            title = { Text("Update Opening Hours") },
            text = {
                OutlinedTextField(
                    value = draftHours,
                    onValueChange = { draftHours = it },
                    label = { Text("e.g., Mon–Sat: 8:00 AM – 8:00 PM") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (draftHours.isNotBlank()) {
                            onUpdateOpeningHours(draftHours.trim())
                        }
                        showHoursDialog = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showHoursDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showWhatsAppConfigDialog) {
        var draftDigits by remember(whatsAppDigits) { mutableStateOf(whatsAppDigits) }
        AlertDialog(
            onDismissRequest = { showWhatsAppConfigDialog = false },
            title = { Text("Institute WhatsApp Number") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter Bliss Academy's 10-digit WhatsApp mobile number (leave empty to open general WhatsApp chat picker).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = draftDigits,
                        onValueChange = { draftDigits = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateWhatsAppDigits(draftDigits)
                        showWhatsAppConfigDialog = false
                        onShowMessage("WhatsApp contact preference updated.")
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showWhatsAppConfigDialog = false }) { Text("Cancel") }
            }
        )
    }
}
