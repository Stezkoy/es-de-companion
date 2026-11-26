package com.esde.companion.ui.onboarding

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.esde.companion.R
import com.esde.companion.data.storage.AllFilesAccessPermission
import com.esde.companion.data.storage.SafPathResolver
import com.esde.companion.domain.model.EsdeConnectionState
import com.esde.companion.domain.model.EsdeEventScriptSettings
import com.esde.companion.domain.model.LogFolderValidation
import com.esde.companion.domain.model.MediaFolderValidation
import com.esde.companion.ui.theme.LocalIsDarkTheme
import com.esde.companion.ui.widgets.fallbackBackgroundAssetPath

/** Forward order (see OnboardingStep's kdoc) - a plain list rather than a `when`-mapped
 * ordinal since [OnboardingStep] is a sealed class with no built-in ordinal. */
private val ORDERED_ONBOARDING_STEPS =
    listOf(
        OnboardingStep.Permission,
        OnboardingStep.EsdeFolder,
        OnboardingStep.MediaFolder,
        OnboardingStep.LegacyScripts,
        OnboardingStep.EventScriptSettings,
        OnboardingStep.LiveLogCheck,
    )

/** Fixed position in the wizard's forward order - used purely to pick the step-transition
 * slide direction below, since some steps are conditionally skipped, so adjacent steps in
 * a given run aren't always adjacent here. */
private val OnboardingStep.order: Int
    get() = ORDERED_ONBOARDING_STEPS.indexOf(this)

/** Slide/fade durations for the step-to-step wizard transition. */
private const val STEP_SLIDE_DURATION_MS = 220
private const val STEP_FADE_OUT_DURATION_MS = 150

/** Onboarding text renders directly over the themed fallback background image rather than
 * an opaque Material surface, so it can't rely on colorScheme.onBackground/onSurface for
 * contrast the way a flat-colored Surface could - white in dark mode, black in light mode,
 * same explicit-contrast approach AppDrawer/AppDock use for text over background art. */
