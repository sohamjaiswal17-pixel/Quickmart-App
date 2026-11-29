package com.example.data.repository

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Firebase Authentication + Jetpack Credential Manager service.
 *
 * The Google **Web client ID** is stored in `res/values/strings.xml` as
 * `R.string.web_client_id`.  This value must match the Web‑client entry in
 * `google-services.json`.
 */
object GoogleAuthManager {

    /** Non‑secret project constants (kept for possible future use). */
    const val PROJECT_ID = "quickmart-website-86f55"
    const val PROJECT_NUMBER = "389863727470"

    /** Lazy singleton of FirebaseAuth – safe to call from any thread. */
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    /** Current signed‑in Firebase user, or `null` if none. */
    fun currentUser(): FirebaseUser? = firebaseAuth.currentUser

    /** Sign out of Firebase (and consequently clears the credential manager state). */
    fun signOut() {
        firebaseAuth.signOut()
    }

    /**
     * Starts Google sign‑in via **Jetpack Credential Manager**, exchanges the returned
     * ID token for a Firebase credential and returns the user’s basic profile.
     *
     * @param context   Android context (usually an Activity or Compose LocalContext).
     * @param onSuccess Called with `(email, displayName, photoUrl?)` on successful sign‑in.
     * @param onError   Called with a human‑readable error message if anything fails.
     */
    suspend fun signInWithCredentialManager(
        context: Context,
        onSuccess: (email: String, name: String, photoUrl: String?) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            // 1️⃣ Build the CredentialManager request using the **Web client ID**
            val credentialManager = CredentialManager.create(context)
            val webClientId = context.getString(R.string.web_client_id)

            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            // 2️⃣ Prompt the user (system UI) and obtain the credential
            val response = credentialManager.getCredential(
                request = request,
                context = context
            )
            val credential = response.credential

            // 3️⃣ Verify we got a Google‑ID‑Token credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                // 4️⃣ Convert the ID token to a Firebase credential
                val firebaseCredential = GoogleAuthProvider.getCredential(
                    googleIdTokenCredential.idToken,
                    null
                )

                // 5️⃣ Sign‑in to Firebase
                val authResult = signInWithFirebaseCredential(firebaseCredential)
                authResult.fold(
                    onSuccess = { user ->
                        // Prefer Firebase‑provided data; fall back to Google data if needed
                        val email = user.email ?: googleIdTokenCredential.id
                        val displayName = user.displayName
                            ?: googleIdTokenCredential.displayName
                            ?: email.substringBefore('@')
                        val photoUrl = user.photoUrl?.toString()
                            ?: googleIdTokenCredential.profilePictureUri?.toString()
                        onSuccess(email, displayName, photoUrl)
                    },
                    onFailure = { err ->
                        Log.e("GoogleAuth", "Firebase sign‑in failed", err)
                        onError(err.localizedMessage ?: "Firebase authentication failed")
                    }
                )
            } else {
                onError("Unsupported credential type: ${credential.type}")
            }
        } catch (_: GetCredentialCancellationException) {
            onError("Sign‑in was cancelled by the user")
        } catch (e: GetCredentialException) {
            Log.e("GoogleAuth", "Credential error", e)
            onError(e.message ?: "Unable to verify Google account on this device")
        } catch (e: Exception) {
            Log.e("GoogleAuth", "Unexpected error", e)
            onError(e.message ?: "Authentication error")
        }
    }

    /**
     * Thin wrapper around `FirebaseAuth.signInWithCredential` that returns a Kotlin
     * `Result<FirebaseUser>`.  It runs in a cancellable coroutine so callers can
     * safely `await` it from Compose or other coroutine scopes.
     */
    private suspend fun signInWithFirebaseCredential(
        credential: com.google.firebase.auth.AuthCredential
    ): Result<FirebaseUser> = suspendCancellableCoroutine { cont ->
        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user != null) cont.resume(Result.success(user))
                else cont.resume(
                    Result.failure(
                        IllegalStateException("Firebase user was null after sign‑in")
                    )
                )
            }
            .addOnFailureListener { exception ->
                cont.resume(Result.failure(exception))
            }
    }
}
