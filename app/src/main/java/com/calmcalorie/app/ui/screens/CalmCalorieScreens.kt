package com.calmcalorie.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.calmcalorie.app.R
import com.calmcalorie.app.model.CookingMethod
import com.calmcalorie.app.model.NutritionCalculator
import com.calmcalorie.app.model.NutritionCatalog
import com.calmcalorie.app.model.PortionUnit
import com.calmcalorie.app.ui.state.CalmCalorieUiState
import com.calmcalorie.app.ui.theme.MacroCarbs
import com.calmcalorie.app.ui.theme.MacroFat
import com.calmcalorie.app.ui.theme.MacroFiber
import com.calmcalorie.app.ui.theme.MacroProtein
import java.io.File

enum class AppRoute { TODAY, SCANNER, REVIEW, DIET, ANALYTICS, ONBOARDING, PROFILE }

private fun createCaptureUri(context: Context): Uri {
    val dir = File(context.cacheDir, "captures").apply { mkdirs() }
    val file = File(dir, "meal_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalmCalorieRoot(
    uiState: CalmCalorieUiState,
    onUpdateState: ((CalmCalorieUiState) -> CalmCalorieUiState) -> Unit
) {
    var route by remember { mutableStateOf(AppRoute.TODAY) }
    var showPaywall by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val planBadge = if (uiState.isPro) {
        stringResource(R.string.plan_pro_no_ads)
    } else {
        stringResource(R.string.plan_free_no_ads)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold)
                        Text(planBadge, style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    TextButton(onClick = { route = AppRoute.ONBOARDING }) { Text("TDEE") }
                    TextButton(onClick = { route = AppRoute.PROFILE }) { Text("Pro") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = route == AppRoute.TODAY,
                    onClick = { route = AppRoute.TODAY },
                    label = { Text(stringResource(R.string.nav_today)) },
                    icon = {}
                )
                NavigationBarItem(
                    selected = route == AppRoute.SCANNER || route == AppRoute.REVIEW,
                    onClick = { route = AppRoute.SCANNER },
                    label = { Text(stringResource(R.string.nav_scan)) },
                    icon = {}
                )
                NavigationBarItem(
                    selected = route == AppRoute.DIET,
                    onClick = { route = AppRoute.DIET },
                    label = { Text(stringResource(R.string.nav_diet)) },
                    icon = {}
                )
                NavigationBarItem(
                    selected = route == AppRoute.ANALYTICS,
                    onClick = { route = AppRoute.ANALYTICS },
                    label = { Text(stringResource(R.string.nav_analytics)) },
                    icon = {}
                )
            }
        }
    ) { innerPadding ->
        when (route) {
            AppRoute.TODAY -> TodayScreen(uiState, innerPadding, onOpenReview = { route = AppRoute.REVIEW })
            AppRoute.SCANNER -> ScannerScreen(
                uiState = uiState,
                padding = innerPadding,
                onUpdateState = onUpdateState,
                onGoReview = { route = AppRoute.REVIEW },
                onQuotaExceeded = { showPaywall = true }
            )
            AppRoute.REVIEW -> PortionReviewScreen(
                uiState = uiState,
                padding = innerPadding,
                onUpdateState = onUpdateState,
                onSaved = { route = AppRoute.TODAY }
            )
            AppRoute.DIET -> DietPlansScreen(uiState, innerPadding, onUpdateState)
            AppRoute.ANALYTICS -> AnalyticsScreen(
                uiState = uiState,
                padding = innerPadding,
                onRequirePro = { showPaywall = true }
            )
            AppRoute.ONBOARDING -> OnboardingScreen(
                uiState = uiState,
                padding = innerPadding,
                onDone = { route = AppRoute.TODAY }
            )
            AppRoute.PROFILE -> ProfileScreen(
                uiState = uiState,
                padding = innerPadding,
                onOpenPaywall = { showPaywall = true },
                onRequestDelete = { showDeleteConfirm = true }
            )
        }
    }

    if (showPaywall) {
        AlertDialog(
            onDismissRequest = { showPaywall = false },
            title = { Text("CalmCalorie Pro (0 Ads)") },
            text = {
                Text("Unlock higher AI scan quota, micronutrient analytics, and CSV/PDF export. 7-day free trial; cancel anytime in Google Play.")
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateState { it.copy(isPro = true) }
                    showPaywall = false
                }) { Text("Start 7-Day Trial") }
            },
            dismissButton = {
                TextButton(onClick = { showPaywall = false }) { Text("Continue Free") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.action_delete_account)) },
            text = { Text("This clears local logs, cached photos, and triggers account deletion.") },
            confirmButton = {
                Button(onClick = {
                    onUpdateState { it.copy(logs = emptyList(), isPro = false) }
                    showDeleteConfirm = false
                    route = AppRoute.TODAY
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TodayScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onOpenReview: () -> Unit
) {
    val targets = uiState.targets
    val kcalRatio = (uiState.totalKcal / targets.targetKcal.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    val remaining = targets.targetKcal - uiState.totalKcal.toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Target ${targets.targetKcal} kcal", style = MaterialTheme.typography.labelMedium)
                    Text("${uiState.totalKcal.toInt()} kcal logged", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (remaining >= 0) "$remaining kcal remaining" else "${-remaining} kcal over target (soft indicator)",
                        color = if (remaining >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    LinearProgressIndicator(progress = { kcalRatio }, modifier = Modifier.fillMaxWidth())
                    MacroBar("Protein", uiState.totalProteinG, targets.proteinGoalG, MacroProtein)
                    MacroBar("Carbs", uiState.totalCarbsG, targets.carbsGoalG, MacroCarbs)
                    MacroBar("Fat", uiState.totalFatG, targets.fatGoalG, MacroFat)
                    MacroBar("Fiber", uiState.totalFiberG, targets.fiberGoalG, MacroFiber)
                }
            }
        }
        item {
            Button(onClick = onOpenReview, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.screen_review))
            }
        }
        items(uiState.logs, key = { it.id }) { entry ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.name, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${entry.slot} · ${entry.grams}g · ${if (entry.verified) "Verified" else "AI Estimate"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text("${entry.kcal.toInt()} kcal", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MacroBar(label: String, current: Double, goal: Int, color: androidx.compose.ui.graphics.Color) {
    val pct = (current / goal.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${"%.1f".format(current)} / ${goal}g", style = MaterialTheme.typography.bodySmall)
        }
        LinearProgressIndicator(progress = { pct }, color = color, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ScannerScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onUpdateState: ((CalmCalorieUiState) -> CalmCalorieUiState) -> Unit,
    onGoReview: () -> Unit,
    onQuotaExceeded: () -> Unit
) {
    val context = LocalContext.current
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var barcodeInput by remember { mutableStateOf("8991003") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun consumeQuotaAndReview(uriString: String, fileName: String?, source: String) {
        if (uiState.aiQuotaUsed >= uiState.activeAiQuotaMax) {
            onQuotaExceeded()
            return
        }
        onUpdateState {
            it.copy(
                aiQuotaUsed = it.aiQuotaUsed + 1,
                portionUiState = run {
                    val matchedIds = NutritionCatalog.foodIdsForFileName(fileName)
                    val catalogById = NutritionCatalog.foods.associateBy { it.id }
                    val newItems = matchedIds.mapIndexedNotNull { idx, id ->
                        catalogById[id]?.let { food ->
                            com.calmcalorie.app.ui.state.PortionReviewItem(
                                uid = "scan_${System.currentTimeMillis()}_$idx",
                                foodId = food.id,
                                name = food.name,
                                grams = if (id == "bumbu-kacang") 60 else 150,
                                unit = PortionUnit.GRAM,
                                cooking = if (id == "sate-ayam") CookingMethod.SAUTEED_OIL else CookingMethod.COOKED_PLAIN,
                                verified = food.verified
                            )
                        }
                    }
                    it.portionUiState.copy(
                        photoUri = uriString,
                        fileName = fileName,
                        captureSource = source,
                        items = if (newItems.isNotEmpty()) newItems else it.portionUiState.items
                    )
                }
            )
        }
        onGoReview()
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            consumeQuotaAndReview(uri.toString(), uri.lastPathSegment, "Gallery Photo Picker")
        } else {
            statusMessage = "No photo selected from gallery."
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val uri = pendingCaptureUri
        if (success && uri != null) {
            consumeQuotaAndReview(uri.toString(), uri.lastPathSegment, "Camera Capture")
        } else {
            statusMessage = "Camera capture cancelled."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        onUpdateState { it.copy(cameraPermissionGranted = granted) }
        if (granted) {
            val uri = createCaptureUri(context)
            pendingCaptureUri = uri
            cameraLauncher.launch(uri)
        } else {
            statusMessage = "Camera permission denied."
        }
    }

    fun launchCameraFlow() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createCaptureUri(context)
            pendingCaptureUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Log & Scanner", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("AI Quota: ${uiState.aiQuotaUsed}/${uiState.activeAiQuotaMax}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = { launchCameraFlow() }, modifier = Modifier.weight(1f)) {
                            Text("Open Camera")
                        }
                        OutlinedButton(
                            onClick = {
                                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Upload Gallery")
                        }
                    }
                    OutlinedTextField(
                        value = barcodeInput,
                        onValueChange = { barcodeInput = it },
                        label = { Text("Barcode Lookup (e.g. 8991003)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val match = NutritionCatalog.foods.firstOrNull { it.barcode == barcodeInput.trim() }
                            if (match != null) {
                                val entry = NutritionCalculator.calcEntry(match, 100, CookingMethod.COOKED_PLAIN)
                                    .copy(slot = "Barcode")
                                onUpdateState { it.copy(logs = it.logs + entry) }
                                statusMessage = "Added ${match.name} via barcode."
                            } else {
                                statusMessage = "Barcode not found. Try 8991003."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Lookup Barcode")
                    }
                    statusMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        items(NutritionCatalog.foods, key = { it.id }) { food ->
            Card {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(food.name, fontWeight = FontWeight.SemiBold)
                        Text("${food.kcalPer100g.toInt()} kcal / 100g", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(onClick = {
                        val entry = NutritionCalculator.calcEntry(food, 100, CookingMethod.COOKED_PLAIN)
                            .copy(slot = "Quick Add")
                        onUpdateState { it.copy(logs = it.logs + entry) }
                    }) { Text("+ Log") }
                }
            }
        }
    }
}

@Composable
private fun PortionReviewScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onUpdateState: ((CalmCalorieUiState) -> CalmCalorieUiState) -> Unit,
    onSaved: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        uiState.portionUiState.photoUri?.let { uri ->
            item {
                Card {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Attached Photo (${uiState.portionUiState.captureSource ?: "Media"})", fontWeight = FontWeight.SemiBold)
                        Text(uri, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        items(uiState.portionUiState.items, key = { it.uid }) { item ->
            Card {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.name, fontWeight = FontWeight.Bold)
                    Text("Portion: ${item.grams}g · ${item.cooking.shortLabel}")
                    Slider(
                        value = item.grams.toFloat(),
                        onValueChange = { newGrams ->
                            val updated = uiState.portionUiState.items.map {
                                if (it.uid == item.uid) it.copy(grams = newGrams.toInt()) else it
                            }
                            onUpdateState { it.copy(portionUiState = it.portionUiState.copy(items = updated)) }
                        },
                        valueRange = 20f..500f
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(PortionUnit.GRAM, PortionUnit.CENTONG, PortionUnit.SENDOK).forEach { unit ->
                            FilterChip(
                                selected = item.unit == unit,
                                onClick = {
                                    val updated = uiState.portionUiState.items.map {
                                        if (it.uid == item.uid) it.copy(unit = unit, grams = unit.gramsPerUnit.toInt().coerceIn(20, 500)) else it
                                    }
                                    onUpdateState { it.copy(portionUiState = it.portionUiState.copy(items = updated)) }
                                },
                                label = { Text(unit.name) }
                            )
                        }
                    }
                }
            }
        }
        item {
            Button(
                onClick = {
                    val byId = NutritionCatalog.foods.associateBy { it.id }
                    val newEntries = uiState.portionUiState.items.mapNotNull { item ->
                        byId[item.foodId]?.let { food ->
                            NutritionCalculator.calcEntry(food, item.grams, item.cooking)
                        }
                    }
                    onUpdateState { it.copy(logs = it.logs + newEntries) }
                    onSaved()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.action_save_today)) }
        }
    }
}

@Composable
private fun DietPlansScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onUpdateState: ((CalmCalorieUiState) -> CalmCalorieUiState) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(NutritionCatalog.dietPlans, key = { it.id }) { plan ->
            val selected = uiState.selectedDietId == plan.id
            Card {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${plan.name} (${plan.fitPercent}% match)", fontWeight = FontWeight.Bold)
                    Text(plan.deficitLabel, style = MaterialTheme.typography.bodySmall)
                    Text(plan.description, style = MaterialTheme.typography.bodySmall)
                    Text("Local swap: ${plan.localSwap}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { onUpdateState { it.copy(selectedDietId = plan.id) } }) {
                        Text(if (selected) "Active Plan" else "Select Plan")
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onRequirePro: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Priority Micronutrients", fontWeight = FontWeight.Bold)
                Text("Sodium: ${uiState.totalSodiumMg.toInt()} / 2000 mg")
                Text("Saturated Fat: ${"%.1f".format(uiState.totalSaturatedFatG)} / 20 g")
                Text("Potassium: ${uiState.totalPotassiumMg.toInt()} / 3500 mg")
                Text("Iron: ${"%.1f".format(uiState.totalIronMg)} / 18 mg")
                Text("Calcium: ${uiState.totalCalciumMg.toInt()} / 1000 mg")
                Text("Cholesterol: ${uiState.totalCholesterolMg.toInt()} / 300 mg")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { if (!uiState.isPro) onRequirePro() },
                modifier = Modifier.weight(1f)
            ) { Text(if (uiState.isPro) "Export CSV" else "Export CSV (Pro)") }
            OutlinedButton(
                onClick = { if (!uiState.isPro) onRequirePro() },
                modifier = Modifier.weight(1f)
            ) { Text(if (uiState.isPro) "Export PDF" else "Export PDF (Pro)") }
        }
    }
}

@Composable
private fun OnboardingScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onDone: () -> Unit
) {
    val t = uiState.targets
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.screen_onboarding), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("BMR: ${t.bmr} kcal · TDEE: ${t.tdee} kcal")
                Text("Daily Target: ${t.targetKcal} kcal", fontWeight = FontWeight.Bold)
                t.warning?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text("Save & Start")
        }
    }
}

@Composable
private fun ProfileScreen(
    uiState: CalmCalorieUiState,
    padding: PaddingValues,
    onOpenPaywall: () -> Unit,
    onRequestDelete: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.screen_profile), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Subscription-Only (0 Ads)", fontWeight = FontWeight.Bold)
                Button(onClick = onOpenPaywall) {
                    Text(if (uiState.isPro) "Manage Pro" else "Upgrade / Free Trial")
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Non-Medical Disclaimer", fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.disclaimer_non_medical), style = MaterialTheme.typography.bodySmall)
            }
        }
        OutlinedButton(onClick = onRequestDelete, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_delete_account))
        }
    }
}