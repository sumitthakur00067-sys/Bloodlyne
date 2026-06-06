package com.example.data

// --- Data classes for Workouts & Exercises ---
data class Exercise(
    val name: String,
    val category: String, // e.g. "Chest", "Triceps", "Back", "Biceps", "Forearms", "Legs", "Shoulders", "Lower Abs", "Full Abs", "Cardio"
    val description: String = ""
)

data class FoodTemplate(
    val name: String,
    val category: String, // Dairy, Eggs, Protein Sources, Carbs, Healthy Fats, Fruits, Vegetables
    val servingSize: String, // "100g", "250ml", "1 piece", "1 tbsp"
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fats: Int
)

object ExerciseDatabase {
    // List of exercises grouped by body parts as requested by user
    val exercises = listOf(
        // Chest
        Exercise("Push-Ups", "Chest"),
        Exercise("Incline Push-Ups", "Chest"),
        Exercise("Decline Push-Ups", "Chest"),
        Exercise("Bench Press", "Chest"),
        Exercise("Incline Bench Press", "Chest"),
        Exercise("Chest Fly", "Chest"),
        
        // Triceps
        Exercise("Diamond Push-Ups", "Triceps"),
        Exercise("Bench Dips", "Triceps"),
        Exercise("Close-Grip Push-Ups", "Triceps"),
        Exercise("Tricep Pushdown", "Triceps"),
        Exercise("Overhead Tricep Extension", "Triceps"),
        Exercise("Skull Crushers", "Triceps"),
        
        // Upper Abs
        Exercise("Crunches", "Upper Abs"),
        Exercise("Sit-Ups", "Upper Abs"),
        Exercise("Plank", "Upper Abs"),
        Exercise("Cable Crunch", "Upper Abs"),
        Exercise("Decline Crunch", "Upper Abs"),
        Exercise("Machine Crunch", "Upper Abs"),
        
        // Back
        Exercise("Pull-Ups", "Back"),
        Exercise("Chin-Ups", "Back"),
        Exercise("Superman Hold", "Back"),
        Exercise("Lat Pulldown", "Back"),
        Exercise("Barbell Row", "Back"),
        Exercise("Seated Cable Row", "Back"),
        
        // Biceps
        Exercise("Chin-Ups", "Biceps"),
        Exercise("Towel Curls", "Biceps"),
        Exercise("Backpack Curls", "Biceps"),
        Exercise("Barbell Curl", "Biceps"),
        Exercise("Hammer Curl", "Biceps"),
        Exercise("Single Dumbbell Curl", "Biceps"),
        
        // Forearms
        Exercise("Wrist Curls", "Forearms"),
        Exercise("Reverse Wrist Curls", "Forearms"),
        Exercise("Towel Grip Hold", "Forearms"),
        Exercise("Wrist Curl Machine", "Forearms"),
        Exercise("Reverse Wrist Curl Machine", "Forearms"),
        Exercise("Handgripper Press", "Forearms"),
        
        // Legs
        Exercise("Bodyweight Squats", "Legs"),
        Exercise("Lunges", "Legs"),
        Exercise("Bulgarian Split Squats", "Legs"),
        Exercise("Calf Raises", "Legs"),
        Exercise("Barbell Squat", "Legs"),
        Exercise("Leg Press", "Legs"),
        Exercise("Romanian Deadlift", "Legs"),
        Exercise("Standing Calf Raise", "Legs"),
        
        // Shoulders
        Exercise("Pike Push-Ups", "Shoulders"),
        Exercise("Wall Handstand Hold", "Shoulders"),
        Exercise("Arm Circles", "Shoulders"),
        Exercise("Overhead Press", "Shoulders"),
        Exercise("Lateral Raise", "Shoulders"),
        Exercise("Rear Delt Fly", "Shoulders"),
        
        // Lower Abs
        Exercise("Leg Raises", "Lower Abs"),
        Exercise("Plank", "Lower Abs"),
        Exercise("Flutter Kicks", "Lower Abs"),
        Exercise("Hanging Leg Raises", "Lower Abs"),
        Exercise("Captain's Chair Raises", "Lower Abs"),
        Exercise("Cable Leg Raises", "Lower Abs"),
        
        // Full Abs
        Exercise("Plank", "Full Abs"),
        Exercise("Crunches", "Full Abs"),
        Exercise("Leg Raises", "Full Abs"),
        Exercise("Cable Crunch", "Full Abs"),
        Exercise("Hanging Leg Raise", "Full Abs"),
        Exercise("Ab Machine Crunch", "Full Abs"),

        // Endurance specific
        Exercise("Running", "Cardio"),
        Exercise("Jump Rope", "Cardio"),
        Exercise("High Knees", "Cardio"),
        Exercise("Burpees", "Cardio"),
        Exercise("Mountain Climbers", "Cardio"),
        Exercise("Cycling", "Cardio")
    )

