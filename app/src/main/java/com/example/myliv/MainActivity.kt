@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.example.myliv

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.location.Location
import android.media.ExifInterface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.myliv.ui.theme.MyLivTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

// Replace this key with a newly generated one from ImgBB!
private const val IMGBB_API_KEY = "YOUR_IMGBB_KEY_HERE"
private const val CONTACT_EMAIL = "ragelabs7@gmail.com"
private const val PAGE_SIZE = 12
private const val MAX_ACTIVE_POSTS = 3
private const val MAX_IMAGE_SIDE = 1280
private const val FEED_DAYS = 30L
private const val MAX_SAVED_POSTS = 30

private val LIVINGSTONE_AREAS = listOf(
    "Town", "Dambwa", "Maramba", "Libuyu", "Highlands", "Linda", "Other"
)

private const val GUIDELINES =
    "Listing Guidelines and Safety\n\n" +
            "All listings published on MyLiv must comply with our marketplace policies. Listings that contain misleading information, " +
            "or involve prohibited items, including illegal goods, drugs, weapons, counterfeit products, and other restricted items, " +
            "are not permitted. MyLiv reserves the right to remove listings that violate these rules.\n\n" +
            "Stay safe when buying or selling:\n" +
            "• Meet in safe, public places.\n" +
            "• Inspect items carefully before making payment.\n" +
            "• Avoid sending money before verifying the item.\n" +
            "• Report suspicious listings or users.\n\n" +
            "Privacy: We store your email, name, phone, approximate location, and photos (hosted on ImgBB) to operate the app. Email " + CONTACT_EMAIL + " to delete your data.\n\n" +
            "Important notice: MyLiv connects buyers and sellers. We do not take part in, supervise, or guarantee transactions. " +
            "Listings are not reviewed before they are published. Users engage in transactions at their own risk."

val LocalDark = compositionLocalOf { false }
private val Brand = Color(0xFFFFCA28)
private val XBlue = Color(0xFF1D9BF0)
private val WhatsAppGreen = Color(0xFF25D366)
private val Subtle = Color(0xFF71767B)
private val AvatarColors = listOf(Color(0xFFF91880), Color(0xFF7856FF), Color(0xFF00BA7C), Color(0xFFFF7A00), Color(0xFF1D9BF0))

@Composable @ReadOnlyComposable
private fun bg() = if (LocalDark.current) Color.Black else Color.White

@Composable @ReadOnlyComposable
private fun fg() = if (LocalDark.current) Color(0xFFE7E9EA) else Color(0xFF0F1419)

@Composable @ReadOnlyComposable
private fun line() = if (LocalDark.current) Color(0xFF2F3336) else Color(0xFFEFF3F4)

data class UserProfile(val userId: String = "", val name: String = "", val phone: String = "")

data class Post(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val price: String = "",
    val location: String = "",
    val area: String = "",
    val phone: String = "",
    val mapUrl: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhone: String = "",
    val isSold: Boolean = false,
    val niche: String = "",
    val imageUrls: List<String> = emptyList(),
    val createdAt: Date? = null
)

data class SavedPost(
    val id: String = "",
    val title: String = "",
    val price: String = "",
    val firstImageUrl: String = "",
    val userName: String = ""
)

enum class LoadState { Loading, Ready, NeedsSetup, Error }
enum class RowAction { Edit, Sold, Delete, Report, Share, WhatsApp, Call }

sealed interface Overlay {
    data class Detail(val post: Post) : Overlay
    data class ItemForm(val category: String, val edit: Post?) : Overlay
    data class CommunityForm(val edit: Post?) : Overlay
    data class ViewProfile(val userId: String, val userName: String) : Overlay
}

data class PendingAction(val type: RowAction, val post: Post)

fun isOnline(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

fun cleanText(s: String): String =
    s.replace(Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u202A-\\u202E\\u2066-\\u2069]"), "").trim()

fun DocumentSnapshot.toPost() = Post(
    id = id,
    title = getString("title") ?: "",
    description = getString("description") ?: "",
    category = getString("category") ?: "",
    price = getString("price") ?: "",
    location = getString("location") ?: "",
    area = getString("area") ?: "",
    phone = getString("phone") ?: "",
    mapUrl = getString("mapUrl")?.takeIf { it.startsWith("https://maps.google.com/") } ?: "",
    userId = getString("userId") ?: "",
    userName = getString("userName").orEmpty().ifBlank { "MyLiv user" },
    userPhone = getString("userPhone") ?: "",
    isSold = getBoolean("isSold") ?: false,
    niche = getString("niche") ?: "",
    imageUrls = (get("imageUrls") as? List<*>)?.filterIsInstance<String>()?.filter { it.startsWith("https://") } ?: emptyList(),
    createdAt = getTimestamp("createdAt")?.toDate()
)

fun normalizePhone(raw: String): String {
    var d = raw.filter { it.isDigit() }
    if (d.startsWith("00")) d = d.drop(2)
    if (d.startsWith("0")) d = "260" + d.drop(1) else if (d.length == 9) d = "260$d"
    return d
}

fun isValidPhone(raw: String) = normalizePhone(raw).length in 11..13
fun priceText(price: String) = if (price.isBlank()) "Negotiable" else "K $price"
fun categoryLabel(p: Post) = when (p.category) {
    "Community" -> if (p.niche.isNotBlank()) "Community · ${p.niche}" else "Community"
    "Service" -> "Service"
    "Job" -> "Looking for work"
    "Hiring" -> "Hiring"
    else -> "For sale"
}

fun categoryColor(cat: String) = when (cat) {
    "Goods" -> Color(0xFF1D9BF0)
    "Service" -> Color(0xFF9C27B0)
    "Job" -> Color(0xFF00BA7C)
    "Hiring" -> Color(0xFFFF7A00)
    else -> Color(0xFF71767B)
}

fun formatTimeAgo(date: Date?): String {
    if (date == null) return "now"
    val seconds = (System.currentTimeMillis() - date.time) / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    return when {
        seconds < 60 -> "now"
        minutes < 60 -> "${minutes}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(date)
    }
}

private fun toast(context: Context, msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

fun openWhatsApp(context: Context, post: Post) {
    val phone = normalizePhone(post.phone)
    if (phone.isBlank()) { toast(context, "No phone number on this post"); return }
    val text = "Hi, I saw your post on MyLiv: ${post.title.ifBlank { "your post" }}"
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, "https://wa.me/$phone?text=${Uri.encode(text)}".toUri()))
    } catch (e: Exception) { toast(context, "Couldn't open WhatsApp") }
}

fun callNumber(context: Context, post: Post) {
    val phone = normalizePhone(post.phone)
    if (phone.isBlank()) { toast(context, "No phone number on this post"); return }
    try { context.startActivity(Intent(Intent.ACTION_DIAL, "tel:+$phone".toUri())) } catch (e: Exception) { toast(context, "Couldn't open dialer") }
}

fun sharePost(context: Context, post: Post) {
    val text = buildString {
        append(post.title.ifBlank { post.description.take(80) })
        if (post.category != "Community") append(" - ${priceText(post.price)}")
        if (post.area.isNotBlank() && post.category != "Community") append(" (${post.area})")
        append("\nSeen on MyLiv, the Livingstone community marketplace.")
    }
    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

private fun getSavedPosts(context: Context, uid: String): List<SavedPost> {
    val prefs = context.getSharedPreferences("myliv_saved_$uid", Context.MODE_PRIVATE)
    val jsonString = prefs.getString("saved_list", "[]") ?: "[]"
    val list = mutableListOf<SavedPost>()
    try {
        val array = JSONArray(jsonString)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(SavedPost(obj.getString("id"), obj.getString("title"), obj.getString("price"), obj.getString("firstImageUrl"), obj.getString("userName")))
        }
    } catch (e: Exception) {}
    return list
}

private fun savePostLocally(context: Context, post: Post, uid: String) {
    val prefs = context.getSharedPreferences("myliv_saved_$uid", Context.MODE_PRIVATE)
    val current = getSavedPosts(context, uid).toMutableList()
    if (current.none { it.id == post.id }) {
        if (current.size >= MAX_SAVED_POSTS) current.removeAt(0)
        current.add(SavedPost(post.id, post.title, post.price, post.imageUrls.firstOrNull() ?: "", post.userName))
        val array = JSONArray()
        current.forEach {
            val obj = JSONObject()
            obj.put("id", it.id); obj.put("title", it.title); obj.put("price", it.price); obj.put("firstImageUrl", it.firstImageUrl); obj.put("userName", it.userName)
            array.put(obj)
        }
        prefs.edit().putString("saved_list", array.toString()).apply()
        toast(context, "Saved locally!")
    }
}

