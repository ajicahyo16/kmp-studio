package studio.starter.android

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

private const val WEB_CLIENT_ID =
    "569654843049-ubbjje8kfivsaigv9hinuqe6mq0ntcqp.apps.googleusercontent.com"

class GoogleIdentityProvider(context: Context) {
    private val credentialManager = CredentialManager.create(context)

    suspend fun requestIdToken(context: Context): String? {
        try {
            val option = GetSignInWithGoogleOption.Builder(WEB_CLIENT_ID).build()
            val result = credentialManager.getCredential(
                context = context,
                request = GetCredentialRequest.Builder()
                    .addCredentialOption(option)
                    .build()
            )
            val credential = result.credential as? CustomCredential
                ?: throw GoogleLoginException("Respons login Google tidak dikenali.")
            if (credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                throw GoogleLoginException("Credential yang dipilih bukan Google ID.")
            }
            return GoogleIdTokenCredential.createFrom(credential.data).idToken
        } catch (error: GetCredentialCancellationException) {
            throw GoogleLoginException("Login Google dibatalkan.", error)
        } catch (error: NoCredentialException) {
            throw GoogleLoginException(
                "Tidak ada akun Google yang tersedia. Tambahkan akun Google di perangkat lalu coba lagi.",
                error
            )
        } catch (error: GetCredentialProviderConfigurationException) {
            Log.e("SebelahGoogleAuth", "Credential provider is not configured.", error)
            throw GoogleLoginException(
                "Google Credential Provider belum tersedia atau perlu diperbarui.",
                error
            )
        } catch (error: GetCredentialException) {
            Log.e(
                "SebelahGoogleAuth",
                "Credential Manager failed: type=${error.type}, message=${error.message}",
                error
            )
            val configurationProblem = error.message.orEmpty().contains(
                "developer",
                ignoreCase = true
            ) || error.message.orEmpty().contains("28444")
            throw GoogleLoginException(
                if (configurationProblem) {
                    "Konfigurasi OAuth Android belum cocok dengan package atau SHA-1 aplikasi."
                } else {
                    "Google tidak dapat menyelesaikan login (${error.type})."
                },
                error
            )
        }
    }

    suspend fun clearState() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }
}

class GoogleLoginException(message: String, cause: Throwable? = null) :
    IllegalStateException(message, cause)
