package com.example.kothafinder.repository

import com.example.kothafinder.model.UserModel
import com.example.kothafinder.utils.DbNodes
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.UserRoles
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference

class UserRepoImpl : UserRepo {
    private fun getAuth(): FirebaseAuth? {
        return try {
            FirebaseStatus.getAuth()
        } catch (_: Throwable) {
            null
        }
    }

    private fun getUsersRef(): DatabaseReference? {
        return try {
            FirebaseStatus.getDatabase().getReference(DbNodes.USERS)
        } catch (_: Throwable) {
            null
        }
    }

    override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        val auth = getAuth()
        if (auth == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        try {
            auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Signed in successfully.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        val auth = getAuth()
        if (auth == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, null)
            return
        }
        try {
            auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val uid = task.result?.user?.uid ?: auth.currentUser?.uid
                        if (uid.isNullOrBlank()) {
                            callback(false, "Account created, but user ID is unavailable.", null)
                        } else {
                            callback(true, "Account created successfully.", uid)
                        }
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception), null)
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t), null)
        }
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        val auth = getAuth()
        if (auth == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        try {
            auth.signOut()
            callback(true, "Signed out successfully.")
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        val auth = getAuth()
        if (auth == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        try {
            auth.sendPasswordResetEmail(email.trim())
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Password reset link sent to ${email.trim()}.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        val ref = getUsersRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        if (id.isBlank()) {
            callback(false, "Invalid user ID.")
            return
        }
        model.id = id
        if (model.createdAt <= 0L) {
            model.createdAt = System.currentTimeMillis()
        }
        model.role = when (model.role) {
            UserRoles.SEEKER, UserRoles.OWNER -> model.role
            else -> UserRoles.SEEKER
        }
        try {
            ref.child(id).setValue(model)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Profile saved successfully.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit) {
        val ref = getUsersRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, null)
            return
        }
        if (id.isBlank()) {
            callback(false, "Invalid user ID.", null)
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref.child(id),
            onData = { snapshot ->
                if (!snapshot.exists()) {
                    callback(false, "User profile not found", null)
                    return@readOnceWithTimeout
                }
                val user = try {
                    snapshot.getValue(UserModel::class.java)
                } catch (_: Throwable) {
                    null
                }
                if (user == null) {
                    callback(false, "User profile not found", null)
                } else {
                    if (user.id.isBlank()) {
                        user.id = snapshot.key ?: id
                    }
                    callback(true, "User profile loaded.", user)
                }
            },
            onFailure = { message ->
                callback(false, message, null)
            }
        )
    }

    override fun getAllUsers(callback: (Boolean, String, List<UserModel>) -> Unit) {
        val ref = getUsersRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, emptyList())
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref,
            onData = { snapshot ->
                val users = mutableListOf<UserModel>()
                for (child in snapshot.children) {
                    val user = try {
                        child.getValue(UserModel::class.java)
                    } catch (_: Throwable) {
                        null
                    }
                    if (user != null) {
                        if (user.id.isBlank()) {
                            user.id = child.key.orEmpty()
                        }
                        users.add(user)
                    }
                }
                callback(true, "Users loaded.", users.sortedByDescending { it.createdAt })
            },
            onFailure = { message ->
                callback(false, message, emptyList())
            }
        )
    }

    override fun editProfile(
        id: String,
        name: String,
        phone: String,
        callback: (Boolean, String) -> Unit
    ) {
        val ref = getUsersRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        if (id.isBlank()) {
            callback(false, "Invalid user ID.")
            return
        }
        val updates = mapOf<String, Any?>(
            "name" to name.trim(),
            "phone" to phone.trim()
        )
        try {
            ref.child(id).updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Profile updated successfully.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun updateVerification(
        id: String,
        isVerified: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        val ref = getUsersRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        if (id.isBlank()) {
            callback(false, "Invalid user ID.")
            return
        }
        val updates = mapOf<String, Any?>("isVerified" to isVerified)
        try {
            ref.child(id).updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, if (isVerified) "Owner verified." else "Verification removed.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun getCurrentUserId(): String? {
        return getAuth()?.currentUser?.uid
    }
}
