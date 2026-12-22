package com.lichamviet.app.lunar

import java.util.Calendar
import kotlin.math.floor

enum class DayQuality(val label: String) {
    HOANG_DAO("Ngày Hoàng Đạo"),
    HAC_DAO("Ngày Hắc Đạo"),
    BINH_THUONG("Ngày Bình Thường")
}

data class AuspiciousHour(
    val branchName: String,
    val timeRange: String,
    val isAuspicious: Boolean,
    val starName: String
)

data class StarInfo(
    val name: String,
    val fullName: String,
    val isGood: Boolean,
    val goodFor: String,
    val badFor: String
)

data class DayDetail(
    val solarDay: Int,
    val solarMonth: Int,
    val solarYear: Int,
    val dayOfWeek: Int, // 1=CN, 2=T2..7=T7
    val dayOfWeekName: String,
    val lunar: LunarDate,
    val canChiDay: String,
    val canChiMonth: String,
    val canChiYear: String,
    val canChiHourStart: String,
    val dayBranchIndex: Int,
    val quality: DayQuality,
    val qualityStarName: String,
    val score: Int, // 1..5 stars
    val solarTerm: String,
    val isSolarTermStart: Boolean,
    val trucName: String,
    val trucIsGood: Boolean,
    val trucSummary: String,
    val starInfo: StarInfo,
    val auspiciousHours: List<AuspiciousHour>,
    val hyThanDirection: String,
    val taiThanDirection: String,
    val goodActivities: List<String>,
    val badActivities: List<String>,
    val solarHoliday: String?,
    val lunarHoliday: String?,
    val specialNote: String?
)

object VietnameseCalendarEngine {
    val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    val CHI_HOURS = arrayOf(
        "23h-1h", "1h-3h", "3h-5h", "5h-7h", "7h-9h", "9h-11h",
        "11h-13h", "13h-15h", "15h-17h", "17h-19h", "19h-21h", "21h-23h"
    )
    val DAY_OF_WEEK_NAMES = arrayOf(
        "", "Chủ Nhật", "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy"
    )

    // 24 Tiết khí theo kinh độ Mặt Trời (mỗi tiết 15 độ, bắt đầu từ 0° là Xuân phân)
    private val SOLAR_TERMS = arrayOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    // 12 Kiến Trừ (Trực)
    private val TRUC_NAMES = arrayOf(
        "Kiến", "Trừ", "Mãn", "Bình", "Định", "Chấp", "Phá", "Nguy", "Thành", "Thu", "Khai", "Bế"
    )
    private val TRUC_GOOD = booleanArrayOf(
        false, true, true, true, true, true, false, false, true, false, true, false
    )
    private val TRUC_DESC = arrayOf(
        "Tốt cho xuất hành, nhậm chức; tránh động thổ, chôn cất.",
        "Tốt cho dọn dẹp, chữa bệnh, giải trừ vận xấu, cầu phúc.",
        "Tốt cho cầu tài, khai trương, xuất hành, ký kết, hôn thú.",
        "Tốt cho sửa sang đường sá, xây dựng nhỏ, cầu an bình hòa.",
        "Tốt cho giao dịch, lập khế ước, cưới hỏi, nhập trạch.",
        "Tốt cho xây dựng, tu sửa, nhận người, giữ vững tài sản.",
        "Ngày phá: chỉ nên phá dỡ nhà cũ, tránh cưới hỏi, khai trương.",
        "Ngày nguy: thận trọng khi đi xa, leo cao, ký kết lớn.",
        "Tốt cho khai trương, nhập học, cưới hỏi, giao dịch, ký kết.",
        "Tốt cho thu hoạch, thu nợ, mua sắm; kỵ xuất hành, động thổ.",
        "Tốt cho khai trương, khởi công, xuất hành, cầu tài, giao dịch.",
        "Tốt cho xây tường, tu sửa, cất giữ; tránh khai trương, cưới hỏi."
    )