private fun removeSavedPost(context: Context, postId: String, uid: String) {
    val prefs = context.getSharedPreferences("myliv_saved_$uid", Context.MODE_PRIVATE)
    val current = getSavedPosts(context, uid).toMutableList()
    current.removeAll { it.id == postId }
    val array = JSONArray()
    current.forEach {
        val obj = JSONObject()
        obj.put("id", it.id); obj.put("title", it.title); obj.put("price", it.price); obj.put("firstImageUrl", it.firstImageUrl); obj.put("userName", it.userName)
        array.put(obj)
    }
    prefs.edit().putString("saved_list", array.toString()).apply()
    toast(context, "Removed from saved")
}

private fun readCachedProfile(prefs: SharedPreferences, uid: String): UserProfile? {
    if (prefs.getString("p_uid", null) != uid) return null
    val name = prefs.getString("p_name", "") ?: ""
    if (name.isBlank()) return null
    return UserProfile(uid, name, prefs.getString("p_phone", "") ?: "")
}

private fun cacheProfile(prefs: SharedPreferences, p: UserProfile) {
    prefs.edit().putString("p_uid", p.userId).putString("p_name", p.name).putString("p_phone", p.phone).apply()
}

private fun prepareImageBase64(context: Context, uri: Uri): String? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val longest = max(bounds.outWidth, bounds.outHeight)
    var sample = 1
    while (longest / (sample * 2) >= MAX_IMAGE_SIDE) sample *= 2

    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null

    val rotation = try {
        resolver.openInputStream(uri)?.use { s ->
            when (ExifInterface(s).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    } catch (e: Exception) { 0f }

    val matrix = Matrix()
    if (rotation != 0f) matrix.postRotate(rotation)
    val scale = min(1f, MAX_IMAGE_SIDE / max(decoded.width, decoded.height).toFloat())
    if (scale < 1f) matrix.postScale(scale, scale)

    val out = if (rotation != 0f || scale < 1f) Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true) else decoded
    val baos = ByteArrayOutputStream()
    out.compress(Bitmap.CompressFormat.JPEG, 80, baos)
    if (out !== decoded) out.recycle()
    decoded.recycle()
    return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
}

private suspend fun uploadPhoto(context: Context, client: OkHttpClient, uri: Uri): String? = withContext(Dispatchers.IO) {
    val base64 = (try { prepareImageBase64(context, uri) } catch (e: Exception) { null }) ?: return@withContext null
    repeat(2) {
        try {
            val body = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("key", IMGBB_API_KEY)
                .addFormDataPart("image", base64)
                .build()
            val request = Request.Builder().url("https://api.imgbb.com/1/upload").post(body).build()
            client.newCall(request).execute().use { resp ->
                val text = resp.body?.string()
                if (resp.isSuccessful && text != null) {
                    val url = JSONObject(text).optJSONObject("data")?.optString("display_url")
                    if (!url.isNullOrEmpty()) return@withContext url
                }
            }
        } catch (e: Exception) { }
    }
    null
}

@SuppressLint("MissingPermission")
private fun fetchLocation(client: FusedLocationProviderClient, onResult: (Double?, Double?) -> Unit) {
    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { loc: Location? -> if (loc != null) onResult(loc.latitude, loc.longitude) else onResult(null, null) }
        .addOnFailureListener { onResult(null, null) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("myliv_prefs", Context.MODE_PRIVATE)
        enableEdgeToEdge()
        setContent {
            var themeMode by remember { mutableIntStateOf(prefs.getInt("theme", -1)) }
            val systemDark = isSystemInDarkTheme()
            val dark = when (themeMode) { 0 -> false; 1 -> true; else -> systemDark }

            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }

            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = d.fontScale.coerceAtMost(1.3f))) {
                MyLivTheme(darkTheme = dark) {
                    CompositionLocalProvider(LocalDark provides dark) {
                        Surface(modifier = Modifier.fillMaxSize(), color = bg(), contentColor = fg()) {
                            AppRoot(prefs = prefs, dark = dark, onToggleTheme = {
                                val m = if (dark) 0 else 1
                                themeMode = m
                                prefs.edit().putInt("theme", m).apply()
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppRoot(prefs: SharedPreferences, dark: Boolean, onToggleTheme: () -> Unit) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { a -> currentUser = a.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }
    val user = currentUser
    if (user == null) AuthScreen() else SignedInRoot(user.uid, prefs, dark, onToggleTheme)
}

@Composable
fun SignedInRoot(uid: String, prefs: SharedPreferences, dark: Boolean, onToggleTheme: () -> Unit) {
    var profile by remember(uid) { mutableStateOf(readCachedProfile(prefs, uid)) }
    var state by remember(uid) { mutableStateOf(if (profile != null) LoadState.Ready else LoadState.Loading) }
    var attempt by remember(uid) { mutableIntStateOf(0) }
    var slow by remember(uid) { mutableStateOf(false) }
    var errorMsg by remember(uid) { mutableStateOf("") }

    LaunchedEffect(uid, attempt) {
        Firebase.firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val name = doc.getString("name").orEmpty()
                if (doc.exists() && name.isNotBlank()) {
                    val p = UserProfile(uid, name, doc.getString("phone").orEmpty())
                    cacheProfile(prefs, p)
                    profile = p
                    state = LoadState.Ready
                } else {
                    profile = null
                    state = LoadState.NeedsSetup
                }
            }
            .addOnFailureListener { e ->
                if (profile == null) { errorMsg = e.message ?: "Unknown error"; state = LoadState.Error }
            }
    }
    LaunchedEffect(uid, attempt) { delay(8000); if (state == LoadState.Loading) slow = true }

    val p = profile
    when {
        state == LoadState.Ready && p != null -> MyLivMainScreen(p, dark, onToggleTheme)
        state == LoadState.NeedsSetup -> ProfileSetupScreen(uid) { created -> cacheProfile(prefs, created); profile = created; state = LoadState.Ready }
        state == LoadState.Error -> Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text("Couldn't load your profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = fg())
            Text("Check your internet connection and try again.", color = Subtle, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            if (errorMsg.isNotBlank()) Text(errorMsg, color = Subtle, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
            Spacer(Modifier.height(16.dp))
            Button(onClick = { state = LoadState.Loading; slow = false; attempt++ }) { Text("Retry") }
            TextButton(onClick = { Firebase.auth.signOut() }) { Text("Log out") }
        }
        else -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("MyLiv", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Brand)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = XBlue)
            if (slow) {
                Text("Taking longer than usual…", color = Subtle, modifier = Modifier.padding(top = 16.dp))
                TextButton(onClick = { slow = false; attempt++ }) { Text("Retry") }
            }
        }
    }
}

@Composable
fun AuthScreen() {
    val context = LocalContext.current
    val auth = Firebase.auth
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoginMode by rememberSaveable { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val passwordsMatch = password == confirmPassword
    val showPasswordError = !isLoginMode && confirmPassword.isNotBlank() && !passwordsMatch

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Text("MyLiv", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Brand)
        Text("Livingstone Community Hub", fontSize = 14.sp, color = Subtle)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(value = email, onValueChange = { email = it.trim() }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true, shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = "Toggle password")
                }
            }
        )

        if (!isLoginMode) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password") }, modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true, isError = showPasswordError, shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                        Icon(imageVector = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, contentDescription = "Toggle password")
                    }
                }
            )
            if (showPasswordError) Text("Passwords do not match", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, top = 4.dp))
        }
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); return@Button }
                if (email.isBlank() || password.isBlank()) { toast(context, "Fill all fields"); return@Button }
                if (!isLoginMode && !passwordsMatch) { toast(context, "Passwords don't match"); return@Button }
                if (!isLoginMode && password.length < 6) { toast(context, "Password must be at least 6 characters"); return@Button }
                isLoading = true
                if (isLoginMode) auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { isLoading = false; if (!it.isSuccessful) Toast.makeText(context, it.exception?.message ?: "Login failed", Toast.LENGTH_LONG).show() }
                else auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { isLoading = false; if (!it.isSuccessful) Toast.makeText(context, "Sign up failed: ${it.exception?.message}", Toast.LENGTH_LONG).show() }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !isLoading, shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = XBlue, contentColor = Color.White)
        ) {
            if (isLoading) CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
            else Text(if (isLoginMode) "Log In" else "Create Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        if (isLoginMode) {
            TextButton(onClick = {
                if (email.isBlank()) toast(context, "Enter your email first")
                else auth.sendPasswordResetEmail(email).addOnCompleteListener { toast(context, if (it.isSuccessful) "Reset link sent to $email" else (it.exception?.message ?: "Couldn't send reset email")) }
            }) { Text("Forgot password?") }
        }
        TextButton(onClick = { isLoginMode = !isLoginMode; password = ""; confirmPassword = "" }) {
            Text(if (isLoginMode) "New here? Sign Up" else "Have an account? Log In")
        }
    }
}

