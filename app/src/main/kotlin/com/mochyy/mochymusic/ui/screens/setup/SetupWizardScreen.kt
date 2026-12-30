package com.mochyy.mochymusic.ui.screens.setup

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.screens.setup.onboarding.AppTermsVersion
import com.mochyy.mochymusic.ui.screens.setup.onboarding.RestoringPage
import com.mochyy.mochymusic.ui.screens.setup.onboarding.WelcomeBackPage
import com.mochyy.mochymusic.ui.screens.setup.onboarding.rememberOnboardingCloud
import com.mochyy.mochymusic.viewmodels.OnboardingViewModel
import com.mochyy.mochymusic.viewmodels.TransferStep
import com.mochyy.mochymusic.viewmodels.TransferViewModel
import kotlinx.coroutines.launch

@Composable
internal fun SetupWizardScreen(onComplete: (String, Uri?) -> Unit) {
    val vm: OnboardingViewModel = hiltViewModel()
    var restoring by rememberSaveable { mutableStateOf(false) }
    var setup by rememberSaveable { mutableStateOf(false) }
    var restored by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(vm) {
        if (vm.resumingAfterRestore()) {
            restored = true
            restoring = false
            setup = true
        }
    }
    if (restoring) {
        RestoreMusic(vm) { restoring = false }
        return
    }
    BackHandler(enabled = setup && !restored) { setup = false }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val scroll = rememberScrollState()
    val terms = rememberScrollState()
    var accepted by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        Image(painterResource(if (setup) R.drawable.elite_logo else R.drawable.elite_kuro), null,
            Modifier.size(if (setup) 68.dp else 218.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        if (!setup) {
            Text(stringResource(R.string.elite_tagline), textAlign = TextAlign.Center)
            Button(onClick = { setup = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.get_started))
            }
            TextButton(onClick = { restoring = true }) { Text(stringResource(R.string.elite_restore)) }
        } else {
            Text(stringResource(R.string.elite_permissions), textAlign = TextAlign.Center)
            Row {
                TextButton(onClick = { permission.launch(TransferViewModel.AudioPermission) }) {
                    Text(stringResource(R.string.library_tab_local))
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    TextButton(onClick = { permission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text(stringResource(R.string.elite_notifications))
                    }
                }
            }
            Text(stringResource(R.string.terms_of_use_title), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.terms_of_use_body), modifier = Modifier.heightIn(max = 220.dp).verticalScroll(terms),
                style = MaterialTheme.typography.bodyMedium)
            val read = terms.maxValue != Int.MAX_VALUE && !terms.canScrollForward
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(accepted, { accepted = it }, enabled = read || accepted)
                Text(stringResource(if (read || accepted) R.string.onb_terms_agree else R.string.onb_terms_read_first))
            }
            Button(enabled = accepted, modifier = Modifier.fillMaxWidth(), onClick = {
                vm.acceptTerms(AppTermsVersion)
                if (restored) vm.finishResume() else vm.saveCard()
                onComplete("", null)
            }) { Text(stringResource(R.string.elite_enter)) }
        }
    }
}

@Composable
private fun RestoreMusic(vm: OnboardingViewModel, onBack: () -> Unit) {
    val transfer: TransferViewModel = hiltViewModel()
    val step by transfer.import.collectAsState()
    val cloud = rememberOnboardingCloud(onRestored = vm::markResumeAfterRestore)
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var pending by rememberSaveable { mutableStateOf<Uri?>(null) }
    val access = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        pending?.let(transfer::importFrom)
        pending = null
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            transfer.check(uri).onSuccess {
                if (transfer.wantsAudioPermission(it)) {
                    pending = uri
                    access.launch(TransferViewModel.AudioPermission)
                } else transfer.importFrom(uri)
            }.onFailure { error = it.message }
        }
    }
    LaunchedEffect(step) {
        when (val current = step) {
            TransferStep.Done -> vm.markResumeAfterRestore()
            is TransferStep.Failed -> {
                error = current.message
                transfer.clearImport()
            }
            else -> Unit
        }
    }
    val busy = step is TransferStep.Working || step == TransferStep.Done
    BackHandler { if (!busy) onBack() }
    if (busy) {
        RestoringPage(step, transfer.manifest.collectAsState().value)
    } else {
        WelcomeBackPage(
            driveAvailable = cloud.driveAvailable, waiting = cloud.waiting, message = error ?: cloud.message,
            isProblem = error != null || cloud.isProblem, onCloud = { error = null; cloud.pick(it) },
            onLocal = { picker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
            onBack = onBack,
        )
    }
}