    // 12 thần Thanh Long Hoàng Đạo -> vị trí khởi theo Chi tháng
    private val THAN_12 = arrayOf(
        "Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước", "Kim Quỹ", "Thiên Đức",
        "Bạch Hổ", "Ngọc Đường", "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trận"
    )
    private val THAN_12_GOOD = booleanArrayOf(
        true, true, false, false, true, true,
        false, true, false, false, true, false
    )

    // Giờ Hoàng đạo theo Chi ngày (Thanh Long khởi tại chi)
    private val GIO_HOANG_DAO_START = intArrayOf(
        0, 2, 4, 6, 8, 10, 0, 2, 4, 6, 8, 10
    )

    // Hướng Hỷ Thần theo Thiên Can ngày
    private val HY_THAN = arrayOf(
        "Đông Bắc", "Tây Bắc", "Tây Nam", "Chính Nam", "Đông Nam",
        "Đông Bắc", "Tây Bắc", "Tây Nam", "Chính Nam", "Đông Nam"
    )

    // Hướng Tài Thần theo Thiên Can ngày
    private val TAI_THAN = arrayOf(
        "Đông Nam", "Đông Nam", "Chính Đông", "Chính Đông", "Chính Bắc",
        "Chính Nam", "Tây Nam", "Tây Nam", "Chính Tây", "Tây Bắc"
    )

    // Nhị thập bát tú (28 sao) theo chu kỳ JD
    private val STARS_28 = arrayOf(
        StarInfo("Giác", "Giác Mộc Giao", true, "Cưới hỏi, khai trương, xuất hành, thi cử.", "An táng, sửa mồ mả."),
        StarInfo("Cang", "Cang Kim Long", false, "May mặc, dọn dẹp.", "Cưới hỏi, xây dựng, khai trương, đi xa."),
        StarInfo("Đê", "Đê Thổ Lạc", false, "Học tập, cầu an.", "Khởi công, cưới hỏi, xuất hành đường thủy."),
        StarInfo("Phòng", "Phòng Nhật Thố", true, "Xây dựng, cưới hỏi, xuất hành, ký kết.", "Đi xa bằng đường thủy."),
        StarInfo("Tâm", "Tâm Nguyệt Hồ", false, "Cúng tế, giải hạn.", "Khai trương, cưới hỏi, động thổ, giao dịch."),
        StarInfo("Vĩ", "Vĩ Hỏa Hổ", true, "Khởi công, cưới hỏi, xuất hành, khai trương.", "May mặc, cắt tóc."),
        StarInfo("Cơ", "Cơ Thủy Báo", true, "Khai trương, xuất hành, xây dựng, dời nhà.", "Cưới hỏi, tranh tụng."),
        StarInfo("Đẩu", "Đẩu Mộc Giải", true, "Khai trương, động thổ, cưới hỏi, cầu tài.", "Đi xa hướng Bắc."),
        StarInfo("Ngưu", "Ngưu Kim Ngưu", false, "Chăn nuôi, thu dọn.", "Cưới hỏi, khai trương, xây nhà."),
        StarInfo("Nữ", "Nữ Thổ Bức", false, "May vá, học hành.", "Cưới hỏi, khởi công, kiện tụng."),
        StarInfo("Hư", "Hư Nhật Thử", false, "Cầu phúc, cúng tế.", "Cưới hỏi, khai trương, động thổ."),
        StarInfo("Nguy", "Nguy Nguyệt Yến", false, "Giữ mình cẩn trọng.", "Đi thuyền, leo cao, khởi công."),
        StarInfo("Thất", "Thất Hỏa Trư", true, "Xây dựng, cưới hỏi, khai trương, xuất hành.", "Kiện tụng, tranh chấp."),
        StarInfo("Bích", "Bích Thủy Du", true, "Cưới hỏi, nhập trạch, khai trương, thi cử.", "Đi xa ngày xấu."),
        StarInfo("Khuê", "Khuê Mộc Lang", false, "Học tập, đọc sách.", "Khai trương, động thổ, cưới hỏi."),
        StarInfo("Lâu", "Lâu Kim Cẩu", true, "Cưới hỏi, khởi công, xuất hành, cầu tài.", "May mặc, đóng giường."),
        StarInfo("Vị", "Vị Thổ Trĩ", true, "Khai trương, cưới hỏi, giao dịch, nhập trạch.", "Đào đất, đi thuyền."),
        StarInfo("Mão", "Mão Nhật Kê", false, "Tế tự, sửa sang nhỏ.", "Cưới hỏi, khai trương, xuất hành."),
        StarInfo("Tất", "Tất Nguyệt Ô", true, "Cưới hỏi, xây dựng, khai trương, ký kết.", "Đóng tàu, kiện tụng."),
        StarInfo("Chủy", "Chủy Hỏa Hầu", false, "Cúng tế, an tịnh.", "Khai trương, cưới hỏi, động thổ."),
        StarInfo("Sâm", "Sâm Thủy Viên", true, "Kinh doanh, giao dịch, xuất hành, nhập học.", "Cưới hỏi, sửa mồ mả."),
        StarInfo("Tỉnh", "Tỉnh Mộc Hãn", true, "Tế tự, xây dựng, mở cửa hàng, cầu tài.", "Đi thuyền, chôn cất."),
        StarInfo("Quỷ", "Quỷ Kim Dương", false, "An táng, sửa sang.", "Cưới hỏi, xuất hành, khai trương."),
        StarInfo("Liễu", "Liễu Thổ Chương", false, "Dọn dẹp, chữa bệnh.", "Cưới hỏi, khởi công, giao dịch."),
        StarInfo("Tinh", "Tinh Nhật Mã", false, "Xây tường, sửa bếp.", "Cưới hỏi, khai trương, đi xa."),
        StarInfo("Trương", "Trương Nguyệt Lộc", true, "Cưới hỏi, khai trương, nhập trạch, xuất hành.", "Kiện tụng, an táng."),
        StarInfo("Dực", "Dực Hỏa Xà", false, "Cắt may, dọn nhà.", "Cưới hỏi, động thổ, khai trương."),
        StarInfo("Chẩn", "Chẩn Thủy Dẫn", true, "Xuất hành, cưới hỏi, khai trương, học tập.", "Chôn cất, tranh chấp.")
    )

