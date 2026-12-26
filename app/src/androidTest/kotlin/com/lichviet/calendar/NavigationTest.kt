package com.lichviet.calendar

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar
import java.util.TimeZone

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appStartsOnTodayScreen() {
        rule.onNodeWithText("Giờ hoàng đạo").assertExists()
        rule.onNodeWithText("Can Chi và tiết khí").assertExists()
        rule.onNodeWithText("Sự kiện sắp tới").assertExists()
    }

    @Test
    fun bottomNavigationOpensEveryTab() {
        rule.onNodeWithText("Lịch").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("calendar_month_title").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("calendar_month_title").assertExists()

        rule.onNodeWithText("Thời tiết").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Tìm địa điểm").fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithText("Sự kiện").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("add_event_fab").fetchSemanticsNodes().isNotEmpty()
        }

        rule.onNodeWithText("Cài đặt").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Giao diện").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun calendarMovesToNextMonth() {
        rule.onNodeWithText("Lịch").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("calendar_month_title").fetchSemanticsNodes().isNotEmpty()
        }
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)
        val nextMonth = if (month == 12) 1 else month + 1
        val nextYear = if (month == 12) year + 1 else year

        rule.onNodeWithContentDescription("Tháng sau").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Tháng $nextMonth, $nextYear").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Tháng $nextMonth, $nextYear").assertExists()
    }
}
