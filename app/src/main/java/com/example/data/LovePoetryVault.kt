package com.example.data

import android.content.Context
import java.util.Calendar
import java.util.Locale

data class LovePoem(
    val id: Int,
    val title: String,
    val body: String,
    val mood: String
) {
    val charCount: Int get() = body.length
}

object LovePoetryVault {

    private const val PREFS_NAME = "kenechukwu_poetry_prefs"
    private const val KEY_FAVORITES = "favorite_poem_ids"
    private const val MILLIS_PER_DAY = 86_400_000L

    /**
     * Curated anthology of original short love poems (each <= 200 characters),
     * automatically rotating every 24 hours.
     */
    val poems: List<LovePoem> = listOf(
        LovePoem(
            1,
            "Golden Wall",
            "You stand where the warm sun rests,\nturning an ordinary afternoon\ninto the softest memory I own.\nEvery color learns how to glow\nthe moment you smile, Mara.",
            "Warmth"
        ),
        LovePoem(
            2,
            "Quiet Return",
            "Out of all the places the wind could blow,\nmy heart keeps folding its wings beside you.\nNot because you ask it to stay,\nbut because with you, it is finally home.",
            "Home"
        ),
        LovePoem(
            3,
            "Mid-Laugh",
            "If I could bottle one sound forever,\nit would be the laugh you forget to hide—\nbright enough to steady a heavy day,\nwarm enough to keep winter outside.",
            "Joy"
        ),
        LovePoem(
            4,
            "Unrushed Grace",
            "You never try to outshine the room;\nyou simply arrive like morning tea—\ngentle, familiar, quietly golden—\nand suddenly everything feels right.",
            "Grace"
        ),
        LovePoem(
            5,
            "Royal Blue Note",
            "Even the sky borrows your confidence\nwhen you step out draped in blue.\nStill, the rarest shade you wear\nis the kindness you carry without trying.",
            "Admiration"
        ),
        LovePoem(
            6,
            "Small Eternity",
            "Love is rarely thunder or fireworks.\nMost days it is a saved photograph,\na late reply that makes me grin,\nand knowing your name lives softly in mine.",
            "Devotion"
        ),
        LovePoem(
            7,
            "Over Your Shoulder",
            "You look back once on sunlit steps\nand leave me breathless without a word.\nSome moments are meant for museums;\nI am grateful to keep them in my heart.",
            "Wonder"
        ),
        LovePoem(
            8,
            "Softest Light",
            "Before you, silence felt empty.\nNow it feels like eyes gently closed,\ntwo steady breaths in golden dusk,\nand peace that never asks for noise.",
            "Serenity"
        ),
        LovePoem(
            9,
            "Terracotta Heart",
            "Like fired clay warmed by afternoon sun,\nwhat I feel for you holds steady and deep—\nnever fragile, never fleeting,\nshaped patiently to last every season.",
            "Endurance"
        ),
        LovePoem(
            10,
            "Blooming Hue",
            "You wear color like a promise\nthat life is meant to be celebrated.\nWherever your footsteps wander,\nsomething lovely remembers how to bloom.",
            "Radiance"
        ),
        LovePoem(
            11,
            "Every Tomorrow",
            "I do not ask for perfect roads\nor skies without a trace of cloud.\nOnly that each tomorrow begins\nwith your voice somewhere near my morning.",
            "Promise"
        ),
        LovePoem(
            12,
            "Doorway Frame",
            "A threshold, a shadow, a quiet grin—\nthat is all it takes to make art.\nYou turn passing seconds into keepsakes\nwithout ever reaching for the spotlight.",
            "Elegance"
        ),
        LovePoem(
            13,
            "Keeper of Calm",
            "When the world talks too loudly,\nyour name lowers the volume at once.\nYou are the pause between rushed hours,\nthe gentle hand that grounds my mind.",
            "Calm"
        ),
        LovePoem(
            14,
            "Star-Kissed Denim",
            "No gala gown could rival you\non a simple weekend walk.\nYour ease is the finest fashion;\nyour honesty, the brightest jewel.",
            "Charm"
        ),
        LovePoem(
            15,
            "Letters in Light",
            "I built a gallery of tiny lights\nbecause one life feels too small\nto hold how often I am thankful\nfor the wonder of loving you.",
            "Gratitude"
        ),
        LovePoem(
            16,
            "Weekend Weather",
            "You feel like Saturday morning air\nslipping through half-open curtains—\nunhurried, warm, deeply alive,\nand impossible to take for granted.",
            "Tenderness"
        ),
        LovePoem(
            17,
            "Two Satin Ribbons",
            "Even on your simplest days,\nwith laughter tucked in your hair,\nyou carry a sweetness no filter\ncould ever invent or improve.",
            "Sweetness"
        ),
        LovePoem(
            18,
            "What Stays",
            "Trends fade and calendars turn page,\nrooms rearrange and seasons drift.\nStill, the warmth you bring to my life\nnever loses a single degree.",
            "Constancy"
        ),
        LovePoem(
            19,
            "Still Water",
            "You love without making it loud,\nyet I hear it in every small care.\nLike a river smoothing stone,\nyour gentleness changes everything.",
            "Depth"
        ),
        LovePoem(
            20,
            "Borrowed Sun",
            "The sun sets late in admiration\nwhenever you step into the yard.\nEven dusk wants one more minute\nto linger near your smile.",
            "Glow"
        ),
        LovePoem(
            21,
            "My Favorite Frame",
            "Twelve pictures could never finish\nthe story written in your eyes.\nEach one is simply a bookmark\nin a book I plan to read forever.",
            "Forever"
        ),
        LovePoem(
            22,
            "First Thought",
            "Before coffee, before the news,\nbefore the rush claims the day,\nyou are the quiet gratitude\nthat greets me when I wake.",
            "Morning"
        ),
        LovePoem(
            23,
            "Safe Harbor",
            "If courage ever thins at night,\nremember how brightly you are held.\nIn every storm and every calm,\nmy love stands steady by your side.",
            "Safety"
        ),
        LovePoem(
            24,
            "Simple Poetry",
            "I tried to borrow grander words\nto describe the grace of your heart.\nThen I realized plain truth wins:\nyou are my favorite blessing.",
            "Honesty"
        ),
        LovePoem(
            25,
            "Dusk Promise",
            "When daylight folds into amber\nand city lights begin to blink,\nI look forward to one simple thing:\nsharing the end of the day with you.",
            "Evening"
        ),
        LovePoem(
            26,
            "Kindred Rhythm",
            "We move at a music all our own—\nhalf laughter, half quiet understanding.\nNo crowd has to hear the melody\nfor it to fill our entire world.",
            "Harmony"
        ),
        LovePoem(
            27,
            "True Compass",
            "Maps point north with stubborn lines,\nyet mine learned a warmer way.\nNo matter how far a day stretches,\nmy thoughts always face toward Mara.",
            "Longing"
        ),
        LovePoem(
            28,
            "Open Hand",
            "Real love never closes a fist;\nit leaves a window wide to the breeze.\nThank you for making space to grow\nand still choosing to stay near.",
            "Trust"
        ),
        LovePoem(
            29,
            "Unfiltered Beauty",
            "Adjust the warmth or dim the shade—\nnot one preset alters the truth.\nYour beauty begins in your spirit\nand shines effortlessly outward.",
            "Truth"
        ),
        LovePoem(
            30,
            "Quiet Celebration",
            "You deserve flowers on ordinary Tuesdays,\npraise when no trophy is handed out,\nand a love that celebrates who you are\nlong after the party lights dim.",
            "Celebration"
        ),
        LovePoem(
            31,
            "Soft Anchor",
            "Some souls pass like hurried sparks;\nyours stays like hearth-fire at night.\nSteady, faithful, deeply warm,\nturning every dark hour gentle.",
            "Faithful"
        ),
        LovePoem(
            32,
            "Always Yours",
            "Every twenty-four hours brings new verse,\nyet the core line stays unchanged:\namong every story under the sun,\nmy favorite will always be us.",
            "Timeless"
        )
    )

    fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply { timeInMillis = nowMillis }.let { cal ->
            val localOffset = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
            (nowMillis + localOffset) / MILLIS_PER_DAY
        }

    fun poemForEpochDay(epochDay: Long): LovePoem {
        val idx = ((epochDay % poems.size) + poems.size) % poems.size
        return poems[idx.toInt()]
    }

    fun todayPoem(nowMillis: Long = System.currentTimeMillis()): LovePoem =
        poemForEpochDay(currentEpochDay(nowMillis))

    fun recentEditions(count: Int = 6, nowMillis: Long = System.currentTimeMillis()): List<Pair<Long, LovePoem>> {
        val today = currentEpochDay(nowMillis)
        return (0 until count).map { offset ->
            val day = today - offset
            offset.toLong() to poemForEpochDay(day)
        }
    }

    /**
     * Milliseconds remaining until local midnight (next 24-hour reload).
     */
    fun millisUntilNextReload(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (cal.timeInMillis - nowMillis).coerceAtLeast(1_000L)
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.getDefault(), "%02dh %02dm %02ds", hours, minutes, seconds)
    }

    fun loadFavoriteIds(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITES, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            .orEmpty()
    }

    fun toggleFavoriteId(context: Context, poemId: Int): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = loadFavoriteIds(context).toMutableSet()
        if (!updated.add(poemId)) updated.remove(poemId)
        prefs.edit().putStringSet(KEY_FAVORITES, updated.map { it.toString() }.toSet()).apply()
        return updated
    }
}
