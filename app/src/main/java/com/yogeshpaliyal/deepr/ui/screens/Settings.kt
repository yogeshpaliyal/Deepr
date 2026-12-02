package com.yogeshpaliyal.deepr.ui.screens

import android.app.KeyguardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.yogeshpaliyal.deepr.BuildConfig
import com.yogeshpaliyal.deepr.MainActivity
import com.yogeshpaliyal.deepr.R
import com.yogeshpaliyal.deepr.ui.LocalNavigator
import com.yogeshpaliyal.deepr.ui.TopLevelRoute
import com.yogeshpaliyal.deepr.ui.components.AppUpdateSettingsItem
import com.yogeshpaliyal.deepr.ui.components.DeeprSwitch
import com.yogeshpaliyal.deepr.ui.components.LanguageSelectionDialog
import com.yogeshpaliyal.deepr.ui.components.LinkActionSelectionDialog
import com.yogeshpaliyal.deepr.ui.components.ProfileSelectionDialog
import com.yogeshpaliyal.deepr.ui.components.ServerStatusBar
import com.yogeshpaliyal.deepr.ui.components.SettingsItem
import com.yogeshpaliyal.deepr.ui.components.SettingsSection
import com.yogeshpaliyal.deepr.ui.components.ThemeSelectionDialog
import com.yogeshpaliyal.deepr.ui.screens.home.LinkAction
import com.yogeshpaliyal.deepr.util.LanguageUtil
import com.yogeshpaliyal.deepr.viewmodel.AccountViewModel
import compose.icons.TablerIcons
import compose.icons.tablericons.AlertTriangle
import compose.icons.tablericons.ArrowLeft
import compose.icons.tablericons.Click
import compose.icons.tablericons.Clipboard
import compose.icons.tablericons.Download
import compose.icons.tablericons.ExternalLink
import compose.icons.tablericons.Folders
import compose.icons.tablericons.HandFinger
import compose.icons.tablericons.InfoCircle
import compose.icons.tablericons.Language
import compose.icons.tablericons.Lock
import compose.icons.tablericons.Moon
import compose.icons.tablericons.Photo
import compose.icons.tablericons.Server
import compose.icons.tablericons.Settings
import compose.icons.tablericons.Share
import compose.icons.tablericons.Star
import compose.icons.tablericons.Upload
import org.koin.androidx.compose.koinViewModel

object Settings : TopLevelRoute {
    override val icon: ImageVector
        get() = TablerIcons.Settings
    override val label: Int
        get() = R.string.settings

