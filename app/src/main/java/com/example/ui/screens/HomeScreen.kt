package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.EmojiObjects
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.GalleryItem
import com.example.data.InstituteCatalog
import com.example.data.InstituteFeature
import com.example.data.VerifiedInstituteInfo
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedRatingBadge
import com.example.ui.theme.AcademicNavy
import com.example.ui.theme.BlissMonoLabelStyle
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.WhatsAppGreen
import com.example.util.IntentActions

@Composable
fun HomeScreen(
    configuredWhatsAppDigits: String,
    onNavigateToAdmission: () -> Unit,
    onNavigateToCourses: () -> Unit,
    onNavigateToPortal: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var previewPhoto by remember { mutableStateOf<GalleryItem?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. HERO BANNER
            item {
                HeroSection(
                    onGetAdmission = onNavigateToAdmission,
                    onCallNow = {
                        if (!IntentActions.dialBlissAcademy(context)) {
                            onShowMessage("Dial ${VerifiedInstituteInfo.PHONE_DISPLAY}")
                        }
                    },
                    onWhatsApp = {
                        IntentActions.openWhatsAppChat(
                            context = context,
                            message = "Hello Bliss Academy, I would like to enquire about admissions and courses.",
                            configuredWhatsAppDigits = configuredWhatsAppDigits
                        )
                    },
                    onDirections = {
                        if (!IntentActions.openDirectionsInMaps(context)) {
                            onShowMessage("Location: ${VerifiedInstituteInfo.ADDRESS}")
                        }
                    }
                )
            }

            // 2. ADMISSION OPEN BANNER
            item {
                AdmissionOpenSpotlight(
                    onApplyNow = onNavigateToAdmission,
                    onOpenPortal = onNavigateToPortal,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 3. ABOUT US (Mission, Vision, Why Choose)
            item {
                AboutUsSection(
                    onExploreCourses = onNavigateToCourses,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 4. KEY FEATURES
            item {
                FeaturesSection(modifier = Modifier.padding(horizontal = 16.dp))
            }

            // 5. VERIFIED GOOGLE REVIEWS
            item {
                VerifiedReviewsSection()
            }

            // 6. CAMPUS GALLERY
            item {
                CampusGallerySection(
                    onSelectPhoto = { previewPhoto = it }
                )
            }
        }
    }

    previewPhoto?.let { photo ->
        GalleryLightboxDialog(
            item = photo,
            onDismiss = { previewPhoto = null }
        )
    }
}

@Composable
private fun HeroSection(
    onGetAdmission: () -> Unit,
    onCallNow: () -> Unit,
    onWhatsApp: () -> Unit,
    onDirections: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AcademicNavy)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_campus_1797240219956),
            contentDescription = stringResource(R.string.cd_hero_campus),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(430.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AcademicNavy.copy(alpha = 0.52f),
                            AcademicNavy.copy(alpha = 0.86f),
                            AcademicNavy
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AcademicNavy,
                    border = BorderStroke(1.5.dp, ChampagneGold),
                    modifier = Modifier.size(44.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_bliss_app_icon_1797240221657),
                        contentDescription = stringResource(R.string.cd_academy_emblem),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                VerifiedRatingBadge(
                    rating = VerifiedInstituteInfo.RATING,
                    reviewCount = VerifiedInstituteInfo.REVIEW_COUNT
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = VerifiedInstituteInfo.CATEGORY.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = VerifiedInstituteInfo.NAME,
                style = MaterialTheme.typography.displayLarge,
                color = CrispWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ambitious learning, excellent teachers, and personal academic mentorship in Junagadh.",
                style = MaterialTheme.typography.bodyLarge,
                color = CrispWhite.copy(alpha = 0.90f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Address",
                    tint = ChampagneGold,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(top = 2.dp)
                )
                Text(
                    text = VerifiedInstituteInfo.ADDRESS,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrispWhite.copy(alpha = 0.82f)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Hero CTA Grid (Call Now, WhatsApp, Get Admission, Directions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "Get Admission",
                    icon = Icons.Filled.HowToReg,
                    containerColor = ChampagneGold,
                    contentColor = AcademicNavy,
                    testTag = "hero_get_admission_button",
                    onClick = onGetAdmission,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Call Now",
                    icon = Icons.Filled.Call,
                    containerColor = CrispWhite,
                    contentColor = AcademicNavy,
                    testTag = "hero_call_now_button",
                    onClick = onCallNow,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "WhatsApp",
                    icon = Icons.Filled.Chat,
                    containerColor = WhatsAppGreen,
                    contentColor = CrispWhite,
                    testTag = "hero_whatsapp_button",
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Directions",
                    icon = Icons.Filled.Directions,
                    containerColor = RoyalNavy,
                    contentColor = CrispWhite,
                    testTag = "hero_directions_button",
                    onClick = onDirections,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AdmissionOpenSpotlight(
    onApplyNow: () -> Unit,
    onOpenPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldPillBadge(text = "Admissions Open", icon = Icons.Filled.School)
                Text(
                    text = VerifiedInstituteInfo.PHONE_DISPLAY,
                    style = BlissMonoLabelStyle,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Apply Online in 4 Guided Steps",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Submit your course preferences, batch timings, and guardian details directly through our validated online admission form, or sign in to the Student Portal.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApplyNow,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("banner_start_admission_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AcademicNavy,
                        contentColor = CrispWhite
                    )
                ) {
                    Text("Start Application")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                OutlinedButton(
                    onClick = onOpenPortal,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("banner_student_portal_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Text("Student Portal")
                }
            }
        }
    }
}

@Composable
private fun AboutUsSection(
    onExploreCourses: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionHeader(
            eyebrow = "About Bliss Academy",
            title = "Built for Ambitious Learners in Junagadh",
            subtitle = "Conveniently situated at Saffron Complex, 2nd Floor, near Reliance Mall, Bliss Academy is recognized by students for an amicable environment and dedicated teachers."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MissionVisionCard(
                title = "Our Mission",
                body = "Deliver structured academic mentoring, consistent assessments, and supportive doubt-solving so every learner progresses with clarity.",
                modifier = Modifier.weight(1f)
            )
            MissionVisionCard(
                title = "Our Vision",
                body = "Nurture disciplined, high-achieving students across the Junagadh district through quality instruction and personal attention.",
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Why Choose Bliss Academy?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rated 4.3 ★ across 132 verified Google reviews with praise for teaching quality and student-friendly mentorship.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(
                    onClick = onExploreCourses,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("about_explore_courses_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Courses")
                }
            }
        }
    }
}

@Composable
private fun MissionVisionCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(BurnishedGold)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeaturesSection(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Institute Pillars",
            title = "Student-Focused Learning Experience"
        )
        val featureIcons = listOf(
            Icons.Filled.Verified,
            Icons.Filled.Groups,
            Icons.Filled.FactCheck,
            Icons.Filled.Psychology,
            Icons.Filled.AutoStories,
            Icons.Filled.EmojiObjects
        )
        InstituteCatalog.features.chunked(2).forEachIndexed { rowIdx, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEachIndexed { colIdx, feature ->
                    val icon = featureIcons.getOrElse(rowIdx * 2 + colIdx) { Icons.Filled.Verified }
                    FeatureCard(
                        feature = feature,
                        icon = icon,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    feature: InstituteFeature,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = feature.title,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = feature.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = feature.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VerifiedReviewsSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Google Review Summary",
            title = "4.3 ★ from 132 Verified Reviews",
            subtitle = "Actual student & parent review excerpts from Bliss Academy's Google Maps listing.",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(InstituteCatalog.verifiedReviews, key = { it.id }) { review ->
                Card(
                    modifier = Modifier.width(290.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatQuote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(26.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(5) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "\"${review.quote}\"",
                            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = review.sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusGallerySection(
    onSelectPhoto: (GalleryItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            eyebrow = "Learning Spaces",
            title = "Campus Gallery",
            subtitle = "Representative educational visuals (tap any image to inspect; replace with official campus photos anytime).",
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(InstituteCatalog.gallery, key = { it.id }) { item ->
                Card(
                    modifier = Modifier
                        .width(260.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelectPhoto(item) }
                        .testTag("gallery_card_${item.id}"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Box {
                            Image(
                                painter = painterResource(id = item.imageRes),
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                            )
                            Surface(
                                color = AcademicNavy.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "Illustrative",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.caption,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryLightboxDialog(
    item: GalleryItem,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .widthIn(max = 640.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column {
                Box {
                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .testTag("close_gallery_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = CrispWhite
                        )
                    }
                }
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
