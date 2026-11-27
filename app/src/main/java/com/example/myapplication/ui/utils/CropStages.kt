package com.example.myapplication.ui.utils

data class ActivityStage(
    val title: String,
    val category: String
)

object CropStages {
    val riceStages = listOf(
        ActivityStage("Nursery preparation", "Land Preparation"),
        ActivityStage("Puddling and land preparation", "Land Preparation"),
        ActivityStage("Transplanting", "Labour"),
        ActivityStage("Water management and weeding", "Labour"),
        ActivityStage("Fertilizer application", "Fertilizer"),
        ActivityStage("Pest, disease and bird control", "Pesticides"),
        ActivityStage("Harvesting", "Labour"),
        ActivityStage("Threshing, drying and storage", "Other"),
        ActivityStage("Transport", "Transport")
    )

    val maizeStages = listOf(
        ActivityStage("Land preparation: clearing and ridging", "Land Preparation"),
        ActivityStage("Planting and seed", "Seeds"),
        ActivityStage("First fertilizer application: basal", "Fertilizer"),
        ActivityStage("First weeding", "Labour"),
        ActivityStage("Second fertilizer application: top dressing", "Fertilizer"),
        ActivityStage("Second weeding", "Labour"),
        ActivityStage("Pest control", "Pesticides"),
        ActivityStage("Harvesting", "Labour"),
        ActivityStage("Drying and shelling", "Labour"),
        ActivityStage("Storage", "Other"),
        ActivityStage("Transport", "Transport")
    )
}
