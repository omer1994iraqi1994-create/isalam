package com.example

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.FajrAlarmScheduler
import com.example.domain.model.FajrSettings
import com.example.domain.prayer.ArabicDateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FajrAlarmRobolectricTest {

    @Test
    fun app_name_matches_istaiqiz_al_fajr() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("استيقظ للفجر", context.getString(R.string.app_name))
    }

    @Test
    fun hijri_date_formats_in_arabic() {
        val text = ArabicDateFormatter.formatHijriDate(1797580800000L, "Asia/Baghdad")
        assertTrue("Hijri date should end with هـ", text.endsWith("هـ"))
    }

    @Test
    fun scheduler_schedules_and_cancels_fajr_alarm() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarm = shadowOf(alarmManager)
        val scheduler = FajrAlarmScheduler(context)

        val scheduledMillis = scheduler.scheduleFromSettings(FajrSettings(alarmEnabled = true))
        assertNotNull("Expected scheduled Fajr timestamp", scheduledMillis)
        assertTrue(shadowAlarm.scheduledAlarms.isNotEmpty() || shadowAlarm.nextScheduledAlarm != null)

        val disabledResult = scheduler.scheduleFromSettings(FajrSettings(alarmEnabled = false))
        assertNull(disabledResult)
    }
}
