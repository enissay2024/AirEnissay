package com.airenissay.gesture.data.local.db

import com.airenissay.gesture.domain.model.AndroidAction
import com.airenissay.gesture.domain.model.GestureProfile
import com.airenissay.gesture.domain.model.GestureRule
import com.airenissay.gesture.domain.model.GestureTriggerType
import com.airenissay.gesture.domain.model.MovementDirection
import com.airenissay.gesture.domain.model.ProfileType

object DefaultSeedData {

    fun defaultProfiles(): List<GestureProfile> = listOf(
        GestureProfile(
            id = "profile_general",
            name = "General",
            nameAr = "عام",
            type = ProfileType.GENERAL,
            isActive = true
        ),
        GestureProfile(
            id = "profile_media",
            name = "Media",
            nameAr = "الوسائط",
            type = ProfileType.MEDIA,
            isActive = false
        ),
        GestureProfile(
            id = "profile_browsing",
            name = "Browsing",
            nameAr = "التصفح",
            type = ProfileType.BROWSING,
            isActive = false
        ),
        GestureProfile(
            id = "profile_custom",
            name = "Custom",
            nameAr = "مخصص",
            type = ProfileType.CUSTOM,
            isActive = false
        )
    )

    fun defaultRules(): List<GestureRule> = listOf(
        // GENERAL PROFILE
        GestureRule(
            id = "gen_left_click",
            profileId = "profile_general",
            name = "Thumb + Index Pinch (Left Click)",
            nameAr = "قرصة الإبهام والسبابة (نقر أيسر)",
            triggerType = GestureTriggerType.PINCH_THUMB_INDEX,
            activationDurationMs = 80L,
            action = AndroidAction.LEFT_CLICK,
            isDefault = true,
            cooldownMs = 300L
        ),
        GestureRule(
            id = "gen_right_click",
            profileId = "profile_general",
            name = "Thumb + Middle Pinch (Right Click)",
            nameAr = "قرصة الإبهام والوسطى (نقر أيمن)",
            triggerType = GestureTriggerType.PINCH_THUMB_MIDDLE,
            activationDurationMs = 100L,
            action = AndroidAction.RIGHT_CLICK,
            isDefault = true,
            cooldownMs = 450L
        ),
        GestureRule(
            id = "gen_double_click",
            profileId = "profile_general",
            name = "Double Pinch (Double Click)",
            nameAr = "قرصتان سريعتان (نقر مزدوج)",
            triggerType = GestureTriggerType.DOUBLE_PINCH,
            activationDurationMs = 80L,
            action = AndroidAction.DOUBLE_CLICK,
            isDefault = true,
            cooldownMs = 500L
        ),
        GestureRule(
            id = "gen_pinch_hold",
            profileId = "profile_general",
            name = "Pinch & Hold (Drag / Long Press)",
            nameAr = "قرص مع التثبيت (سحب / ضغط مطول)",
            triggerType = GestureTriggerType.PINCH_AND_HOLD,
            activationDurationMs = 450L,
            action = AndroidAction.DRAG_AND_DROP,
            isDefault = true,
            cooldownMs = 400L
        ),
        GestureRule(
            id = "gen_open_palm",
            profileId = "profile_general",
            name = "Open Palm (Home)",
            nameAr = "كف مفتوح (الرئيسية)",
            triggerType = GestureTriggerType.OPEN_PALM,
            activationDurationMs = 350L,
            action = AndroidAction.HOME,
            isDefault = true,
            cooldownMs = 900L
        ),
        GestureRule(
            id = "gen_closed_fist",
            profileId = "profile_general",
            name = "Closed Fist (Pause Control)",
            nameAr = "قبضة مغلقة (إيقاف مؤقت)",
            triggerType = GestureTriggerType.CLOSED_FIST,
            activationDurationMs = 450L,
            action = AndroidAction.PAUSE_CONTROL,
            isDefault = true,
            cooldownMs = 1200L
        ),
        GestureRule(
            id = "gen_scroll_up",
            profileId = "profile_general",
            name = "Hand Up (Scroll Up)",
            nameAr = "حركة اليد للأعلى (تمرير للأعلى)",
            triggerType = GestureTriggerType.SWIPE_UP,
            movementDirection = MovementDirection.UP,
            activationDurationMs = 100L,
            action = AndroidAction.SCROLL_UP,
            isDefault = true,
            cooldownMs = 450L
        ),
        GestureRule(
            id = "gen_scroll_down",
            profileId = "profile_general",
            name = "Hand Down (Scroll Down)",
            nameAr = "حركة اليد للأسفل (تمرير للأسفل)",
            triggerType = GestureTriggerType.SWIPE_DOWN,
            movementDirection = MovementDirection.DOWN,
            activationDurationMs = 100L,
            action = AndroidAction.SCROLL_DOWN,
            isDefault = true,
            cooldownMs = 450L
        ),
        GestureRule(
            id = "gen_scroll_left",
            profileId = "profile_general",
            name = "Hand Left (Scroll Left)",
            nameAr = "حركة اليد لليسار (تمرير لليسار)",
            triggerType = GestureTriggerType.SWIPE_LEFT,
            movementDirection = MovementDirection.LEFT,
            activationDurationMs = 100L,
            action = AndroidAction.SCROLL_LEFT,
            isDefault = true,
            cooldownMs = 450L
        ),
        GestureRule(
            id = "gen_scroll_right",
            profileId = "profile_general",
            name = "Hand Right (Scroll Right)",
            nameAr = "حركة اليد لليمين (تمرير لليمين)",
            triggerType = GestureTriggerType.SWIPE_RIGHT,
            movementDirection = MovementDirection.RIGHT,
            activationDurationMs = 100L,
            action = AndroidAction.SCROLL_RIGHT,
            isDefault = true,
            cooldownMs = 450L
        ),
        GestureRule(
            id = "gen_thumb_up",
            profileId = "profile_general",
            name = "Thumb Up (Back)",
            nameAr = "رفع الإبهام (رجوع)",
            triggerType = GestureTriggerType.THUMB_UP,
            activationDurationMs = 350L,
            action = AndroidAction.BACK,
            isDefault = true,
            cooldownMs = 800L
        ),

        // MEDIA PROFILE
        GestureRule(
            id = "med_play_pause",
            profileId = "profile_media",
            name = "Open Palm (Play / Pause)",
            nameAr = "كف مفتوح (تشغيل / إيقاف)",
            triggerType = GestureTriggerType.OPEN_PALM,
            activationDurationMs = 300L,
            action = AndroidAction.MEDIA_PLAY_PAUSE,
            isDefault = true,
            cooldownMs = 800L
        ),
        GestureRule(
            id = "med_next",
            profileId = "profile_media",
            name = "Hand Right (Next Track)",
            nameAr = "حركة لليمين (المقطع التالي)",
            triggerType = GestureTriggerType.SWIPE_RIGHT,
            movementDirection = MovementDirection.RIGHT,
            activationDurationMs = 100L,
            action = AndroidAction.MEDIA_NEXT,
            isDefault = true,
            cooldownMs = 700L
        ),
        GestureRule(
            id = "med_prev",
            profileId = "profile_media",
            name = "Hand Left (Previous Track)",
            nameAr = "حركة لليسار (المقطع السابق)",
            triggerType = GestureTriggerType.SWIPE_LEFT,
            movementDirection = MovementDirection.LEFT,
            activationDurationMs = 100L,
            action = AndroidAction.MEDIA_PREVIOUS,
            isDefault = true,
            cooldownMs = 700L
        ),
        GestureRule(
            id = "med_vol_up",
            profileId = "profile_media",
            name = "Hand Up (Volume Up)",
            nameAr = "حركة للأعلى (رفع الصوت)",
            triggerType = GestureTriggerType.SWIPE_UP,
            movementDirection = MovementDirection.UP,
            activationDurationMs = 100L,
            action = AndroidAction.VOLUME_UP,
            isDefault = true,
            cooldownMs = 400L
        ),
        GestureRule(
            id = "med_vol_down",
            profileId = "profile_media",
            name = "Hand Down (Volume Down)",
            nameAr = "حركة للأسفل (خفض الصوت)",
            triggerType = GestureTriggerType.SWIPE_DOWN,
            movementDirection = MovementDirection.DOWN,
            activationDurationMs = 100L,
            action = AndroidAction.VOLUME_DOWN,
            isDefault = true,
            cooldownMs = 400L
        ),
        GestureRule(
            id = "med_pause",
            profileId = "profile_media",
            name = "Closed Fist (Pause Control)",
            nameAr = "قبضة مغلقة (إيقاف مؤقت)",
            triggerType = GestureTriggerType.CLOSED_FIST,
            activationDurationMs = 450L,
            action = AndroidAction.PAUSE_CONTROL,
            isDefault = true,
            cooldownMs = 1200L
        ),
        GestureRule(
            id = "med_click",
            profileId = "profile_media",
            name = "Thumb + Index Pinch (Left Click)",
            nameAr = "قرصة الإبهام والسبابة (نقر أيسر)",
            triggerType = GestureTriggerType.PINCH_THUMB_INDEX,
            activationDurationMs = 80L,
            action = AndroidAction.LEFT_CLICK,
            isDefault = true,
            cooldownMs = 300L
        ),

        // BROWSING PROFILE
        GestureRule(
            id = "brw_click",
            profileId = "profile_browsing",
            name = "Thumb + Index Pinch (Left Click)",
            nameAr = "قرصة الإبهام والسبابة (نقر أيسر)",
            triggerType = GestureTriggerType.PINCH_THUMB_INDEX,
            activationDurationMs = 80L,
            action = AndroidAction.LEFT_CLICK,
            isDefault = true,
            cooldownMs = 300L
        ),
        GestureRule(
            id = "brw_double",
            profileId = "profile_browsing",
            name = "Double Pinch (Double Click)",
            nameAr = "قرصتان سريعتان (نقر مزدوج)",
            triggerType = GestureTriggerType.DOUBLE_PINCH,
            activationDurationMs = 80L,
            action = AndroidAction.DOUBLE_CLICK,
            isDefault = true,
            cooldownMs = 500L
        ),
        GestureRule(
            id = "brw_scroll_up",
            profileId = "profile_browsing",
            name = "Hand Up (Scroll Up)",
            nameAr = "حركة للأعلى (تمرير للأعلى)",
            triggerType = GestureTriggerType.SWIPE_UP,
            movementDirection = MovementDirection.UP,
            activationDurationMs = 100L,
            action = AndroidAction.SCROLL_UP,
            isDefault = true,
            cooldownMs = 400L
        ),
        GestureRule(
            id = "brw_scroll_down",
            profileId = "profile_browsing",
            name = "Hand Down (Scroll Down)",
            nameAr = "حركة للأسفل (تمرير للأسفل)",
            triggerType = GestureTriggerType.SWIPE_DOWN,
            movementDirection = MovementDirection.DOWN,
            activationDurationMs = 100L,
            action = AndroidAction.SCROLL_DOWN,
            isDefault = true,
            cooldownMs = 400L
        ),
        GestureRule(
            id = "brw_back",
            profileId = "profile_browsing",
            name = "Hand Left (Back)",
            nameAr = "حركة لليسار (رجوع)",
            triggerType = GestureTriggerType.SWIPE_LEFT,
            movementDirection = MovementDirection.LEFT,
            activationDurationMs = 100L,
            action = AndroidAction.BACK,
            isDefault = true,
            cooldownMs = 700L
        ),
        GestureRule(
            id = "brw_recents",
            profileId = "profile_browsing",
            name = "Hand Right (Recent Apps)",
            nameAr = "حركة لليمين (التطبيقات الأخيرة)",
            triggerType = GestureTriggerType.SWIPE_RIGHT,
            movementDirection = MovementDirection.RIGHT,
            activationDurationMs = 100L,
            action = AndroidAction.RECENTS,
            isDefault = true,
            cooldownMs = 700L
        ),
        GestureRule(
            id = "brw_pause",
            profileId = "profile_browsing",
            name = "Closed Fist (Pause Control)",
            nameAr = "قبضة مغلقة (إيقاف مؤقت)",
            triggerType = GestureTriggerType.CLOSED_FIST,
            activationDurationMs = 450L,
            action = AndroidAction.PAUSE_CONTROL,
            isDefault = true,
            cooldownMs = 1200L
        )
    )
}
