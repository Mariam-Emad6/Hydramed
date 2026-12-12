package com.example.hydramed

import android.os.Bundle
import android.app.Activity
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val HydraBlue = Color(0xFF4A88C7)
val HydraSky = Color(0xFFE3F0FB)
val HydraNavy = Color(0xFF1F3A5F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                HydraMedRoot()
            }
        }
    }
}

enum class ReminderType { WATER, MEDICINE }

data class OldReminder(
    val name: String,
    val type: ReminderType,
    val time: String,
    val repeat: String = "Daily",
    val notes: String = "",
    val isDone: Boolean = false
)

@Composable
fun HydraMedRoot() {
    var screen by remember { mutableStateOf("welcome") }
    when (screen) {
        "welcome" -> WelcomeScreen(
            onStart = { screen = "login" },
            onLogIn = { screen = "login" }
        )
        "login" -> LogInScreen(onLogIn = { screen = "main" })
         else -> HydraMedApp()
    }
}

@Composable
fun WelcomeScreen(onStart: () -> Unit = {}, onLogIn: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HydraSky)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Row {
            Text(text = "💧", fontSize = 64.sp)
            Text(text = "💊", fontSize = 52.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "HydraMed",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = HydraNavy
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Small reminders...\nfor a healthier you 💙",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = HydraNavy
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HydraBlue)
        ) {
            Text(text = "Get Started", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onLogIn) {
            Text(text = "Log In", color = HydraBlue, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
fun LogInScreen(onLogIn: () -> Unit = {}) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HydraSky)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Welcome back", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = HydraNavy)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onLogIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HydraBlue)
        ) {
            Text(text = "Log In", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onLogIn) {
            Text(text = "Continue without account", color = HydraBlue)
        }
    }
}

@Composable
fun MainTabs() {
    var selected by remember { mutableStateOf(0) }
    val tabs = listOf(
        "🏠" to "Home",
        "🔔" to "Reminders",
        "📊" to "Stats",
        "⚙️" to "Settings"
    )
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Text(tab.first, fontSize = 18.sp) },
                        label = { Text(tab.second, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(HydraSky)
                .padding(innerPadding)
        ) {
            when (selected) {
                0 -> SimpleScreen("Home", "ملخص يومك من المية والدوا")
                1 -> SimpleScreen("Reminders", "كل التنبيهات بتاعتك هتظهر هنا")
                2 -> SimpleScreen("Stats", "هنا هيظهر تقدمك")
                else -> SettingsScreen()
            }
        }
    }
}
@Composable
fun SettingRow(icon: String, title: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
    ) {
        Text(text = icon, fontSize = 18.sp, modifier = Modifier.padding(end = 12.dp))
        Text(text = title, fontSize = 15.sp, color = HydraNavy, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(text = value, fontSize = 13.sp, color = Color.Gray)
        }
    }
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(text = "Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = HydraNavy)
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "👤", fontSize = 42.sp, modifier = Modifier.padding(end = 14.dp))
            Column {
                Text(text = "Mariam", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HydraNavy)
                Text(text = "Edit profile", fontSize = 13.sp, color = Color.Gray)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingRow("🔔", "Notification settings", "")
        SettingRow("🎨", "Appearance", "Light")
        SettingRow("🥛", "Units", "Glasses (250ml)")
        SettingRow("ℹ️", "About app", "")
        SettingRow("❓", "Help & Support", "")
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = { (context as? Activity)?.recreate() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "Log Out", color = HydraBlue)
        }
    }
}

@Composable
fun SimpleScreen(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = HydraNavy)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = subtitle, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
fun P1() { MaterialTheme { WelcomeScreen() } }

@Preview(showBackground = true)
@Composable
fun P2() { MaterialTheme { LogInScreen() } }

@Preview(showBackground = true)
@Composable
fun P3() { MaterialTheme { SettingsScreen() } }

@Preview(showBackground = true)
@Composable
fun P4() { MaterialTheme { MainTabs() } }
object HydraSettings {
    var notificationsOn by mutableStateOf(true)
    var darkMode by mutableStateOf(false)
    var units by mutableStateOf("Glasses (250ml)")
    var userName by mutableStateOf("Mariam Emad")
}

@Composable
fun SettingsSwitchRow(icon: String, title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(text = icon, fontSize = 18.sp, modifier = Modifier.padding(end = 12.dp))
        Text(text = title, fontSize = 15.sp, color = HydraNavy, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsScreen2() {
    val context = LocalContext.current
    var dialog by remember { mutableStateOf("") }
    var nameDraft by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(text = "Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = HydraNavy)
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "@", fontSize = 42.sp, modifier = Modifier.padding(end = 14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = HydraSettings.userName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HydraNavy)
                Text(text = "Edit profile", fontSize = 13.sp, color = Color.Gray)
            }
            TextButton(onClick = { nameDraft = HydraSettings.userName; dialog = "profile" }) {
                Text(text = "Edit")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingsSwitchRow("N", "Notification settings", HydraSettings.notificationsOn) {
            HydraSettings.notificationsOn = it
        }
        SettingsSwitchRow("A", "Appearance", HydraSettings.darkMode) {
            HydraSettings.darkMode = it
        }
        TextButton(
            onClick = {
                HydraSettings.units =
                    if (HydraSettings.units.startsWith("Glasses")) "ml (250)" else "Glasses (250ml)"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            SettingRow("U", "Units", HydraSettings.units)
        }
        TextButton(onClick = { dialog = "about" }, modifier = Modifier.fillMaxWidth()) {
            SettingRow("i", "About app", ">")
        }
        TextButton(onClick = { dialog = "help" }, modifier = Modifier.fillMaxWidth()) {
            SettingRow("?", "Help & Support", ">")
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = {
                val activity = context as? Activity
                activity?.let { HydraNotificationHelper.ensureNotificationPermission(it) }
                HydraNotificationHelper.scheduleReminderAlarm(
                    context = context,
                    requestCode = 4001,
                    triggerAtMillis = System.currentTimeMillis() + 15_000L,
                    title = "Time to Hydrate!",
                    message = "Drink a glass of water",
                    isWaterReminder = true
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(text = "Test notification (15s)")
        }
        OutlinedButton(
            onClick = { (context as? Activity)?.recreate() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(text = "Log Out", color = HydraBlue)
        }
    }
    if (dialog == "profile") {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text("Your name") },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    HydraSettings.userName = nameDraft
                    dialog = ""
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { dialog = "" }) { Text("Cancel") }
            }
        )
    }
    if (dialog == "about") {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text("About app") },
            text = { Text("HydraMed: water and medicine reminders. Mobile application course project.") },
            confirmButton = {
                TextButton(onClick = { dialog = "" }) { Text("OK") }
            }
        )
    }
    if (dialog == "help") {
        AlertDialog(
            onDismissRequest = { dialog = "" },
            title = { Text("Help & Support") },
            text = { Text("If you need help, message the team on the WhatsApp group.") },
            confirmButton = {
                TextButton(onClick = { dialog = "" }) { Text("OK") }
            }
        )
    }
}
