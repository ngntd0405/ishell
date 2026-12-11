# Keep public Android component names stable for settings, notification listener,
# quick settings tile, and accessibility-service grants.
-keep class com.ngntd.dynamicisland.MainActivity {
    public <init>();
}

-keep class com.ngntd.dynamicisland.IslandService {
    public <init>();
}

-keep class com.ngntd.dynamicisland.IslandNotificationListener {
    public <init>();
}

-keep class com.ngntd.dynamicisland.IslandTileService {
    public <init>();
}