    private val SOLAR_HOLIDAYS = mapOf(
        "1/1" to "Tết Dương Lịch",
        "14/2" to "Lễ Tình Nhân (Valentine)",
        "27/2" to "Ngày Thầy Thuốc Việt Nam",
        "8/3" to "Quốc Tế Phụ Nữ",
        "26/3" to "Ngày Thành Lập Đoàn TNCS HCM",
        "30/4" to "Ngày Giải Phóng Miền Nam",
        "1/5" to "Quốc Tế Lao Động",
        "19/5" to "Ngày Sinh Chủ Tịch Hồ Chí Minh",
        "1/6" to "Quốc Tế Thiếu Nhi",
        "28/6" to "Ngày Gia Đình Việt Nam",
        "27/7" to "Ngày Thương Binh Liệt Sĩ",
        "19/8" to "Cách Mạng Tháng Tám",
        "2/9" to "Quốc Khánh Việt Nam",
        "10/10" to "Ngày Giải Phóng Thủ Đô",
        "13/10" to "Ngày Doanh Nhân Việt Nam",
        "20/10" to "Ngày Phụ Nữ Việt Nam",
        "20/11" to "Ngày Nhà Giáo Việt Nam",
        "22/12" to "Ngày Thành Lập QĐND Việt Nam",
        "24/12" to "Lễ Giáng Sinh (Noel)",
        "25/12" to "Ngày Lễ Giáng Sinh"
    )

