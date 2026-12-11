package com.ngntd.standbydroid.core.orientation

data class OrientationState(
    val kind: OrientationKind = OrientationKind.Portrait
) {
    val isLandscape: Boolean
        get() = kind == OrientationKind.Landscape || kind == OrientationKind.ReverseLandscape

    val label: String
        get() = when (kind) {
            OrientationKind.Portrait -> "Portrait"
            OrientationKind.Landscape -> "Landscape"
            OrientationKind.ReverseLandscape -> "Reverse landscape"
        }
}

enum class OrientationKind {
    Portrait,
    Landscape,
    ReverseLandscape
}
