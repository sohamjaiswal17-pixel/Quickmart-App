package com.example.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Firebase Authentication + Jetpack Credential Manager service.
 * Uses the Google Web Client ID from google-services.json to obtain a Google ID token
 * and exchanges it for a FirebaseAuth session.
 */
object GoogleAuthManager {
  const val OAUTH_CLIENT_ID = "389863727470-9p7l4ffjj18b1ng4vjilo4ugocb6a39u.apps.googleusercontent.com"
  const val PROJECT_ID = "quickmart-website-86f55"
  const val PROJECT_NUMBER = "389863727470"

  private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

  fun currentUser(): FirebaseUser? = firebaseAuth.currentUser

  fun signOut() {
    firebaseAuth.signOut()
  }

  /**
   * Triggers Jetpack Credential Manager for Google Sign-In, then signs into FirebaseAuth
   * with the resulting Google ID token.
   */
  suspend fun signInWithCredentialManager(
    context: Context,
    onSuccess: (email: String, name: String, photoUrl: String?) -> Unit,
    onError: (String) -> Unit
  ) {
    try {
      val credentialManager = CredentialManager.create(context)
      val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(OAUTH_CLIENT_ID)
        .build()

      val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInWithGoogleOption)
        .build()

      val response = credentialManager.getCredential(
        request = request,
        context = context
      )

      val credential = response.credential
      if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

        val authResult = signInWithFirebaseCredential(firebaseCredential)
        authResult.fold(
          onSuccess = { user ->
            val email = user.email ?: googleIdTokenCredential.id
            val displayName = user.displayName ?: googleIdTokenCredential.displayName ?: email.substringBefore('@')
            val photoUrl = user.photoUrl?.toString() ?: googleIdTokenCredential.profilePictureUri?.toString()
            onSuccess(email, displayName, photoUrl)
          },
          onFailure = { err ->
            onError(err.localizedMessage ?: "Firebase authentication failed")
          }
        )
      } else {
        onError("Unsupported credential type: ${credential.type}")
      }
    } catch (_: GetCredentialCancellationException) {
      onError("Sign-in was cancelled by user")
    } catch (e: GetCredentialException) {
      onError(e.message ?: "Unable to verify Google account on this device")
    } catch (e: Exception) {
      onError(e.message ?: "Authentication error")
    }
  }

  private suspend fun signInWithFirebaseCredential(
    credential: com.google.firebase.auth.AuthCredential
  ): Result<FirebaseUser> = suspendCancellableCoroutine { cont ->
    firebaseAuth.signInWithCredential(credential)
      .addOnSuccessListener { result ->
        val user = result.user
        if (user != null) {
          cont.resume(Result.success(user))
        } else {
          cont.resume(Result.failure(IllegalStateException("Firebase user was null after sign-in")))
        }
      }
      .addOnFailureListener { exception ->
        cont.resume(Result.failure(exception))
      }
  }
}
