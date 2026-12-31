package com.example.data.local

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.ComicChapter
import com.example.data.model.ComicPage
import com.example.data.model.ComicSeries
import com.example.data.model.DataSourceType
import com.example.data.model.SeriesStatus

object SeedCatalog {
    const val COVER_CYBER = "cyber"
    const val COVER_MYTH = "myth"
    const val COVER_NOIR = "noir"
    const val COVER_HERO = "hero"

    @DrawableRes
    fun resolveCoverRes(key: String): Int = when (key) {
        COVER_CYBER -> R.drawable.img_cover_cyber
        COVER_MYTH -> R.drawable.img_cover_myth
        COVER_NOIR -> R.drawable.img_cover_noir
        COVER_HERO -> R.drawable.img_hero_showcase
        else -> R.drawable.img_cover_cyber
    }

    fun initialEntities(): List<ComicEntity> = listOf(
        ComicEntity(
            id = "redline-courier",
            title = "Redline Courier",
            creator = "T. Kurosawa & M. Okafor",
            genre = "Sci-Fi",
            status = SeriesStatus.LIVE_DROP.name,
            rating = 4.9f,
            synopsis = "When an orbital relay goes dark above Sector 9, a lone highway courier carries the last analog key across the salt flats before midnight lockdown.",
            totalChapters = 14,
            liveScheduleNote = "Live Premiere · Thu 21:00",
            coverKey = COVER_CYBER,
            remoteCoverUrl = null,
            isLiveFeatured = true,
            accentHex = 0xFFFF5A36,
            isFromRemote = false,
            updatedAtMillis = System.currentTimeMillis(),
        ),
        ComicEntity(
            id = "sky-serpent-chronicle",
            title = "Sky Serpent Chronicle",
            creator = "N. Al-Mansoor",
            genre = "Fantasy",
            status = SeriesStatus.LIVE_DROP.name,
            rating = 4.8f,
            synopsis = "Above the cloud terraces, lantern-keepers summon dormant storm dragons to mend a fractured sky bridge linking seven cliffside cities.",
            totalChapters = 18,
            liveScheduleNote = "Live Drop · Fri 20:00",
            coverKey = COVER_MYTH,
            remoteCoverUrl = null,
            isLiveFeatured = true,
            accentHex = 0xFF2CEAA3,
            isFromRemote = false,
            updatedAtMillis = System.currentTimeMillis(),
        ),
        ComicEntity(
            id = "amber-alley-noir",
            title = "Amber Alley",
            creator = "D. Vance & L. Sato",
            genre = "Noir",
            status = SeriesStatus.ONGOING.name,
            rating = 4.7f,
            synopsis = "Every rainy Tuesday a missing printmaker leaves an inked proof under Lamp 14. Detective Mara traces each sketch back to a city that officially burned down.",
            totalChapters = 9,
            liveScheduleNote = "Weekly Issue · Tue 19:30",
            coverKey = COVER_NOIR,
            remoteCoverUrl = null,
            isLiveFeatured = true,
            accentHex = 0xFFFFC857,
            isFromRemote = false,
            updatedAtMillis = System.currentTimeMillis(),
        ),
        ComicEntity(
            id = "midnight-rooftops",
            title = "Midnight Rooftops",
            creator = "R. Morales",
            genre = "Action",
            status = SeriesStatus.ONGOING.name,
            rating = 4.6f,
            synopsis = "Courier syndicates race along skyline cables and neon water towers while a pirate radio host broadcasts every ambush live.",
            totalChapters = 11,
            liveScheduleNote = "Next Issue · Sun 18:00",
            coverKey = COVER_HERO,
            remoteCoverUrl = null,
            isLiveFeatured = false,
            accentHex = 0xFFFF5A36,
            isFromRemote = false,
            updatedAtMillis = System.currentTimeMillis(),
        ),
        ComicEntity(
            id = "neon-salt-drift",
            title = "Neon Salt Drift",
            creator = "H. Lindqvist",
            genre = "Sci-Fi",
            status = SeriesStatus.COMPLETED.name,
            rating = 4.5f,
            synopsis = "A retired hover-racer takes one final run along the glass meridian to settle an old guild debt.",
            totalChapters = 6,
            liveScheduleNote = "Full Volume Available",
            coverKey = COVER_CYBER,
            remoteCoverUrl = null,
            isLiveFeatured = false,
            accentHex = 0xFF39C5FF,
            isFromRemote = false,
            updatedAtMillis = System.currentTimeMillis(),
        ),
        ComicEntity(
            id = "rain-ledger",
            title = "The Rain Ledger",
            creator = "E. Mensah",
            genre = "Anthology",
            status = SeriesStatus.COMPLETED.name,
            rating = 4.8f,
            synopsis = "Six interlocking graphic shorts set during the longest monsoon in port history, bound by one misplaced brass key.",
            totalChapters = 6,
            liveScheduleNote = "Complete Anthology",
            coverKey = COVER_NOIR,
            remoteCoverUrl = null,
            isLiveFeatured = false,
            accentHex = 0xFFFFC857,
            isFromRemote = false,
            updatedAtMillis = System.currentTimeMillis(),
        ),
    )