@Composable
fun ProfileSetupScreen(userId: String, onProfileCreated: (UserProfile) -> Unit) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    val phoneOk = phone.isBlank() || isValidPhone(phone)
    val isNameValid = cleanText(name.trim()).length >= 2

    Column(Modifier.fillMaxSize().imePadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Avatar(name.ifBlank { "?" }, 72.dp)
        Spacer(Modifier.height(16.dp))
        Text("Welcome to MyLiv!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = fg())
        Text("Let's set up your profile.", fontSize = 14.sp, color = Subtle)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(value = name, onValueChange = { name = it.take(40) }, label = { Text("Your name (required)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("WhatsApp number (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), isError = !phoneOk)
        if (!phoneOk) Text("Enter a valid phone number", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start).padding(start = 8.dp, top = 4.dp))
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); return@Button }
                isSaving = true
                val cleanName = cleanText(name.trim())
                val profile = UserProfile(userId, cleanName, if (phone.isBlank()) "" else normalizePhone(phone))
                Firebase.firestore.collection("users").document(userId)
                    .set(hashMapOf("userId" to profile.userId, "name" to profile.name, "phone" to profile.phone))
                    .addOnSuccessListener { onProfileCreated(profile) }
                    .addOnFailureListener { isSaving = false; toast(context, "Failed to save profile: ${it.message}") }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp), enabled = !isSaving && isNameValid && phoneOk, shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = XBlue, contentColor = Color.White)
        ) {
            if (isSaving) CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp) else Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Avatar(name: String, size: Dp, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val color = AvatarColors[(name.hashCode() and 0x7fffffff) % AvatarColors.size]
    Box(
        modifier = modifier.size(size).clip(CircleShape).background(color)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        val firstChar = if (name.isBlank()) "?" else String(Character.toChars(name.trim().codePointAt(0)))
        Text(firstChar.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.42f).sp)
    }
}

@Composable
private fun ActionItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 10.dp, horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = tint, fontSize = 13.sp)
    }
}

@Composable
private fun SkeletonRow() {
    val t = rememberInfiniteTransition(label = "skeleton")
    val a by t.animateFloat(0.25f, 0.6f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "alpha")
    val c = Subtle.copy(alpha = a * 0.5f)
    Row(Modifier.fillMaxWidth().padding(16.dp)) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(c))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(0.4f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(c))
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(c))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.75f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(c))
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp)).background(c))
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = fg())
        Text(subtitle, color = Subtle, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(8.dp))
        Text("Couldn't load the feed", fontWeight = FontWeight.Bold, color = fg(), fontSize = 18.sp)
        Text("Check your connection and try again.", color = Subtle, modifier = Modifier.padding(top = 4.dp))
        Text(message, color = Subtle, fontSize = 11.sp, maxLines = 5, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = XBlue, contentColor = Color.White)) { Text("Retry") }
    }
}

@Composable
private fun MediaGrid(urls: List<String>, priceLabel: String?, onImage: (String) -> Unit) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(16.dp)
    @Composable
    fun Img(url: String, modifier: Modifier) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(url).crossfade(true).build(),
            contentDescription = "Photo",
            modifier = modifier.background(line()).clickable { onImage(url) },
            contentScale = ContentScale.Crop,
            error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_report_image),
            placeholder = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery)
        )
    }
    Box(Modifier.fillMaxWidth().padding(top = 10.dp).clip(shape).border(1.dp, line(), shape)) {
        when (urls.size) {
            1 -> Img(urls[0], Modifier.fillMaxWidth().aspectRatio(16f / 10f))
            2 -> Row(Modifier.fillMaxWidth().height(200.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                urls.forEach { Img(it, Modifier.weight(1f).fillMaxHeight()) }
            }
            else -> Row(Modifier.fillMaxWidth().height(220.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Img(urls[0], Modifier.weight(1f).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Img(urls[1], Modifier.weight(1f).fillMaxWidth())
                    Img(urls[2], Modifier.weight(1f).fillMaxWidth())
                }
            }
        }
        if (priceLabel != null) {
            Surface(color = Color.Black.copy(alpha = 0.75f), shape = RoundedCornerShape(8.dp), modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                Text(priceLabel, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
            }
        }
    }
}

@Composable
private fun PostRow(post: Post, isOwner: Boolean, isSaved: Boolean, onOpen: () -> Unit, onImage: (String) -> Unit, onAction: (RowAction, Post) -> Unit, onToggleSave: () -> Unit, onViewProfile: (String, String) -> Unit) {
    val isCommunity = post.category == "Community"
    val hasPhone = isValidPhone(post.phone)
    var menuOpen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp)) {
            Avatar(post.userName, 40.dp, Modifier.clickable { onViewProfile(post.userId, post.userName) })
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(post.userName, color = fg(), fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).clickable { onViewProfile(post.userId, post.userName) })
                    Text(" · ${formatTimeAgo(post.createdAt)}", color = Subtle, fontSize = 14.sp, maxLines = 1)
                    Spacer(Modifier.weight(1f))

                    if (post.isSold) {
                        Surface(color = Color.Red, shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(end = 8.dp)) {
                            Text("SOLD", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }

                    IconButton(onClick = onToggleSave, modifier = Modifier.size(32.dp)) {
                        Icon(if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, "Save", tint = if (isSaved) XBlue else Subtle, modifier = Modifier.size(18.dp))
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.MoreVert, "More", tint = Subtle, modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            if (isOwner) {
                                DropdownMenuItem(text = { Text("Edit") }, leadingIcon = { Icon(Icons.Default.Edit, null) }, onClick = { menuOpen = false; onAction(RowAction.Edit, post) })
                                if ((post.category == "Goods" || post.category == "Service") && !post.isSold) {
                                    DropdownMenuItem(text = { Text("Mark as sold") }, leadingIcon = { Icon(Icons.Default.CheckCircle, null) }, onClick = { menuOpen = false; onAction(RowAction.Sold, post) })
                                }
                                DropdownMenuItem(text = { Text("Delete", color = Color.Red) }, leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) }, onClick = { menuOpen = false; onAction(RowAction.Delete, post) })
                            } else {
                                DropdownMenuItem(text = { Text("View Profile") }, leadingIcon = { Icon(Icons.Default.Person, null) }, onClick = { menuOpen = false; onViewProfile(post.userId, post.userName) })
                                DropdownMenuItem(text = { Text("Share") }, leadingIcon = { Icon(Icons.Default.Share, null) }, onClick = { menuOpen = false; onAction(RowAction.Share, post) })
                                DropdownMenuItem(text = { Text("Report") }, leadingIcon = { Icon(Icons.Default.Flag, null) }, onClick = { menuOpen = false; onAction(RowAction.Report, post) })
                            }
                        }
                    }
                }

                Text(categoryLabel(post), color = categoryColor(post.category), fontSize = 12.sp, fontWeight = FontWeight.Bold)

                if (post.title.isNotBlank()) Text(post.title, color = fg(), fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 4.dp))
                if (post.description.isNotBlank()) Text(post.description, color = fg(), fontSize = 15.sp, maxLines = 6, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))

                if (!isCommunity && post.imageUrls.isEmpty()) {
                    Text(priceText(post.price), color = XBlue, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.padding(top = 6.dp))
                }
                if (post.imageUrls.isNotEmpty()) {
                    MediaGrid(post.imageUrls.take(3), if (isCommunity) null else priceText(post.price), onImage)
                }
                if (!isCommunity && (post.area.isNotBlank() || post.location.isNotBlank())) {
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = Subtle, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(post.area.ifBlank { post.location }, color = Subtle, fontSize = 13.sp, maxLines = 1)
                    }
                }

                Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    if (!isOwner && hasPhone && !post.isSold) {
                        ActionItem(Icons.AutoMirrored.Filled.Chat, "WhatsApp", WhatsAppGreen) { onAction(RowAction.WhatsApp, post) }
                        ActionItem(Icons.Default.Phone, "Call", Subtle) { onAction(RowAction.Call, post) }
                    }
                    ActionItem(Icons.Default.Share, "Share", Subtle) { onAction(RowAction.Share, post) }
                }
            }
        }
        HorizontalDivider(color = line(), thickness = 0.5.dp)
    }
}

@Composable
private fun SavedRow(s: SavedPost, onOpen: () -> Unit, onRemove: () -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (s.firstImageUrl.isNotBlank())
                AsyncImage(model = s.firstImageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)), error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_report_image))
            else Box(Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(line()))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.title.ifBlank { "Post" }, color = fg(), fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (s.price.isNotBlank()) Text("K ${s.price}", color = XBlue, fontWeight = FontWeight.ExtraBold)
                Text("by ${s.userName}", color = Subtle, fontSize = 12.sp, maxLines = 1)
            }
            IconButton(onClick = onRemove) { Icon(Icons.Filled.Bookmark, "Remove", tint = XBlue) }
        }
        HorizontalDivider(color = line(), thickness = 0.5.dp)
    }
}

