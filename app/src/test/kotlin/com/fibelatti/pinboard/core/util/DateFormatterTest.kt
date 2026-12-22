package com.fibelatti.pinboard.core.util

import com.fibelatti.pinboard.core.android.PreferredDateFormat
import com.fibelatti.pinboard.features.user.domain.UserRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import kotlinx.datetime.TimeZoneContext
import org.junit.jupiter.api.Test

internal class DateFormatterTest {

    private val testUserRepository = mockk<UserRepository>()
    private val fakeTimeZoneContext = FakeTimeZoneContext()
    private val dateFormatter = DateFormatter(
        userRepository = testUserRepository,
        timeZoneContext = fakeTimeZoneContext,
    )

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is DayMonthYearWithTime THEN it is correctly returned`() {
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.DayMonthYearWithTime()

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20T11:00:00Z"))
            .isEqualTo("20/08/91, 11:00")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is DayMonthYearWithTime THEN it is correctly returned - with millis`() {
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.DayMonthYearWithTime()

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20T11:00:00.123456Z"))
            .isEqualTo("20/08/91, 11:00")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is DayMonthYearWithTime THEN it is correctly returned - no time`() {
        every { testUserRepository.preferredDateFormat } returns
            PreferredDateFormat.DayMonthYearWithTime(includeTime = false)

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20T11:00:00Z"))
            .isEqualTo("20/08/91")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is MonthDayYearWithTime THEN it is correctly returned`() {
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.MonthDayYearWithTime()

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20T11:00:00Z"))
            .isEqualTo("08/20/91, 11:00")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is DayMonthYearWithTime THEN it is correctly returned - notes`() {
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.DayMonthYearWithTime()

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20 11:00:00"))
            .isEqualTo("20/08/91, 11:00")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is MonthDayYearWithTime THEN it is correctly returned - notes`() {
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.MonthDayYearWithTime()

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20 11:00:00"))
            .isEqualTo("08/20/91, 11:00")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called THEN the date is converted to the current time zone`() {
        fakeTimeZoneContext.timeZone = TimeZoneContext.System.get("America/New_York")
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.DayMonthYearWithTime()

        assertThat(dateFormatter.dataFormatToDisplayFormat("2024-10-21T02:00:00Z"))
            .isEqualTo("20/10/24, 22:00")
    }

    @Test
    fun `WHEN dataFormatToDisplayFormat is called AND preferred date format is NoDate THEN it is correctly returned`() {
        every { testUserRepository.preferredDateFormat } returns PreferredDateFormat.NoDate

        assertThat(dateFormatter.dataFormatToDisplayFormat("1991-08-20 11:00:00"))
            .isEqualTo("")
    }

    @Test
    fun `WHEN nowAsDataFormat is called THEN format should be correct`() {
        val result = dateFormatter.nowAsDataFormat().matches(
            "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.\\d{6}Z$".toRegex(),
        )

        assertThat(result).isTrue()
    }
}