    @Composable
    override fun Content(windowInsets: WindowInsets) {
        SettingsScreen(windowInsets)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SettingsScreen(
    windowInsets: WindowInsets,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val navigatorContext = LocalNavigator.current

    // Collect the shortcut icon preference state
    val useLinkBasedIcons by viewModel.useLinkBasedIcons.collectAsStateWithLifecycle()

    // Collect language preference state
    val languageCode by viewModel.languageCode.collectAsStateWithLifecycle()
    var showLanguageDialog by remember { mutableStateOf(false) }

    // Collect theme preference state
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    var showThemeDialog by remember { mutableStateOf(false) }

    // Collect default page preference state
    val defaultPageFavourites by viewModel.defaultPageFavouritesEnabled.collectAsStateWithLifecycle()
    val isThumbnailEnable by viewModel.isThumbnailEnable.collectAsStateWithLifecycle()
    val showOpenCounter by viewModel.showOpenCounter.collectAsStateWithLifecycle()
    val tapAction by viewModel.tapAction.collectAsStateWithLifecycle()
    val longPressAction by viewModel.longPressAction.collectAsStateWithLifecycle()
    var showTapActionDialog by remember { mutableStateOf(false) }
    var showLongPressActionDialog by remember { mutableStateOf(false) }
    val clipboardLinkDetectionEnabled by viewModel.clipboardLinkDetectionEnabled.collectAsStateWithLifecycle()
    val appLockEnabled by viewModel.appLockEnabled.collectAsStateWithLifecycle()
    val keyguardManager = remember { context.getSystemService<KeyguardManager>() }

    // Collect profiles and silent save profile preference
    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val silentSaveProfileId by viewModel.silentSaveProfileId.collectAsStateWithLifecycle()
    var showSilentSaveProfileDialog by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        contentWindowInsets = windowInsets,
        modifier =
            modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                LargeFlexibleTopAppBar(
                    title = {
                        Text(stringResource(R.string.settings))
                    },
                    subtitle = {
                        Text(stringResource(R.string.app_version, BuildConfig.VERSION_NAME))
                    },
                    scrollBehavior = scrollBehavior,
                    navigationIcon = {
                        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

                        IconButton(onClick = {
                            navigatorContext.removeLast()
                        }) {
                            Icon(
                                TablerIcons.ArrowLeft,
                                contentDescription = stringResource(R.string.back),
                                modifier =
                                    if (isRtl) {
                                        Modifier.graphicsLayer(scaleX = -1f)
                                    } else {
                                        Modifier
                                    },
                            )
                        }
                    },
                )
                ServerStatusBar(
                    onServerStatusClick = {
                        // Navigate to LocalNetworkServer screen when status bar is clicked
                        if (navigatorContext.getLast() !is LocalNetworkServer) {
                            navigatorContext.add(LocalNetworkServer)
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsSection(stringResource(R.string.settings_section_data)) {
                SettingsItem(
                    TablerIcons.Upload,
                    title = stringResource(R.string.backup),
                    description = stringResource(R.string.backup_description),
                    onClick = {
                        navigatorContext.add(BackupScreen)
                    },
                )

                SettingsItem(
                    TablerIcons.Download,
                    title = stringResource(R.string.restore),
                    description = stringResource(R.string.restore_description),
                    onClick = {
                        navigatorContext.add(RestoreScreen)
                    },
                )
            }

            DriveSettingsItem()

            SettingsSection(stringResource(R.string.settings_section_appearance)) {
                SettingsItem(
                    TablerIcons.Moon,
                    title = stringResource(R.string.theme),
                    description =
                        when (themeMode) {
                            "light" -> stringResource(R.string.theme_light)
                            "dark" -> stringResource(R.string.theme_dark)
                            else -> stringResource(R.string.system_default)
                        },
                    onClick = {
                        showThemeDialog = true
                    },
                )

                SettingsItem(
                    TablerIcons.Language,
                    title = stringResource(R.string.language),
                    description =
                        if (languageCode.isEmpty()) {
                            stringResource(R.string.system_default)
                        } else {
                            LanguageUtil.getLanguageNativeName(languageCode).ifEmpty {
                                stringResource(R.string.system_default)
                            }
                        },
                    onClick = {
                        showLanguageDialog = true
                    },
                )

                SettingsItem(
                    TablerIcons.Photo,
                    title = stringResource(R.string.show_thumbnails),
                    description = stringResource(R.string.show_thumbnails_description),
                    onClick = {
                        viewModel.setIsThumbnailEnable(!isThumbnailEnable)
                    },
                    trailing = {
                        DeeprSwitch(
                            checked = isThumbnailEnable,
                            onCheckedChange = { viewModel.setIsThumbnailEnable(it) },
                        )
                    },
                )

                SettingsItem(
                    TablerIcons.ExternalLink,
                    title = stringResource(R.string.show_open_counter),
                    description = stringResource(R.string.show_open_counter_description),
                    onClick = {
                        viewModel.setShowOpenCounter(!showOpenCounter)
                    },
                    trailing = {
                        DeeprSwitch(
                            checked = showOpenCounter,
                            onCheckedChange = { viewModel.setShowOpenCounter(it) },
                        )
                    },
                )
            }

            SettingsSection(stringResource(R.string.settings_section_links)) {
                SettingsItem(
                    TablerIcons.Star,
                    title = stringResource(R.string.default_page),
                    description =
                        if (defaultPageFavourites) {
                            stringResource(R.string.default_page_favourites)
                        } else {
                            stringResource(R.string.default_page_all)
                        },
                    onClick = {
                        viewModel.setDefaultPageFavourites(!defaultPageFavourites)
                    },
                    trailing = {
                        DeeprSwitch(
                            checked = defaultPageFavourites,
                            onCheckedChange = { viewModel.setDefaultPageFavourites(it) },
                        )
                    },
                )

                SettingsItem(
                    TablerIcons.Click,
                    title = stringResource(R.string.tap_action),
                    description = stringResource(tapAction.label),
                    onClick = {
                        showTapActionDialog = true
                    },
                )

                SettingsItem(
                    TablerIcons.HandFinger,
                    title = stringResource(R.string.long_press_action),
                    description = stringResource(longPressAction.label),
                    onClick = {
                        showLongPressActionDialog = true
                    },
                )

                SettingsItem(
                    TablerIcons.Settings,
                    title = stringResource(R.string.shortcut_icon),
                    description =
                        if (useLinkBasedIcons) {
                            stringResource(
                                R.string.use_link_app_icon,
                            )
                        } else {
                            stringResource(R.string.use_deepr_app_icon)
                        },
                    onClick = {
                        viewModel.setUseLinkBasedIcons(!useLinkBasedIcons)
                    },
                    trailing = {
                        DeeprSwitch(
                            checked = useLinkBasedIcons,
                            onCheckedChange = { viewModel.setUseLinkBasedIcons(it) },
                        )
                    },
                )

                SettingsItem(
                    TablerIcons.Clipboard,
                    title = stringResource(R.string.clipboard_link_detection),
                    description = stringResource(R.string.clipboard_link_detection_description),
                    onClick = {
                        viewModel.setClipboardLinkDetectionEnabled(!clipboardLinkDetectionEnabled)
                    },
                    trailing = {
                        DeeprSwitch(
                            checked = clipboardLinkDetectionEnabled,
                            onCheckedChange = { viewModel.setClipboardLinkDetectionEnabled(it) },
                        )
                    },
                )

                SettingsItem(
                    TablerIcons.Folders,
                    title = stringResource(R.string.silent_save_profile),
                    description =
                        allProfiles.find { it.id == silentSaveProfileId }?.name
                            ?: stringResource(R.string.silent_save_profile_description),
                    onClick = {
                        showSilentSaveProfileDialog = true
                    },
                )
            }

            SettingsSection(stringResource(R.string.settings_section_sharing)) {
                SettingsItem(
                    TablerIcons.Server,
                    title = stringResource(R.string.local_network_server),
                    onClick = {
                        navigatorContext.add(LocalNetworkServer)
                    },
                )
            }

            SettingsSection(stringResource(R.string.settings_section_security)) {
                SettingsItem(
                    TablerIcons.Lock,
                    title = stringResource(R.string.app_lock),
                    description = stringResource(R.string.app_lock_description),
                    onClick = {
                        if (appLockEnabled || keyguardManager?.isDeviceSecure == true) {
                            viewModel.setAppLockEnabled(!appLockEnabled)
                        } else {
                            Toast
                                .makeText(
                                    context,
                                    context.getString(R.string.app_lock_unavailable),
                                    Toast.LENGTH_LONG,
                                ).show()
                        }
                    },
                    trailing = {
                        DeeprSwitch(
                            checked = appLockEnabled,
                            onCheckedChange = { enabled ->
                                if (!enabled || keyguardManager?.isDeviceSecure == true) {
                                    viewModel.setAppLockEnabled(enabled)
                                } else {
                                    Toast
                                        .makeText(
                                            context,
                                            context.getString(R.string.app_lock_unavailable),
                                            Toast.LENGTH_LONG,
                                        ).show()
                                }
                            },
                        )
                    },
                )
            }

            SettingsSection(stringResource(R.string.settings_section_about)) {
                val appName = stringResource(R.string.app_name)
                SettingsItem(
                    icon = TablerIcons.AlertTriangle,
                    title = stringResource(R.string.report_problem),
                    shouldShowLoading = false,
                    description = stringResource(R.string.report_problem_description),
                    onClick = {
                        val emailIntent =
                            Intent(Intent.ACTION_SENDTO).apply {
                                data = "mailto:".toUri()
                                putExtra(
                                    Intent.EXTRA_EMAIL,
                                    arrayOf("yogeshpaliyal.foss+deepr@gmail.com"),
                                )
                                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.feedback_email_subject, appName))
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    context.getString(R.string.feedback_email_body, BuildConfig.VERSION_NAME),
                                )
                            }
                        context.startActivity(
                            Intent.createChooser(
                                emailIntent,
                                context.getString(R.string.send_email_via),
                            ),
                        )
                    },
                )

                AppUpdateSettingsItem()

                SettingsItem(
                    icon = TablerIcons.Star,
                    title = stringResource(R.string.rate_app),
                    description = stringResource(R.string.rate_app_description),
                    shouldShowLoading = false,
                    onClick = {
                        viewModel.requestReview(context as MainActivity)
                    },
                )

                SettingsItem(
                    icon = TablerIcons.Share,
                    title = stringResource(R.string.share_app, appName),
                    shouldShowLoading = false,
                    description = stringResource(R.string.share_app_description),
                    onClick = {
                        val shareIntent =
                            Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    context.getString(
                                        R.string.share_app_message,
                                        "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}",
                                    ),
                                )
                                type = "text/plain"
                            }
                        context.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                context.getString(R.string.share_via),
                            ),
                        )
                    },
                )

                SettingsItem(
                    TablerIcons.InfoCircle,
                    title = stringResource(R.string.about_us),
                    onClick = {
                        navigatorContext.add(AboutUs)
                    },
                )
            }

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterHorizontally)
                        .padding(8.dp),
            ) {
                Text(
                    stringResource(R.string.app_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.made_with_love),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Language Selection Dialog
        if (showLanguageDialog) {
            LanguageSelectionDialog(
                currentLanguageCode = languageCode,
                onLanguageSelect = { selectedLanguageCode ->
                    viewModel.setLanguageCode(selectedLanguageCode)
                    showLanguageDialog = false
                    // Recreate activity to apply language change
                    (context as? MainActivity)?.recreate()
                },
                onDismiss = { showLanguageDialog = false },
            )
        }

        // Theme Selection Dialog
        if (showThemeDialog) {
            ThemeSelectionDialog(
                currentThemeMode = themeMode,
                onThemeSelect = { selectedTheme ->
                    viewModel.setThemeMode(selectedTheme)
                    showThemeDialog = false
                },
                onDismiss = { showThemeDialog = false },
            )
        }

        if (showTapActionDialog) {
            LinkActionSelectionDialog(
                title = stringResource(R.string.tap_action),
                currentAction = tapAction,
                onActionSelect = { action: LinkAction ->
                    viewModel.setTapAction(action)
                    showTapActionDialog = false
                },
                onDismiss = { showTapActionDialog = false },
            )
        }

        if (showLongPressActionDialog) {
            LinkActionSelectionDialog(
                title = stringResource(R.string.long_press_action),
                currentAction = longPressAction,
                onActionSelect = { action: LinkAction ->
                    viewModel.setLongPressAction(action)
                    showLongPressActionDialog = false
                },
                onDismiss = { showLongPressActionDialog = false },
            )
        }

        // Silent Save Profile Selection Dialog
        if (showSilentSaveProfileDialog) {
            ProfileSelectionDialog(
                profiles = allProfiles,
                currentProfileId = silentSaveProfileId,
                onProfileSelect = { selectedProfileId ->
                    viewModel.setSilentSaveProfile(selectedProfileId)
                    showSilentSaveProfileDialog = false
                },
                onDismiss = { showSilentSaveProfileDialog = false },
                title = stringResource(R.string.silent_save_profile),
            )
        }
    }
}
