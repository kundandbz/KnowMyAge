package com.example.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.RegistryTool
import com.example.data.ToolRoutes
import com.example.domain.ApplianceBrand
import com.example.domain.PetSpecies
import com.example.domain.SafetyItemType
import com.example.domain.VintageItemType
import com.example.ui.components.KNOWMYAGE_WEB_URL
import com.example.ui.components.PrivacyPermissionsSheet
import com.example.ui.components.openWebsiteUrl
import com.example.ui.screens.AgeCalculatorScreen
import com.example.ui.screens.AgeDifferenceScreen
import com.example.ui.screens.DecodersHubScreen
import com.example.ui.screens.GradeLevelScreen
import com.example.ui.screens.HeartMetabolicAgeScreen
import com.example.ui.screens.KoreanAgeScreen
import com.example.ui.screens.PetsAndScienceScreen
import com.example.ui.screens.PreemieAdjustedAgeScreen
import com.example.ui.screens.ToolsDirectoryScreen
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.ThemePreference

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(
        route = ToolRoutes.TAB_AGE,
        label = "Age",
        selectedIcon = Icons.Rounded.Cake,
        unselectedIcon = Icons.Outlined.Cake,
        testTag = "nav_age"
    ),
    TopLevelDestination(
        route = ToolRoutes.TAB_TOOLS,
        label = "Tools",
        selectedIcon = Icons.Rounded.Apps,
        unselectedIcon = Icons.Outlined.Apps,
        testTag = "nav_tools"
    ),
    TopLevelDestination(
        route = ToolRoutes.TAB_DECODERS,
        label = "Decoders",
        selectedIcon = Icons.Rounded.QrCodeScanner,
        unselectedIcon = Icons.Outlined.QrCodeScanner,
        testTag = "nav_decoders"
    ),
    TopLevelDestination(
        route = ToolRoutes.TAB_PETS_SPACE,
        label = "Pets & Space",
        selectedIcon = Icons.Rounded.Pets,
        unselectedIcon = Icons.Outlined.Pets,
        testTag = "nav_pets_space"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowMyAgeApp(
    viewModel: KnowMyAgeViewModel
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    val navController = rememberNavController()
    var showPrivacySheet by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshTodayIfNeeded()
        onPauseOrDispose {}
    }

    val ageUiState by viewModel.ageUiState.collectAsStateWithLifecycle()
    val themePreference by viewModel.themePreference.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val decoderSubTab by viewModel.decoderSubTab.collectAsStateWithLifecycle()
    val selectedSafetyItem by viewModel.selectedSafetyItem.collectAsStateWithLifecycle()
    val selectedApplianceBrand by viewModel.selectedApplianceBrand.collectAsStateWithLifecycle()
    val selectedVintageItem by viewModel.selectedVintageItem.collectAsStateWithLifecycle()
    val petsScienceSubTab by viewModel.petsScienceSubTab.collectAsStateWithLifecycle()
    val selectedPetSpecies by viewModel.selectedPetSpecies.collectAsStateWithLifecycle()
    val selectedScienceToolIndex by viewModel.selectedScienceToolIndex.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevelRoute = TOP_DESTINATIONS.any { it.route == currentDestination?.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openToolRoute(route: String) {
        when (route) {
            ToolRoutes.TAB_AGE -> navigateTopLevel(ToolRoutes.TAB_AGE)
            ToolRoutes.TOOL_DECODER_SAFETY -> {
                viewModel.setDecoderSubTab(0)
                navigateTopLevel(ToolRoutes.TAB_DECODERS)
            }
            ToolRoutes.TOOL_DECODER_APPLIANCE -> {
                viewModel.setDecoderSubTab(1)
                navigateTopLevel(ToolRoutes.TAB_DECODERS)
            }
            ToolRoutes.TOOL_DECODER_VINTAGE -> {
                viewModel.setDecoderSubTab(2)
                navigateTopLevel(ToolRoutes.TAB_DECODERS)
            }
            ToolRoutes.TOOL_PETS -> {
                viewModel.setPetsScienceSubTab(0)
                navigateTopLevel(ToolRoutes.TAB_PETS_SPACE)
            }
            ToolRoutes.TOOL_SCIENCE -> {
                viewModel.setPetsScienceSubTab(1)
                navigateTopLevel(ToolRoutes.TAB_PETS_SPACE)
            }
            else -> navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    fun openRegistryTool(tool: RegistryTool) {
        when (tool.id) {
            "dog_age_dna" -> viewModel.setSelectedPetSpecies(PetSpecies.DOG)
            "cat_age_aafp" -> viewModel.setSelectedPetSpecies(PetSpecies.CAT)
            "exotic_pets" -> viewModel.setSelectedPetSpecies(PetSpecies.PARROT_SMALL)
            "water_heater_decoder" -> viewModel.setSelectedApplianceBrand(ApplianceBrand.RHEEM)
            "hvac_serial_decoder" -> viewModel.setSelectedApplianceBrand(ApplianceBrand.CARRIER)
            "whirlpool_maytag_decoder" -> viewModel.setSelectedApplianceBrand(ApplianceBrand.WHIRLPOOL)
            "smoke_detector_nfpa" -> viewModel.setSelectedSafetyItem(SafetyItemType.SMOKE_DETECTOR)
            "propane_tank_exp" -> viewModel.setSelectedSafetyItem(SafetyItemType.PROPANE_TANK)
            "planet_age" -> viewModel.setSelectedScienceToolIndex(0)
            "moon_phase" -> viewModel.setSelectedScienceToolIndex(1)
            "tree_age_dbh" -> viewModel.setSelectedScienceToolIndex(2)
            "time_dilation" -> viewModel.setSelectedScienceToolIndex(3)
            "carbon_14" -> viewModel.setSelectedScienceToolIndex(4)
            "zippo_decoder" -> viewModel.setSelectedVintageItem(VintageItemType.ZIPPO)
            "guitar_amp_lookup" -> viewModel.setSelectedVintageItem(VintageItemType.GIBSON)
            "piano_singer_lookup" -> viewModel.setSelectedVintageItem(VintageItemType.YAMAHA_PIANO)
        }
        openToolRoute(tool.targetRoute)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (isTopLevelRoute) {
                    Column {
                        TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_app_icon_fg),
                                        contentDescription = stringResource(R.string.cd_app_logo),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = 1.dp,
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                    )
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "KnowMyAge",
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { openWebsiteUrl(context, KNOWMYAGE_WEB_URL) }
                                                    .testTag("topbar_brand_web_badge")
                                            ) {
                                                Text(
                                                    text = ".com ↗",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = stringResource(R.string.brand_tagline),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showPrivacySheet = true },
                                    modifier = Modifier.testTag("topbar_privacy_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = stringResource(R.string.cd_privacy_permissions),
                                        tint = semantic.safe
                                    )
                                }
                                IconButton(
                                    onClick = { openWebsiteUrl(context, KNOWMYAGE_WEB_URL) },
                                    modifier = Modifier.testTag("topbar_open_website_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = stringResource(R.string.cd_open_website),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.cycleThemePreference() },
                                    modifier = Modifier.testTag("theme_toggle_button")
                                ) {
                                    val icon = when (themePreference) {
                                        ThemePreference.SYSTEM -> Icons.Rounded.BrightnessAuto
                                        ThemePreference.LIGHT -> Icons.Rounded.LightMode
                                        ThemePreference.DARK -> Icons.Rounded.DarkMode
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = stringResource(R.string.cd_toggle_theme),
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                        HorizontalDivider(thickness = 1.dp, color = semantic.cardBorder.copy(alpha = 0.75f))
                    }
                }
            },
            bottomBar = {
                if (isTopLevelRoute && !useRail) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = semantic.cardBorder.copy(alpha = 0.75f))
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            val navItemColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TOP_DESTINATIONS.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    },
                                    colors = navItemColors,
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        val railColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = railColors,
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    KnowMyAgeNavHost(
                        navController = navController,
                        ageUiState = ageUiState,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        decoderSubTab = decoderSubTab,
                        selectedSafetyItem = selectedSafetyItem,
                        selectedApplianceBrand = selectedApplianceBrand,
                        selectedVintageItem = selectedVintageItem,
                        petsScienceSubTab = petsScienceSubTab,
                        selectedPetSpecies = selectedPetSpecies,
                        selectedScienceToolIndex = selectedScienceToolIndex,
                        viewModel = viewModel,
                        onOpenToolRoute = ::openToolRoute,
                        onOpenRegistryTool = ::openRegistryTool,
                        onOpenPrivacySheet = { showPrivacySheet = true }
                    )
                }
            }
        }
    }

    if (showPrivacySheet) {
        PrivacyPermissionsSheet(
            onDismiss = { showPrivacySheet = false },
            onOpenWebsite = { openWebsiteUrl(context, KNOWMYAGE_WEB_URL) }
        )
    }
}