@Composable
private fun HomeHeader(name: String, tabs: List<String>, selected: String, onTab: (String) -> Unit, onAvatar: () -> Unit, onSearch: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(bg())) {
        Box(Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 16.dp)) {
            Avatar(name, 32.dp, Modifier.align(Alignment.CenterStart), onAvatar)
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(
                    id = if (LocalDark.current) com.example.myliv.R.drawable.myliv_logo_white
                    else com.example.myliv.R.drawable.myliv_logo
                ),
                contentDescription = "MyLiv",
                modifier = Modifier.align(Alignment.Center).height(36.dp)
            )
            IconButton(onClick = onSearch, modifier = Modifier.align(Alignment.CenterEnd)) { Icon(Icons.Outlined.Search, "Search", tint = fg()) }
        }
        LazyRow(Modifier.fillMaxWidth()) {
            items(tabs) { tab ->
                val sel = tab == selected
                Column(
                    Modifier.clickable { onTab(tab) }.padding(horizontal = 14.dp).width(IntrinsicSize.Max),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(tab, color = if (sel) fg() else Subtle, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, fontSize = 15.sp, modifier = Modifier.padding(vertical = 14.dp), maxLines = 1)
                    Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(if (sel) XBlue else Color.Transparent))
                }
            }
        }
        HorizontalDivider(color = line(), thickness = 0.5.dp)
    }
}

