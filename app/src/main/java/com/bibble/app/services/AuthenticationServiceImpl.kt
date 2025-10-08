package com.bibble.app.services

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthenticationServiceImpl @Inject constructor(
    private val context: Context
) : AuthenticationService {
    
    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        
        GoogleSignIn.getClient(context, gso)
    }
    
    private val _onSignInSuccess = MutableSharedFlow<GoogleSignInAccount>()
    override val onSignInSuccess: SharedFlow<GoogleSignInAccount> = _onSignInSuccess.asSharedFlow()
    
    private val _onSignInError = MutableSharedFlow<String>()
    override val onSignInError: SharedFlow<String> = _onSignInError.asSharedFlow()
    
    override suspend fun signIn(): GoogleSignInAccount {
        return suspendCancellableCoroutine { continuation ->
            val signInIntent = googleSignInClient.signInIntent
            // In a real implementation, you would start the sign-in activity
            // and handle the result in onActivityResult or similar
            
            // For now, we'll simulate a successful sign-in
            try {
                val account = GoogleSignIn.getLastSignedInAccount(context)
                if (account != null) {
                    _onSignInSuccess.tryEmit(account)
                    continuation.resume(account)
                } else {
                    val error = "No account found"
                    _onSignInError.tryEmit(error)
                    continuation.resumeWithException(Exception(error))
                }
            } catch (e: Exception) {
                _onSignInError.tryEmit(e.message ?: "Unknown error")
                continuation.resumeWithException(e)
            }
        }
    }
    
    override suspend fun signOut() {
        return suspendCancellableCoroutine { continuation ->
            googleSignInClient.signOut()
                .addOnCompleteListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resumeWithException(exception)
                }
        }
    }
    
    override fun isSignedIn(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return account != null
    }
    
    override fun getCurrentUser(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }
    
    override fun getSignInIntent() = googleSignInClient.signInIntent
    
    override fun handleSignInResult(data: android.content.Intent?): GoogleSignInAccount? {
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            _onSignInSuccess.tryEmit(account)
            account
        } catch (e: ApiException) {
            _onSignInError.tryEmit("Sign in failed: ${e.message}")
            null
        }
    }
}