package com.example.myapplication.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.ExpenseRepository
import com.example.myapplication.data.HarvestRepository
import com.example.myapplication.data.SaleRepository
import com.example.myapplication.data.SeasonRepository
import com.example.myapplication.data.UserSession
import com.example.myapplication.data.sync.NetworkMonitor
import com.example.myapplication.data.sync.SyncManager
import com.example.myapplication.model.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    WELCOME,
    LOGIN,
    REGISTER,
    MAIN_APP,
    DEV_TOOLS
}

enum class MainTab {
    HOME,
    SEASONS,
    ADD,
    REPORTS,
    PROFILE
}

enum class SeasonLoadState {
    LOADING,
    HAS_SEASONS,
    NO_SEASONS
}

class AgriTrackViewModel(application: Application) : AndroidViewModel(application) {

    constructor() : this(
        try {
            Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null) as? Application
                ?: throw IllegalStateException()
        } catch (e: Exception) {
            try {
                Class.forName("androidx.test.core.app.ApplicationProvider")
                    .getMethod("getApplicationContext")
                    .invoke(null) as? Application
                    ?: throw Exception()
            } catch (ex: Exception) {
                object : Application() {}
            }
        }
    )

    private val authRepo = AuthRepository()
    private val seasonRepo = SeasonRepository(application)
    private val expenseRepo = ExpenseRepository(application)
    private val harvestRepo = HarvestRepository(application)
    private val saleRepo = SaleRepository(application)
    private val networkMonitor = NetworkMonitor(application)

    var currentScreen by mutableStateOf(AppScreen.SPLASH)
    var currentTab by mutableStateOf(MainTab.HOME)

    var profile by mutableStateOf(FarmerProfile())
    var seasonLoadState by mutableStateOf(SeasonLoadState.LOADING)
    var userMessage by mutableStateOf<String?>(null)

    fun showMessage(message: String) {
        userMessage = message
    }

    fun clearMessage() {
        userMessage = null
    }

    var seasons by mutableStateOf(mutableListOf<FarmingSeason>())
        private set

    var selectedSeasonId by mutableStateOf("")

    var expenses by mutableStateOf(mutableListOf<Expense>())
        private set

    var harvests by mutableStateOf(mutableListOf<HarvestRecord>())
        private set

    var sales by mutableStateOf(mutableListOf<SaleRecord>())
        private set

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online) {
                    SyncManager.requestSync(getApplication())
                }
            }
        }
        viewModelScope.launch {
            val uid = UserSession.currentUidOrNull
            if (uid != null) {
                SyncManager.requestSync(getApplication())
                val res = authRepo.fetchUserProfile(uid)
                if (res.isSuccess) {
                    profile = res.getOrDefault(profile)
                }
            }
            seasonRepo.getSeasonsFlow().collectLatest { list ->
                seasons = list.toMutableList()
                if (list.isNotEmpty()) {
                    seasonLoadState = SeasonLoadState.HAS_SEASONS
                    if (selectedSeasonId.isBlank() || list.none { it.id == selectedSeasonId }) {
                        selectedSeasonId = list.first().id
                        loadSeasonData(selectedSeasonId)
                    }
                } else {
                    seasonLoadState = SeasonLoadState.NO_SEASONS
                }
            }
        }
    }

    fun triggerInitialSync() {
        viewModelScope.launch {
            seasonLoadState = SeasonLoadState.LOADING
            try {
                SyncManager.requestSync(getApplication())
            } catch (e: Exception) {
                // Ignore sync errors during offline start
            }
            val uid = UserSession.currentUidOrNull
            if (uid != null) {
                val res = authRepo.fetchUserProfile(uid)
                if (res.isSuccess) {
                    profile = res.getOrDefault(profile)
                }
            }
            seasonLoadState = if (seasons.isNotEmpty()) SeasonLoadState.HAS_SEASONS else SeasonLoadState.NO_SEASONS
        }
    }

    fun loadSeasonData(seasonId: String) {
        if (seasonId.isBlank()) return
        selectedSeasonId = seasonId
        viewModelScope.launch {
            expenseRepo.getExpensesFlow(seasonId).collectLatest { list ->
                expenses = list.toMutableList()
            }
        }
        viewModelScope.launch {
            harvestRepo.getHarvestsFlow(seasonId).collectLatest { list ->
                harvests = list.toMutableList()
            }
        }
        viewModelScope.launch {
            saleRepo.getSalesFlow(seasonId).collectLatest { list ->
                sales = list.toMutableList()
            }
        }
    }

    val currentSeason: FarmingSeason
        get() = seasons.find { it.id == selectedSeasonId } ?: seasons.firstOrNull() ?: FarmingSeason(
            id = "default",
            seasonName = "Default Season",
            farmName = "My Farm",
            farmLocation = "Malawi",
            farmSize = 1.0,
            cropType = CropType.MAIZE,
            startDate = "2026",
            isCurrent = true
        )

    val currentSeasonExpenses: List<Expense>
        get() = expenses.filter { it.seasonId == selectedSeasonId }

    val currentSeasonActivities: List<Expense>
        get() = currentSeasonExpenses

    val currentSeasonHarvests: List<HarvestRecord>
        get() = harvests.filter { it.seasonId == selectedSeasonId }

    val currentSeasonSales: List<SaleRecord>
        get() = sales.filter { it.seasonId == selectedSeasonId }

    val totalCostForCurrentSeason: Double
        get() = currentSeasonExpenses.sumOf { it.amount }

    val totalIncomeForCurrentSeason: Double
        get() = currentSeasonSales.sumOf { it.totalIncome }

    val profitForCurrentSeason: Double
        get() = totalIncomeForCurrentSeason - totalCostForCurrentSeason

    val totalHarvestKg: Double
        get() = currentSeasonHarvests.sumOf { it.quantityKg }

    val totalSoldKg: Double
        get() = currentSeasonSales.sumOf { it.quantitySoldKg }

    val remainingKg: Double
        get() = totalHarvestKg - totalSoldKg

    fun isValidMalawiPhone(phone: String): Boolean {
        val cleaned = phone.trim().replace(" ", "").replace("-", "")
        val localRegex = Regex("^0[89][89]\\d{7}$")
        val intlRegex = Regex("^\\+?265[89][89]\\d{7}$")
        return localRegex.matches(cleaned) || intlRegex.matches(cleaned)
    }

    fun prepareNewUserSeasons() {
        seasons = mutableListOf()
    }

    suspend fun addExpense(
        category: ExpenseCategory,
        description: String,
        amount: Double,
        date: String,
        quantity: Double?,
        unit: String?,
        workersCount: Int? = null,
        pricePerWorker: Double? = null,
        labourType: String? = null,
        numberOfPeople: Int? = null,
        amountPerPerson: Double? = null,
        numberOfPickups: Int? = null,
        costPerPickup: Double? = null,
        numberOfTons: Double? = null,
        costPerTon: Double? = null
    ): Result<Unit> {
        return expenseRepo.saveExpense(
            seasonId = selectedSeasonId,
            expenseId = null,
            category = category,
            description = description,
            amount = amount,
            date = date,
            quantity = quantity,
            unit = unit,
            workersCount = workersCount,
            pricePerWorker = pricePerWorker,
            labourType = labourType,
            numberOfPeople = numberOfPeople,
            amountPerPerson = amountPerPerson,
            numberOfPickups = numberOfPickups,
            costPerPickup = costPerPickup,
            numberOfTons = numberOfTons,
            costPerTon = costPerTon
        )
    }

    suspend fun deleteExpense(id: String): Result<Unit> {
        return expenseRepo.deleteExpense(id)
    }

    suspend fun addActivity(name: String, date: String, description: String, cost: Double): Result<Unit> {
        return expenseRepo.saveExpense(
            seasonId = selectedSeasonId,
            expenseId = null,
            category = ExpenseCategory.LABOUR,
            description = "$name: $description",
            amount = cost,
            date = date,
            quantity = null,
            unit = null,
            workersCount = null,
            pricePerWorker = null,
            labourType = "Manual labour",
            numberOfPeople = 1,
            amountPerPerson = cost,
            numberOfPickups = null,
            costPerPickup = null,
            numberOfTons = null,
            costPerTon = null
        )
    }

    suspend fun deleteActivity(id: String): Result<Unit> {
        return expenseRepo.deleteExpense(id)
    }

    suspend fun addHarvest(crop: String, date: String, quantityKg: Double, bagsCount: Int, avgWeight: Double): Result<Unit> {
        val targetSeasonId = if (selectedSeasonId.isNotBlank()) selectedSeasonId else (seasons.firstOrNull()?.id ?: "default")
        return harvestRepo.saveHarvest(targetSeasonId, crop, date, quantityKg, bagsCount, avgWeight)
    }

    suspend fun deleteHarvest(id: String): Result<Unit> {
        return harvestRepo.deleteHarvest(id)
    }

    suspend fun addSale(date: String, quantitySoldKg: Double, pricePerUnit: Double): Result<Unit> {
        val targetSeasonId = if (selectedSeasonId.isNotBlank()) selectedSeasonId else (seasons.firstOrNull()?.id ?: "default")
        return saleRepo.saveSale(targetSeasonId, date, quantitySoldKg, pricePerUnit)
    }

    suspend fun deleteSale(id: String): Result<Unit> {
        return saleRepo.deleteSale(id)
    }

    suspend fun createSeason(seasonName: String, farmName: String, farmLocation: String, farmSize: Double, cropType: CropType, startDate: String, endDate: String): Result<Unit> {
        val res = seasonRepo.createSeason(seasonName, farmName, farmLocation, farmSize, cropType, startDate, endDate)
        if (res.isSuccess && selectedSeasonId.isBlank()) {
            selectedSeasonId = seasons.firstOrNull()?.id ?: ""
        }
        return res
    }

    suspend fun deleteSeason(seasonId: String): Result<Unit> {
        return seasonRepo.deleteSeason(seasonId)
    }

    fun updateProfile(name: String, phone: String, email: String, location: String) {
        profile = profile.copy(name = name, phone = phone, email = email, location = location)
    }
}
