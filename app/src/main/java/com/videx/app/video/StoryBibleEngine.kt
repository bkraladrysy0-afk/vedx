package com.videx.app.video

import com.videx.app.data.model.SceneSpec
import com.videx.app.data.model.StoryBible
import org.json.JSONArray
import org.json.JSONObject

object StoryBibleEngine {

    fun buildStoryBible(prompt: String): StoryBible {
        val lower = prompt.lowercase()
        return when {
            lower.contains("بحر") || lower.contains("سقطرى") || lower.contains("شاطئ") || lower.contains("sea") -> {
                StoryBible(
                    characters = "بطل شاب بملامح شرق أوسطية ثابتة وشعر داكن قصير وحقيبة ظهر صغيرة",
                    wardrobe = "قميص كتاني فاتح مع سترة بحرية داكنة وساعة جلدية",
                    visualFeatures = "ملامح وجه ثابتة، عيون داكنة، إضاءة شمسية ناعمة على الوجه",
                    lighting = "إضاءة ذهبية ساحلية تنعكس على المياه الفيروزية مع عمق ميدان سينمائي",
                    setting = "ساحل فيروزي صخري وأشجار دم الأخوين تحت سماء صافية",
                    colorPaletteHex = "#0B2E3D",
                    accentHex = "#00E5FF"
                )
            }
            lower.contains("ليل") || lower.contains("مستقبل") || lower.contains("مدينة") || lower.contains("مطر") || lower.contains("cyber") -> {
                StoryBible(
                    characters = "شخصية رئيسية بملامح حادة ثابتة ومعطف طويل عازل للمطر",
                    wardrobe = "معطف رمادي داكن بياقة مرتفعة وحزام ضوئي خافت سماوي",
                    visualFeatures = "ملامح وجه متناسقة في كل لقطة دون تغيّر مع انعكاسات نيون هادئة",
                    lighting = "أضواء نيون سماوية وعنبرية على أسفلت مبلل بالمطر وضباب خفيف",
                    setting = "مدينة مستقبلية أنيقة بأبراج زجاجية مضيئة ليلاً",
                    colorPaletteHex = "#0D1526",
                    accentHex = "#00E5FF"
                )
            }
            lower.contains("صحراء") || lower.contains("رمال") || lower.contains("قافلة") || lower.contains("desert") -> {
                StoryBible(
                    characters = "رحّالة عربي بملامح أصيلة ثابتة ووشاح رملي خفيف على الكتف",
                    wardrobe = "ثوب سفر بلون رملي دافئ وعباءة خفيفة بنية",
                    visualFeatures = "نفس الملامح والملابس في جميع اللقطات من البداية للنهاية",
                    lighting = "غروب صحراوي دافئ بظلال طويلة وتدرجات ذهبية",
                    setting = "كثبان رملية ممتدة تحت سماء عنبرية متدرجة إلى البنفسجي الداكن",
                    colorPaletteHex = "#2A1810",
                    accentHex = "#FFB020"
                )
            }
            else -> {
                StoryBible(
                    characters = "الشخصية الرئيسية من القصة بملامح وجه ثابتة ومتناسقة في كل مشهد",
                    wardrobe = "ملابس سفر سينمائية أنيقة بألوان داكنة متناسقة وتفاصيل دقيقة",
                    visualFeatures = "ثبات كامل في ملامح الوجه، لون العينين، تسريحة الشعر، وتفاصيل الملابس",
                    lighting = "إضاءة سينمائية طبيعية وقت الغروب مع تباين ناعم وهالة ضوئية دافئة",
                    setting = "مشهد بانورامي فوق مدرجات جبلية وضباب خفيف في الأفق",
                    colorPaletteHex = "#121C2D",
                    accentHex = "#FFB020"
                )
            }
        }
    }

    fun toJson(bible: StoryBible): String {
        return JSONObject().apply {
            put("characters", bible.characters)
            put("wardrobe", bible.wardrobe)
            put("visualFeatures", bible.visualFeatures)
            put("lighting", bible.lighting)
            put("setting", bible.setting)
            put("colorPaletteHex", bible.colorPaletteHex)
            put("accentHex", bible.accentHex)
        }.toString()
    }

