package com.google.ai.edge.gallery.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.ai.edge.gallery.R
import com.google.ai.edge.gallery.data.Accelerator
import com.google.ai.edge.gallery.data.ConfigKeys
import com.google.ai.edge.gallery.data.Model
import com.google.ai.edge.gallery.data.isGguf
import com.google.ai.edge.gallery.data.characters.LogExporter
import com.google.ai.edge.gallery.i18n.NexoLocale
import com.google.ai.edge.gallery.ui.modelmanager.ModelManagerViewModel
import com.google.ai.edge.gallery.ui.roleplay.EnginePerfScreen
import com.google.ai.edge.gallery.ui.roleplay.RestoreBackupDialog
import com.google.ai.edge.gallery.ui.roleplay.RoleplayViewModel
import com.google.ai.edge.gallery.ui.roleplay.SamplerScreen
import com.google.ai.edge.gallery.ui.roleplay.TtsSettingsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Configuración: cada fila abre su pantalla o su ajuste. */
@Composable
fun NexoSettingsScreen(
  onBack: () -> Unit,
  onOpenInference: () -> Unit,
  activeModel: Model? = null,
  viewModel: RoleplayViewModel = hiltViewModel(),
  modelManagerViewModel: ModelManagerViewModel = hiltViewModel(),
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val activeModelIsGguf = activeModel?.isGguf() == true
  val activeModelAccelerator =
    activeModel?.takeIf { !activeModelIsGguf }?.let { model ->
      model.getStringConfigValue(
        ConfigKeys.ACCELERATOR,
        model.accelerators.firstOrNull()?.label ?: Accelerator.CPU.label,
      )
    }
  val activeModelIsNpu =
    activeModelAccelerator == Accelerator.NPU.label || activeModelAccelerator == Accelerator.TPU.label
  val showSamplerCard =
    activeModelIsGguf || (activeModel != null && !activeModelIsGguf && !activeModelIsNpu)
  var showTts by remember { mutableStateOf(false) }
  var showNexoSettings by rememberSaveable { mutableStateOf(false) }
  var showAppearance by remember { mutableStateOf(false) }
  var showSampler by remember { mutableStateOf(false) }
  var showPerf by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf<String?>(null) }
  var clearLogsStatus by remember { mutableStateOf<String?>(null) }
  var showClearLogs by remember { mutableStateOf(false) }
  var diagOn by remember { mutableStateOf(com.google.ai.edge.gallery.data.characters.DiagLog.isEnabled(context)) }
  // BUG-023: el backend de restauración ya existe; solo faltaba la UI. Estado propio de Ajustes.
  var restoreStatus by remember { mutableStateOf<String?>(null) }
  var restorePlan by remember { mutableStateOf<RoleplayViewModel.RestorePlan.Choose?>(null) }
  val restoreLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        scope.launch {
          when (val plan = viewModel.prepareRestore(uri)) {
            is RoleplayViewModel.RestorePlan.Done -> restoreStatus = plan.message
            is RoleplayViewModel.RestorePlan.Choose -> restorePlan = plan
          }
        }
      }
    }
  restorePlan?.let { plan ->
    RestoreBackupDialog(
      contents = plan.contents,
      onDismiss = { restorePlan = null },
      onConfirm = { sections ->
        restorePlan = null
        scope.launch { restoreStatus = viewModel.restoreBackup(plan.bytes, sections) }
      },
    )
  }

  if (showClearLogs) {
    AlertDialog(
      onDismissRequest = { showClearLogs = false },
      title = { Text(stringResource(R.string.rpmain_clear_logs_title)) },
      text = {
        Text(stringResource(R.string.rpmain_clear_logs_body))
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearLogs = false
            scope.launch {
              val result = withContext(Dispatchers.IO) { runCatching { LogExporter.clearStoredLogs(context) } }
              clearLogsStatus =
                result.fold(
                  { context.getString(R.string.rpmain_logs_cleared) },
                  { context.getString(R.string.rpmain_logs_clear_failed, it.message) },
                )
            }
          }
        ) { Text(stringResource(R.string.rpmain_delete)) }
      },
      dismissButton = { TextButton(onClick = { showClearLogs = false }) { Text(stringResource(R.string.rpmain_cancel)) } },
    )
  }

  when {
    showAppearance -> NexoAppearanceScreen(onBack = { showAppearance = false }, modelManagerViewModel = modelManagerViewModel)
    showNexoSettings ->
      NexoOwnSettingsScreen(
        onBack = { showNexoSettings = false },
        onOpenAppearance = { showAppearance = true },
      )
    showTts -> TtsSettingsScreen(onBack = { showTts = false })
    showSampler && showSamplerCard ->
      SamplerScreen(
        onBack = { showSampler = false },
        activeModel = activeModel,
        onLiteRtSamplingChange = { temperature, topP, topK ->
          activeModel?.let { modelManagerViewModel.saveLiteRtSampling(it, temperature, topP, topK) }
        },
      )
    showPerf -> EnginePerfScreen(onBack = { showPerf = false })
    else -> NexoScaffold(title = stringResource(R.string.rpmain_settings_title), subtitle = stringResource(R.string.rpmain_settings_subtitle), onBack = onBack) {
    Column(
      Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
    ) {
      NexoActionCard(
        icon = Icons.Rounded.Memory,
        title = stringResource(R.string.rpmain_inference_settings),
        subtitle = stringResource(R.string.rpmain_inference_settings_subtitle),
        onClick = onOpenInference,
      )
      NexoActionCard(
        icon = Icons.Rounded.RecordVoiceOver,
        title = stringResource(R.string.rpmain_tts_settings),
        subtitle = stringResource(R.string.rpmain_tts_settings_subtitle),
        onClick = { showTts = true },
      )
      NexoActionCard(
        icon = Icons.Rounded.Settings,
        title = stringResource(R.string.rpmain_nexo_settings),
        subtitle = stringResource(R.string.rpmain_nexo_settings_subtitle),
        onClick = { showNexoSettings = true },
      )

      // Muestreo: GGUF completo; LiteRT-LM solo Temperatura/Top-P/Top-K en CPU/GPU (en NPU/TPU
      // LiteRT ignora el sampler, así que la tarjeta se oculta). Rendimiento sigue siendo solo GGUF.
      if (showSamplerCard) {
        NexoActionCard(
          icon = Icons.Rounded.Tune,
          title = stringResource(R.string.rpmain_sampler),
          subtitle = stringResource(R.string.rpmain_sampler_subtitle),
          onClick = { showSampler = true },
        )
      }
      if (activeModelIsGguf) {
        NexoActionCard(
          icon = Icons.Rounded.Speed,
          title = stringResource(R.string.rpmain_engine_perf),
          subtitle = stringResource(R.string.rpmain_engine_perf_subtitle),
          onClick = { showPerf = true },
        )
      }

      NexoSectionLabel(stringResource(R.string.rpmain_support_section))
      NexoActionCard(
        icon = Icons.Rounded.Backup,
        title = stringResource(R.string.rpmain_backup_title),
        subtitle = status ?: stringResource(R.string.rpmain_backup_subtitle),
        onClick = {
          scope.launch {
            runCatching {
              val zip = viewModel.backupZip()
              val dir = java.io.File(context.cacheDir, "backup").apply { mkdirs() }
              dir.listFiles()?.forEach { it.delete() }
              val f = java.io.File(dir, "nexo-copia.zip").apply { writeBytes(zip) }
              val uri =
                androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.provider", f)
              val send =
                android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                  type = "application/zip"
                  putExtra(android.content.Intent.EXTRA_STREAM, uri)
                  addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
              context.startActivity(android.content.Intent.createChooser(send, context.getString(R.string.rpmain_backup_chooser_title)))
            }
              .onFailure { status = context.getString(R.string.rpmain_backup_failed, it.message) }
          }
        },
      )
      NexoActionCard(
        icon = Icons.Rounded.Backup,
        title = stringResource(R.string.rpmain_restore_title),
        subtitle = restoreStatus ?: stringResource(R.string.rpmain_restore_subtitle),
        onClick = {
          restoreLauncher.launch(arrayOf("application/zip", "application/json", "image/png"))
        },
      )
      NexoActionCard(
        icon = Icons.Rounded.BugReport,
        title = stringResource(R.string.rpmain_export_logs_title),
        subtitle = stringResource(R.string.rpmain_export_logs_subtitle),
        onClick = {
          scope.launch(Dispatchers.IO) { runCatching { LogExporter.share(context) } }
        },
      )
      NexoActionCard(
        icon = Icons.Rounded.Delete,
        title = stringResource(R.string.rpmain_clear_logs_title),
        subtitle = clearLogsStatus
          ?: stringResource(R.string.rpmain_clear_logs_subtitle),
        onClick = { showClearLogs = true },
      )
      NexoActionCard(
        icon = Icons.Rounded.BugReport,
        title = stringResource(R.string.rpmain_diag_mode_title),
        subtitle = stringResource(R.string.rpmain_diag_mode_subtitle),
        onClick = {
          diagOn = !diagOn
          com.google.ai.edge.gallery.data.characters.DiagLog.setEnabled(context, diagOn)
        },
        trailing = {
          androidx.compose.material3.Switch(
            checked = diagOn,
            onCheckedChange = {
              diagOn = it
              com.google.ai.edge.gallery.data.characters.DiagLog.setEnabled(context, it)
            },
          )
        },
      )
      // Ajustes originales de Nexo, recuperados: privacidad y cifrado.
      var screenshotsOn by remember {
        mutableStateOf(com.google.ai.edge.gallery.security.AppLockManager.isScreenshotsEnabled())
      }
      NexoActionCard(
        icon = Icons.Rounded.BugReport,
        title = stringResource(R.string.rpmain_allow_screenshots),
        subtitle = stringResource(R.string.rpmain_allow_screenshots_subtitle),
        onClick = {
          screenshotsOn = !screenshotsOn
          com.google.ai.edge.gallery.security.AppLockManager.setScreenshotsEnabled(context, screenshotsOn)
        },
        trailing = {
          androidx.compose.material3.Switch(
            checked = screenshotsOn,
            onCheckedChange = {
              screenshotsOn = it
              com.google.ai.edge.gallery.security.AppLockManager.setScreenshotsEnabled(context, it)
            },
          )
        },
      )
      BiometricEncryptionSection(context)
      androidx.compose.foundation.layout.Spacer(Modifier.padding(bottom = 24.dp))
    }
  }
  }
}

