package com.example.funduscare

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.GetContent

// Required imports
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*


//import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material3.TopAppBar


import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

import androidx.navigation.compose.*

import coil.compose.rememberAsyncImagePainter

import com.example.funduscare.ui.theme.FundusCareTheme

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

import java.io.File
import java.text.SimpleDateFormat
import java.util.*

import org.json.JSONArray
import org.json.JSONObject


import androidx.navigation.NavHostController
import com.example.funduscare.ui.FundusCareIcons


// -----------------------------------------------------------------------------
// SCREEN ENUM
// -----------------------------------------------------------------------------
enum class Screen(val route: String, val title: String) {
    Splash("splash", ""),
    Home("home", "Home"),
    Camera("camera", "Camera"),
    Instructions("instructions", "Instructions"),
    Settings("settings", "Settings")
}

// ---------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    // -------------------------------------------------------------------------
    // FIX: Static constants accessible from AppState
    // -------------------------------------------------------------------------
    companion object {
        const val REPORTS_JSON_FILE = "reports.json"
        const val IMAGE_DIR = "report_images"
    }

    // Report model
    data class Report(
        val id: String,
        val imageFilename: String,
        val uploadedAt: String,
        val prediction: String
    ) {
        fun toJson(): JSONObject = JSONObject().apply {
            put("id", id)
            put("imageFilename", imageFilename)
            put("uploadedAt", uploadedAt)
            put("prediction", prediction)
        }

        companion object {
            fun fromJson(json: JSONObject) = Report(
                id = json.getString("id"),
                imageFilename = json.getString("imageFilename"),
                uploadedAt = json.getString("uploadedAt"),
                prediction = json.getString("prediction")
            )
        }
    }

    interface ApiService {
        @Multipart
        @POST("upload")
        suspend fun uploadImage(@Part file: MultipartBody.Part): Response<UploadResponse>
    }

    data class UploadResponse(val result: String)

    private val apiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://your-api-server.com/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // -----------------------------------------------------------------------
    // AppState
    // -----------------------------------------------------------------------
    class AppState(
        private val context: ComponentActivity,
        private val apiService: MainActivity.ApiService
    ) {

        var isDarkTheme by mutableStateOf(false)
        var reports by mutableStateOf<List<Report>>(emptyList())

        suspend fun loadReports() = withContext(Dispatchers.IO) {
            val file = File(context.filesDir, REPORTS_JSON_FILE)
            if (!file.exists()) return@withContext

            val jsonArray = JSONArray(file.readText())
            val list = mutableListOf<Report>()
            for (i in 0 until jsonArray.length()) {
                list.add(Report.fromJson(jsonArray.getJSONObject(i)))
            }
            reports = list
        }

        private suspend fun saveReports() = withContext(Dispatchers.IO) {
            val jsonArray = JSONArray()
            reports.forEach { jsonArray.put(it.toJson()) }

            File(context.filesDir, REPORTS_JSON_FILE)
                .writeText(jsonArray.toString())
        }

        suspend fun uploadPhotoAndSave(uri: Uri): Report {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw Exception("Cannot open URI")

            val imgDir = File(context.filesDir, IMAGE_DIR)
            if (!imgDir.exists()) imgDir.mkdir()

            val timestamp = System.currentTimeMillis()
            val fileName = "img_$timestamp.jpg"
            val imgFile = File(imgDir, fileName)

            withContext(Dispatchers.IO) {
                imgFile.outputStream().use { output -> inputStream.copyTo(output) }
            }

            val reqBody = imgFile
                .asRequestBody("image/jpeg".toMediaType())

            val multipart = MultipartBody.Part.createFormData(
                "file", fileName, reqBody
            )

            val response = apiService.uploadImage(multipart)

            if (!response.isSuccessful) {
                throw Exception("Upload failed ${response.code()}")
            }

            val result = response.body()?.result ?: "No result"

            val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())
            val report = Report(
                UUID.randomUUID().toString(),
                fileName,
                dateFormat.format(Date()),
                "Prediction: $result"
            )

            reports = listOf(report) + reports
            saveReports()
            return report
        }

        fun getImageUri(filename: String): Uri =
            Uri.fromFile(File(File(context.filesDir, IMAGE_DIR), filename))
    }

    // -------------------------------------------------------------------------
    // ONCREATE
    // -------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

