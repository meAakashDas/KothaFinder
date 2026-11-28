package com.example.kothafinder.utils

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.kothafinder.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

object FirebaseStatus {
    const val NOT_CONFIGURED_MESSAGE =
        "Firebase is not connected yet. Add app/google-services.json to enable live authentication and database sync."

    @Volatile
    private var emulatorConfigured = false

    @Volatile
    private var cachedAuth: FirebaseAuth? = null

    @Volatile
    private var cachedDatabase: FirebaseDatabase? = null

    private fun configureEmulatorIfEnabled() {
        if (!BuildConfig.USE_FIREBASE_EMULATOR || emulatorConfigured) return
        synchronized(this) {
            if (emulatorConfigured) return
            try {
                getAuth()
                getDatabase()
                emulatorConfigured = true
            } catch (_: Throwable) {
            }
        }
    }

    fun getAuth(): FirebaseAuth {
        cachedAuth?.let { return it }
        return synchronized(this) {
            cachedAuth?.let { return it }
            FirebaseAuth.getInstance().also { auth ->
                if (BuildConfig.USE_FIREBASE_EMULATOR) {
                    auth.useEmulator("10.0.2.2", 9099)
                }
                cachedAuth = auth
            }
        }
    }

    fun getDatabase(): FirebaseDatabase {
        cachedDatabase?.let { return it }
        return synchronized(this) {
            cachedDatabase?.let { return it }
            FirebaseDatabase.getInstance().also { db ->
                if (BuildConfig.USE_FIREBASE_EMULATOR) {
                    db.useEmulator("10.0.2.2", 9000)
                }
                cachedDatabase = db
            }
        }
    }

    fun isConfigured(context: Context): Boolean {
        return try {
            val ready = FirebaseApp.getApps(context).isNotEmpty()
            if (ready) configureEmulatorIfEnabled()
            ready
        } catch (_: Throwable) {
            false
        }
    }

    fun readableError(throwable: Throwable?): String {
        val raw = throwable?.message?.trim().orEmpty()
        if (raw.isEmpty()) {
            return "Something went wrong. Please try again."
        }
        val lower = raw.lowercase(Locale.US)
        return when {
            lower.contains("invalid-credential") ||
                lower.contains("invalid credential") ||
                lower.contains("wrong-password") ||
                lower.contains("password is invalid") ||
                lower.contains("supplied auth credential is incorrect") ->
                "Incorrect email or password. Please check your credentials and try again."

            lower.contains("email-already-in-use") ||
                lower.contains("already in use") ->
                "An account with this email already exists."

            lower.contains("user-not-found") ||
                lower.contains("no user record") ->
                "No account was found with that email address."

            lower.contains("weak-password") ||
                lower.contains("at least 6 characters") ->
                "Password is too weak. Please use at least 6 characters."

            lower.contains("invalid-email") ||
                lower.contains("badly formatted") ->
                "Please enter a valid email address."

            lower.contains("network") ||
                lower.contains("timeout") ||
                lower.contains("unable to resolve host") ||
                lower.contains("failed to connect") ->
                "Network error. Please check your internet connection and try again."

            lower.contains("permission_denied") ||
                lower.contains("permission denied") ->
                "You do not have permission to perform this action."

            lower.contains("too-many-requests") ||
                lower.contains("unusual activity") ->
                "Too many attempts. Please wait a moment and try again."

            lower.contains("user-disabled") ->
                "This account has been disabled. Please contact support."

            else -> "Unable to complete your request. Please try again."
        }
    }

    fun readOnceWithTimeout(
        query: Query,
        timeoutMs: Long = 6_000L,
        onData: (DataSnapshot) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val finished = AtomicBoolean(false)
        val handler = Handler(Looper.getMainLooper())
        lateinit var listener: ValueEventListener

        val timeoutRunnable = Runnable {
            if (finished.compareAndSet(false, true)) {
                try {
                    query.removeEventListener(listener)
                } catch (_: Throwable) {
                }
                onFailure("Connection timed out. Please check your internet connection and try again.")
            }
        }

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (finished.compareAndSet(false, true)) {
                    handler.removeCallbacks(timeoutRunnable)
                    onData(snapshot)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                if (finished.compareAndSet(false, true)) {
                    handler.removeCallbacks(timeoutRunnable)
                    onFailure(readableError(error.toException()))
                }
            }
        }

        handler.postDelayed(timeoutRunnable, timeoutMs)
        try {
            query.addListenerForSingleValueEvent(listener)
        } catch (t: Throwable) {
            if (finished.compareAndSet(false, true)) {
                handler.removeCallbacks(timeoutRunnable)
                onFailure(readableError(t))
            }
        }
    }
}