@Composable
private fun onboardingContentColor(): Color = if (LocalIsDarkTheme.current) Color.White else Color.Black

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onOnboardingComplete: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val onBack: (() -> Unit)? = if (uiState.stepBackStack.isNotEmpty()) viewModel::onBack else null

    LaunchedEffect(Unit) {
        viewModel.onboardingComplete.collect { onOnboardingComplete() }
    }

    // Onboarding never exits the app on back - either pop to the previous step, or (on
    // the first step) simply consume the event, same "never exit" principle CLAUDE.md
    // documents for MainScreen/SettingsScreen/EditWidgetsOverlay.
    BackHandler(enabled = true) { viewModel.onBack() }

    // Re-check permission whenever this screen resumes - covers returning from the
    // system Settings screen after granting (or not granting) All files access.
    val currentOnPermissionResult = rememberUpdatedState(viewModel::onPermissionResult)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    currentOnPermissionResult.value(AllFilesAccessPermission.isGranted())
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = fallbackBackgroundAssetPath(LocalIsDarkTheme.current),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent,
            contentColor = onboardingContentColor(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    // Slide direction mirrors the step's position in the linear wizard
                    // sequence (see OnboardingStep.order above) - moving forward slides
                    // in from the right, going back (via onBack) slides in from the
                    // left, same drill-down idiom LongPressSettingsMenu's AnimatedContent
                    // uses for its category subpages.
                    AnimatedContent(
                        targetState = uiState.step,
                        transitionSpec = {
                            val movingForward = targetState.order > initialState.order
                            val slideDistance = { width: Int -> width / 3 }
                            if (movingForward) {
                                (
                                    slideInHorizontally(tween(STEP_SLIDE_DURATION_MS)) { slideDistance(it) } +
                                        fadeIn(tween(STEP_SLIDE_DURATION_MS))
                                ).togetherWith(
                                    slideOutHorizontally(tween(STEP_SLIDE_DURATION_MS)) { -slideDistance(it) } +
                                        fadeOut(tween(STEP_FADE_OUT_DURATION_MS)),
                                )
                            } else {
                                (
                                    slideInHorizontally(tween(STEP_SLIDE_DURATION_MS)) { -slideDistance(it) } +
                                        fadeIn(tween(STEP_SLIDE_DURATION_MS))
                                ).togetherWith(
                                    slideOutHorizontally(tween(STEP_SLIDE_DURATION_MS)) { slideDistance(it) } +
                                        fadeOut(tween(STEP_FADE_OUT_DURATION_MS)),
                                )
                            }
                        },
                        label = "onboardingStepContent",
                    ) { step ->
                        when (step) {
                            OnboardingStep.Permission ->
                                PermissionStep(
                                    granted = uiState.permissionGranted,
                                    onBack = onBack,
                                    onNext = { viewModel.onPermissionResult(uiState.permissionGranted) },
                                )

                            OnboardingStep.EsdeFolder ->
                                EsdeFolderStep(
                                    path = uiState.logFolderPath,
                                    validation = uiState.logFolderValidation,
                                    isValidating = uiState.isValidatingLogFolder,
                                    isCheckingInstallation = uiState.isCheckingInstallation,
                                    onPickFolder = { uri ->
                                        SafPathResolver.resolvePath(uri)?.let(viewModel::onEsdeFolderPicked)
                                    },
                                    onBack = onBack,
                                    onNext = viewModel::onEsdeFolderConfirmed,
                                )

                            OnboardingStep.MediaFolder ->
                                MediaFolderStep(
                                    path = uiState.mediaFolderPath,
                                    validation = uiState.mediaFolderValidation,
                                    isValidating = uiState.isValidatingMediaFolder,
                                    autoDetected = uiState.mediaFolderAutoDetected,
                                    onPickFolder = { uri ->
                                        SafPathResolver.resolvePath(uri)?.let(viewModel::onMediaFolderPicked)
                                    },
                                    onBack = onBack,
                                    onNext = viewModel::onMediaFolderConfirmed,
                                )

                            OnboardingStep.LegacyScripts ->
                                LegacyScriptsStep(
                                    scriptFiles = uiState.legacyScriptFiles,
                                    isDeleting = uiState.isDeletingLegacyScripts,
                                    onDelete = viewModel::onDeleteLegacyScriptFiles,
                                    onBack = onBack,
                                    onNext = viewModel::onLegacyScriptsConfirmed,
                                )

                            OnboardingStep.EventScriptSettings ->
                                EventScriptSettingsStep(
                                    settings = uiState.eventScriptSettings,
                                    onBack = onBack,
                                    onNext = viewModel::onEventScriptSettingsConfirmed,
                                )

                            OnboardingStep.LiveLogCheck ->
                                LiveLogCheckStep(
                                    connectionState = uiState.connectionState,
                                    passed = uiState.liveCheckPassed,
                                    isCompleting = uiState.isCompleting,
                                    onBack = onBack,
                                    onNext = viewModel::onFinishSetup,
                                )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStep(
    granted: Boolean,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            // Result code is ignored - the DisposableEffect's ON_RESUME check in
            // OnboardingScreen is what actually re-evaluates isExternalStorageManager().
        }

    StepScaffold(
        text =
            StepScaffoldText(
                title = stringResource(R.string.onboarding_permission_title),
                description = stringResource(R.string.onboarding_permission_description),
            ),
        next = StepScaffoldNext(enabled = granted),
        onBack = onBack,
        onNext = onNext,
    ) {
        if (granted) {
            Text(stringResource(R.string.onboarding_permission_granted))
        } else {
            Button(onClick = { launcher.launch(AllFilesAccessPermission.requestIntent(context)) }) {
                Text(stringResource(R.string.onboarding_permission_grant))
            }
        }
    }
}

@Composable
private fun EsdeFolderStep(
    path: String,
    validation: LogFolderValidation?,
    isValidating: Boolean,
    isCheckingInstallation: Boolean,
    onPickFolder: (Uri) -> Unit,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let(onPickFolder)
        }

    val settingsFileFound = (validation as? LogFolderValidation.FolderFound)?.settingsFileFound == true
    val folderExistsButLooksWrong = validation is LogFolderValidation.FolderFound && !settingsFileFound

    StepScaffold(
        text =
            StepScaffoldText(
                title = stringResource(R.string.onboarding_esde_folder_title),
                description = stringResource(R.string.onboarding_esde_folder_description, path),
            ),
        next = StepScaffoldNext(enabled = settingsFileFound && !isValidating && !isCheckingInstallation),
        onBack = onBack,
        onNext = onNext,
    ) {
        when {
            isValidating -> CircularProgressIndicator()
            settingsFileFound -> Text(stringResource(R.string.onboarding_esde_folder_looks_right))
            folderExistsButLooksWrong -> Text(stringResource(R.string.onboarding_esde_folder_wrong))
            validation is LogFolderValidation.FolderNotFound ->
                Text(stringResource(R.string.onboarding_folder_not_exist))
        }

        if (isCheckingInstallation) {
            CircularProgressIndicator()
            Text(stringResource(R.string.onboarding_checking_installation))
        }

        OutlinedButton(onClick = { launcher.launch(null) }) {
            Text(stringResource(R.string.onboarding_choose_different_folder))
        }
    }
}

@Composable
private fun MediaFolderStep(
    path: String,
    validation: MediaFolderValidation?,
    isValidating: Boolean,
    autoDetected: Boolean,
    onPickFolder: (Uri) -> Unit,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let(onPickFolder)
        }

    StepScaffold(
        text =
            StepScaffoldText(
                title = stringResource(R.string.onboarding_media_folder_title),
                description = stringResource(R.string.onboarding_media_folder_description, path),
            ),
        next = StepScaffoldNext(enabled = !isValidating),
        onBack = onBack,
        onNext = onNext,
    ) {
        when {
            isValidating -> CircularProgressIndicator()
            validation is MediaFolderValidation.FolderFound ->
                Text(stringResource(R.string.onboarding_media_folder_found))
            validation is MediaFolderValidation.FolderNotFound && autoDetected ->
                Text(stringResource(R.string.onboarding_media_folder_auto_missing))
            validation is MediaFolderValidation.FolderNotFound ->
                Text(stringResource(R.string.onboarding_folder_not_exist))
        }

        OutlinedButton(onClick = { launcher.launch(null) }) {
            Text(stringResource(R.string.onboarding_choose_different_folder))
        }
    }
}

