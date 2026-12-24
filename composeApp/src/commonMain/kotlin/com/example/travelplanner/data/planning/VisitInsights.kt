package com.example.travelplanner.data.planning

import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.planning_data_christmas
import com.example.travelplanner.resources.planning_data_da_lat_best_season
import com.example.travelplanner.resources.planning_data_diwali
import com.example.travelplanner.resources.planning_data_dussehra
import com.example.travelplanner.resources.planning_data_eravikulam
import com.example.travelplanner.resources.planning_data_eravikulam_confirmed
import com.example.travelplanner.resources.planning_data_eravikulam_season
import com.example.travelplanner.resources.planning_data_gandhi_jayanti
import com.example.travelplanner.resources.planning_data_himachal_day
import com.example.travelplanner.resources.planning_data_himachal_statehood
import com.example.travelplanner.resources.planning_data_hoi_an_best_season
import com.example.travelplanner.resources.planning_data_holiday_central
import com.example.travelplanner.resources.planning_data_holiday_state
import com.example.travelplanner.resources.planning_data_independence_day
import com.example.travelplanner.resources.planning_data_kullu_dussehra
import com.example.travelplanner.resources.planning_data_kullu_dussehra_period
import com.example.travelplanner.resources.planning_data_manali_best_season
import com.example.travelplanner.resources.planning_data_manali_carnival
import com.example.travelplanner.resources.planning_data_manali_carnival_period
import com.example.travelplanner.resources.planning_data_munnar_best_season
import com.example.travelplanner.resources.planning_data_onam
import com.example.travelplanner.resources.planning_data_onam_period
import com.example.travelplanner.resources.planning_data_phu_quoc_best_season
import com.example.travelplanner.resources.planning_data_republic_day
import com.example.travelplanner.resources.planning_data_rohtang_pass
import com.example.travelplanner.resources.planning_data_rohtang_pass_season
import com.example.travelplanner.resources.planning_data_source_da_lat_tourism
import com.example.travelplanner.resources.planning_data_source_eravikulam
import com.example.travelplanner.resources.planning_data_source_himachal_calendar
import com.example.travelplanner.resources.planning_data_source_hoi_an_climate
import com.example.travelplanner.resources.planning_data_source_india_calendar
import com.example.travelplanner.resources.planning_data_source_kerala_calendar
import com.example.travelplanner.resources.planning_data_source_kerala_tourism
import com.example.travelplanner.resources.planning_data_source_kullu
import com.example.travelplanner.resources.planning_data_source_manali
import com.example.travelplanner.resources.planning_data_source_phu_quoc_tourism
import com.example.travelplanner.resources.planning_data_source_road_status
import com.example.travelplanner.resources.planning_data_source_vietnam_holidays_2027
import com.example.travelplanner.resources.planning_data_tet_2027
import com.example.travelplanner.resources.planning_data_tet_2027_detail
import com.example.travelplanner.resources.planning_data_vishu
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number
import org.jetbrains.compose.resources.StringResource

enum class CrowdLevel { QUIET, MODERATE, BUSY }
enum class CrowdFactor { WEEKEND, PEAK_SEASON, HOLIDAY, FESTIVAL }
enum class VisitNoticeKind { HOLIDAY, FESTIVAL, CLOSURE }

data class VisitSource(val label: StringResource, val url: String)

data class VisitNotice(
    val kind: VisitNoticeKind,
    val title: StringResource,
    val detail: StringResource,
    val source: VisitSource,
    val isConfirmed: Boolean,
)

data class VisitInsights(
    val bestSeason: StringResource,
    val isRecommendedSeason: Boolean,
    val crowd: CrowdLevel,
    val crowdFactors: Set<CrowdFactor>,
    val notices: List<VisitNotice>,
    val sources: List<VisitSource>,
)

fun visitInsights(placeId: String, date: LocalDate): VisitInsights? {
    val destination = visitDestinations[placeId] ?: return null
    val month = date.month.number
    val notices = destination.notices.mapNotNull { it.noticeFor(date) }
    val factors = buildSet {
        if (date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY) add(CrowdFactor.WEEKEND)
        if (month in destination.peakMonths) add(CrowdFactor.PEAK_SEASON)
        if (notices.any { it.isConfirmed && it.kind == VisitNoticeKind.HOLIDAY }) add(CrowdFactor.HOLIDAY)
        if (notices.any { it.isConfirmed && it.kind == VisitNoticeKind.FESTIVAL }) add(CrowdFactor.FESTIVAL)
    }
    val crowd = when {
        CrowdFactor.HOLIDAY in factors || CrowdFactor.FESTIVAL in factors || factors.size >= 2 -> CrowdLevel.BUSY
        factors.isNotEmpty() -> CrowdLevel.MODERATE
        else -> CrowdLevel.QUIET
    }
    return VisitInsights(
        bestSeason = destination.bestSeason,
        isRecommendedSeason = month in destination.recommendedMonths,
        crowd = crowd,
        crowdFactors = factors,
        notices = notices,
        sources = (destination.sources + notices.map { it.source }).distinctBy { it.url },
    )
}