@Composable
private fun KnowMyAgeNavHost(
    navController: NavHostController,
    ageUiState: AgeUiState,
    searchQuery: String,
    selectedCategory: com.example.data.ToolCategory?,
    decoderSubTab: Int,
    selectedSafetyItem: SafetyItemType,
    selectedApplianceBrand: ApplianceBrand,
    selectedVintageItem: VintageItemType,
    petsScienceSubTab: Int,
    selectedPetSpecies: PetSpecies,
    selectedScienceToolIndex: Int,
    viewModel: KnowMyAgeViewModel,
    onOpenToolRoute: (String) -> Unit,
    onOpenRegistryTool: (RegistryTool) -> Unit,
    onOpenPrivacySheet: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = ToolRoutes.TAB_AGE,
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(140)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(140)) },
        modifier = Modifier.fillMaxSize()
    ) {
        composable(ToolRoutes.TAB_AGE) {
            AgeCalculatorScreen(
                uiState = ageUiState,
                onBirthDateChange = viewModel::setBirthDate,
                onTargetDateChange = viewModel::setTargetDate,
                onResetTargetToday = viewModel::resetTargetToToday,
                onDayRolledOver = viewModel::refreshTodayIfNeeded,
                onNavigateToTool = onOpenToolRoute,
                onOpenPrivacySheet = onOpenPrivacySheet
            )
        }
        composable(ToolRoutes.TAB_TOOLS) {
            ToolsDirectoryScreen(
                searchQuery = searchQuery,
                selectedCategory = selectedCategory,
                onSearchQueryChange = viewModel::setSearchQuery,
                onCategorySelected = viewModel::setSelectedCategory,
                onToolSelected = onOpenRegistryTool
            )
        }
        composable(ToolRoutes.TAB_DECODERS) {
            DecodersHubScreen(
                selectedTab = decoderSubTab,
                onSelectTab = viewModel::setDecoderSubTab,
                selectedSafetyItem = selectedSafetyItem,
                onSelectSafetyItem = viewModel::setSelectedSafetyItem,
                selectedApplianceBrand = selectedApplianceBrand,
                onSelectApplianceBrand = viewModel::setSelectedApplianceBrand,
                selectedVintageItem = selectedVintageItem,
                onSelectVintageItem = viewModel::setSelectedVintageItem
            )
        }
        composable(ToolRoutes.TAB_PETS_SPACE) {
            PetsAndScienceScreen(
                selectedTab = petsScienceSubTab,
                onSelectTab = viewModel::setPetsScienceSubTab,
                selectedSpecies = selectedPetSpecies,
                onSelectSpecies = viewModel::setSelectedPetSpecies,
                selectedScienceToolIndex = selectedScienceToolIndex,
                onSelectScienceToolIndex = viewModel::setSelectedScienceToolIndex,
                userBirthDate = ageUiState.birthDate,
                userTotalDaysOld = ageUiState.result.totalDays
            )
        }
        composable(ToolRoutes.TOOL_AGE_DIFF) {
            AgeDifferenceScreen(
                initialFirstDate = ageUiState.birthDate,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ToolRoutes.TOOL_KOREAN_AGE) {
            KoreanAgeScreen(
                initialBirthDate = ageUiState.birthDate,
                onBack = { navController.popBackStack() }
            )
        }
        composable(ToolRoutes.TOOL_HEART_METABOLIC) {
            HeartMetabolicAgeScreen(
                initialAgeYears = ageUiState.result.years.coerceAtLeast(18),
                onBack = { navController.popBackStack() }
            )
        }
        composable(ToolRoutes.TOOL_PREEMIE) {
            PreemieAdjustedAgeScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(ToolRoutes.TOOL_GRADE_LEVEL) {
            GradeLevelScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
