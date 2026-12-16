package com.example.badmintonshop.ui.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.badmintonshop.data.api.AdminProfileUpdate
import com.example.badmintonshop.data.api.ApiClient
import com.example.badmintonshop.data.model.User
import com.example.badmintonshop.data.model.UserRole
import com.example.badmintonshop.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun AccountProfileScreen(
    expectedRole: UserRole,
    onClose: () -> Unit,
    onOrders: () -> Unit,
    expectedId: String? = null,
    onSaved: (User) -> Unit = {}
) {
    val admin = expectedRole == UserRole.ADMIN
    val palette = MaterialTheme.colorScheme
    val header = if (admin) AdminCardBg else MidnightNavy
    val photoStore = if (admin) "admin_photos" else "customer_photos"
    val context = LocalContext.current
    val prefs = remember(context, photoStore) { context.getSharedPreferences(photoStore, Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var user by remember { mutableStateOf<User?>(null) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var avatar by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var leave by remember { mutableStateOf<(() -> Unit)?>(null) }
    val dirty = user?.let {
        name != it.name || phone != it.phone.orEmpty() || address != it.address.orEmpty() || pending != null
    } ?: false

    fun navigate(action: () -> Unit) {
        if (!busy) {
            if (dirty) leave = action else action()
        }
    }
    BackHandler { if (user == null) onClose() else navigate(onClose) }
    leave?.let { action ->
        AlertDialog(
            onDismissRequest = { leave = null },
            title = { Text("Bỏ thay đổi chưa lưu?") },
            confirmButton = { TextButton(onClick = { leave = null; action() }) { Text("Bỏ thay đổi") } },
            dismissButton = { TextButton(onClick = { leave = null }) { Text("Tiếp tục sửa") } }
        )
    }
    fun fill(account: User) {
        user = account
        name = account.name
        phone = account.phone.orEmpty()
        address = account.address.orEmpty()
        avatar = prefs.getString(account.id, null)
    }
    LaunchedEffect(attempt) {
        busy = true
        error = null
        try {
            val response = ApiClient.apiService.getMe()
            val account = response.body()
            if (response.isSuccessful && account != null && account.role == expectedRole && (expectedId == null || account.id == expectedId)) {
                fill(account)
            } else error = ApiClient.extractErrorMessage(response, "Không tải được hồ sơ")
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            error = "Không tải được hồ sơ. Hãy kiểm tra kết nối máy chủ."
        } finally {
            busy = false
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pending = uri
            saved = false
            error = null
        }
    }
    fun save(account: User) {
        saved = false
        error = null
        if (name.isBlank()) {
            error = "Vui lòng nhập họ tên."
            return
        }
        val photo = pending
        val previous = avatar
        busy = true
        scope.launch {
            try {
                val result = ApiClient.apiService.updateAdminProfile(
                    AdminProfileUpdate(name.trim(), phone.trim(), address.trim())
                )
                val updated = result.body()
                if (!result.isSuccessful || updated == null || updated.id != account.id || updated.role != expectedRole) {
                    error = ApiClient.extractErrorMessage(result, "Không thể lưu hồ sơ")
                    return@launch
                }
                fill(updated)
                onSaved(updated)
                if (photo != null) {
                    try {
                        val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
                        context.contentResolver.takePersistableUriPermission(photo, flag)
                        prefs.edit().putString(account.id, photo.toString()).apply()
                        avatar = photo.toString()
                        pending = null
                        if (previous != null && previous != avatar && prefs.all.values.none { it == previous } &&
                            context.getSharedPreferences(if (admin) "customer_photos" else "admin_photos", Context.MODE_PRIVATE).all.values.none { it == previous }) {
                            runCatching { context.contentResolver.releasePersistableUriPermission(Uri.parse(previous), flag) }
                        }
                    } catch (_: Exception) {
                        error = "Đã lưu thông tin. Hãy chọn lại ảnh từ bộ nhớ thiết bị."
                        pending = null
                        return@launch
                    }
                }
                saved = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error = "Chưa xác nhận được thay đổi. Hãy kiểm tra kết nối và thử lại."
            } finally {
                busy = false
            }
        }
    }

    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.fillMaxSize().background(palette.background).imePadding()) {
        Row(Modifier.fillMaxWidth().background(header).padding(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (user == null) onClose() else navigate(onClose) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = Color.White)
            }
            Text(if (admin) "Thông Tin Admin" else "Thông tin người dùng", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) profileContent@{
            // Show the form only after loading the signed-in administrator.
            val account = user
            if (account == null) {
                if (busy) CircularProgressIndicator()
                error?.let {
                    Text(it, color = palette.onSurface)
                    Button(onClick = { attempt++ }) { Text("Thử lại") }
                }
                return@profileContent
            }
            val photo = pending?.toString() ?: avatar
            Box(Modifier.size(96.dp).clip(CircleShape).background(if (admin) AdminCardBg else TealContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, Modifier.size(54.dp), tint = if (admin) AdminTextSecondary else ElectricTeal)
                if (photo != null) AsyncImage(model = photo, contentDescription = "Ảnh đại diện",
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            OutlinedButton(onClick = { picker.launch(arrayOf("image/*")) }, enabled = !busy) {
                Text("Đổi ảnh đại diện", color = palette.onSurface)
            }
            Button(onClick = { navigate(onOrders) }, enabled = !busy, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = header), shape = shape) {
                Icon(Icons.Default.ReceiptLong, null)
                Spacer(Modifier.width(8.dp))
                Text(if (admin) "Xem đơn hàng" else "Đơn hàng của tôi", fontWeight = FontWeight.Bold)
            }
            Column(Modifier.fillMaxWidth().background(palette.surface, shape).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it.take(100); saved = false; error = null },
                    label = { Text("Họ và tên") }, modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !busy)
                OutlinedTextField(value = account.email, onValueChange = {}, readOnly = true, singleLine = true,
                    label = { Text("Email đăng nhập") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it.take(20); saved = false; error = null },
                    label = { Text("Số điện thoại") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), enabled = !busy)
                OutlinedTextField(value = address, onValueChange = { address = it.take(255); saved = false; error = null },
                    label = { Text("Địa chỉ") }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, enabled = !busy)
            }
            error?.let { Text(it, color = if (admin) AdminWarning else CrimsonRed) }
            if (saved) Text("Đã lưu thay đổi", color = if (admin) AdminSecondary else ElectricTeal)
            Button(onClick = { save(account) }, enabled = dirty && !busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = shape) {
                Text(if (busy) "Đang lưu…" else "Lưu thay đổi", fontWeight = FontWeight.Bold)
            }
        }
    }
}