@Composable
private fun TitleHeader(title: String) {
    Column(Modifier.fillMaxWidth().background(bg())) {
        Box(Modifier.fillMaxWidth().statusBarsPadding().height(52.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
            Text(title, color = fg(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
        HorizontalDivider(color = line(), thickness = 0.5.dp)
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Column(Modifier.background(bg())) {
        HorizontalDivider(color = line(), thickness = 0.5.dp)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().height(52.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            val icons = listOf(Icons.Filled.Home to Icons.Outlined.Home, Icons.Filled.Search to Icons.Outlined.Search, Icons.Filled.Person to Icons.Outlined.Person)
            val labels = listOf("Home", "Search", "Profile")
            icons.forEachIndexed { i, (filled, outlined) ->
                IconButton(onClick = { onSelect(i) }) {
                    Icon(if (selected == i) filled else outlined, labels[i], tint = fg(), modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color = fg(), trailing: @Composable (() -> Unit)? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = tint, fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

@Composable
fun MyLivMainScreen(profile: UserProfile, dark: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current
    val db = Firebase.firestore
    val scope = rememberCoroutineScope()
    val uid = profile.userId

    var overlay by remember { mutableStateOf<Overlay?>(null) }
    var imageViewerUrl by remember { mutableStateOf<String?>(null) }
    var pending by remember { mutableStateOf<PendingAction?>(null) }
    var reportTarget by remember { mutableStateOf<Post?>(null) }
    var showChooser by rememberSaveable { mutableStateOf(false) }
    var showLimit by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }

    var bottomTab by rememberSaveable { mutableIntStateOf(0) }
    var profileSubTab by rememberSaveable { mutableIntStateOf(0) }

    val tabs = listOf("All", "Goods", "Services", "Jobs", "Hiring", "Community")
    var feedTab by rememberSaveable { mutableStateOf("All") }

    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var lastDoc by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var hasMore by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var feedError by remember { mutableStateOf<String?>(null) }
    var requestId by remember { mutableIntStateOf(0) }
    val feedState = rememberLazyListState()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchPosts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var searchLoaded by remember { mutableStateOf(false) }
    var searchLoading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    var myPosts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var myLoading by remember { mutableStateOf(false) }
    var mineVersion by remember { mutableIntStateOf(0) }

    var savedPosts by remember { mutableStateOf(getSavedPosts(context, uid)) }
    var savedVersion by remember { mutableIntStateOf(0) }

    fun since() = Date(System.currentTimeMillis() - FEED_DAYS * 24 * 60 * 60 * 1000)

    fun loadPosts(reset: Boolean, showSkeleton: Boolean = true) {
        if (!reset && (isLoadingMore || isLoading || !hasMore)) return
        if (!isOnline(context)) { feedError = "No internet connection."; isLoading = false; return }

        val myId: Int
        if (reset) {
            requestId++
            myId = requestId
            if (showSkeleton) { isLoading = true; posts = emptyList() }
            lastDoc = null
            hasMore = false
        } else {
            myId = requestId
            isLoadingMore = true
        }
        val category = when (feedTab) { "Goods" -> "Goods"; "Services" -> "Service"; "Jobs" -> "Job"; "Hiring" -> "Hiring"; "Community" -> "Community"; else -> null }
        var q: Query = db.collection("listings")
        if (category != null) q = q.whereEqualTo("category", category)
        q = q.whereGreaterThan("createdAt", since()).orderBy("createdAt", Query.Direction.DESCENDING).limit(PAGE_SIZE.toLong())
        if (!reset) lastDoc?.let { q = q.startAfter(it) }

        q.get().addOnSuccessListener { snap ->
            if (myId != requestId) return@addOnSuccessListener
            val fresh = snap.documents.map { it.toPost() }.filter { !it.isSold }
            posts = if (reset) fresh else posts + fresh
            lastDoc = snap.documents.lastOrNull() ?: lastDoc
            hasMore = snap.size() >= PAGE_SIZE
            isLoading = false; isLoadingMore = false; feedError = null
        }.addOnFailureListener { e ->
            if (myId != requestId) return@addOnFailureListener
            isLoading = false; isLoadingMore = false; feedError = e.message ?: "Unknown error"
        }
    }

    fun refreshAll() {
        loadPosts(true, showSkeleton = false)
        mineVersion++
        searchLoaded = false
        savedVersion++
    }

    LaunchedEffect(feedTab) { loadPosts(true); feedState.scrollToItem(0) }

    val nearEnd by remember {
        derivedStateOf {
            val info = feedState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, posts.size, hasMore) { if (nearEnd && hasMore && !isLoading && !isLoadingMore) loadPosts(false) }

    LaunchedEffect(bottomTab, searchLoaded) {
        if (bottomTab == 1 && !searchLoaded && !searchLoading) {
            if (!isOnline(context)) { searchError = "No internet connection."; return@LaunchedEffect }
            searchLoading = true; searchError = null
            db.collection("listings").whereGreaterThan("createdAt", since()).orderBy("createdAt", Query.Direction.DESCENDING).limit(100).get()
                .addOnSuccessListener { snap ->
                    searchPosts = snap.documents.map { it.toPost() }.filter { !it.isSold }
                    searchLoaded = true; searchLoading = false
                }
                .addOnFailureListener { e -> searchError = e.message ?: "Couldn't load"; searchLoading = false }
        }
    }

    LaunchedEffect(bottomTab, mineVersion) {
        if (bottomTab == 2) {
            if (!isOnline(context)) { return@LaunchedEffect }
            myLoading = true
            db.collection("listings").whereEqualTo("userId", uid).limit(50).get()
                .addOnSuccessListener { snap ->
                    myPosts = snap.documents.map { it.toPost() }.sortedByDescending { it.createdAt?.time ?: Long.MAX_VALUE }
                    myLoading = false
                }
                .addOnFailureListener { myLoading = false; toast(context, "Couldn't load your posts") }
        }
    }

    LaunchedEffect(savedVersion) {
        savedPosts = getSavedPosts(context, uid)
    }

    BackHandler(enabled = overlay != null) { overlay = null }
    BackHandler(enabled = overlay == null && bottomTab != 0) { bottomTab = 0 }

    fun handlePostAction(post: Post, markSold: Boolean) {
        if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); return }
        val docRef = db.collection("listings").document(post.id)

        if (markSold) {
            docRef.update("isSold", true)
                .addOnSuccessListener { toast(context, "Marked as sold"); overlay = null; refreshAll() }
                .addOnFailureListener { toast(context, "Failed: ${it.message}") }
        } else {
            docRef.delete()
                .addOnSuccessListener { toast(context, "Post deleted"); overlay = null; refreshAll() }
                .addOnFailureListener { toast(context, "Failed: ${it.message}") }
        }
    }

    fun sendReport(post: Post, reason: String) {
        if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); return }
        db.collection("reports").document("${post.id}_$uid")
            .set(hashMapOf("listingId" to post.id, "reporterId" to uid, "reason" to reason, "timestamp" to FieldValue.serverTimestamp()))
            .addOnSuccessListener { toast(context, "Report sent. Thank you.") }
            .addOnFailureListener { toast(context, "Couldn't send report (you may have already reported this post).") }
    }

    val onAction: (RowAction, Post) -> Unit = { action, post ->
        when (action) {
            RowAction.Edit -> overlay = if (post.category == "Community") Overlay.CommunityForm(post) else Overlay.ItemForm(post.category, post)
            RowAction.Sold, RowAction.Delete -> pending = PendingAction(action, post)
            RowAction.Report -> reportTarget = post
            RowAction.Share -> sharePost(context, post)
            RowAction.WhatsApp -> openWhatsApp(context, post)
            RowAction.Call -> callNumber(context, post)
        }
    }

    val onToggleSave: (Post) -> Unit = { post ->
        if (savedPosts.any { it.id == post.id }) {
            removeSavedPost(context, post.id, uid)
        } else {
            savePostLocally(context, post, uid)
        }
        savedVersion++
    }

    fun saveFromForm(post: Post, edit: Post?, onFinished: () -> Unit) {
        if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); onFinished(); return }

        if (edit != null) {
            val map = hashMapOf<String, Any>(
                "title" to cleanText(post.title), "description" to cleanText(post.description), "category" to post.category,
                "price" to post.price, "location" to cleanText(post.area), "area" to post.area, "phone" to post.phone,
                "mapUrl" to post.mapUrl, "imageUrls" to post.imageUrls, "niche" to post.niche
            )
            db.collection("listings").document(edit.id).update(map)
                .addOnSuccessListener { toast(context, "Updated!"); onFinished(); overlay = null; refreshAll() }
                .addOnFailureListener { toast(context, "Update failed: ${it.message}"); onFinished() }
        } else {
            val map = hashMapOf<String, Any>(
                "title" to cleanText(post.title), "description" to cleanText(post.description), "category" to post.category,
                "price" to post.price, "location" to cleanText(post.area), "area" to post.area, "phone" to post.phone,
                "mapUrl" to post.mapUrl, "imageUrls" to post.imageUrls, "niche" to post.niche,
                "userId" to uid, "userName" to profile.name, "userPhone" to profile.phone,
                "isSold" to false, "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("listings").add(map)
                .addOnSuccessListener { toast(context, "Published!"); onFinished(); overlay = null; refreshAll() }
                .addOnFailureListener { toast(context, "Failed: ${it.message}"); onFinished() }
        }
    }

    fun openComposer() {
        if (bottomTab == 2) { showChooser = true; return }
        when (feedTab) {
            "Goods" -> overlay = Overlay.ItemForm("Goods", null)
            "Services" -> overlay = Overlay.ItemForm("Service", null)
            "Jobs" -> overlay = Overlay.ItemForm("Job", null)
            "Hiring" -> overlay = Overlay.ItemForm("Hiring", null)
            "Community" -> overlay = Overlay.CommunityForm(null)
            else -> showChooser = true
        }
    }

    val onFab = {
        if (!isOnline(context)) { toast(context, "No internet. Connect and try again.") }
        else {
            db.collection("listings").whereEqualTo("userId", uid).limit(MAX_ACTIVE_POSTS.toLong()).get()
                .addOnSuccessListener { snap -> if (snap.size() >= MAX_ACTIVE_POSTS) showLimit = true else openComposer() }
                .addOnFailureListener { toast(context, "Couldn't check your post limit. Check your connection.") }
        }
        Unit
    }

    Box(Modifier.fillMaxSize().background(bg())) {
        when (val o = overlay) {
            is Overlay.Detail -> PostDetailScreen(
                post = o.post, isOwner = o.post.userId == uid, isSaved = savedPosts.any { it.id == o.post.id },
                onBack = { overlay = null }, onImage = { imageViewerUrl = it }, onAction = onAction, onToggleSave = { onToggleSave(o.post) },
                onViewProfile = { uId, uName -> overlay = Overlay.ViewProfile(uId, uName) }
            )
            is Overlay.ItemForm -> FullScreenItemPost(
                profile = profile, edit = o.edit, initialCategory = o.category,
                onDismiss = { overlay = null }, onSave = { p, done -> saveFromForm(p, o.edit, done) }
            )
            is Overlay.CommunityForm -> FullScreenCommunityPost(
                profile = profile, edit = o.edit,
                onDismiss = { overlay = null }, onSave = { p, done -> saveFromForm(p, o.edit, done) }
            )
            is Overlay.ViewProfile -> ProfileViewScreen(
                userId = o.userId, userName = o.userName,
                onBack = { overlay = null }, onImage = { imageViewerUrl = it },
                onAction = onAction, onToggleSave = { post -> onToggleSave(post) }, savedPosts = savedPosts,
                onOpenDetail = { post -> overlay = Overlay.Detail(post) } // FIXED: Passes the detail view
            )
            null -> Scaffold(
                containerColor = bg(),
                topBar = {
                    when (bottomTab) {
                        0 -> HomeHeader(profile.name, tabs, feedTab, onTab = { t -> if (t == feedTab) { scope.launch { feedState.animateScrollToItem(0) }; loadPosts(true, showSkeleton = false) } else feedTab = t }, onAvatar = { bottomTab = 2 }, onSearch = { bottomTab = 1 })
                        1 -> {
                            val focus = remember { FocusRequester() }
                            LaunchedEffect(Unit) { focus.requestFocus() }
                            Column(Modifier.fillMaxWidth().background(bg())) {
                                Box(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 56.dp).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                    TextField(
                                        value = searchQuery, onValueChange = { searchQuery = it }, singleLine = true,
                                        placeholder = { Text("Search MyLiv", color = Subtle) },
                                        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = Subtle) },
                                        trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, "Clear", tint = Subtle) } },
                                        shape = CircleShape,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = line(), unfocusedContainerColor = line(),
                                            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                                            focusedTextColor = fg(), unfocusedTextColor = fg()
                                        ),
                                        modifier = Modifier.fillMaxWidth().focusRequester(focus)
                                    )
                                }
                                HorizontalDivider(color = line(), thickness = 0.5.dp)
                            }
                        }
                        else -> TitleHeader("Profile")
                    }
                },
                bottomBar = { BottomBar(bottomTab) { i -> if (i == 0 && bottomTab == 0) { scope.launch { feedState.animateScrollToItem(0) }; loadPosts(true, showSkeleton = false) } else bottomTab = i } },
                floatingActionButton = {
                    if (bottomTab != 1) FloatingActionButton(onClick = { onFab() }, shape = CircleShape, containerColor = XBlue, contentColor = Color.White) {
                        Icon(Icons.Default.Add, "New post")
                    }
                }
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (bottomTab) {
                        0 -> when {
                            feedError != null && posts.isEmpty() -> ErrorState(feedError ?: "") { loadPosts(true) }
                            isLoading -> Column { repeat(5) { SkeletonRow() } }
                            posts.isEmpty() -> EmptyState("Nothing here yet", "Be the first to post in ${if (feedTab == "All") "MyLiv" else feedTab}. Tap the + button.")
                            else -> LazyColumn(state = feedState, contentPadding = PaddingValues(bottom = 88.dp)) {
                                items(posts, key = { it.id }) { post ->
                                    PostRow(post, post.userId == uid, isSaved = savedPosts.any { it.id == post.id }, onOpen = { overlay = Overlay.Detail(post) }, onImage = { imageViewerUrl = it }, onAction = onAction, onToggleSave = { onToggleSave(post) }, onViewProfile = { uId, uName -> overlay = Overlay.ViewProfile(uId, uName) })
                                }
                                if (isLoadingMore) item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp, color = XBlue) } }
                            }
                        }
                        1 -> {
                            val q = searchQuery.trim()
                            val results = if (q.isBlank()) emptyList() else searchPosts.filter {
                                it.title.contains(q, true) || it.description.contains(q, true) || it.location.contains(q, true) || it.area.contains(q, true) ||
                                        it.niche.contains(q, true) || it.userName.contains(q, true) || categoryLabel(it).contains(q, true)
                            }
                            when {
                                searchError != null -> ErrorState(searchError ?: "") { searchError = null; searchLoaded = false }
                                searchLoading -> Column { repeat(3) { SkeletonRow() } }
                                q.isBlank() -> EmptyState("Search MyLiv", "Find items, services, jobs and posts from the last $FEED_DAYS days.")
                                results.isEmpty() -> EmptyState("No results for \"$q\"", "Try a different word, an area like Dambwa, or a category.")
                                else -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
                                    items(results, key = { it.id }) { post ->
                                        PostRow(post, post.userId == uid, isSaved = savedPosts.any { it.id == post.id }, onOpen = { overlay = Overlay.Detail(post) }, onImage = { imageViewerUrl = it }, onAction = onAction, onToggleSave = { onToggleSave(post) }, onViewProfile = { uId, uName -> overlay = Overlay.ViewProfile(uId, uName) })
                                    }
                                }
                            }
                        }
                        else -> LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                            item {
                                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                    Avatar(profile.name, 72.dp)
                                    Text(profile.name, color = fg(), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 12.dp))
                                    if (profile.phone.isNotBlank()) Text("+${normalizePhone(profile.phone)}", color = Subtle, fontSize = 14.sp)
                                }
                                HorizontalDivider(color = line(), thickness = 0.5.dp)
                                SettingsRow(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, if (dark) "Light mode" else "Dark mode", trailing = { Switch(checked = dark, onCheckedChange = { onToggleTheme() }) }) { onToggleTheme() }
                                SettingsRow(Icons.Default.Info, "Rules and safety") { showRules = true }
                                SettingsRow(Icons.Default.Email, "Contact MyLiv") {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply { data = "mailto:$CONTACT_EMAIL".toUri(); putExtra(Intent.EXTRA_SUBJECT, "MyLiv App Feedback") }
                                    try { context.startActivity(intent) } catch (e: Exception) { toast(context, "No email app found") }
                                }
                                SettingsRow(Icons.AutoMirrored.Filled.ExitToApp, "Log out", tint = Color.Red) { showLogout = true }
                                HorizontalDivider(color = line(), thickness = 0.5.dp)

                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    TextButton(onClick = { profileSubTab = 0 }) {
                                        Text("My posts (${myPosts.size}/$MAX_ACTIVE_POSTS)", color = if (profileSubTab == 0) fg() else Subtle, fontWeight = if (profileSubTab == 0) FontWeight.Bold else FontWeight.Normal)
                                    }
                                    TextButton(onClick = { profileSubTab = 1 }) {
                                        Text("Saved (${savedPosts.size})", color = if (profileSubTab == 1) fg() else Subtle, fontWeight = if (profileSubTab == 1) FontWeight.Bold else FontWeight.Normal)
                                    }
                                }
                                HorizontalDivider(color = line(), thickness = 0.5.dp)

                                if (profileSubTab == 0) {
                                    Text("Posts older than $FEED_DAYS days no longer show in the feed, but still count toward your limit until you delete them.", color = Subtle, fontSize = 12.sp, modifier = Modifier.padding(16.dp))
                                }
                            }

                            if (profileSubTab == 0) {
                                if (myLoading && myPosts.isEmpty()) item { SkeletonRow() }
                                else if (myPosts.isEmpty()) item { Text("You haven't posted anything yet.", color = Subtle, modifier = Modifier.padding(16.dp)) }
                                else items(myPosts, key = { it.id }) { post ->
                                    PostRow(post, true, isSaved = savedPosts.any { it.id == post.id }, onOpen = { overlay = Overlay.Detail(post) }, onImage = { imageViewerUrl = it }, onAction = onAction, onToggleSave = { onToggleSave(post) }, onViewProfile = { uId, uName -> overlay = Overlay.ViewProfile(uId, uName) })
                                }
                            } else {
                                if (savedPosts.isEmpty()) item { Text("No saved posts yet.", color = Subtle, modifier = Modifier.padding(16.dp)) }
                                else {
                                    items(savedPosts, key = { it.id }) { s ->
                                        SavedRow(s,
                                            onOpen = {
                                                db.collection("listings").document(s.id).get()
                                                    .addOnSuccessListener { doc ->
                                                        if (doc.exists()) overlay = Overlay.Detail(doc.toPost())
                                                        else { toast(context, "This post is no longer available"); removeSavedPost(context, s.id, uid); savedVersion++ }
                                                    }
                                                    .addOnFailureListener { toast(context, "Couldn't open it. Check your connection.") }
                                            },
                                            onRemove = { removeSavedPost(context, s.id, uid); savedVersion++ }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pending?.let { act ->
        val isSold = act.type == RowAction.Sold
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(if (isSold) "Mark as sold?" else "Delete post?") },
            text = { Text(if (isSold) "This post will be marked as SOLD and hidden from the main feed. It will still appear in your profile." else "This permanently deletes the post and cannot be undone.") },
            confirmButton = { Button(onClick = { handlePostAction(act.post, isSold); pending = null }, colors = ButtonDefaults.buttonColors(containerColor = if (isSold) Color(0xFFFFA000) else Color.Red)) { Text(if (isSold) "Yes, mark sold" else "Yes, delete") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancel") } }
        )
    }

    reportTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Why are you reporting this?") },
            text = {
                Column {
                    listOf("Scam or fraud", "Prohibited item", "Spam or fake", "Offensive content", "Other").forEach { reason ->
                        TextButton(onClick = { sendReport(target, reason); reportTarget = null }, modifier = Modifier.fillMaxWidth()) {
                            Text(reason, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { reportTarget = null }) { Text("Cancel") } }
        )
    }

    if (showChooser) {
        AlertDialog(
            onDismissRequest = { showChooser = false },
            title = { Text("What do you want to post?") },
            text = {
                Column {
                    listOf("Sell something" to "Goods", "Offer a service" to "Service", "Find work" to "Job", "Hire someone" to "Hiring", "Community post" to "Community").forEach { (label, cat) ->
                        TextButton(
                            onClick = { showChooser = false; overlay = if (cat == "Community") Overlay.CommunityForm(null) else Overlay.ItemForm(cat, null) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(label, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start, fontSize = 16.sp) }
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showLimit) {
        AlertDialog(
            onDismissRequest = { showLimit = false }, title = { Text("Post limit reached") },
            text = { Text("You can have up to $MAX_ACTIVE_POSTS posts at a time. Open Profile, then My posts, and delete an old one to make room.") },
            confirmButton = { Button(onClick = { showLimit = false; bottomTab = 2; profileSubTab = 0 }) { Text("Go to my posts") } },
            dismissButton = { TextButton(onClick = { showLimit = false }) { Text("Close") } }
        )
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false }, title = { Text("Log out?") }, text = { Text("Are you sure you want to log out of MyLiv?") },
            confirmButton = { Button(onClick = { showLogout = false; Firebase.auth.signOut() }) { Text("Yes, log out") } },
            dismissButton = { TextButton(onClick = { showLogout = false }) { Text("Cancel") } }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false }, title = { Text("Rules and safety") },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(GUIDELINES, fontSize = 14.sp) } },
            confirmButton = { TextButton(onClick = { showRules = false }) { Text("Close") } }
        )
    }

    imageViewerUrl?.let { FullScreenImageViewer(it) { imageViewerUrl = null } }
}

@Composable
fun ProfileViewScreen(
    userId: String,
    userName: String,
    onBack: () -> Unit,
    onImage: (String) -> Unit,
    onAction: (RowAction, Post) -> Unit,
    onToggleSave: (Post) -> Unit,
    savedPosts: List<SavedPost>,
    onOpenDetail: (Post) -> Unit
) {
    val context = LocalContext.current
    val db = Firebase.firestore
    val currentUid = Firebase.auth.currentUser?.uid ?: ""

    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var userPhone by remember { mutableStateOf("") }

    LaunchedEffect(userId) {
        db.collection("users").document(userId).get().addOnSuccessListener { doc ->
            userPhone = doc.getString("phone") ?: ""
        }

        db.collection("listings").whereEqualTo("userId", userId).get()
            .addOnSuccessListener { snap ->
                posts = snap.documents.map { it.toPost() }.filter { !it.isSold }.sortedByDescending { it.createdAt?.time ?: Long.MAX_VALUE }
                isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    Scaffold(
        containerColor = bg(),
        topBar = {
            TopAppBar(
                title = { Text(userName, fontWeight = FontWeight.ExtraBold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg(), titleContentColor = fg(), navigationIconContentColor = fg())
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            item {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Avatar(userName, 80.dp)
                    Text(userName, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = fg(), modifier = Modifier.padding(top = 12.dp))
                    if (userPhone.isNotBlank()) {
                        val normalized = normalizePhone(userPhone)
                        TextButton(onClick = {
                            try {
                                val text = "Hi $userName, I saw your profile on MyLiv."
                                context.startActivity(Intent(Intent.ACTION_VIEW, "https://wa.me/$normalized?text=${Uri.encode(text)}".toUri()))
                            } catch (e: Exception) { toast(context, "Couldn't open WhatsApp") }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.Chat, null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Message on WhatsApp", color = WhatsAppGreen)
                        }
                    }
                }
                HorizontalDivider(color = line(), thickness = 0.5.dp)
                Text("Active Listings (${posts.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = fg(), modifier = Modifier.padding(16.dp))
            }

            if (isLoading) {
                item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = XBlue) } }
            } else if (posts.isEmpty()) {
                item { Text("No active listings.", color = Subtle, modifier = Modifier.padding(16.dp)) }
            } else {
                items(posts, key = { it.id }) { post ->
                    PostRow(
                        post = post,
                        isOwner = post.userId == currentUid,
                        isSaved = savedPosts.any { it.id == post.id },
                        onOpen = { onOpenDetail(post) }, // FIXED: Correctly opens the post
                        onImage = onImage,
                        onAction = onAction,
                        onToggleSave = { onToggleSave(post) },
                        onViewProfile = { _, _ -> }
                    )
                }
            }
        }
    }
}

@Composable
fun PostDetailScreen(post: Post, isOwner: Boolean, isSaved: Boolean, onBack: () -> Unit, onImage: (String) -> Unit, onAction: (RowAction, Post) -> Unit, onToggleSave: () -> Unit, onViewProfile: (String, String) -> Unit) {
    val isCommunity = post.category == "Community"
    val isJob = post.category == "Job" || post.category == "Hiring"
    val context = LocalContext.current
    val hasPhone = isValidPhone(post.phone)

    Scaffold(
        containerColor = bg(),
        topBar = {
            TopAppBar(
                title = { Text(if (post.isSold) "SOLD" else "Post", fontWeight = FontWeight.ExtraBold, color = if (post.isSold) Color.Red else fg()) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = onToggleSave) { Icon(if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, "Save", tint = if (isSaved) XBlue else fg()) }
                    IconButton(onClick = { onAction(RowAction.Share, post) }) { Icon(Icons.Default.Share, "Share") }
                    if (!isOwner) IconButton(onClick = { onAction(RowAction.Report, post) }) { Icon(Icons.Default.Flag, "Report") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg(), titleContentColor = fg(), navigationIconContentColor = fg(), actionIconContentColor = fg())
            )
        },
        bottomBar = {
            if (!isOwner && hasPhone && !post.isSold) {
                Column(Modifier.background(bg())) {
                    HorizontalDivider(color = line(), thickness = 0.5.dp)
                    Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onAction(RowAction.WhatsApp, post) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = Color.White)) {
                            Icon(Icons.AutoMirrored.Filled.Chat, null); Spacer(Modifier.width(8.dp))
                            Text(if (isCommunity) "Reply" else if (isJob) "Apply" else "Message", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = { onAction(RowAction.Call, post) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = CircleShape) {
                            Icon(Icons.Default.Phone, null); Spacer(Modifier.width(8.dp)); Text("Call", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {

            Row(Modifier.padding(16.dp).clickable { onViewProfile(post.userId, post.userName) }, verticalAlignment = Alignment.CenterVertically) {
                Avatar(post.userName, 48.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(post.userName, color = fg(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(categoryLabel(post), color = categoryColor(post.category), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (post.title.isNotBlank()) Text(post.title, color = fg(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 16.dp))
            if (!isCommunity) Text(priceText(post.price), color = XBlue, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            if (post.description.isNotBlank()) Text(post.description, color = fg(), fontSize = 17.sp, lineHeight = 24.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

            if (post.imageUrls.isNotEmpty()) {
                val pager = rememberPagerState(pageCount = { post.imageUrls.size })
                Box(Modifier.padding(16.dp).fillMaxWidth().height(320.dp).clip(RoundedCornerShape(16.dp)).background(line())) {
                    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(post.imageUrls[page]).crossfade(true).build(),
                            contentDescription = "Photo ${page + 1}", contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clickable { onImage(post.imageUrls[page]) },
                            error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_report_image),
                            placeholder = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery)
                        )
                    }
                    if (post.imageUrls.size > 1) {
                        Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(12.dp), modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
                            Text("${pager.currentPage + 1}/${post.imageUrls.size}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }

            if (!isCommunity && (post.area.isNotBlank() || post.location.isNotBlank())) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Subtle, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(post.area.ifBlank { post.location }, color = Subtle, fontSize = 15.sp)
                    if (post.mapUrl.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { try { context.startActivity(Intent(Intent.ACTION_VIEW, post.mapUrl.toUri())) } catch (e: Exception) { toast(context, "No maps app found") } }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("View on map") }
                    }
                }
            }

            post.createdAt?.let {
                Text(SimpleDateFormat("h:mm a · d MMM yyyy", Locale.getDefault()).format(it), color = Subtle, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
            }

            if (!isOwner && !isCommunity && !post.isSold) {
                Text("Safety: meet in a public place and never pay before you see the item.", color = Color(0xFFE0245E), fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 16.dp))
            }

            if (isOwner) {
                HorizontalDivider(color = line(), thickness = 0.5.dp, modifier = Modifier.padding(top = 16.dp))
                Text("Your post", color = Subtle, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onAction(RowAction.Edit, post) }, shape = CircleShape) { Text("Edit") }
                    if ((post.category == "Goods" || post.category == "Service") && !post.isSold) {
                        OutlinedButton(onClick = { onAction(RowAction.Sold, post) }, shape = CircleShape) { Text("Mark sold") }
                    }
                    OutlinedButton(onClick = { onAction(RowAction.Delete, post) }, shape = CircleShape, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)) { Text("Delete") }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun FullScreenItemPost(profile: UserProfile, edit: Post?, initialCategory: String, onDismiss: () -> Unit, onSave: (Post, () -> Unit) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val client = remember { OkHttpClient.Builder().connectTimeout(30, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).writeTimeout(60, TimeUnit.SECONDS).build() }

    var title by rememberSaveable { mutableStateOf(edit?.title ?: "") }
    var description by rememberSaveable { mutableStateOf(edit?.description ?: "") }
    var price by rememberSaveable { mutableStateOf(edit?.price ?: "") }
    var area by rememberSaveable { mutableStateOf(edit?.area?.ifBlank { edit.location } ?: "Town") }
    var phone by rememberSaveable { mutableStateOf(edit?.phone ?: profile.phone) }
    var category by rememberSaveable { mutableStateOf(edit?.category ?: initialCategory) }
    var keptUrls by rememberSaveable { mutableStateOf(edit?.imageUrls ?: emptyList()) }
    var newUriStrings by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    val newUris = newUriStrings.map { it.toUri() }

    var mapUrl by rememberSaveable { mutableStateOf(edit?.mapUrl ?: "") }

    var isSaving by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf("") }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var showLocationWarning by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var expandedArea by remember { mutableStateOf(false) }

    val isJob = category == "Job" || category == "Hiring"
    val needsPrice = !isJob
    val phoneOk = isValidPhone(phone)
    val canPost = title.isNotBlank() && (!needsPrice || price.isNotBlank()) && phoneOk && !isSaving

    val dirty = if (edit == null) {
        title.isNotBlank() || description.isNotBlank() || price.isNotBlank() || newUris.isNotEmpty()
    } else {
        title != edit.title || description != edit.description || price != edit.price ||
                area != (edit.area.ifBlank { edit.location }) || phone != edit.phone || category != edit.category ||
                mapUrl != edit.mapUrl || keptUrls != edit.imageUrls || newUris.isNotEmpty()
    }

    val totalPhotos = keptUrls.size + newUris.size

    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }
    fun pinNow() {
        isFetchingLocation = true
        fetchLocation(fused) { lat, lon ->
            isFetchingLocation = false
            if (lat != null && lon != null) {
                val rLat = round(lat * 1000) / 1000.0
                val rLon = round(lon * 1000) / 1000.0
                mapUrl = "https://maps.google.com/?q=$rLat,$rLon"
                toast(context, "Approximate location pinned")
            } else toast(context, "Couldn't get location. Turn on GPS and try again.")
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) pinNow() else toast(context, "Location permission denied")
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(3)) { uris ->
        newUriStrings = (newUriStrings + uris.map { it.toString() }).distinct().take(3 - keptUrls.size)
    }

    val requestClose = { if (dirty && !isSaving) showDiscard = true else onDismiss() }
    BackHandler { if (isSaving) toast(context, "Still posting, please wait…") else requestClose() }

    fun submit() {
        if (isSaving) return
        if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); return }
        isSaving = true

        scope.launch {
            var urls = keptUrls
            val failed = mutableListOf<Uri>()
            newUris.forEachIndexed { i, uri ->
                progress = "Photo ${i + 1}/${newUris.size}…"
                val url = uploadPhoto(context, client, uri)
                if (url != null) urls = urls + url else failed.add(uri)
            }
            keptUrls = urls
            newUriStrings = failed.map { it.toString() }

            if (failed.isNotEmpty()) {
                toast(context, "${failed.size} photo(s) failed to upload. Check your connection and tap Post again.")
                isSaving = false
                return@launch
            }
            progress = "Saving…"
            onSave(
                Post(
                    title = title.trim(), description = description.trim(), category = category, price = price.trim(),
                    location = area, area = area, phone = normalizePhone(phone), mapUrl = mapUrl, imageUrls = urls, isSold = edit?.isSold ?: false
                )
            ) { isSaving = false }
        }
    }

    Scaffold(
        containerColor = bg(),
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = requestClose, enabled = !isSaving) { Icon(Icons.Default.Close, "Close", tint = fg()) }
                Spacer(Modifier.weight(1f))
                if (isSaving) Text(progress, color = Subtle, fontSize = 13.sp, modifier = Modifier.padding(end = 12.dp))
                Button(
                    onClick = { submit() }, enabled = canPost, shape = CircleShape, modifier = Modifier.heightIn(min = 36.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = XBlue, contentColor = Color.White, disabledContainerColor = XBlue.copy(alpha = 0.4f), disabledContentColor = Color.White.copy(alpha = 0.7f))
                ) {
                    if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    else Text(if (edit == null) "Post" else "Save", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Goods" to "For sale", "Service" to "Service", "Job" to "Looking for work", "Hiring" to "Hiring").forEach { (cat, label) ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(label, fontSize = 13.sp) })
                }
            }
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(value = title, onValueChange = { title = it.take(100) }, label = { Text(if (isJob) "Role / job title" else "What are you selling or offering?") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(value = description, onValueChange = { description = it.take(1000) }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = price, onValueChange = { v -> price = v.filter { it.isDigit() || it == '.' }.take(10) },
                label = { Text(if (isJob) "Salary per month (optional)" else "Price") }, prefix = { Text("K ") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            if (isJob) Text("Leave empty to show \"Negotiable\".", color = Subtle, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
            Spacer(Modifier.height(12.dp))

            ExposedDropdownMenuBox(expanded = expandedArea, onExpandedChange = { expandedArea = !expandedArea }) {
                OutlinedTextField(
                    value = area,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Area in Livingstone") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedArea) },
                    modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(expanded = expandedArea, onDismissRequest = { expandedArea = false }) {
                    LIVINGSTONE_AREAS.forEach { a ->
                        DropdownMenuItem(text = { Text(a) }, onClick = { area = a; expandedArea = false })
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it.take(16) }, label = { Text("WhatsApp / phone number") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), isError = !phoneOk
            )
            if (!phoneOk) Text("A valid phone number is required so buyers can reach you.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, top = 2.dp))

            Spacer(Modifier.height(20.dp))
            Text("Photos ($totalPhotos/3)", color = fg(), fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                @Composable
                fun Thumb(model: Any, onRemove: () -> Unit) {
                    Box(Modifier.size(84.dp)) {
                        AsyncImage(model = model, contentDescription = "Photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)))
                        IconButton(onClick = onRemove, enabled = !isSaving, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp).background(Color.Black.copy(alpha = 0.65f), CircleShape)) {
                            Icon(Icons.Default.Close, "Remove", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                keptUrls.forEachIndexed { i, url -> Thumb(url) { keptUrls = keptUrls.toMutableList().also { it.removeAt(i) } } }
                newUris.forEachIndexed { i, uri -> Thumb(uri) { newUriStrings = newUriStrings.toMutableList().also { it.removeAt(i) } } }
                if (totalPhotos < 3) {
                    Box(Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, line(), RoundedCornerShape(12.dp)).clickable(enabled = !isSaving) {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CameraAlt, "Add photo", tint = XBlue)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            OutlinedButton(
                onClick = { showLocationWarning = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (mapUrl.isBlank()) XBlue else WhatsAppGreen)
            ) {
                if (isFetchingLocation) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else { Icon(Icons.Default.LocationOn, null); Spacer(Modifier.width(8.dp)); Text(if (mapUrl.isBlank()) "Pin approximate location (optional)" else "Location pinned ✓") }
            }

            Spacer(Modifier.height(24.dp))
            Text(GUIDELINES, fontSize = 12.sp, color = Subtle, lineHeight = 18.sp)
            Spacer(Modifier.height(48.dp))
        }
    }

    if (showLocationWarning) {
        AlertDialog(
            onDismissRequest = { showLocationWarning = false }, title = { Text("Pin location?") },
            text = { Text("Only do this if you're at the item's location. To protect your privacy we save an approximate area (about 100 m), not your exact doorstep.") },
            confirmButton = {
                Button(onClick = {
                    showLocationWarning = false
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    if (granted) pinNow() else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }) { Text("Yes, I'm here") }
            },
            dismissButton = { TextButton(onClick = { showLocationWarning = false }) { Text("No, keep private") } }
        )
    }
    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false }, title = { Text("Discard this post?") }, text = { Text("Your draft will be lost.") },
            confirmButton = { Button(onClick = { showDiscard = false; onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { showDiscard = false }) { Text("Keep editing") } }
        )
    }
}

@Composable
fun FullScreenCommunityPost(profile: UserProfile, edit: Post?, onDismiss: () -> Unit, onSave: (Post, () -> Unit) -> Unit) {
    val context = LocalContext.current
    var headline by rememberSaveable { mutableStateOf(edit?.title ?: "") }
    var description by rememberSaveable { mutableStateOf(edit?.description ?: "") }
    var phone by rememberSaveable { mutableStateOf(edit?.phone ?: profile.phone) }
    var niche by rememberSaveable { mutableStateOf(edit?.niche?.ifBlank { "None" } ?: "None") }
    var expandedNiche by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    val niches = listOf("None", "Technology", "Farming", "Sports", "Local News", "Hobbies", "Business", "Education", "Relationships", "Other")
    val phoneOk = phone.isBlank() || isValidPhone(phone)
    val canPost = description.isNotBlank() && phoneOk && !isSaving

    val dirty = if (edit == null) {
        description.isNotBlank() || headline.isNotBlank()
    } else {
        description != edit.description || headline != edit.title || phone != edit.phone || niche != edit.niche
    }

    val clear = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)

    val requestClose = { if (dirty && !isSaving) showDiscard = true else onDismiss() }
    BackHandler { if (isSaving) toast(context, "Still posting, please wait…") else requestClose() }

    Scaffold(
        containerColor = bg(),
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().height(56.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = requestClose, enabled = !isSaving) { Icon(Icons.Default.Close, "Close", tint = fg()) }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (isSaving) return@Button
                        if (!isOnline(context)) { toast(context, "No internet. Connect and try again."); return@Button }
                        isSaving = true
                        onSave(
                            Post(title = headline.trim(), description = description.trim(), category = "Community", phone = if (phone.isBlank()) "" else normalizePhone(phone), niche = if (niche == "None") "" else niche, isSold = edit?.isSold ?: false)
                        ) { isSaving = false }
                    },
                    enabled = canPost, shape = CircleShape, modifier = Modifier.heightIn(min = 36.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = XBlue, contentColor = Color.White, disabledContainerColor = XBlue.copy(alpha = 0.4f), disabledContentColor = Color.White.copy(alpha = 0.7f))
                ) {
                    if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (edit == null) "Post" else "Save", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Avatar(profile.name, 40.dp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    TextField(value = headline, onValueChange = { headline = it.take(80) }, placeholder = { Text("Headline (optional)", color = Subtle) }, singleLine = true, modifier = Modifier.fillMaxWidth(), colors = clear, textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp))
                    TextField(value = description, onValueChange = { description = it.take(500) }, placeholder = { Text("What's happening in Livingstone?", color = Subtle, fontSize = 20.sp) }, modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp), colors = clear, textStyle = LocalTextStyle.current.copy(fontSize = 20.sp))
                    Text("${description.length}/500", color = Subtle, fontSize = 12.sp, modifier = Modifier.align(Alignment.End).padding(end = 8.dp))
                }
            }
            HorizontalDivider(color = line(), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 12.dp))
            ExposedDropdownMenuBox(expanded = expandedNiche, onExpandedChange = { expandedNiche = !expandedNiche }) {
                OutlinedTextField(value = niche, onValueChange = {}, readOnly = true, label = { Text("Topic (optional)") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedNiche) }, modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                ExposedDropdownMenu(expanded = expandedNiche, onDismissRequest = { expandedNiche = false }) {
                    niches.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { niche = it; expandedNiche = false }) }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = phone, onValueChange = { phone = it.take(16) }, label = { Text("WhatsApp number (optional)") },
                supportingText = { Text(if (phoneOk) "Add it so people can reply on WhatsApp." else "Enter a valid phone number.") },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), isError = !phoneOk
            )
            Spacer(Modifier.height(48.dp))
        }
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false }, title = { Text("Discard this post?") }, text = { Text("Your draft will be lost.") },
            confirmButton = { Button(onClick = { showDiscard = false; onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { showDiscard = false }) { Text("Keep editing") } }
        )
    }
}

@Composable
fun FullScreenImageViewer(url: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            var scale by remember { mutableStateOf(1f) }
            var offset by remember { mutableStateOf(Offset.Zero) }
            AsyncImage(
                model = url, contentDescription = "Full screen image",
                modifier = Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            offset = if (scale > 1f) offset + pan else Offset.Zero
                        }
                    }
                    .graphicsLayer(scaleX = scale, scaleY = scale, translationX = offset.x, translationY = offset.y)
                    .clickable { onDismiss() },
                contentScale = ContentScale.Fit,
                error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_report_image),
                placeholder = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(16.dp)) {
                Icon(Icons.Default.Close, "Close", tint = Color.White, modifier = Modifier.size(32.dp))
            }
        }
    }
}