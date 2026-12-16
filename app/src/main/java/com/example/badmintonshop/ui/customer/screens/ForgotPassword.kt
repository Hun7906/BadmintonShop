package com.example.badmintonshop.ui.customer.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.ui.theme.MidnightNavy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

private data class Delivery(val channel: String)
private interface RecoveryApi {
    @POST("api/v1/auth/forgot-password")
    suspend fun request(@Body data: Map<String, String>): retrofit2.Response<Delivery>
    @POST("api/v1/auth/reset-password")
    suspend fun reset(@Body data: Map<String, String>): retrofit2.Response<Unit>
}

// Use the configured emulator URL without the app's BODY logging interceptor.
private val recovery by lazy {
    Retrofit.Builder().baseUrl(ApiClient.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create()).build().create(RecoveryApi::class.java)
}

@Composable
internal fun ForgotPasswordLink(initialEmail: String, enabled: Boolean, onDone: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        TextButton(enabled = enabled, onClick = { open = true }) {
            Text("Quên mật khẩu?", color = MidnightNavy, fontWeight = FontWeight.Bold)
        }
    }
    if (open) RecoveryDialog(initialEmail, { open = false }) {
        open = false
        onDone(it)
    }
}

@Composable
private fun RecoveryDialog(initialEmail: String, close: () -> Unit, done: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf(initialEmail.trim()) }
    var channel by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var success by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(seconds) {
        if (seconds > 0) {
            delay(1000)
            seconds--
        }
    }
    fun submit(sendCode: Boolean) {
        if (busy) return
        error = when {
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Vui lòng nhập email hợp lệ."
            !sendCode && code.length != 6 -> "Nhập đủ 6 chữ số."
            !sendCode && (password.trim().length < 6 || password.toByteArray().size > 72) ->
                "Mật khẩu cần ít nhất 6 ký tự và tối đa 72 byte."
            !sendCode && password != repeatPassword -> "Hai mật khẩu chưa khớp."
            else -> ""
        }
        if (error.isNotEmpty()) return
        busy = true
        scope.launch {
            try {
                val data = mapOf("email" to email.trim())
                if (sendCode) {
                    val response = recovery.request(data)
                    if (response.isSuccessful) {
                        channel = response.body()?.channel ?: "email"
                        seconds = 60
                        code = ""
                    } else error = ApiClient.extractErrorMessage(response, "Không thể yêu cầu mã")
                } else {
                    val response = recovery.reset(data + mapOf("code" to code, "password" to password))
                    if (response.isSuccessful) {
                        password = ""
                        repeatPassword = ""
                        code = ""
                        success = true
                    } else error = ApiClient.extractErrorMessage(response, "Không thể đổi mật khẩu")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error = "Không kết nối được máy chủ. Kiểm tra Backend và ADB."
            } finally {
                busy = false
            }
        }
    }
    fun exit() {
        if (!busy) {
            if (success) done(email.trim()) else close()
        }
    }
    AlertDialog(
        onDismissRequest = { exit() },
        title = { Text(if (success) "Đã đổi mật khẩu" else "Quên mật khẩu?", color = MidnightNavy, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (success) {
                    Text("Hãy đăng nhập bằng mật khẩu mới của bạn.")
                } else {
                    OutlinedTextField(email, { email = it; error = "" }, label = { Text("Email đã đăng ký") },
                        readOnly = channel.isNotEmpty(), enabled = !busy, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    if (channel.isNotEmpty()) {
                        Text(if (channel == "console") "Nếu tài khoản tồn tại, xem mã 6 số trong CMD đang chạy npm start. Mã có hiệu lực 5 phút."
                            else "Nếu tài khoản tồn tại, hãy kiểm tra email và thư rác. Mã có hiệu lực 5 phút.")
                        OutlinedTextField(code, { code = it.filter { c -> c in '0'..'9' }.take(6); error = "" },
                            label = { Text("Mã xác nhận") }, singleLine = true, enabled = !busy,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
                        OutlinedTextField(password, { password = it; error = "" }, label = { Text("Mật khẩu mới") },
                            singleLine = true, enabled = !busy, visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                        OutlinedTextField(repeatPassword, { repeatPassword = it; error = "" }, label = { Text("Nhập lại mật khẩu") },
                            singleLine = true, enabled = !busy, visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                        TextButton(onClick = { submit(true) }, enabled = !busy && seconds == 0) {
                            Text(if (seconds > 0) "Gửi lại mã sau ${seconds}s" else "Gửi lại mã")
                        }
                    }
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = { if (success) exit() else submit(channel.isEmpty()) },
                colors = ButtonDefaults.buttonColors(containerColor = MidnightNavy)) {
                Text(when {
                    busy -> "Đang xử lý…"
                    success -> "Đăng nhập"
                    channel.isEmpty() -> "Nhận mã"
                    else -> "Đổi mật khẩu"
                })
            }
        },
        dismissButton = { if (!success) TextButton(onClick = { exit() }, enabled = !busy) { Text("Hủy") } }
    )
}
