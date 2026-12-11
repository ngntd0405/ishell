package com.ngntd.dynamicisland

object NotificationDisplayPolicy {
    const val DEV_TEST_APP_NAME = "Dev Test"

    fun shouldShow(
        showNotifications: Boolean,
        currentTitle: String?,
        event: IslandEvent.OnNotificationPosted
    ): Boolean {
        val isDevTest = event.appName == DEV_TEST_APP_NAME
        return (showNotifications || isDevTest) && currentTitle != event.title
    }
}
