package com.example.presentation.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocalLanguage
import com.example.core.localization.LocalNumeralStyle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateUtils
import com.example.infrastructure.AppUpdateInstaller
import kotlinx.coroutines.launch
import java.io.File
import com.example.infrastructure.AppReleaseInfo
import com.example.infrastructure.AppUpdateChecker
import com.example.presentation.state.AppUpdateUiState
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.WarmGold

@Composable
fun AppUpdateDashboardBanner(
    currentVersion: String,
    release: AppReleaseInfo,
    onViewUpdate: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalLanguage.current
    val finance = LocalFinanceColors.current
    val isBn = language == AppLanguage.BANGLA

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = finance.incomeContainer,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onViewUpdate)
            .testTag("dashboard_update_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isBn) "নতুন আপডেট পাওয়া গেছে (v${release.versionName})"
                    else "New Update Available (v${release.versionName})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val sizeSuffix = AppUpdateChecker.formatFileSize(release.apkSizeBytes)?.let { " • $it" }.orEmpty()
                Text(
                    text = if (isBn) "বর্তমান v$currentVersion$sizeSuffix • বিস্তারিত ও ডাউনলোড"
                    else "Current v$currentVersion$sizeSuffix • Tap to view & update",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onViewUpdate)
                    .testTag("dashboard_update_now_button")
            ) {
                Text(
                    text = if (isBn) "আপডেট" else "Update",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(32.dp)
                    .testTag("dashboard_update_dismiss_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = LocalAppStrings.current.close,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppUpdateDetailsDialog(
    currentVersion: String,
    release: AppReleaseInfo,
    onOpenReleasePage: (String) -> Unit,
    onDismiss: () -> Unit,
    onSkipVersion: ((String) -> Unit)? = null
) {
    val language = LocalLanguage.current
    val finance = LocalFinanceColors.current
    val isBn = language == AppLanguage.BANGLA

    val releaseBullets = remember(release.releaseNotes) {
        AppUpdateChecker.parseReleaseNotesBullets(release.releaseNotes)
    }
    val formattedSize = remember(release.apkSizeBytes) {
        AppUpdateChecker.formatFileSize(release.apkSizeBytes)
    }
    val formattedDate = remember(release.publishedAt) {
        AppUpdateChecker.formatPublishedDateShort(release.publishedAt)
    }

    // In-app download + install state (GitHub direct distribution)
    val context = LocalContext.current
    val numerals = LocalNumeralStyle.current
    val scope = rememberCoroutineScope()
    var isDownloading by remember(release.tagName) { mutableStateOf(false) }
    var isVerifying by remember(release.tagName) { mutableStateOf(false) }
    var downloadPercent by remember(release.tagName) { mutableStateOf(-1) }
    var downloadedApkFile by remember(release.tagName) { mutableStateOf<File?>(null) }
    var downloadError by remember(release.tagName) { mutableStateOf<String?>(null) }
    var installHint by remember(release.tagName) { mutableStateOf(false) }

    FormModalSheet(
        title = if (isBn) "নতুন আপডেট প্রস্তুত!" else "New Update Available!",
        subtitle = release.releaseTitle.ifBlank { if (isBn) "জমাখরচ v${release.versionName}" else "JomaKhoroch v${release.versionName}" },
        headerIcon = Icons.Filled.SystemUpdate,
        accentColor = MaterialTheme.colorScheme.primary,
        accentContainerColor = finance.incomeContainer,
        onDismiss = onDismiss,
        footer = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val primaryButtonText = when {
                    downloadedApkFile != null -> if (isBn) "ইনস্টল করুন" else "Install now"
                    isVerifying -> if (isBn) "যাচাই হচ্ছে…" else "Verifying…"
                    isDownloading -> {
                        if (downloadPercent in 0..99) {
                            val pct = CurrencyFormatter.toLocalizedDigits(downloadPercent.toString(), numerals)
                            if (isBn) "ডাউনলোড হচ্ছে $pct%" else "Downloading $pct%"
                        } else {
                            if (isBn) "ডাউনলোড হচ্ছে…" else "Downloading…"
                        }
                    }
                    downloadError != null -> if (isBn) "আবার ডাউনলোড করুন" else "Retry download"
                    else -> if (isBn) {
                        val sizePart = formattedSize?.let { " ($it)" }.orEmpty()
                        "v${release.versionName} ডাউনলোড করুন$sizePart"
                    } else {
                        val sizePart = formattedSize?.let { " ($it)" }.orEmpty()
                        "Download v${release.versionName}$sizePart"
                    }
                }
                FormPrimaryButton(
                    text = primaryButtonText,
                    enabled = !isDownloading && !isVerifying,
                    onClick = {
                        val readyFile = downloadedApkFile
                        if (readyFile != null) {
                            if (AppUpdateInstaller.canInstallPackages(context)) {
                                if (!AppUpdateInstaller.installApk(context, readyFile)) {
                                    downloadError = if (isBn) {
                                        "ইনস্টলার খুলতে ব্যর্থ হয়েছে"
                                    } else {
                                        "Could not open the installer"
                                    }
                                }
                            } else {
                                installHint = true
                                AppUpdateInstaller.openInstallPermissionSettings(context)
                            }
                        } else {
                            scope.launch {
                                isDownloading = true
                                downloadError = null
                                downloadPercent = -1
                                installHint = false
                                val result = AppUpdateInstaller.downloadApk(
                                    context = context,
                                    url = release.apkDownloadUrl,
                                    fileName = release.apkFileName
                                ) { percent ->
                                    downloadPercent = percent
                                }
                                result.onSuccess { (file, shaHex) ->
                                    isVerifying = true
                                    val expected = AppUpdateInstaller.fetchExpectedChecksum(
                                        release.checksumsUrl,
                                        release.apkFileName.ifBlank { file.name }
                                    )
                                    isVerifying = false
                                    isDownloading = false
                                    if (expected != null && !expected.equals(shaHex, ignoreCase = true)) {
                                        file.delete()
                                        downloadError = if (isBn) {
                                            "ডাউনলোড যাচাই ব্যর্থ হয়েছে — আবার চেষ্টা করুন"
                                        } else {
                                            "Download verification failed — please retry"
                                        }
                                    } else {
                                        downloadedApkFile = file
                                        if (!AppUpdateInstaller.canInstallPackages(context)) {
                                            installHint = true
                                            AppUpdateInstaller.openInstallPermissionSettings(context)
                                        }
                                    }
                                }.onFailure { e ->
                                    isDownloading = false
                                    isVerifying = false
                                    val base = if (isBn) "ডাউনলোড ব্যর্থ হয়েছে" else "Download failed"
                                    downloadError = e.localizedMessage?.let { "$base — $it" } ?: base
                                }
                            }
                        }
                    },
                    icon = Icons.Filled.Download,
                    modifier = Modifier.testTag("dialog_download_update_button")
                )

                if (isDownloading) {
                    if (downloadPercent in 0..100) {
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { downloadPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    } else {
                        androidx.compose.material3.LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
                downloadError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (installHint && downloadedApkFile != null) {
                    Text(
                        text = if (isBn) {
                            "Install অনুমতি দিয়ে ফিরে আসুন, তারপর আবার Install চাপুন"
                        } else {
                            "Allow installs, come back, then tap Install again"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onOpenReleasePage(release.releasePageUrl) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_release_page_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isBn) "রিলিজ পেজ" else "Release Page",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.testTag("dialog_update_later_button")
                    ) {
                        Text(
                            text = if (isBn) "পরে করব" else "Later",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (onSkipVersion != null) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = {
                                onSkipVersion(release.versionName)
                                onDismiss()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("dialog_skip_version_button")
                        ) {
                            Text(
                                text = if (isBn) "এই ভার্সনটি (v${release.versionName}) আর দেখাবেন না"
                                else "Skip version v${release.versionName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    ) {
        // Hero version progression banner
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                WarmGold.copy(alpha = 0.16f)
                            )
                        )
                    )
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isBn) "বর্তমান ভার্সন" else "Current",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "v$currentVersion",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (isBn) "নতুন ভার্সন" else "Latest Release",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "v${release.versionName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        formattedDate?.let { dateStr ->
                            UpdateMetaChip(
                                icon = Icons.Filled.CalendarToday,
                                label = dateStr
                            )
                        }
                        formattedSize?.let { sizeStr ->
                            UpdateMetaChip(
                                icon = Icons.Filled.Storage,
                                label = sizeStr
                            )
                        }
                        UpdateMetaChip(
                            icon = Icons.Filled.CloudDone,
                            label = if (isBn) "অফিশিয়াল GitHub রিলিজ" else "Official GitHub Release"
                        )
                    }
                }
            }
        }

        // Structured "What's New" section
        FormSectionLabel(
            title = if (isBn) "এই ভার্সনে নতুন যা যা আছে" else "What's New in This Version",
            icon = Icons.Filled.AutoAwesome
        )

        FormFieldGroupCard {
            if (releaseBullets.isEmpty()) {
                Text(
                    text = if (isBn) {
                        "নতুন ফিচার, পারফরম্যান্স উন্নতি, নিরাপত্তা আপডেট এবং গুরুত্বপূর্ণ বাগ ফিক্স যুক্ত করা হয়েছে।"
                    } else {
                        "Includes new features, performance improvements, security updates, and important bug fixes."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    releaseBullets.forEach { bullet ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Data-safety & compliant handoff reassurance card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = finance.incomeContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, finance.income.copy(alpha = 0.22f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = finance.income,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
                Text(
                    text = if (isBn) {
                        "আপডেট অ্যাপের ভেতরেই ডাউনলোড হবে এবং SHA-256 যাচাইয়ের পর install অফার করা হবে। আপনার সব হিসাব, খাতা ও ডাটা সম্পূর্ণ সুরক্ষিত থাকবে।"
                    } else {
                        "The update downloads inside the app and is verified with SHA-256 before install is offered. Your books and data stay intact."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun UpdateMetaChip(
    icon: ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ConfigureUpdateRepoDialog(
    currentRepo: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val language = LocalLanguage.current
    val strings = LocalAppStrings.current
    val isBn = language == AppLanguage.BANGLA
    var repoText by remember(currentRepo) { mutableStateOf(currentRepo) }
    var validationError by remember { mutableStateOf<String?>(null) }

    FormModalSheet(
        title = if (isBn) "GitHub রিলিজ রিপোজিটরি" else "GitHub Release Repository",
        subtitle = if (isBn) "অটো আপডেট চেকের সোর্স সেট করুন" else "Configure automatic release check source",
        headerIcon = Icons.Filled.CloudDone,
        onDismiss = onDismiss,
        footer = {
            FormPrimaryButton(
                text = strings.save,
                onClick = {
                    val trimmed = repoText.trim()
                    if (trimmed.isNotEmpty() && AppUpdateChecker.normalizeGitHubRepo(trimmed) == null) {
                        validationError = if (isBn) {
                            "সঠিক ফরম্যাটে লিখুন (যেমন: username/jomakhoroch)"
                        } else {
                            "Please enter a valid repository (e.g., username/jomakhoroch)"
                        }
                    } else {
                        onSave(trimmed)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_update_repo_button")
            )
        }
    ) {
        Text(
            text = if (isBn) {
                "যে GitHub রিপোজিটরিতে নতুন ভার্সন রিলিজ হয় তা লিখুন (যেমন: username/jomakhoroch বা সম্পূর্ণ GitHub লিংক)।"
            } else {
                "Enter the GitHub repository where new releases are published (e.g., username/jomakhoroch or full GitHub URL)."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FormFieldGroupCard {
            StyledFormTextField(
                value = repoText,
                onValueChange = {
                    repoText = it
                    validationError = null
                },
                label = if (isBn) "রিপোজিটরি (owner/repo)" else "Repository (owner/repo)",
                placeholder = "username/jomakhoroch",
                imeAction = ImeAction.Done,
                modifier = Modifier.testTag("update_repo_input")
            )
        }

        validationError?.let { err ->
            FormErrorBanner(message = err)
        }
    }
}
