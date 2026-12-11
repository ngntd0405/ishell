package com.ngntd.dynamicisland

object DualIslandPolicy {
    fun select(
        config: IslandConfig,
        callSlot: DualSlot.Call?,
        musicSlot: DualSlot.Music?,
        recordingSlot: DualSlot.Recording?,
        notificationSlot: DualSlot.Notification?,
        chargingSlot: DualSlot.Charging?
    ): IslandState.Dual? {
        if (!config.enableDualIsland) return null

        if (callSlot != null && config.showCalls) {
            if (musicSlot != null) return IslandState.Dual(callSlot, musicSlot)
            if (notificationSlot != null) return IslandState.Dual(callSlot, notificationSlot)
            if (recordingSlot != null) return IslandState.Dual(callSlot, recordingSlot)
        }

        if (!config.enableAdvancedDualCombos) return null

        if (recordingSlot != null && musicSlot != null) return IslandState.Dual(recordingSlot, musicSlot)
        if (musicSlot != null && notificationSlot != null) return IslandState.Dual(musicSlot, notificationSlot)
        if (recordingSlot != null && notificationSlot != null) return IslandState.Dual(recordingSlot, notificationSlot)
        if (musicSlot != null && chargingSlot != null) return IslandState.Dual(musicSlot, chargingSlot)
        if (notificationSlot != null && chargingSlot != null) return IslandState.Dual(notificationSlot, chargingSlot)
        if (recordingSlot != null && chargingSlot != null) return IslandState.Dual(recordingSlot, chargingSlot)
        return null
    }
}
