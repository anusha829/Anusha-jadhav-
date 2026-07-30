package com.anusha.blooodbridge.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.UUID

class AuthManager(private val context: Context) {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val credentialManager = CredentialManager.create(context)
    
    companion object {
        const val WEB_CLIENT_ID = "976125141480-geb57ch6p3klcjfivfh8oqgrnnqhbd8c.apps.googleusercontent.com"
        const val TAG = "AuthManager"
    }

    suspend fun signInWithGoogle(): String? {
        return try {
            val rawNonce = UUID.randomUUID().toString()
            val bytes = rawNonce.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

            val googleIdOption = GetSignInWithGoogleOption.Builder(WEB_CLIENT_ID)
                .setNonce(hashedNonce)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val activityContext = context.getActivity() ?: context

            val result = credentialManager.getCredential(
                request = request,
                context = activityContext
            )

            handleSignIn(result, rawNonce)
        } catch (e: GetCredentialException) {
            Log.e(TAG, "GetCredentialException", e)
            "Credential Error: ${e.message}"
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            "Sign-In Error: ${e.message}"
        }
    }

    private suspend fun handleSignIn(result: GetCredentialResponse, rawNonce: String): String? {
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, rawNonce)
                val authResult = auth.signInWithCredential(firebaseCredential).await()
                
                val user = authResult.user
                if (user != null) {
                    // Create or update user in Firestore
                    val userData = hashMapOf(
                        "uid" to user.uid,
                        "email" to user.email,
                        "displayName" to user.displayName,
                        "photoUrl" to user.photoUrl?.toString(),
                        "lastLogin" to System.currentTimeMillis()
                    )
                    
                    firestore.collection("users").document(user.uid)
                        .set(userData)
                        .await()
                    
                    return null // Success
                }
            } catch (e: GoogleIdTokenParsingException) {
                Log.e(TAG, "Received an invalid google id token response", e)
                return "Invalid ID token response: ${e.message}"
            } catch (e: Exception) {
                Log.e(TAG, "Firebase auth failed", e)
                return "Firebase Error: ${e.message}"
            }
        } else {
            Log.e(TAG, "Unexpected type of credential")
            return "Unexpected credential type"
        }
        return "Unknown error occurred"
    }

    private tailrec fun Context.getActivity(): android.app.Activity? = when (this) {
        is android.app.Activity -> this
        is android.content.ContextWrapper -> baseContext.getActivity()
        else -> null
    }
}