/** Ajustes propios de Nexo: apariencia (tema y paleta) e idioma de la interfaz. */
@Composable
private fun NexoOwnSettingsScreen(
  onBack: () -> Unit,
  onOpenAppearance: () -> Unit,
) {
  val context = LocalContext.current
  var languageCode by remember { mutableStateOf(NexoLocale.saved(context)) }
  val rawSystemTag = NexoLocale.systemTag(context)
  fun nativeName(tag: String): String =
    when (tag) {
      "es" -> "Español"
      "en" -> "English"
      "fr" -> "Français"
      "de" -> "Deutsch"
      "it" -> "Italiano"
      "pt" -> "Português"
      "zh" -> "中文"
      "hi" -> "हिन्दी"
      "ru" -> "Русский"
      "ja" -> "日本語"
      "ko" -> "한국어"
      else -> {
        val l = java.util.Locale.forLanguageTag(tag)
        l.getDisplayLanguage(l).replaceFirstChar { it.uppercase() }
      }
    }
  val systemLabel =
    if (NexoLocale.systemIsSupported(context)) {
      stringResource(R.string.nexo_language_system_detected, nativeName(rawSystemTag))
    } else {
      stringResource(
        R.string.nexo_language_system_fallback,
        nativeName(rawSystemTag),
        nativeName("es"),
      )
    }
  val languageOptions =
    listOf(
      "" to systemLabel,
      "es" to stringResource(R.string.nexo_language_spanish),
      "en" to stringResource(R.string.nexo_language_english),
      "fr" to stringResource(R.string.nexo_language_french),
      "de" to stringResource(R.string.nexo_language_german),
      "it" to stringResource(R.string.nexo_language_italian),
      "pt" to stringResource(R.string.nexo_language_portuguese),
      "zh" to stringResource(R.string.nexo_language_chinese),
      "hi" to stringResource(R.string.nexo_language_hindi),
      "ru" to stringResource(R.string.nexo_language_russian),
      "ja" to stringResource(R.string.nexo_language_japanese),
      "ko" to stringResource(R.string.nexo_language_korean),
    )

  NexoScaffold(
    title = stringResource(R.string.rpmain_nexo_settings),
    subtitle = stringResource(R.string.rpmain_nexo_settings_subtitle),
    onBack = onBack,
  ) {
    Column(
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
    ) {
      NexoActionCard(
        icon = Icons.Rounded.Palette,
        title = stringResource(R.string.rpmain_appearance),
        subtitle = stringResource(R.string.rpmain_appearance_subtitle),
        onClick = onOpenAppearance,
      )

      // Idioma de la interfaz: «Seguir sistema» por defecto y el resto en una lista.
      NexoSectionLabel(stringResource(R.string.nexo_language_section))
      languageOptions.forEach { (code, label) ->
        fun select() {
          if (languageCode != code) {
            NexoLocale.set(context, code)
            languageCode = code
            NexoLocale.recreate(context)
          }
        }
        Row(
          Modifier
            .fillMaxWidth()
            .clickable { select() }
            .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RadioButton(selected = languageCode == code, onClick = { select() })
          Text(label, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}
