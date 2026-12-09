package io.github.sayach.dshmobile

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins the two halves of the external Session link: the trampoline that validates it and the
 * Activity that consumes the target computer. A helper nobody calls is the failure these catch.
 */
class SessionLinkWiringTest {
    @Test
    fun theTrampolineValidatesAndForwardsTheLink() {
        val source = source("SessionLinkActivity.kt")
        assertTrue(source.contains("NativeBridgePolicy.parseSessionLink("))
        assertTrue(source.contains("putExtra(NativeBridgePolicy.EXTRA_NOTIFICATION_NAVIGATE, link.route)"))
        assertTrue(source.contains("EXTRA_SESSION_LINK_TARGET"))
        assertTrue(source.contains("FLAG_ACTIVITY_CLEAR_TOP"))
        assertTrue(source.contains("FLAG_ACTIVITY_SINGLE_TOP"))
        assertTrue("the trampoline must not stay on the back stack", source.contains("finish()"))
    }

    @Test
    fun theActivityConsumesTheTargetAndCanSwitchComputers() {
        val source = source("MainActivity.kt")
        assertTrue(source.contains("parseSessionTarget(intent)"))
        assertTrue(source.contains("removeExtra(SessionLinkActivity.EXTRA_SESSION_LINK_TARGET)"))
        assertTrue(source.contains("matchesSessionTarget"))
        assertTrue(source.contains("connectPairedDevice(record)"))
        assertTrue(source.contains("STATE_PENDING_SESSION_TARGET"))
    }

    private fun source(name: String): String =
        generateSequence(File(requireNotNull(System.getProperty("user.dir")))) { it.parentFile }
            .flatMap { base ->
                listOf("src/main", "app/src/main", "apps/mobile/android/app/src/main").asSequence()
                    .map { File(base, "$it/java/io/github/sayach/dshmobile/$name") }
            }
            .first { it.isFile }
            .readText()
}
