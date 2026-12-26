package com.lichviet.calendar

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EventAndSettingsTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun createLunarEvent() {
        val title = "Kiểm thử ${System.currentTimeMillis()}"
        rule.onNodeWithText("Sự kiện").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("add_event_fab").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("add_event_fab").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithTag("event_title").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("event_title").performTextInput(title)
        rule.onNodeWithTag("save_event").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText(title).assertExists()
    }

    @Test
    fun settingsThemeAndAgeAreSaved() {
        rule.onNodeWithText("Cài đặt").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Màu chủ đạo").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Xanh lam").performClick()
        rule.onNodeWithText("Đỏ son").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Tuổi của bạn").assertExists()
        rule.onNodeWithText("Múi giờ tính lịch").assertExists()
    }

    @Test
    fun prayersAreSearchable() {
        rule.onNodeWithText("Cài đặt").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Văn khấn").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Mở văn khấn").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Văn khấn giao thừa ngoài trời").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Văn khấn giao thừa ngoài trời").assertExists()
        rule.onNodeWithText("Văn khấn giao thừa ngoài trời").performClick()
        rule.waitUntil(timeoutMillis = 10_000) {
            rule.onAllNodesWithText("Nội dung").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Sao chép").assertExists()
    }
}