    // Complete Ranks list (1 to 10)
    val Ranks = listOf(
        "Rookie",
        "Athlete",
        "Elite",
        "Champion",
        "Warrior",
        "Legend",
        "Master",
        "Superhuman",
        "Blood Monarch",
        "Immortal"
    )

    // Profiles, frames and aura definitions
    val Badges = listOf("Rookie Badge", "Iron Will", "Overload Master", "Hydration King", "Sovereign Aura", "Crimson Champion", "Dragon Slayer", "God Speed")
    val Frames = listOf("Bronze Border", "Steel Grate", "Neon Blood Line", "Golden Crown", "Aether Aura", "Immortal Core")
    val Auras = listOf("None", "Ruby Spark", "Crimson Vortex", "Glitch Plasma", "Divine Bloodline", "Infinite Void")
    val Titles = listOf("Recruit", "Slayer", "Beast Mode", "Iron Monk", "Ashen Monarch", "The Blood Ruler", "Immortal Legend")

    // Skill Tree System setup
    data class SkillNode(
        val id: String,
        val name: String,
        val description: String,
        val tree: String, // "Strength", "Speed", "Endurance", "Vitality", "Monarch", "Immortal"
        val bonusText: String,
        val cost: Int = 1,
        val levelRequired: Int = 1
    )

    val skillTrees = listOf(
        // Strength Tree
        SkillNode("str_1", "Overload Focus", "+10% Exp on Strength reps", "Strength", "Exp multiplier on weights", 1, 1),
        SkillNode("str_2", "Shatter Limit", "+5 Strength Stat points", "Strength", "+5 Max Strength", 1, 5),
        SkillNode("str_3", "Titan Power", "Unlocks Chest Press Heavy multiplier", "Strength", "2x Boss Slash Damage", 1, 10),
        
        // Speed Tree
        SkillNode("spd_1", "Haste Step", "+10% Cardio efficiency", "Speed", "+10% Speed gain", 1, 1),
        SkillNode("spd_2", "Lightning Reflex", "+5 Speed Stat points", "Speed", "+5 Max Speed", 1, 5),
        SkillNode("spd_3", "Shadow Dash", "Unlocks Wind sprints tracking", "Speed", "+5% Workout XP bonus", 1, 10),

        // Endurance Tree
        SkillNode("end_1", "Oxygen Reserves", "-15% fatigue rating", "Endurance", "+10% Endurance gain", 1, 1),
        SkillNode("end_2", "Unstoppable Engine", "+5 Endurance Stat points", "Endurance", "+5 Max Endurance", 1, 5),
        SkillNode("end_3", "Colossus Armor", "+20% rep capacity limits", "Endurance", "Raid Boss survival 2x", 1, 10),

        // Vitality Tree
        SkillNode("vit_1", "Hydra Cell", "+10% XP on Water targets", "Vitality", "Double Water rewards", 1, 1),
        SkillNode("vit_2", "Immune Barrier", "+5 Vitality Stat points", "Vitality", "+5 Max Vitality", 1, 5),
        SkillNode("vit_3", "Blood Rebirth", "Recover stat locks on reset", "Vitality", "+15% passive XP increase", 1, 10),

        // Monarch Tree
        SkillNode("mon_1", "Monarch Command", "+15% Glory gain in guild activities", "Monarch", "+15% Glory", 1, 25),
        SkillNode("mon_2", "Crimson Grip", "Double contribution to raids", "Monarch", "+100% Boss Damage", 1, 35),

        // Immortal Tree
        SkillNode("imm_1", "Eternal Spark", "Immunity to active Guild Decay", "Immortal", "Decay Shield", 1, 50),
        SkillNode("imm_2", "Apex God", "Unlock animated character background", "Immortal", "Full visual halo", 1, 75)
    )

