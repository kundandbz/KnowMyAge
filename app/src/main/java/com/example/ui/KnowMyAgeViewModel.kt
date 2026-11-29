package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ToolCategory
import com.example.data.UserPreferencesRepository
import com.example.domain.AgeCalculatorEngine
import com.example.domain.ApplianceBrand
import com.example.domain.ChronologicalAgeResult
import com.example.domain.PetSpecies
import com.example.domain.SafetyItemType
import com.example.domain.SimpleDate
import com.example.domain.VintageItemType
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class AgeUiState(
    val birthDate: SimpleDate = SimpleDate(1995, 6, 15),
    val targetDate: SimpleDate = SimpleDate.today(),
    val useTodayAsTarget: Boolean = true,
    val result: ChronologicalAgeResult = AgeCalculatorEngine.calculateChronologicalAge(
        birthDate = SimpleDate(1995, 6, 15),
        targetDate = SimpleDate.today(),
        nowMillis = System.currentTimeMillis(),
        useLiveClock = true
    )
)

class KnowMyAgeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = UserPreferencesRepository(application.applicationContext)

    val themePreference: StateFlow<ThemePreference> = prefsRepo.themePreferenceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePreference.SYSTEM)

    private val _birthDate = MutableStateFlow(SimpleDate(1995, 6, 15))
    private val _targetDate = MutableStateFlow(SimpleDate.today())
    private val _useTodayAsTarget = MutableStateFlow(true)
    private val _currentDay = MutableStateFlow(SimpleDate.today())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ToolCategory?>(null)
    val selectedCategory: StateFlow<ToolCategory?> = _selectedCategory.asStateFlow()

    private val _decoderSubTab = MutableStateFlow(0)
    val decoderSubTab: StateFlow<Int> = _decoderSubTab.asStateFlow()

    private val _selectedSafetyItem = MutableStateFlow(SafetyItemType.SMOKE_DETECTOR)
    val selectedSafetyItem: StateFlow<SafetyItemType> = _selectedSafetyItem.asStateFlow()

    private val _selectedApplianceBrand = MutableStateFlow(ApplianceBrand.RHEEM)
    val selectedApplianceBrand: StateFlow<ApplianceBrand> = _selectedApplianceBrand.asStateFlow()

    private val _selectedVintageItem = MutableStateFlow(VintageItemType.ZIPPO)
    val selectedVintageItem: StateFlow<VintageItemType> = _selectedVintageItem.asStateFlow()

    private val _petsScienceSubTab = MutableStateFlow(0)
    val petsScienceSubTab: StateFlow<Int> = _petsScienceSubTab.asStateFlow()

    private val _selectedPetSpecies = MutableStateFlow(PetSpecies.DOG)
    val selectedPetSpecies: StateFlow<PetSpecies> = _selectedPetSpecies.asStateFlow()

    private val _selectedScienceToolIndex = MutableStateFlow(0)
    val selectedScienceToolIndex: StateFlow<Int> = _selectedScienceToolIndex.asStateFlow()

    // Event-driven calculation: ONLY recomputes when birthDate, targetDate, or calendar day changes.
    // The 1-second visual ticker is isolated inside HeroLiveTickerBar so 99% of the UI does zero work per second.
    val ageUiState: StateFlow<AgeUiState> = combine(
        _birthDate,
        _targetDate,
        _useTodayAsTarget,
        _currentDay
    ) { dob, target, useToday, today ->
        val effectiveTarget = if (useToday) today else target
        val computed = AgeCalculatorEngine.calculateChronologicalAge(
            birthDate = dob,
            targetDate = effectiveTarget,
            nowMillis = System.currentTimeMillis(),
            useLiveClock = useToday
        )
        AgeUiState(
            birthDate = dob,
            targetDate = effectiveTarget,
            useTodayAsTarget = useToday,
            result = computed
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AgeUiState())

    init {
        viewModelScope.launch {
            prefsRepo.savedBirthdateMillisFlow.collect { savedMs ->
                if (savedMs != null) {
                    _birthDate.value = SimpleDate.fromUtcMillis(savedMs)
                }
            }
        }
    }

    fun refreshTodayIfNeeded() {
        val now = SimpleDate.today()
        if (_currentDay.value != now) {
            _currentDay.value = now
            if (_useTodayAsTarget.value) {
                _targetDate.value = now
            }
        }
    }

    fun setBirthDate(date: SimpleDate) {
        _birthDate.value = date
        viewModelScope.launch {
            prefsRepo.saveBirthdateUtcMillis(date.toUtcMidnightMillis())
        }
    }

    fun setTargetDate(date: SimpleDate) {
        _targetDate.value = date
        _useTodayAsTarget.value = false
    }

    fun resetTargetToToday() {
        val now = SimpleDate.today()
        _currentDay.value = now
        _targetDate.value = now
        _useTodayAsTarget.value = true
    }

    fun cycleThemePreference() {
        val next = when (themePreference.value) {
            ThemePreference.SYSTEM -> ThemePreference.DARK
            ThemePreference.DARK -> ThemePreference.LIGHT
            ThemePreference.LIGHT -> ThemePreference.SYSTEM
        }
        viewModelScope.launch {
            prefsRepo.setThemePreference(next)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: ToolCategory?) {
        _selectedCategory.value = category
    }

    fun setDecoderSubTab(index: Int) {
        _decoderSubTab.value = index.coerceIn(0, 2)
    }

    fun setSelectedSafetyItem(item: SafetyItemType) {
        _selectedSafetyItem.value = item
    }

    fun setSelectedApplianceBrand(brand: ApplianceBrand) {
        _selectedApplianceBrand.value = brand
    }

    fun setSelectedVintageItem(item: VintageItemType) {
        _selectedVintageItem.value = item
    }

    fun setPetsScienceSubTab(index: Int) {
        _petsScienceSubTab.value = index.coerceIn(0, 1)
    }

    fun setSelectedPetSpecies(species: PetSpecies) {
        _selectedPetSpecies.value = species
    }

    fun setSelectedScienceToolIndex(index: Int) {
        _selectedScienceToolIndex.value = index.coerceIn(0, 4)
    }
}
