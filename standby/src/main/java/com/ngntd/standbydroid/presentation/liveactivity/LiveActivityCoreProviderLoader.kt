package com.ngntd.standbydroid.presentation.liveactivity

import kotlinx.coroutines.CoroutineScope

/**
 * Runtime loader for the optional typed :liveactivity-core bridge.
 *
 * The typed bridge source lives in app/src/liveactivityCore and is compiled only
 * when the Gradle project includes :liveactivity-core. Keeping this loader in
 * main lets the StandByDroid app remain buildable as a standalone module while
 * still preferring the shared core manager whenever it is present in the same
 * app process.
 */
class LiveActivityCoreProviderLoader {
    fun createProviderOrNull(coroutineScope: CoroutineScope): StandByLiveActivityProvider? {
        val factoryClass = try {
            Class.forName(CORE_FACTORY_CLASS_NAME)
        } catch (_: ClassNotFoundException) {
            return null
        }

        val factory = factoryClass.getDeclaredConstructor().newInstance()
        val createMethod = factory.javaClass.getDeclaredMethod(
            CORE_FACTORY_CREATE_METHOD,
            CoroutineScope::class.java
        )
        return createMethod.invoke(factory, coroutineScope) as StandByLiveActivityProvider
    }

    private companion object {
        const val CORE_FACTORY_CLASS_NAME =
            "com.ngntd.standbydroid.presentation.liveactivity.LiveActivityCoreStandByProviderFactory"
        const val CORE_FACTORY_CREATE_METHOD = "create"
    }
}
