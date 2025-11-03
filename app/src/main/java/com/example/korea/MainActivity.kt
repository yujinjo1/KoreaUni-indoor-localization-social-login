package com.example.korea

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.korea.ui.theme.KoreaTheme
import com.kakao.sdk.user.UserApiClient
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import java.security.MessageDigest
import com.navercorp.nid.NaverIdLoginSDK
import com.navercorp.nid.oauth.OAuthLoginCallback


class MainActivity : ComponentActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        printKeyHash(this)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
        auth = FirebaseAuth.getInstance()

        // ✅ 자동 로그인 방지
        auth.signOut()
        googleSignInClient.signOut()


        setContent {
            KoreaTheme {
                val currentUser = remember { mutableStateOf(auth.currentUser) }
                val navController = rememberNavController()

                // 🔹 Firebase 로그인 상태 감시 (구글용)
                LaunchedEffect(Unit) {
                    auth.addAuthStateListener { firebaseAuth ->
                        currentUser.value = firebaseAuth.currentUser
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = if (currentUser.value != null) "home" else "login"
                ) {
                    composable("login") {
                        SocialLoginScreen(
                            onLoginSuccess = { nickname ->
                                Toast.makeText(
                                    this@MainActivity,
                                    "환영합니다, ${nickname ?: "사용자"} 님!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                // ✅ 로그인 성공 시 홈으로 이동 (카카오 + 구글 공통)
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onLoginFail = { message ->
                                Toast.makeText(
                                    this@MainActivity,
                                    "로그인 실패: $message",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onGoogleLogin = { signInWithGoogle() }
                        )
                    }

                    composable("home") {
                        HomeScreen(
                            onLogout = {
                                auth.signOut()
                                googleSignInClient.signOut()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // ✅ 구글 로그인 시작
    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, 1001)
    }

    // ✅ 구글 로그인 결과 처리
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                Log.d("GoogleLogin", "구글 계정 가져옴: ${account.email}")
                firebaseAuthWithGoogle(account)
            } catch (e: ApiException) {
                Log.e("GoogleLogin", "Google 로그인 실패: ${e.statusCode}", e)
                Toast.makeText(this, "Google 로그인 실패 (code: ${e.statusCode})", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ✅ Firebase 인증
    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount?) {
        val credential = GoogleAuthProvider.getCredential(account?.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    Toast.makeText(this, "Google 로그인 성공: ${user?.displayName}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "로그인 실패", Toast.LENGTH_SHORT).show()
                }
            }
    }
}

@Composable
fun SocialLoginScreen(
    onLoginSuccess: (String?) -> Unit,
    onLoginFail: (String) -> Unit,
    onGoogleLogin: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ✅ 카카오 로그인
        Button(
            onClick = {
                if (UserApiClient.instance.isKakaoTalkLoginAvailable(activity)) {
                    UserApiClient.instance.loginWithKakaoTalk(activity) { token, error ->
                        if (error != null) onLoginFail(error.message ?: "카카오 로그인 실패")
                        else fetchUserInfo(onLoginSuccess)
                    }
                } else {
                    UserApiClient.instance.loginWithKakaoAccount(activity) { token, error ->
                        if (error != null) onLoginFail(error.message ?: "카카오 로그인 실패")
                        else fetchUserInfo(onLoginSuccess)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text("카카오 로그인", style = MaterialTheme.typography.bodyLarge)
        }

        // ✅ 구글 로그인
        Button(
            onClick = onGoogleLogin,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text("Google 로그인", style = MaterialTheme.typography.bodyLarge)
        }



// ✅ 네이버 로그인
        Button(
                    onClick = {
                        val activity = context as ComponentActivity

                        // 초기화
                        NaverIdLoginSDK.initialize(
                            context,
                            "9bXw0KRj2PnMLIgKBTIc",   // Client ID
                            "BS2AbgJ259",             // Client Secret
                            "korea"                   // 앱 이름
                        )

                        // 로그인 시도
                        NaverIdLoginSDK.authenticate(activity, object : OAuthLoginCallback {
                            override fun onSuccess() {
                                val accessToken = NaverIdLoginSDK.getAccessToken()
                                Log.d("NaverLogin", "AccessToken: $accessToken")
                                Toast.makeText(context, "네이버 로그인 성공!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess("Naver 사용자") // ✅ 로그인 성공 시 화면 전환
                            }

                            override fun onFailure(httpStatus: Int, message: String) {
                                Toast.makeText(context, "로그인 실패: $message", Toast.LENGTH_SHORT).show()
                            }

                            override fun onError(errorCode: Int, message: String) {
                                onFailure(errorCode, message)
                            }
                        })
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text("Naver 로그인", style = MaterialTheme.typography.bodyLarge)
                }

    }
}

private fun fetchUserInfo(onLoginSuccess: (String?) -> Unit) {
    UserApiClient.instance.me { user, error ->
        if (error != null) {
            onLoginSuccess(null)
        } else {
            val nickname = user?.kakaoAccount?.profile?.nickname ?: "이름 없음"
            Log.d("KakaoUser", "닉네임: $nickname")
            onLoginSuccess(nickname)
        }
    }
}

@Composable
fun HomeScreen(onLogout: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎉 로그인 성공! 홈 화면입니다.", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onLogout) {
                Text("로그아웃")
            }
        }
    }
}

fun printKeyHash(context: Context) {
    try {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNING_CERTIFICATES
        )
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val signatures = info.signingInfo?.apkContentsSigners
            signatures?.forEach { signature ->
                val md = MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val keyHash = String(Base64.encode(md.digest(), 0))
                Log.d("KakaoKeyHash", keyHash)
            }
        } else {
            val signatures = info.signatures
            signatures?.forEach { signature ->
                val md = MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val keyHash = String(Base64.encode(md.digest(), 0))
                Log.d("KakaoKeyHash", keyHash)
            }
        }
    } catch (e: Exception) {
        Log.e("KakaoKeyHash", "Error printing KeyHash", e)
    }
}
