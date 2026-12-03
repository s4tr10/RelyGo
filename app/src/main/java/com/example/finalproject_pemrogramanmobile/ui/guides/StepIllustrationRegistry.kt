package com.example.finalproject_pemrogramanmobile.ui.guides

import androidx.annotation.DrawableRes
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId

/** Exhaustive mapping of all 47 RelyGo editorial WebP step illustrations. */
object StepIllustrationRegistry {

    @DrawableRes
    fun drawableResFor(visualId: StepVisualId): Int = when (visualId) {
        StepVisualId.TIE_1_DRAPE -> R.drawable.step_tie_1_drape
        StepVisualId.TIE_2_CROSS -> R.drawable.step_tie_2_cross
        StepVisualId.TIE_3_FRONT_LOOP -> R.drawable.step_tie_3_front_loop
        StepVisualId.TIE_4_TUCK_SLIDE -> R.drawable.step_tie_4_tuck_slide
        StepVisualId.BUTTON_1_THREAD_KNOT -> R.drawable.step_button_1_thread_knot
        StepVisualId.BUTTON_2_ANCHOR_UNDER -> R.drawable.step_button_2_anchor_under
        StepVisualId.BUTTON_3_CROSS_STITCH -> R.drawable.step_button_3_cross_stitch
        StepVisualId.BUTTON_4_WRAP_SHANK -> R.drawable.step_button_4_wrap_shank
        StepVisualId.IRON_1_COLLAR -> R.drawable.step_iron_1_collar
        StepVisualId.IRON_2_CUFFS_SLEEVES -> R.drawable.step_iron_2_cuffs_sleeves
        StepVisualId.IRON_3_BACK_FRONT -> R.drawable.step_iron_3_back_front
        StepVisualId.IRON_4_HANG_UNPLUG -> R.drawable.step_iron_4_hang_unplug
        StepVisualId.LAUNDRY_1_SORT_PILES -> R.drawable.step_laundry_1_sort_piles
        StepVisualId.LAUNDRY_2_CARE_TAGS -> R.drawable.step_laundry_2_care_tags
        StepVisualId.LAUNDRY_3_DRUM_CAP -> R.drawable.step_laundry_3_drum_cap
        StepVisualId.LAUNDRY_4_SHAKE_HANG -> R.drawable.step_laundry_4_shake_hang
        StepVisualId.SHELF_1_MARK_FIRST -> R.drawable.step_shelf_1_mark_first
        StepVisualId.SHELF_2_WALL_SCAN -> R.drawable.step_shelf_2_wall_scan
        StepVisualId.SHELF_3_SPIRIT_LEVEL -> R.drawable.step_shelf_3_spirit_level
        StepVisualId.SHELF_4_ANCHOR_TIGHTEN -> R.drawable.step_shelf_4_anchor_tighten
        StepVisualId.FAUCET_1_VALVE_BUCKET -> R.drawable.step_faucet_1_valve_bucket
        StepVisualId.FAUCET_2_CLEAR_TRAP -> R.drawable.step_faucet_2_clear_trap
        StepVisualId.FAUCET_3_SWAP_WASHER -> R.drawable.step_faucet_3_swap_washer
        StepVisualId.FAUCET_4_DRY_CHECK -> R.drawable.step_faucet_4_dry_check
        StepVisualId.POWER_1_LIGHT_SHOES -> R.drawable.step_power_1_light_shoes
        StepVisualId.POWER_2_UNPLUG_HEAVY -> R.drawable.step_power_2_unplug_heavy
        StepVisualId.POWER_3_RESET_MCB -> R.drawable.step_power_3_reset_mcb
        StepVisualId.POWER_4_CHANGE_BULB -> R.drawable.step_power_4_change_bulb
        StepVisualId.KNOT_1_SQUARE -> R.drawable.step_knot_1_square
        StepVisualId.KNOT_2_CLOVE_HITCH -> R.drawable.step_knot_2_clove_hitch
        StepVisualId.KNOT_3_BOWLINE -> R.drawable.step_knot_3_bowline
        StepVisualId.TIRE_1_SLOPE_PARK -> R.drawable.step_tire_1_slope_park
        StepVisualId.TIRE_2_LOOSEN_LUGS -> R.drawable.step_tire_2_loosen_lugs
        StepVisualId.TIRE_3_JACK_PINCH -> R.drawable.step_tire_3_jack_pinch
        StepVisualId.TIRE_4_STAR_PATTERN -> R.drawable.step_tire_4_star_pattern
        StepVisualId.TIRE_5_LOWER_TIGHTEN -> R.drawable.step_tire_5_lower_tighten
        StepVisualId.JUMP_1_POSITION_CARS -> R.drawable.step_jump_1_position_cars
        StepVisualId.JUMP_2_RED_POSITIVE -> R.drawable.step_jump_2_red_positive
        StepVisualId.JUMP_3_BLACK_GROUND -> R.drawable.step_jump_3_black_ground
        StepVisualId.JUMP_4_REVERSE_REMOVE -> R.drawable.step_jump_4_reverse_remove
        StepVisualId.OIL_1_DIPSTICK -> R.drawable.step_oil_1_dipstick
        StepVisualId.OIL_2_IDLE_SOUND -> R.drawable.step_oil_2_idle_sound
        StepVisualId.OIL_3_TIRE_PSI -> R.drawable.step_oil_3_tire_psi
        StepVisualId.FIRSTAID_1_PRESS_RINSE -> R.drawable.step_firstaid_1_press_rinse
        StepVisualId.FIRSTAID_2_COVER_CLEAN -> R.drawable.step_firstaid_2_cover_clean
        StepVisualId.FIRSTAID_3_COOL_BURN -> R.drawable.step_firstaid_3_cool_burn
        StepVisualId.FIRSTAID_4_PROTECT_BLISTER -> R.drawable.step_firstaid_4_protect_blister
    }

    @DrawableRes
    fun drawableResForOrNull(visualId: StepVisualId): Int? = drawableResFor(visualId)
}