private data class VisitDestination(
    val bestSeason: StringResource,
    val recommendedMonths: Set<Int>,
    val peakMonths: Set<Int>,
    val notices: List<NoticeRule>,
    val sources: List<VisitSource>,
)

private data class NoticeRule(val notice: VisitNotice, val appliesTo: (LocalDate) -> Boolean) {
    fun noticeFor(date: LocalDate): VisitNotice? = notice.takeIf { appliesTo(date) }
}

private fun noticeDuring(notice: VisitNotice, start: LocalDate, end: LocalDate = start): NoticeRule =
    NoticeRule(notice) { it in start..end }

private fun annualHoliday(title: StringResource, month: Int, day: Int): NoticeRule =
    NoticeRule(holiday(title, indiaCalendar, Res.string.planning_data_holiday_central)) {
        it.month.number == month && it.day == day
    }

private fun holiday(title: StringResource, source: VisitSource, detail: StringResource = Res.string.planning_data_holiday_state) =
    VisitNotice(VisitNoticeKind.HOLIDAY, title, detail, source, isConfirmed = true)

private val indiaCalendar = VisitSource(
    Res.string.planning_data_source_india_calendar,
    "https://www.iirs.gov.in/holidaycalender/",
)
private val manaliTourism = VisitSource(
    Res.string.planning_data_source_manali,
    "https://himachaltourism.gov.in/destination/manali/",
)
private val himachalCalendar = VisitSource(
    Res.string.planning_data_source_himachal_calendar,
    "https://himachal.nic.in/gad/ControlsAsync/ViewFTPFile?qs=KI3gZ53zz1wuR%2FkdMfdTGzp2SnuxbG%2Fn5X0WvXYQ3tNRx8Enp4wM%2FSH0XI81zHLd99mD41SMVqeD1zNX4sfOEhma1%2BGqqZkIdLn2RcrlH%2BU%3D#page=3",
)
private val kulluCulture = VisitSource(
    Res.string.planning_data_source_kullu,
    "https://hpkullu.nic.in/culture-heritage/",
)
private val roadStatus = VisitSource(
    Res.string.planning_data_source_road_status,
    "https://hplahaulspiti.nic.in/road-status/",
)
private val keralaTourism = VisitSource(
    Res.string.planning_data_source_kerala_tourism,
    "https://www.keralatourism.org/faq/20-things-to-know-before-you-visit-kerala",
)
private val keralaCalendar = VisitSource(
    Res.string.planning_data_source_kerala_calendar,
    "https://gad.kerala.gov.in/sites/default/files/inline-files/diary27.pdf#page=181",
)
private val eravikulamOrder = VisitSource(
    Res.string.planning_data_source_eravikulam,
    "https://forest.kerala.gov.in/forestapp/public/uploads/whatsnew/govtorder24012026074544.pdf#page=1",
)

private val indiaHolidays = listOf(
    annualHoliday(Res.string.planning_data_republic_day, 1, 26),
    annualHoliday(Res.string.planning_data_independence_day, 8, 15),
    annualHoliday(Res.string.planning_data_gandhi_jayanti, 10, 2),
    annualHoliday(Res.string.planning_data_christmas, 12, 25),
)

private val manaliNotices = listOf(
    NoticeRule(
        VisitNotice(
            VisitNoticeKind.CLOSURE, Res.string.planning_data_rohtang_pass,
            Res.string.planning_data_rohtang_pass_season, manaliTourism, isConfirmed = false,
        ),
    ) { it.month.number in setOf(12, 1, 2, 3, 4) },
    NoticeRule(
        VisitNotice(
            VisitNoticeKind.FESTIVAL, Res.string.planning_data_manali_carnival,
            Res.string.planning_data_manali_carnival_period, manaliTourism, isConfirmed = false,
        ),
    ) { it.month.number == 1 },
    NoticeRule(
        VisitNotice(
            VisitNoticeKind.FESTIVAL, Res.string.planning_data_kullu_dussehra,
            Res.string.planning_data_kullu_dussehra_period, kulluCulture, isConfirmed = false,
        ),
    ) { it.month.number == 10 },
    noticeDuring(holiday(Res.string.planning_data_himachal_statehood, himachalCalendar), LocalDate(2027, 1, 25)),
    noticeDuring(holiday(Res.string.planning_data_himachal_day, himachalCalendar), LocalDate(2027, 4, 15)),
    noticeDuring(holiday(Res.string.planning_data_dussehra, himachalCalendar), LocalDate(2027, 10, 9)),
    noticeDuring(holiday(Res.string.planning_data_diwali, himachalCalendar), LocalDate(2027, 10, 29)),
)

