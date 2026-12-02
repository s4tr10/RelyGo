package com.example.finalproject_pemrogramanmobile.data.model

enum class StepVisualId {
    TIE_1_DRAPE,
    TIE_2_CROSS,
    TIE_3_FRONT_LOOP,
    TIE_4_TUCK_SLIDE,

    BUTTON_1_THREAD_KNOT,
    BUTTON_2_ANCHOR_UNDER,
    BUTTON_3_CROSS_STITCH,
    BUTTON_4_WRAP_SHANK,

    IRON_1_COLLAR,
    IRON_2_CUFFS_SLEEVES,
    IRON_3_BACK_FRONT,
    IRON_4_HANG_UNPLUG,

    LAUNDRY_1_SORT_PILES,
    LAUNDRY_2_CARE_TAGS,
    LAUNDRY_3_DRUM_CAP,
    LAUNDRY_4_SHAKE_HANG,

    SHELF_1_MARK_FIRST,
    SHELF_2_WALL_SCAN,
    SHELF_3_SPIRIT_LEVEL,
    SHELF_4_ANCHOR_TIGHTEN,

    FAUCET_1_VALVE_BUCKET,
    FAUCET_2_CLEAR_TRAP,
    FAUCET_3_SWAP_WASHER,
    FAUCET_4_DRY_CHECK,

    POWER_1_LIGHT_SHOES,
    POWER_2_UNPLUG_HEAVY,
    POWER_3_RESET_MCB,
    POWER_4_CHANGE_BULB,

    KNOT_1_SQUARE,
    KNOT_2_CLOVE_HITCH,
    KNOT_3_BOWLINE,

    TIRE_1_SLOPE_PARK,
    TIRE_2_LOOSEN_LUGS,
    TIRE_3_JACK_PINCH,
    TIRE_4_STAR_PATTERN,
    TIRE_5_LOWER_TIGHTEN,

    JUMP_1_POSITION_CARS,
    JUMP_2_RED_POSITIVE,
    JUMP_3_BLACK_GROUND,
    JUMP_4_REVERSE_REMOVE,

    OIL_1_DIPSTICK,
    OIL_2_IDLE_SOUND,
    OIL_3_TIRE_PSI,

    FIRSTAID_1_PRESS_RINSE,
    FIRSTAID_2_COVER_CLEAN,
    FIRSTAID_3_COOL_BURN,
    FIRSTAID_4_PROTECT_BLISTER
}

object StepVisualRegistry {

    fun resolveOrNull(guideId: String, stepNumber: Int): StepVisualId? = when (guideId) {
        "tie_necktie" -> when (stepNumber) {
            1 -> StepVisualId.TIE_1_DRAPE
            2 -> StepVisualId.TIE_2_CROSS
            3 -> StepVisualId.TIE_3_FRONT_LOOP
            4 -> StepVisualId.TIE_4_TUCK_SLIDE
            else -> null
        }
        "sew_button" -> when (stepNumber) {
            1 -> StepVisualId.BUTTON_1_THREAD_KNOT
            2 -> StepVisualId.BUTTON_2_ANCHOR_UNDER
            3 -> StepVisualId.BUTTON_3_CROSS_STITCH
            4 -> StepVisualId.BUTTON_4_WRAP_SHANK
            else -> null
        }
        "iron_shirt" -> when (stepNumber) {
            1 -> StepVisualId.IRON_1_COLLAR
            2 -> StepVisualId.IRON_2_CUFFS_SLEEVES
            3 -> StepVisualId.IRON_3_BACK_FRONT
            4 -> StepVisualId.IRON_4_HANG_UNPLUG
            else -> null
        }
        "do_laundry" -> when (stepNumber) {
            1 -> StepVisualId.LAUNDRY_1_SORT_PILES
            2 -> StepVisualId.LAUNDRY_2_CARE_TAGS
            3 -> StepVisualId.LAUNDRY_3_DRUM_CAP
            4 -> StepVisualId.LAUNDRY_4_SHAKE_HANG
            else -> null
        }
        "hang_shelf" -> when (stepNumber) {
            1 -> StepVisualId.SHELF_1_MARK_FIRST
            2 -> StepVisualId.SHELF_2_WALL_SCAN
            3 -> StepVisualId.SHELF_3_SPIRIT_LEVEL
            4 -> StepVisualId.SHELF_4_ANCHOR_TIGHTEN
            else -> null
        }
        "dripping_faucet" -> when (stepNumber) {
            1 -> StepVisualId.FAUCET_1_VALVE_BUCKET
            2 -> StepVisualId.FAUCET_2_CLEAR_TRAP
            3 -> StepVisualId.FAUCET_3_SWAP_WASHER
            4 -> StepVisualId.FAUCET_4_DRY_CHECK
            else -> null
        }
        "power_trips" -> when (stepNumber) {
            1 -> StepVisualId.POWER_1_LIGHT_SHOES
            2 -> StepVisualId.POWER_2_UNPLUG_HEAVY
            3 -> StepVisualId.POWER_3_RESET_MCB
            4 -> StepVisualId.POWER_4_CHANGE_BULB
            else -> null
        }
        "everyday_knots" -> when (stepNumber) {
            1 -> StepVisualId.KNOT_1_SQUARE
            2 -> StepVisualId.KNOT_2_CLOVE_HITCH
            3 -> StepVisualId.KNOT_3_BOWLINE
            else -> null
        }
        "flat_tire" -> when (stepNumber) {
            1 -> StepVisualId.TIRE_1_SLOPE_PARK
            2 -> StepVisualId.TIRE_2_LOOSEN_LUGS
            3 -> StepVisualId.TIRE_3_JACK_PINCH
            4 -> StepVisualId.TIRE_4_STAR_PATTERN
            5 -> StepVisualId.TIRE_5_LOWER_TIGHTEN
            else -> null
        }
        "jump_start" -> when (stepNumber) {
            1 -> StepVisualId.JUMP_1_POSITION_CARS
            2 -> StepVisualId.JUMP_2_RED_POSITIVE
            3 -> StepVisualId.JUMP_3_BLACK_GROUND
            4 -> StepVisualId.JUMP_4_REVERSE_REMOVE
            else -> null
        }
        "check_oil_tires" -> when (stepNumber) {
            1 -> StepVisualId.OIL_1_DIPSTICK
            2 -> StepVisualId.OIL_2_IDLE_SOUND
            3 -> StepVisualId.OIL_3_TIRE_PSI
            else -> null
        }
        "minor_first_aid" -> when (stepNumber) {
            1 -> StepVisualId.FIRSTAID_1_PRESS_RINSE
            2 -> StepVisualId.FIRSTAID_2_COVER_CLEAN
            3 -> StepVisualId.FIRSTAID_3_COOL_BURN
            4 -> StepVisualId.FIRSTAID_4_PROTECT_BLISTER
            else -> null
        }
        else -> null
    }

    fun resolve(guideId: String, stepNumber: Int): StepVisualId {
        return resolveOrNull(guideId, stepNumber) ?: StepVisualId.TIE_1_DRAPE
    }
}
