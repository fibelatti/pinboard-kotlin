package com.fibelatti.pinboard.core.util

import kotlinx.datetime.ExperimentalForInheritanceTimeZoneApi
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

@OptIn(ExperimentalForInheritanceTimeZoneApi::class)
internal class FakeTimeZoneContext(
    var timeZone: TimeZone = TimeZone.UTC,
) : TimeZoneContext by TimeZoneContext.System {

    override fun currentTimeZoneId(): String = timeZone.id

    override fun currentTimeZone(): TimeZone = timeZone
}