@Composable
private fun LegacyScriptsStep(
    scriptFiles: List<String>,
    isDeleting: Boolean,
    onDelete: () -> Unit,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    StepScaffold(
        text =
            StepScaffoldText(
                title = stringResource(R.string.onboarding_legacy_scripts_title),
                description =
                    pluralStringResource(
                        R.plurals.onboarding_legacy_scripts_description,
                        scriptFiles.size,
                        scriptFiles.size,
                    ),
            ),
        next = StepScaffoldNext(enabled = !isDeleting),
        onBack = onBack,
        onNext = onNext,
    ) {
        if (isDeleting) {
            CircularProgressIndicator()
        } else if (scriptFiles.isNotEmpty()) {
            Button(onClick = onDelete) {
                Text(stringResource(R.string.onboarding_legacy_delete))
            }
        } else {
            Text(stringResource(R.string.onboarding_legacy_deleted))
        }
    }
}

@Composable
private fun EventScriptSettingsStep(
    settings: EsdeEventScriptSettings?,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    val allEnabled = settings?.allEnabled == true

    StepScaffold(
        text =
            StepScaffoldText(
                title = stringResource(R.string.onboarding_esde_settings_title),
                description = stringResource(R.string.onboarding_esde_settings_description),
            ),
        next = StepScaffoldNext(enabled = allEnabled),
        onBack = onBack,
        onNext = onNext,
    ) {
        if (settings?.customEventScripts != true) {
            Text(stringResource(R.string.onboarding_esde_setting_custom_scripts))
        }
        if (settings?.customEventScriptsBrowsing != true) {
            Text(stringResource(R.string.onboarding_esde_setting_browsing_custom_scripts))
        }
        if (settings?.debugMode != true) {
            Text(stringResource(R.string.onboarding_esde_setting_debug_mode))
        }

        if (allEnabled) {
            Text(stringResource(R.string.onboarding_esde_settings_confirmed))
        } else {
            Text(stringResource(R.string.onboarding_esde_settings_pending))
        }

        if (settings?.debugSkipInputLogging == true) {
            Text(stringResource(R.string.onboarding_debug_skip_warning))
        }
    }
}

@Composable
private fun LiveLogCheckStep(
    connectionState: EsdeConnectionState?,
    passed: Boolean,
    isCompleting: Boolean,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    StepScaffold(
        text =
            StepScaffoldText(
                title = stringResource(R.string.onboarding_live_check_title),
                description = stringResource(R.string.onboarding_live_check_description),
            ),
        next =
            StepScaffoldNext(
                enabled = passed && !isCompleting,
                labelRes =
                    if (isCompleting) {
                        R.string.onboarding_live_check_finishing
                    } else {
                        R.string.onboarding_live_check_finish
                    },
            ),
        onBack = onBack,
        onNext = onNext,
    ) {
        when {
            connectionState == null -> CircularProgressIndicator()
            connectionState is EsdeConnectionState.LogFileNotFound ->
                Text(stringResource(R.string.onboarding_log_not_found))
            passed -> Text(stringResource(R.string.onboarding_live_check_working))
            else -> Text(stringResource(R.string.onboarding_live_check_waiting))
        }
    }
}

private data class StepScaffoldText(
    val title: String,
    val description: String,
)

private data class StepScaffoldNext(
    val enabled: Boolean,
    @StringRes val labelRes: Int = R.string.common_next,
)

@Composable
private fun StepScaffold(
    text: StepScaffoldText,
    next: StepScaffoldNext,
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = text.title, style = MaterialTheme.typography.headlineSmall)
        Text(text = text.description, style = MaterialTheme.typography.bodyMedium)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            content()
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OutlinedButton(onClick = { onBack?.invoke() }, enabled = onBack != null) {
                Text(stringResource(R.string.common_back))
            }
            Button(onClick = onNext, enabled = next.enabled) {
                Text(stringResource(next.labelRes))
            }
        }
    }
}