    // Prepopulated Nutrition Database
    val nutritionDatabase = listOf(
        // Dairy
        FoodTemplate("Paneer", "Dairy", "100g", 265, 18, 4, 20),
        FoodTemplate("Milk", "Dairy", "250ml", 150, 8, 12, 8),
        FoodTemplate("Curd", "Dairy", "100g", 60, 3, 4, 4),
        FoodTemplate("Greek Yogurt", "Dairy", "100g", 100, 10, 4, 5),
        
        // Eggs
        FoodTemplate("Egg", "Eggs", "1 piece", 75, 6, 1, 5),
        FoodTemplate("Egg White", "Eggs", "1 piece", 17, 4, 0, 0),
        
        // Protein Sources
        FoodTemplate("Soyabean", "Protein Sources", "100g", 432, 36, 30, 20),
        FoodTemplate("Soya Chunks", "Protein Sources", "100g", 345, 52, 33, 1),
        FoodTemplate("Tofu", "Protein Sources", "100g", 144, 15, 3, 8),
        FoodTemplate("Chana", "Protein Sources", "100g", 364, 19, 61, 6),
        FoodTemplate("Rajma", "Protein Sources", "100g", 346, 24, 60, 1),
        FoodTemplate("Moong Dal", "Protein Sources", "100g", 348, 24, 60, 1),
        FoodTemplate("Masoor Dal", "Protein Sources", "100g", 343, 25, 60, 1),
        FoodTemplate("Cooked Dal", "Protein Sources", "100g", 116, 9, 20, 0),
        
        // Carbs
        FoodTemplate("Rice", "Carbs", "100g", 130, 3, 28, 0),
        FoodTemplate("Brown Rice", "Carbs", "100g", 111, 3, 23, 1),
        FoodTemplate("Roti", "Carbs", "1 piece", 85, 3, 18, 0),
        FoodTemplate("Oats", "Carbs", "100g", 389, 17, 66, 7),
        FoodTemplate("Poha", "Carbs", "100g", 110, 2, 25, 0),
        FoodTemplate("Upma", "Carbs", "100g", 132, 4, 27, 1),
        FoodTemplate("Potato", "Carbs", "100g", 87, 2, 20, 0),
        FoodTemplate("Sweet Potato", "Carbs", "100g", 86, 2, 20, 0),
        
        // Healthy Fats
        FoodTemplate("Peanuts", "Healthy Fats", "100g", 567, 26, 16, 49),
        FoodTemplate("Peanut Butter", "Healthy Fats", "1 tbsp", 94, 4, 3, 8),
        FoodTemplate("Almonds", "Healthy Fats", "100g", 579, 21, 22, 49),
        FoodTemplate("Cashews", "Healthy Fats", "100g", 553, 18, 30, 44),
        FoodTemplate("Walnuts", "Healthy Fats", "100g", 654, 15, 14, 65),
        
        // Fruits
        FoodTemplate("Banana", "Fruits", "1 piece", 105, 1, 27, 0),
        FoodTemplate("Apple", "Fruits", "1 piece", 95, 0, 25, 0),
        FoodTemplate("Orange", "Fruits", "1 piece", 62, 1, 15, 0),
        FoodTemplate("Mango", "Fruits", "1 piece", 150, 1, 35, 0),
        FoodTemplate("Papaya", "Fruits", "100g", 43, 0, 11, 0),
        FoodTemplate("Guava", "Fruits", "1 piece", 38, 1, 9, 0),
        FoodTemplate("Watermelon", "Fruits", "100g", 30, 1, 8, 0),
        
        // Vegetables
        FoodTemplate("Broccoli", "Vegetables", "100g", 34, 3, 7, 0),
        FoodTemplate("Spinach", "Vegetables", "100g", 23, 3, 4, 0),
        FoodTemplate("Carrot", "Vegetables", "100g", 41, 1, 10, 0),
        FoodTemplate("Cucumber", "Vegetables", "100g", 15, 1, 4, 0),
        FoodTemplate("Tomato", "Vegetables", "100g", 18, 1, 4, 0)
    )

    // Prepopulated Boss Names
    val bossList = listOf("Iron Dragon", "Shadow Monarch", "Titan Beast")
}