    private val LUNAR_HOLIDAYS = mapOf(
        "1/1" to "Tết Nguyên Đán (Mùng 1)",
        "2/1" to "Tết Nguyên Đán (Mùng 2)",
        "3/1" to "Tết Nguyên Đán (Mùng 3)",
        "15/1" to "Tết Nguyên Tiêu (Rằm tháng Giêng)",
        "3/3" to "Tết Hàn Thực",
        "10/3" to "Giỗ Tổ Hùng Vương",
        "15/4" to "Lễ Phật Đản",
        "5/5" to "Tết Đoan Ngọ",
        "15/7" to "Lễ Vu Lan (Rằm tháng 7)",
        "15/8" to "Tết Trung Thu",
        "9/9" to "Tết Trùng Cửu",
        "10/10" to "Tết Thường Tân",
        "23/12" to "Tiễn Ông Công Ông Táo",
        "30/12" to "Giao Thừa (Tất Niên)"
    )

    fun getDayDetail(solarDay: Int, solarMonth: Int, solarYear: Int): DayDetail {
        val lunar = LunarConverter.convertSolar2Lunar(solarDay, solarMonth, solarYear)
        val jd = lunar.julianDay

        val cal = Calendar.getInstance().apply {
            set(solarYear, solarMonth - 1, solarDay, 12, 0, 0)
        }
        val dow = cal.get(Calendar.DAY_OF_WEEK) // 1=CN..7=T7

        // Can Chi Ngày
        val dayCan = (jd + 9) % 10
        val dayChi = (jd + 1) % 12
        val canChiDay = "${CAN[dayCan]} ${CHI[dayChi]}"

        // Can Chi Năm
        val yearCan = (lunar.year + 6) % 10
        val yearChi = (lunar.year + 8) % 12
        val canChiYear = "${CAN[yearCan]} ${CHI[yearChi]}"

        // Can Chi Tháng (Ngũ hổ độn)
        val monthCan = ((lunar.year * 12 + lunar.month + 3) % 10 + 10) % 10
        val monthChi = (lunar.month + 1) % 12
        val canChiMonth = "${CAN[monthCan]} ${CHI[monthChi]}"

        // Can Chi Giờ Tý (Ngũ thử độn)
        val hourStartCan = (dayCan * 2) % 10
        val canChiHourStart = "${CAN[hourStartCan]} Tý"

        // Tiết khí
        val sunDegToday = LunarConverter.getSunLongitudeDegrees(jd)
        val sunDegYesterday = LunarConverter.getSunLongitudeDegrees(jd - 1)
        val termIndex = floor(sunDegToday / 15.0).toInt() % 24
        val prevTermIndex = floor(sunDegYesterday / 15.0).toInt() % 24
        val solarTerm = SOLAR_TERMS[termIndex]
        val isSolarTermStart = termIndex != prevTermIndex

        // Trực (Kiến Trừ) — tháng âm 1 là Dần (chi 2)
        val trucIndex = (dayChi - monthChi + 12) % 12
        val trucName = TRUC_NAMES[trucIndex]
        val trucIsGood = TRUC_GOOD[trucIndex]

        // 12 thần Hoàng đạo / Hắc đạo
        val thanhLongStart = when (monthChi) {
            2, 8 -> 0   // Dần, Thân -> Tý
            3, 9 -> 2   // Mão, Dậu -> Dần
            4, 10 -> 4  // Thìn, Tuất -> Thìn
            5, 11 -> 6  // Tỵ, Hợi -> Ngọ
            6, 0 -> 8   // Ngọ, Tý -> Thân
            else -> 10  // Mùi, Sửu -> Tuất
        }
        val thanIndex = (dayChi - thanhLongStart + 12) % 12
        val qualityStarName = THAN_12[thanIndex]
        val isHoangDao = THAN_12_GOOD[thanIndex]
        val quality = if (isHoangDao) DayQuality.HOANG_DAO else DayQuality.HAC_DAO

        // 12 Giờ trong ngày
        val gioStart = GIO_HOANG_DAO_START[dayChi]
        val auspiciousHours = (0 until 12).map { chiIdx ->
            val hThanIdx = (chiIdx - gioStart + 12) % 12
            AuspiciousHour(
                branchName = CHI[chiIdx],
                timeRange = CHI_HOURS[chiIdx],
                isAuspicious = THAN_12_GOOD[hThanIdx],
                starName = THAN_12[hThanIdx]
            )
        }

        // Nhị thập bát tú (mốc JD = 2451545 -> 01/01/2000 là sao Hư = index 10)
        // Kiểm chứng: JD 2451545 % 28 = 17; (17 - 7) % 28 = 10 (Hư)
        val starIdx = ((jd + 11) % 28 + 28) % 28
        val starInfo = STARS_28[starIdx]

        // Ngày kỵ dân gian (Tam nương, Nguyệt kỵ)
        val isTamNuong = lunar.day in setOf(3, 7, 13, 18, 22, 27)
        val isNguyetKy = lunar.day in setOf(5, 14, 23)
        val specialNote = buildString {
            if (isTamNuong) append("Ngày Tam Nương (nên thận trọng việc lớn).")
            if (isNguyetKy) {
                if (isNotEmpty()) append(" ")
                append("Ngày Nguyệt Kỵ (mùng năm, mười bốn, hai ba).")
            }
        }.ifBlank { null }

        // Chấm điểm tổng hợp ngày tốt (1..5)
        var score = 3
        if (isHoangDao) score += 1 else score -= 1
        if (trucIsGood) score += 1 else score -= 1
        if (starInfo.isGood) score += 1 else score -= 0
        if (isTamNuong || isNguyetKy) score -= 1
        score = score.coerceIn(1, 5)

        // Tổng hợp việc nên làm / kiêng kỵ
        val goodList = mutableListOf<String>()
        val badList = mutableListOf<String>()
        if (isHoangDao) {
            goodList.add("Khởi sự công việc mới, giao dịch, ký kết")
        } else {
            badList.add("Hạn chế động thổ, cưới hỏi, khai trương lớn")
        }
        goodList.add(starInfo.goodFor)
        badList.add(starInfo.badFor)
        if (trucIsGood) {
            goodList.add("Hợp các việc theo trực $trucName")
        } else {
            badList.add("Lưu ý trực $trucName: ${TRUC_DESC[trucIndex]}")
        }
        if (isTamNuong) badList.add("Tránh cưới hỏi, khai trương, xuất hành xa (Tam Nương)")
        if (isNguyetKy) badList.add("Tránh khởi sự lớn, ký hợp đồng quan trọng (Nguyệt Kỵ)")

        val solarHoliday = SOLAR_HOLIDAYS["$solarDay/$solarMonth"]
        val lunarHoliday = if (!lunar.isLeapMonth) {
            LUNAR_HOLIDAYS["${lunar.day}/${lunar.month}"]
        } else null

        return DayDetail(
            solarDay = solarDay,
            solarMonth = solarMonth,
            solarYear = solarYear,
            dayOfWeek = dow,
            dayOfWeekName = DAY_OF_WEEK_NAMES[dow],
            lunar = lunar,
            canChiDay = canChiDay,
            canChiMonth = canChiMonth,
            canChiYear = canChiYear,
            canChiHourStart = canChiHourStart,
            dayBranchIndex = dayChi,
            quality = quality,
            qualityStarName = qualityStarName,
            score = score,
            solarTerm = solarTerm,
            isSolarTermStart = isSolarTermStart,
            trucName = trucName,
            trucIsGood = trucIsGood,
            trucSummary = TRUC_DESC[trucIndex],
            starInfo = starInfo,
            auspiciousHours = auspiciousHours,
            hyThanDirection = HY_THAN[dayCan],
            taiThanDirection = TAI_THAN[dayCan],
            goodActivities = goodList.distinct(),
            badActivities = badList.distinct(),
            solarHoliday = solarHoliday,
            lunarHoliday = lunarHoliday,
            specialNote = specialNote
        )
    }

    fun getTodayDetail(): DayDetail {
        val cal = Calendar.getInstance()
        return getDayDetail(
            cal.get(Calendar.DAY_OF_MONTH),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.YEAR)
        )
    }

    fun formatShortLunar(lunar: LunarDate): String {
        val dayStr = if (lunar.day == 1) "1/${lunar.month}" else "${lunar.day}"
        return if (lunar.isLeapMonth && lunar.day == 1) "${dayStr}N" else dayStr
    }
}