//            val appState = remember { AppState(this) }
            val appState = remember { AppState(this, apiService) }

            val scope = rememberCoroutineScope()

            LaunchedEffect(Unit) { appState.loadReports() }

            FundusCareTheme(darkTheme = appState.isDarkTheme) {

                val navController = rememberNavController()

                val galleryLauncher = rememberLauncherForActivityResult(
                    contract = GetContent()
                ) { uri: Uri? ->
                    uri?.let {
                        scope.launch {
                            try {
                                appState.uploadPhotoAndSave(it)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }

                Scaffold(
                    bottomBar = { BottomNavBar(navController) },
                    topBar = {
                        val entry by navController.currentBackStackEntryAsState()
                        val screen = Screen.values().find { it.route == entry?.destination?.route }

                        if (screen != null && screen != Screen.Splash) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = screen.title,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF4B2C20)
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0xFFF1C27D),
                                    titleContentColor = Color(0xFF4B2C20),
                                    navigationIconContentColor = Color(0xFF4B2C20)
                                ),
                                navigationIcon = {
                                    if (navController.previousBackStackEntry != null) {
                                        IconButton(onClick = { navController.navigateUp() }) {
                                            Icon(
                                                imageVector = Icons.Filled.ArrowBack,
                                                contentDescription = "Back",
                                                tint = Color(0xFF4B2C20)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(0.dp))  // required non-null slot
                                    }
                                }
                            )


                        }
                    },
                    containerColor = Color(0xFFFEEBD2)
                ) { padding ->

                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route,
                        modifier = Modifier.padding(padding)
                    ) {

                        composable(Screen.Splash.route) {
                            SplashScreen {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        }

                        composable(Screen.Home.route) {
                            HomeScreen(
                                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                                onPreviousReportsClick = { navController.navigate(Screen.Camera.route) },
                                onUploadFromGalleryClick = { galleryLauncher.launch("image/*") }
                            )
                        }

                        composable(Screen.Camera.route) {
                            CameraScreen(
                                reports = appState.reports,
                                imageUriProvider = { appState.getImageUri(it) },
                                onUploadFromGalleryClick = { galleryLauncher.launch("image/*") },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                isDarkTheme = appState.isDarkTheme,
                                onToggleTheme = { appState.isDarkTheme = !appState.isDarkTheme },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        composable(Screen.Instructions.route) {
                            InstructionsScreen(onBackClick = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
//  SPLASH SCREEN
// -----------------------------------------------------------------------------
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        onTimeout()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEEBD2)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                FundusCareIcons.EyeLogo,
                contentDescription = "Logo",
                tint = Color(0xFF4B2C20),
                modifier = Modifier.size(120.dp)
            )


            Spacer(Modifier.height(16.dp))

            Text(
                "FUNDUS CARE",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4B2C20)
            )
        }
    }
}

// -----------------------------------------------------------------------------
// HOME SCREEN
// -----------------------------------------------------------------------------
@Composable
fun HomeScreen(
    onSettingsClick: () -> Unit,
    onPreviousReportsClick: () -> Unit,
    onUploadFromGalleryClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEEBD2))
            .padding(48.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Button(
            onClick = onPreviousReportsClick,
            colors = ButtonDefaults.buttonColors(Color(0xFFF1C27D)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.List, contentDescription = null, tint = Color(0xFF4B2C20))
            Spacer(Modifier.width(12.dp))
            Text("Your Previous Reports", color = Color(0xFF4B2C20))
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onUploadFromGalleryClick,
            colors = ButtonDefaults.buttonColors(Color(0xFFF1C27D)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                FundusCareIcons.ConsultDoctor,
                contentDescription = null,
                tint = Color(0xFF4B2C20)
            )

        }
    }
}

