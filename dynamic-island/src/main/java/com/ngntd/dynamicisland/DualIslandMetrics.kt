package com.ngntd.dynamicisland

object DualIslandMetrics {
    const val SLOT_GAP_DP = 10

    fun widthDp(slot: DualSlot): Int =
        when (slot) {
            is DualSlot.Call -> 120
            is DualSlot.Recording -> 110
            is DualSlot.Notification -> 150
            is DualSlot.Music -> 80
            is DualSlot.Charging -> 90
        }

    fun containerWidthDp(left: DualSlot, right: DualSlot): Int =
        widthDp(left) + SLOT_GAP_DP + widthDp(right)
}
