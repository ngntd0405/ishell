# Keep the StandBy entry activity name stable when this library is packaged
# into the app.
-keep class com.ngntd.standbydroid.MainActivity {
    public <init>();
}

# Loaded by LiveActivityCoreProviderLoader using Class.forName and
# getDeclaredMethod("create", CoroutineScope::class.java).
-keep class com.ngntd.standbydroid.presentation.liveactivity.LiveActivityCoreStandByProviderFactory {
    public <init>();
    public * create(kotlinx.coroutines.CoroutineScope);
}