private val munnarNotices = listOf(
    noticeDuring(
        VisitNotice(
            VisitNoticeKind.CLOSURE, Res.string.planning_data_eravikulam, Res.string.planning_data_eravikulam_confirmed,
            eravikulamOrder, isConfirmed = true,
        ),
        LocalDate(2026, 2, 1),
        LocalDate(2026, 3, 31),
    ),
    NoticeRule(
        VisitNotice(
            VisitNoticeKind.CLOSURE, Res.string.planning_data_eravikulam, Res.string.planning_data_eravikulam_season,
            eravikulamOrder, isConfirmed = false,
        ),
    ) { it.year != 2026 && it.month.number in 2..3 },
    noticeDuring(
        VisitNotice(
            VisitNoticeKind.FESTIVAL, Res.string.planning_data_onam, Res.string.planning_data_onam_period,
            keralaCalendar, isConfirmed = true,
        ),
        LocalDate(2027, 9, 11),
        LocalDate(2027, 9, 14),
    ),
    noticeDuring(holiday(Res.string.planning_data_vishu, keralaCalendar), LocalDate(2027, 4, 15)),
    noticeDuring(holiday(Res.string.planning_data_diwali, keralaCalendar), LocalDate(2027, 10, 28)),
)

private val vietnamHolidays2027 = VisitSource(
    Res.string.planning_data_source_vietnam_holidays_2027,
    "https://luutru.moha.gov.vn/tin-tong-hop/lich-nghi-tet-nguyen-dan-dinh-mui-va-le-quoc-khanh-nam-2027.htm",
)

private val vietnamNotices = listOf(
    noticeDuring(
        holiday(Res.string.planning_data_tet_2027, vietnamHolidays2027, Res.string.planning_data_tet_2027_detail),
        LocalDate(2027, 2, 4),
        LocalDate(2027, 2, 10),
    ),
)

private val visitDestinations = mapOf(
    "da-lat" to VisitDestination(
        bestSeason = Res.string.planning_data_da_lat_best_season,
        recommendedMonths = setOf(12, 1, 2, 3),
        peakMonths = setOf(12, 1, 2),
        notices = vietnamNotices,
        sources = listOf(
            VisitSource(
                Res.string.planning_data_source_da_lat_tourism,
                "https://vietnam.travel/place-to-go/south-central-coast-central-highlands/dalat/",
            ),
            vietnamHolidays2027,
        ),
    ),
    "hoi-an" to VisitDestination(
        bestSeason = Res.string.planning_data_hoi_an_best_season,
        recommendedMonths = (2..4).toSet(),
        peakMonths = (2..4).toSet(),
        notices = vietnamNotices,
        sources = listOf(
            VisitSource(
                Res.string.planning_data_source_hoi_an_climate,
                "https://vietnam.travel/things-to-do/weather-and-climate-vietnam/#weather-in-hoi-an",
            ),
            vietnamHolidays2027,
        ),
    ),
    "phu-quoc" to VisitDestination(
        bestSeason = Res.string.planning_data_phu_quoc_best_season,
        recommendedMonths = setOf(11, 12, 1, 2, 3, 4),
        peakMonths = setOf(12, 1, 2, 3),
        notices = vietnamNotices,
        sources = listOf(
            VisitSource(
                Res.string.planning_data_source_phu_quoc_tourism,
                "https://vietnam.travel/place-to-go/mekong-delta/phu-quoc/",
            ),
            vietnamHolidays2027,
        ),
    ),
    "rohtang-tunnel" to VisitDestination(
        bestSeason = Res.string.planning_data_manali_best_season,
        recommendedMonths = setOf(4, 5, 6),
        peakMonths = (4..7).toSet() + (10..12),
        notices = indiaHolidays + manaliNotices,
        sources = listOf(manaliTourism, roadStatus, himachalCalendar, indiaCalendar),
    ),
    "munnar" to VisitDestination(
        bestSeason = Res.string.planning_data_munnar_best_season,
        recommendedMonths = setOf(11, 12, 1, 2),
        peakMonths = setOf(11, 12, 1, 2),
        notices = indiaHolidays + munnarNotices,
        sources = listOf(keralaTourism, keralaCalendar, eravikulamOrder, indiaCalendar),
    ),
)
