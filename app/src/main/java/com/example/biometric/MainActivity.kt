import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor

class MainActivity : ComponentActivity() {

    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupBiometric()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BiometricScreen(
                        onAuthenticate = { authenticate() },
                        onEnroll = { enrollBiometric() }
                    )
                }
            }
        }
    }

    private fun setupBiometric() {
        val executor: Executor = ContextCompat.getMainExecutor(this)

        biometricPrompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                // Success → go to "home" screen or show toast
                // For demo: you can set a state variable
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                // Handle cancel, too many tries, etc.
            }

            override fun onAuthenticationFailed() {
                // Wrong finger/face
            }
        })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Login")
            .setSubtitle("Log in securely")
            .setNegativeButtonText("Use PIN")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()
    }

    private fun authenticate() {
        biometricPrompt.authenticate(promptInfo)
    }

    private val enrollLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        // After enrollment → you can re-check
    }

    private fun enrollBiometric() {
        val intent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
            putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, BIOMETRIC_STRONG)
        }
        enrollLauncher.launch(intent)
    }
}

@Composable
fun BiometricScreen(
    onAuthenticate: () -> Unit,
    onEnroll: () -> Unit
) {
    var status by remember { mutableStateOf("Checking...") }

    LaunchedEffect(Unit) {
        val manager = BiometricManager.from(LocalContext.current)
        status = when (manager.canAuthenticate(BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Biometrics ready ✓"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "No biometrics enrolled"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "No biometric hardware"
            else -> "Biometric not available"
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = status, style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(32.dp))

        if (status.contains("ready")) {
            Button(onClick = onAuthenticate) {
                Text("Login with Biometric")
            }
        } else if (status.contains("No biometrics")) {
            Button(onClick = onEnroll) {
                Text("Enroll Biometric Now")
            }
        }
    }
}