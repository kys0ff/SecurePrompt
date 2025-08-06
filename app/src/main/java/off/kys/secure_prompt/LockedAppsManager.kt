package off.kys.secure_prompt

object LockedAppsManager {
    val lockedApps = setOf(
        "com.instagram.android",
        "com.whatsapp",
        "com.facebook.katana"
    )

    private val unlockedThisSession = mutableSetOf<String>()

    fun isLocked(pkg: String): Boolean {
        return pkg in lockedApps && pkg !in unlockedThisSession
    }

    fun unlock(pkg: String) {
        unlockedThisSession.add(pkg)
    }

    fun reset() {
        unlockedThisSession.clear()
    }
}