    fun fromJson(json: String): StoryBible {
        return runCatching {
            val obj = JSONObject(json)
            StoryBible(
                characters = obj.optString("characters", "الشخصية الرئيسية ثابتة الملامح"),
                wardrobe = obj.optString("wardrobe", "ملابس سينمائية موحدة"),
                visualFeatures = obj.optString("visualFeatures", "ملامح ثابتة متسقة"),
                lighting = obj.optString("lighting", "إضاءة سينمائية دافئة"),
                setting = obj.optString("setting", "بيئة سينمائية متصلة"),
                colorPaletteHex = obj.optString("colorPaletteHex", "#121C2D"),
                accentHex = obj.optString("accentHex", "#00E5FF")
            )
        }.getOrElse {
            buildStoryBible("")
        }
    }

    fun splitIntoScenes(prompt: String, totalScenes: Int, bible: StoryBible): List<SceneSpec> {
        val count = totalScenes.coerceIn(1, 12)
        val cleanPrompt = prompt.trim().ifBlank { "رحلة سينمائية ملهمة عند الغروب" }
        val storyArc = listOf(
            "المشهد الافتتاحي" to "لقطة واسعة تأسيسية تُظهر المكان والشخصية الرئيسية بهدوء",
            "بداية الحركة" to "اقتراب الكاميرا بسلاسة مع تتبع حركة الشخصية في المشهد",
            "تفاصيل الشعور" to "لقطة متوسطة تبرز تعابير الوجه وثبات الملابس تحت الإضاءة",
            "تصاعد القصة" to "حركة جانبية بانورامية تكشف عنصر التشويق الجديد",
            "لحظة التأمل" to "توقف قصير مع تدرج ضوئي سينمائي في الخلفية",
            "الذروة البصرية" to "زاوية منخفضة درامية تبرز عظمة المشهد وترابط الحدث",
            "استمرار الرحلة" to "لقطة تتبع خلفية تنقل المشاهد بسلاسة إلى أفق جديد",
            "عمق المكان" to "عدسة واسعة تُظهر تناغم الظل والنور مع ثبات الهوية",
            "تحول الإضاءة" to "انسياب الإضاءة نحو المساء بألوان دافئة متسقة",
            "اقتراب الخاتمة" to "تباطؤ إيقاع الكاميرا نحو لحظة سكينة سينمائية",
            "الإشارة الأخيرة" to "إطار متوازن يجمع الشخصية بأفق القصة الممتد",
            "اللقطة الختامية" to "ابتعاد تدريجي للكاميرا ينهي القصة بتناغم بصري كامل"
        )
        val cameras = listOf(
            "تقدم بطيء للأمام (Dolly In)",
            "تتبع جانبي سلس (Tracking Shot)",
            "تحليق هادئ علوي (Crane Glide)",
            "انزياح أفقي بطيء (Slow Pan)",
            "اقتراب ناعم (Push In)",
            "ابتعاد بانورامي (Pull Back)"
        )

        return (0 until count).map { idx ->
            val (title, beatDesc) = storyArc[idx % storyArc.size]
            val camera = cameras[idx % cameras.size]
            val continuity = if (idx == 0) {
                "مرجع البداية: إنشاء الهوية البصرية الثابتة وفق Story Bible."
            } else {
                "استمرارية إلزامية من آخر إطار في المشهد ${idx}: ثبّت الملامح (${bible.visualFeatures})، " +
                    "الملابس (${bible.wardrobe})، والإضاءة (${bible.lighting})."
            }
            SceneSpec(
                index = idx,
                totalScenes = count,
                durationSec = 10,
                titleAr = "$title (${idx + 1}/$count)",
                narrativePrompt = "$cleanPrompt — $beatDesc. [Story Bible: ${bible.characters} | ${bible.wardrobe} | ${bible.setting}]",
                cameraMovement = camera,
                continuityDirective = continuity
            )
        }
    }

    fun scenesSummaryJson(scenes: List<SceneSpec>): String {
        val arr = JSONArray()
        scenes.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("index", s.index)
                    put("titleAr", s.titleAr)
                    put("cameraMovement", s.cameraMovement)
                    put("continuityDirective", s.continuityDirective)
                }
            )
        }
        return arr.toString()
    }
}