// -----------------------------------------------------------------------------
// CAMERA SCREEN
// -----------------------------------------------------------------------------
@Composable
fun CameraScreen(
    reports: List<MainActivity.Report>,
    imageUriProvider: (String) -> Uri,
    onUploadFromGalleryClick: () -> Unit,
    onBackClick: () -> Unit
) {

    Scaffold(
        bottomBar = {
            Button(
                onClick = onUploadFromGalleryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(Color(0xFFF1C27D)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Upload from Gallery", color = Color(0xFF4B2C20))
            }
        }
    ) { padding ->

        if (reports.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No reports uploaded yet.", color = Color(0xFF4B2C20))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .padding(20.dp)
            ) {
                items(reports) { item ->
                    TimelineReportCard(item, imageUriProvider(item.imageFilename))
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// TIMELINE CARD
// -----------------------------------------------------------------------------
@Composable
fun TimelineReportCard(report: MainActivity.Report, imageUri: Uri) {

    Row {

        Column(
            modifier = Modifier.width(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1C27D))
            )

            Spacer(Modifier.height(6.dp))

            Box(
                Modifier
                    .width(4.dp)
                    .height(100.dp)
                    .background(Color(0xFFF1C27D))
            )
        }

        Spacer(Modifier.width(12.dp))

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(Color(0xFFF1C27D))
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            BorderStroke(2.dp, Color(0xFF4B2C20)),
                            RoundedCornerShape(12.dp)
                        )
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    "Uploaded on: ${report.uploadedAt}",
                    color = Color(0xFF4B2C20)
                )

                Text(
                    report.prediction,
                    color = Color(0xFF4B2C20),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// SETTINGS SCREEN
// -----------------------------------------------------------------------------
@Composable
fun SettingsScreen(isDarkTheme: Boolean, onToggleTheme: () -> Unit, onBackClick: () -> Unit) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEEBD2))
            .padding(24.dp)
    ) {

        Text(
            "Fundus Care",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4B2C20)
        )

        Spacer(Modifier.height(40.dp))

        // -------------------------------
        // THEME TOGGLE
        // -------------------------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Change Theme", color = Color(0xFF4B2C20))

            Switch(
                checked = isDarkTheme,
                onCheckedChange = { onToggleTheme() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF4B2C20),
                    uncheckedThumbColor = Color(0xFFF1C27D)
                )
            )
        }

        Spacer(Modifier.height(30.dp))

        // -------------------------------
        // APP VERSION
        // -------------------------------
        Text(
            text = "App Version: 1.0",
            color = Color(0xFF4B2C20),
            fontWeight = FontWeight.SemiBold
        )
    }
}


// -----------------------------------------------------------------------------
// INSTRUCTIONS SCREEN
// -----------------------------------------------------------------------------
@Composable
fun InstructionsScreen(onBackClick: () -> Unit) {

    val steps = listOf(
        "Turn on the smart eye wear module.",
        "Open your registered email ID and note down the IP address.",
        "Click on \"Set IP Address\" and enter the received IP Address.",
        "Position the module properly in front of your eyes.",
        "Navigate to the camera page and click on \"Receive Image\".",
        "The module will click an image and send it to your phone's gallery.",
        "Click on \"Upload from Gallery\" or \"Capture from Camera\" to send images for diagnosis.",
        "Navigate to Reports Page to view current and past diagnosis."
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFFEEBD2))
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Text(
            "INSTRUCTIONS",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4B2C20)
        )

        Spacer(Modifier.height(20.dp))

        steps.forEach {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1C27D))
                )

                Spacer(Modifier.width(12.dp))

                Text(it, color = Color(0xFF4B2C20))
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "Important Note: The pupils should be properly dilated before using the module.",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4B2C20)
        )
    }
}

// -----------------------------------------------------------------------------
// BOTTOM NAV BAR
// -----------------------------------------------------------------------------
@Composable
fun BottomNavBar(navController: NavHostController) {

    val items = listOf(
        BottomNavItem(Screen.Home.route, FundusCareIcons.HomeTab, "Home"),
        BottomNavItem(Screen.Camera.route, FundusCareIcons.CameraTab, "Camera"),
        BottomNavItem(Screen.Instructions.route, FundusCareIcons.InstructionsTab, "Instructions"),
        BottomNavItem(Screen.Settings.route, FundusCareIcons.SettingsTab, "Settings")
    )

    NavigationBar(
        containerColor = Color(0xFFF1C27D),
        tonalElevation = 8.dp
    ) {
        val entry by navController.currentBackStackEntryAsState()
        val currentRoute = entry?.destination?.route ?: Screen.Home.route

        items.forEach { item ->

            NavigationBarItem(
                icon = {
                    Icon(
                        item.icon,
                        contentDescription = item.label,
                        tint = Color(0xFF4B2C20)
                    )
                },
                label = {
                    Text(item.label, color = Color(0xFF4B2C20))
                },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

private data class BottomNavItem(val route: String, val icon: ImageVector, val label: String)

