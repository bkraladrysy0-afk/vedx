package com.videx.app.data.model

enum class PlanTier {
    FREE,
    PREMIUM
}

enum class AspectRatioOption(
    val code: String,
    val labelAr: String,
    val baseWidth720: Int,
    val baseHeight720: Int,
    val baseWidth1080: Int,
    val baseHeight1080: Int
) {
    PORTRAIT(
        code = "9:16",
        labelAr = "عمودي 9:16",
        baseWidth720 = 720,
        baseHeight720 = 1280,
        baseWidth1080 = 1080,
        baseHeight1080 = 1920
    ),
    LANDSCAPE(
        code = "16:9",
        labelAr = "أفقي 16:9",
        baseWidth720 = 1280,
        baseHeight720 = 720,
        baseWidth1080 = 1920,
        baseHeight1080 = 1080
    );

    companion object {
        fun fromCode(code: String): AspectRatioOption =
            entries.firstOrNull { it.code == code } ?: LANDSCAPE
    }
}

enum class ResolutionOption(val code: String, val labelAr: String, val isPremiumOnly: Boolean) {
    HD_720P("720p", "قياسية 720p", false),
    FHD_1080P("1080p", "عالية 1080p", true);

    companion object {
        fun fromCode(code: String): ResolutionOption =
            entries.firstOrNull { it.code == code } ?: HD_720P
    }
}

enum class ProjectStatus {
    QUEUED,
    ANALYZING,
    GENERATING,
    STITCHING,
    PREPARING,
    COMPLETED,
    FAILED
}

enum class GenerationStage(val labelAr: String) {
    ANALYZING("جارٍ تحليل القصة..."),
    GENERATING("جارٍ إنشاء الفيديو..."),
    STITCHING("جارٍ دمج المشاهد..."),
    PREPARING("جارٍ تجهيز التحميل..."),
    COMPLETED("تم تجهيز الفيديو بنجاح"),
    FAILED("تعذّر إكمال الإنشاء، يمكنك المحاولة مجدداً")
}

data class AccountState(
    val isLoggedIn: Boolean = false,
    val phoneE164: String = "",
    val phoneLocal9: String = "",
    val isPremium: Boolean = false,
    val activatedCodeHash: String = "",
    val activatedAtMillis: Long = 0L,
    val smsScanAttempted: Boolean = false,
    val lastSyncStatus: String = ""
) {
    val tier: PlanTier
        get() = if (isPremium) PlanTier.PREMIUM else PlanTier.FREE
}

data class StoryBible(
    val characters: String,
    val wardrobe: String,
    val visualFeatures: String,
    val lighting: String,
    val setting: String,
    val colorPaletteHex: String,
    val accentHex: String
)

data class SceneSpec(
    val index: Int,
    val totalScenes: Int,
    val durationSec: Int = 10,
    val titleAr: String,
    val narrativePrompt: String,
    val cameraMovement: String,
    val continuityDirective: String
)

data class DurationOption(
    val seconds: Int,
    val labelAr: String,
    val isPremiumOnly: Boolean
) {
    val clipCount: Int get() = seconds / 10
}

object VidexPlans {
    const val CLIP_DURATION_SECONDS = 10

    val ALL_DURATIONS = listOf(
        DurationOption(20, "20 ثانية", false),
        DurationOption(30, "30 ثانية", false),
        DurationOption(60, "دقيقة (60ث)", true),
        DurationOption(90, "دقيقة ونصف", true),
        DurationOption(120, "دقيقتان (120ث)", true)
    )
}
