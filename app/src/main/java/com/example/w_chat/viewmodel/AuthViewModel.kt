import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest

class AuthViewModel : ViewModel() {
    private val auth = Firebase.auth

    var user by mutableStateOf(auth.currentUser)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }

    init { auth.addAuthStateListener(listener) }

    override fun onCleared() { auth.removeAuthStateListener(listener) }

    fun signIn(email: String, password: String) {
        if (!validate(email, password)) return
        loading = true; error = null
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                loading = false
                if (!task.isSuccessful) error = task.exception?.localizedMessage
            }
    }

    fun signUp(name: String, email: String, password: String) {
        if (name.isBlank()) { error = "Enter your name"; return }
        if (!validate(email, password)) return
        loading = true; error = null
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val profile = userProfileChangeRequest { displayName = name.trim() }
                    task.result.user?.updateProfile(profile)?.addOnCompleteListener {
                        loading = false
                        user = auth.currentUser // refresh so the name is available
                    }
                } else {
                    loading = false
                    error = task.exception?.localizedMessage
                }
            }
    }

    fun signOut() = auth.signOut()

    private fun validate(email: String, password: String): Boolean {
        error = when {
            email.isBlank() || password.isBlank() -> "Email and password are required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        return error == null
    }
}