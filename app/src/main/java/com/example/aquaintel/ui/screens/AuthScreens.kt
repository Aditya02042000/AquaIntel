package com.example.aquaintel.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.aquaintel.R
import com.example.aquaintel.data.model.User
import com.example.aquaintel.ui.components.AppTextField
import com.example.aquaintel.ui.components.TopBarWithBack
import com.example.aquaintel.ui.theme.*
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.FacebookSdk
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onGuestLogin: () -> Unit = {},
    onSignUp: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()
    val facebookAppId = stringResource(R.string.facebook_app_id)

    val callbackManager = remember { CallbackManager.Factory.create() }

    DisposableEffect(Unit) {
        if (FacebookSdk.isInitialized()) {
            LoginManager.getInstance().registerCallback(
                callbackManager,
                object : FacebookCallback<LoginResult> {
                    override fun onSuccess(result: LoginResult) {
                        isLoading = true
                        val credential = FacebookAuthProvider.getCredential(result.accessToken.token)
                        auth.signInWithCredential(credential)
                            .addOnSuccessListener {
                                isLoading = false
                                onLogin()
                            }
                            .addOnFailureListener { e ->
                                isLoading = false
                                errorMessage = e.localizedMessage ?: "Facebook Login Failed"
                            }
                    }
                    override fun onCancel() { isLoading = false }
                    override fun onError(error: FacebookException) {
                        isLoading = false
                        errorMessage = error.localizedMessage ?: "Facebook Error"
                    }
                }
            )
        }
        onDispose {
            if (FacebookSdk.isInitialized()) {
                LoginManager.getInstance().unregisterCallback(callbackManager)
            }
        }
    }

    fun signInWithGoogle() {
        errorMessage = ""
        isLoading = true
        scope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("YOUR_WEB_CLIENT_ID_HERE")
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(
                    request = request,
                    context = activity ?: context
                )
                val cred = result.credential
                if (cred is CustomCredential &&
                    cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(cred.data)
                    val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                    auth.signInWithCredential(firebaseCred)
                        .addOnSuccessListener {
                            isLoading = false
                            onLogin()
                        }
                        .addOnFailureListener { e ->
                            isLoading = false
                            errorMessage = e.localizedMessage ?: "Google Sign In Failed"
                        }
                } else {
                    isLoading = false
                    errorMessage = "Unsupported credential type"
                }
            } catch (e: GetCredentialException) {
                isLoading = false
                errorMessage = e.localizedMessage ?: "Google Sign In Cancelled"
            } catch (e: Exception) {
                isLoading = false
                errorMessage = e.localizedMessage ?: "Google Sign In Error"
            }
        }
    }

    fun signInWithFacebook() {
        if (facebookAppId.startsWith("YOUR_") || facebookAppId.isBlank()) {
            errorMessage = "Facebook App ID is not configured in strings.xml."
            return
        }
        if (!FacebookSdk.isInitialized()) {
            FacebookSdk.fullyInitialize()
        }
        activity?.let {
            LoginManager.getInstance().logInWithReadPermissions(it, callbackManager, listOf("email", "public_profile"))
        }
    }

    fun signInWithTwitter() {
        if (activity == null) return
        isLoading = true
        val provider = OAuthProvider.newBuilder("twitter.com")
        auth.startActivityForSignInWithProvider(activity, provider.build())
            .addOnSuccessListener {
                isLoading = false
                onLogin()
            }
            .addOnFailureListener { e ->
                isLoading = false
                errorMessage = e.localizedMessage ?: "Twitter Login Failed"
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(Brush.verticalGradient(listOf(ForestGreen, LeafGreen)))
        ) {
            val bgColor = MaterialTheme.colorScheme.background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.78f)
                    cubicTo(
                        size.width * 0.25f, size.height,
                        size.width * 0.75f, size.height * 0.6f,
                        size.width, size.height * 0.82f
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, bgColor)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(68.dp).background(White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(40.dp)) {
                        val cx = size.width / 2
                        val cy = size.height / 2
                        val r = size.width * 0.38f
                        drawRoundRect(
                            color = White,
                            topLeft = Offset(cx - r * 0.28f, cy - r),
                            size = Size(r * 0.56f, r * 2f),
                            cornerRadius = CornerRadius(r * 0.14f)
                        )
                        drawRoundRect(
                            color = White,
                            topLeft = Offset(cx - r, cy - r * 0.28f),
                            size = Size(r * 2f, r * 0.56f),
                            cornerRadius = CornerRadius(r * 0.14f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "AquaIntel", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = White)
                Text(text = "Sign in to continue", fontSize = 13.sp, color = White.copy(alpha = 0.75f))
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Welcome back",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                AppTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = "Email",
                    leadingIcon = Icons.Default.Email
                )

                AppTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = !showPass,
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                imageVector = if (showPass) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    }
                )

                AnimatedVisibility(visible = errorMessage.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = CoralRed.copy(alpha = 0.1f))) {
                        Text(text = errorMessage, color = CoralRed, modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = {
                        errorMessage = ""
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "Please fill all fields"
                        } else {
                            isLoading = true
                            auth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener {
                                    isLoading = false
                                    onLogin()
                                }
                                .addOnFailureListener { e ->
                                    isLoading = false
                                    errorMessage = e.localizedMessage ?: "Login Failed"
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = White, strokeWidth = 2.dp)
                    } else {
                        Text(text = "Sign In", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SocialLoginButton(
                        modifier = Modifier.weight(1f),
                        label = "Google",
                        borderColor = GrayMid.copy(alpha = 0.2f),
                        enabled = !isLoading,
                        icon = { Icon(painter = painterResource(R.drawable.google), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(20.dp)) },
                        onClick = { signInWithGoogle() }
                    )
                    SocialLoginButton(
                        modifier = Modifier.weight(1f),
                        label = "Facebook",
                        borderColor = GrayMid.copy(alpha = 0.2f),
                        enabled = !isLoading,
                        icon = { Icon(painter = painterResource(R.drawable.facebook), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(20.dp)) },
                        onClick = { signInWithFacebook() }
                    )
                    SocialLoginButton(
                        modifier = Modifier.weight(1f),
                        label = "Twitter",
                        borderColor = GrayMid.copy(alpha = 0.2f),
                        enabled = !isLoading,
                        icon = { Icon(painter = painterResource(R.drawable.twitter), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp)) },
                        onClick = { signInWithTwitter() }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Don't have an account?", color = MaterialTheme.colorScheme.onSurface)
                    TextButton(onClick = onSignUp) {
                        Text(text = "Sign Up", color = LeafGreen)
                    }
                }

                OutlinedButton(
                    onClick = onGuestLogin,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LeafGreen.copy(alpha = 0.5f))
                ) {
                    Text("Continue as Guest (Demo)", color = LeafGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun SocialLoginButton(
    modifier: Modifier = Modifier,
    label: String,
    borderColor: Color,
    enabled: Boolean,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(width = 1.dp, color = borderColor),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icon()
            Text(text = label, fontSize = 10.sp, color = GrayMid, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun SignUpScreen(
    onSignUp: (User) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val auth = remember { FirebaseAuth.getInstance() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBarWithBack(
                title = "Create Account",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Join AquaIntel",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Start tracking your health today",
                fontSize = 14.sp,
                color = GrayMid
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Full Name",
                leadingIcon = Icons.Default.Person
            )

            AppTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email",
                leadingIcon = Icons.Default.Email
            )

            AppTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true
            )

            AppTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = "Confirm Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true
            )

            if (errorMessage.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CoralRed.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = errorMessage, color = CoralRed, modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                }
            }

            Button(
                onClick = {
                    errorMessage = ""
                    if (name.isBlank() || email.isBlank() || password.isBlank()) {
                        errorMessage = "Please fill all fields"
                        return@Button
                    }
                    if (password.length < 6) {
                        errorMessage = "Password must be at least 6 characters"
                        return@Button
                    }
                    if (password != confirmPassword) {
                        errorMessage = "Passwords do not match"
                        return@Button
                    }

                    isLoading = true
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            isLoading = false
                            val newUser = User(
                                name = name,
                                email = email,
                                joinDate = java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
                                healthScore = 75
                            )
                            onSignUp(newUser)
                        }
                        .addOnFailureListener { e ->
                            isLoading = false
                            errorMessage = e.localizedMessage ?: "Sign up failed"
                        }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text("Create Account", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