    fun buildChaptersForSeries(entity: ComicEntity): List<ComicChapter> {
        val count = entity.totalChapters.coerceIn(3, 8)
        return (1..count).map { num ->
            val chapterTitle = chapterTitleFor(entity.id, num)
            val pages = buildPagesForChapter(entity.id, entity.title, chapterTitle, num)
            ComicChapter(
                id = "${entity.id}-ch-$num",
                seriesId = entity.id,
                number = num,
                title = chapterTitle,
                releaseDate = if (num == count && entity.status == SeriesStatus.LIVE_DROP.name) {
                    "Premieres Tonight"
                } else {
                    "Issue #0$num"
                },
                pageCount = pages.size,
                isLiveDrop = num == count && entity.status == SeriesStatus.LIVE_DROP.name,
                pages = pages,
            )
        }
    }

    private fun chapterTitleFor(seriesId: String, number: Int): String {
        val titles = when (seriesId) {
            "redline-courier" -> listOf(
                "Zero Signal",
                "Highway of Ash",
                "Tollgate Nine",
                "Turbine Echo",
                "Overdrive",
                "Citadel Perimeter",
                "Blackout Run",
                "Final Delivery",
            )
            "sky-serpent-chronicle" -> listOf(
                "Lantern Oath",
                "Cloud Terrace",
                "Gold Scales",
                "Thunder Bridge",
                "Silent Shrine",
                "High Gale",
                "Amber Storm",
                "Awakening",
            )
            "amber-alley-noir" -> listOf(
                "Lamp Fourteen",
                "Wet Proofs",
                "The Missing Plate",
                "Subway Smoke",
                "Paper Trail",
                "Mirror Alley",
                "Cold Press",
                "Last Ink",
            )
            else -> listOf(
                "Opening Frame",
                "Signal Break",
                "Night Shift",
                "Crosswind",
                "High Wire",
                "Afterglow",
                "Dead Reckoning",
                "Resolution",
            )
        }
        return titles[(number - 1) % titles.size]
    }

    private fun buildPagesForChapter(
        seriesId: String,
        seriesTitle: String,
        chapterTitle: String,
        chapterNumber: Int,
    ): List<ComicPage> = listOf(
        ComicPage(
            pageNumber = 1,
            chapterTitle = chapterTitle,
            sceneTag = "EXT. OPENING PANEL · CH. $chapterNumber",
            narration = "The sky holds its breath just before the sirens start. $seriesTitle opens inside a silence that feels borrowed.",
            speaker = "NARRATOR",
            dialogue = "Hold your lane. Every mile from here costs double.",
            soundEffect = "THOOM!",
            moodIndex = 0,
        ),
        ComicPage(
            pageNumber = 2,
            chapterTitle = chapterTitle,
            sceneTag = "WIDE SHOT · TRANSIT CORRIDOR",
            narration = "Sodium lights cut through the haze, turning damp asphalt into mirrored panels stretching toward the skyline.",
            speaker = "KAI",
            dialogue = "Relay tower two is flashing amber again. We're early.",
            soundEffect = "VRRMMM—",
            moodIndex = 1,
        ),
        ComicPage(
            pageNumber = 3,
            chapterTitle = chapterTitle,
            sceneTag = "CLOSE-UP · DISPATCH CONSOLE",
            narration = "An unsigned stamp burns faint vermilion along the corner of the manifest—proof the old crew is still awake.",
            speaker = "DISPATCH",
            dialogue = "Don't trust the digital beacon. Follow the chalk marks.",
            soundEffect = "CLICK.",
            moodIndex = 2,
        ),
        ComicPage(
            pageNumber = 4,
            chapterTitle = chapterTitle,
            sceneTag = "ACTION SPREAD · CROSSING",
            narration = "Rain snaps sideways as the gate barrier shudders upward, revealing the lower arcade humming beneath the ridge.",
            speaker = "MARA",
            dialogue = "Now! Before the floodlights swing back east!",
            soundEffect = "KRAAK!",
            moodIndex = 3,
        ),
        ComicPage(
            pageNumber = 5,
            chapterTitle = chapterTitle,
            sceneTag = "FINAL PANEL · CLIFFHANGER",
            narration = "At the end of the corridor stands a single lantern, still warm, swinging gently in a room with no wind.",
            speaker = "VOICE",
            dialogue = "You brought the proof. Ready to read the next page?",
            soundEffect = "TO BE CONTINUED…",
            moodIndex = 4,
        ),
    )

    fun toDomain(entity: ComicEntity): ComicSeries {
        val status = runCatching { SeriesStatus.valueOf(entity.status) }.getOrDefault(SeriesStatus.ONGOING)
        return ComicSeries(
            id = entity.id,
            title = entity.title,
            creator = entity.creator,
            genre = entity.genre,
            status = status,
            rating = entity.rating,
            synopsis = entity.synopsis,
            totalChapters = entity.totalChapters,
            liveScheduleNote = entity.liveScheduleNote,
            coverRes = resolveCoverRes(entity.coverKey),
            remoteCoverUrl = entity.remoteCoverUrl,
            isLiveFeatured = entity.isLiveFeatured,
            accentHex = entity.accentHex,
            source = if (entity.isFromRemote) DataSourceType.REMOTE_API else DataSourceType.LOCAL_SEED,
            chapters = buildChaptersForSeries(entity),
        )
    }
}
