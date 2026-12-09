package io.github.sayach.dshmobile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle

/**
 * Trampoline for the external `dshmobile://session/...` link.
 *
 * It resolves the URI, then hands the bounded route and the target computer to the single
 * [MainActivity] with the same reuse flags a task notification uses. Keeping the entry in a
 * separate, no-display activity leaves MainActivity's standard launch behaviour and every
 * existing caller untouched.
 */
class SessionLinkActivity : Activity() {
    /** Every Activity applies the App language, even one that only forwards an Intent. */
    override fun attachBaseContext(newBase: Context) {
        val language = newBase.getSharedPreferences(LocalePreference.PREFERENCES_NAME, MODE_PRIVATE)
            .getString(LocalePreference.KEY, null)
        super.attachBaseContext(LocalePreference.wrap(newBase, language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = intent?.data
        val link = data?.let {
            NativeBridgePolicy.parseSessionLink(
                scheme = it.scheme,
                authority = it.authority,
                pathSegments = it.pathSegments,
                query = it.query,
                fragment = it.fragment,
            )
        }
        val forward = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (link != null) {
                putExtra(NativeBridgePolicy.EXTRA_NOTIFICATION_NAVIGATE, link.route)
                putExtra(EXTRA_SESSION_LINK_TARGET, link.mode.name + ":" + link.instancePrefix)
            }
        }
        startActivity(forward)
        finish()
    }

    companion object {
        /** `MODE:instanceIdPrefix`, written only by this trampoline. */
        const val EXTRA_SESSION_LINK_TARGET = "session_link_target"
    }
}
