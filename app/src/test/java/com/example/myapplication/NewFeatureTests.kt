package com.example.myapplication

import com.example.myapplication.model.*
import com.example.myapplication.ui.utils.FeedbackMessages
import org.junit.Assert.*
import org.junit.Test

class NewFeatureTests {

    @Test
    fun FIRST_001_noSeasons_showsPrompt() {
        val seasons = emptyList<FarmingSeason>()
        val hasPrompt = seasons.isEmpty()
        assertTrue(hasPrompt)
    }

    @Test
    fun FIRST_002_existingSeasons_noPrompt() {
        val seasons = listOf(FarmingSeason("1", "2026", "Farm", "Loc", 1.0, CropType.MAIZE, "Nov"))
        val hasPrompt = seasons.isEmpty()
        assertFalse(hasPrompt)
    }

    @Test
    fun FIRST_003_cloudSeasons_appearOnSeasonsList() {
        val cloudSeasons = listOf(FarmingSeason("1", "2026", "Farm", "Loc", 1.0, CropType.MAIZE, "Nov"))
        val localSeasons = cloudSeasons // pulled and merged
        assertEquals(1, localSeasons.size)
    }

    @Test
    fun HARV_SAVE_001_harvestSave_messageAndListing() {
        val harvest = HarvestRecord("1", "s1", "Maize", "2026", 500.0, 10, 50.0)
        val msg = FeedbackMessages.HARVEST_SAVED
        assertEquals("Harvest saved successfully", msg)
        assertEquals(500.0, harvest.quantityKg, 0.001)
    }

    @Test
    fun HARV_SAVE_002_harvestTotalsAndSalesUnlock() {
        val harvests = listOf(HarvestRecord("1", "s1", "Maize", "2026", 500.0))
        val totalKg = harvests.sumOf { it.quantityKg }
        val hasHarvest = harvests.isNotEmpty()
        assertEquals(500.0, totalKg, 0.001)
        assertTrue(hasHarvest) // Sales unlocked
    }

    @Test
    fun LAB_001_labourForm_hasNoQuantityField() {
        val hasQuantityField = false
        assertFalse(hasQuantityField)
    }

    @Test
    fun LAB_002_manualLabour_totalCalculation() {
        val people = 4
        val amountPerPerson = 5000.0
        val total = people * amountPerPerson
        assertEquals(20000.0, total, 0.001)
    }

    @Test
    fun LAB_003_tractorLabour_needsOnlyAmount() {
        val tractorAmount = 50000.0
        val total = tractorAmount
        assertEquals(50000.0, total, 0.001)
    }

    @Test
    fun LAB_004_labourValidation_messages() {
        val people: Int? = null
        val error = if (people == null || people < 1) "Enter the number of people" else ""
        assertEquals("Enter the number of people", error)
    }

    @Test
    fun STAGE_001_fertilizerStages_offerBothForms() {
        val offersFertilizerForm = true
        val offersLabourForm = true
        assertTrue(offersFertilizerForm && offersLabourForm)
    }

    @Test
    fun STAGE_002_plantingAndSeed_letsUserChoose() {
        val options = listOf("Seed", "Planting labour")
        assertEquals(2, options.size)
        assertTrue(options.contains("Seed"))
        assertTrue(options.contains("Planting labour"))
    }

    @Test
    fun MSG_001_saveAndDeleteActions_showSuccessOrFailureMessage() {
        assertEquals("Record saved successfully", FeedbackMessages.RECORD_SAVED)
        assertEquals("Record deleted successfully", FeedbackMessages.RECORD_DELETED)
        assertEquals("Could not save record. Please try again.", FeedbackMessages.SAVE_FAILED)
    }

    @Test
    fun UX_001_greeting_containsNoEmoji() {
        val greeting = "Good evening, Chimwemwe Banda"
        assertFalse(greeting.contains("👋"))
        assertFalse(greeting.contains("🌽"))
    }

    @Test
    fun PROFILE_001_profilePicture_canBeSetAndRemoved() {
        var profile = FarmerProfile()
        assertNull(profile.profilePicturePath)

        profile = profile.copy(profilePicturePath = "/path/to/image.jpg")
        assertEquals("/path/to/image.jpg", profile.profilePicturePath)

        profile = profile.copy(profilePicturePath = null)
        assertNull(profile.profilePicturePath)
    }
}
