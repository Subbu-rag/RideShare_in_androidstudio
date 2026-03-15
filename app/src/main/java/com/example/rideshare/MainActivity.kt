package com.example.rideshare

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rideshare.ui.theme.RideShareTheme
import java.util.UUID
import kotlin.math.abs

data class User(
    val email: String,
    val username: String,
    val password: String
)

data class Ride(
    val id: String = UUID.randomUUID().toString(),
    val driverName: String,
    val origin: String,
    val destination: String,
    val price: String,
    val departureTime: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RideShareTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RideShareApp()
                }
            }
        }
    }
}

@Composable
fun RideShareApp() {
    var screen by remember { mutableStateOf("login") }
    var currentUser by remember { mutableStateOf<User?>(null) }
    val users = remember { mutableStateListOf<User>() }
    val rides = remember {
        mutableStateListOf(
            Ride(driverName = "Alice", origin = "Central Park", destination = "JFK Airport", price = "$25", departureTime = "10:30 AM"),
            Ride(driverName = "Bob", origin = "Brooklyn", destination = "Manhattan", price = "$15", departureTime = "09:00 AM"),
            Ride(driverName = "Charlie", origin = "Queens", destination = "Bronx", price = "$20", departureTime = "11:15 AM")
        )
    }

    when (screen) {
        "login" -> LoginScreen(
            onLogin = { identifier, password ->
                val user = users.find { (it.email == identifier || it.username == identifier) && it.password == password }
                if (user != null) {
                    currentUser = user
                    screen = "dashboard"
                    true
                } else {
                    false
                }
            },
            onNavigateToRegister = { screen = "register" }
        )
        "register" -> RegisterScreen(
            onRegister = { email, username, password ->
                if (users.none { it.email == email || it.username == username }) {
                    users.add(User(email, username, password))
                    screen = "login"
                    true
                } else {
                    false
                }
            },
            onNavigateToLogin = { screen = "login" }
        )
        "dashboard" -> DashboardScreen(
            userName = currentUser?.username ?: "Guest",
            onFindRide = { screen = "find" },
            onOfferRide = { screen = "offer" },
            onLogout = {
                currentUser = null
                screen = "login"
            }
        )
        "find" -> FindRideScreen(
            rides = rides,
            onBack = { screen = "dashboard" }
        )
        "offer" -> OfferRideScreen(
            onPostRide = { origin, dest, price, time ->
                rides.add(Ride(driverName = currentUser?.username ?: "Unknown", origin = origin, destination = dest, price = price, departureTime = time))
                screen = "dashboard"
            },
            onBack = { screen = "dashboard" }
        )
    }
}

@Composable
fun LoginScreen(onLogin: (String, String) -> Boolean, onNavigateToRegister: () -> Unit) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("RideShare Login", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(
            value = identifier,
            onValueChange = { identifier = it },
            label = { Text("Email or Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (!onLogin(identifier, password)) {
                    Toast.makeText(context, "Invalid credentials", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }
        TextButton(onClick = onNavigateToRegister) {
            Text("Don't have an account? Register")
        }
    }
}

@Composable
fun RegisterScreen(onRegister: (String, String, String) -> Boolean, onNavigateToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Create Account", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                if (password == confirmPassword && email.isNotBlank() && username.isNotBlank() && password.isNotBlank()) {
                    if (!onRegister(email, username, password)) {
                        Toast.makeText(context, "Email or Username already exists", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Please check your details", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }
        TextButton(onClick = onNavigateToLogin) {
            Text("Already have an account? Login")
        }
    }
}

@Composable
fun DashboardScreen(userName: String, onFindRide: () -> Unit, onOfferRide: () -> Unit, onLogout: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hi, $userName!", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            TextButton(onClick = onLogout) { Text("Logout") }
        }
        Spacer(modifier = Modifier.height(64.dp))
        Card(modifier = Modifier.fillMaxWidth().height(150.dp), onClick = onFindRide) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("Find a Ride", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth().height(150.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer), onClick = onOfferRide) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("Offer a Ride", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindRideScreen(rides: List<Ride>, onBack: () -> Unit) {
    var source by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var searchPerformed by remember { mutableStateOf(false) }
    var estimatedFare by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Ride") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = destination, onValueChange = { destination = it }, label = { Text("Destination") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    if (source.isNotBlank() && destination.isNotBlank()) {
                        searchPerformed = true
                        val base = 10
                        val diff = abs(source.length - destination.length)
                        estimatedFare = "$${base + diff * 2}"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Get Estimate & Search")
            }

            if (searchPerformed) {
                Spacer(modifier = Modifier.height(16.dp))
                estimatedFare?.let {
                    Text("Estimated Fare: $it", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text("Available Rides:", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val filteredRides = rides.filter { 
                        it.origin.contains(source, ignoreCase = true) || it.destination.contains(destination, ignoreCase = true)
                    }
                    if (filteredRides.isEmpty()) {
                        item { Text("No exact matches found. Showing all rides.") }
                        items(rides) { ride -> RideItem(ride) { Toast.makeText(context, "Ride Booked with ${ride.driverName}!", Toast.LENGTH_SHORT).show() } }
                    } else {
                        items(filteredRides) { ride -> RideItem(ride) { Toast.makeText(context, "Ride Booked with ${ride.driverName}!", Toast.LENGTH_SHORT).show() } }
                    }
                }
            }
        }
    }
}

@Composable
fun RideItem(ride: Ride, onBook: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ride.driverName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(ride.price, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("From: ${ride.origin}")
            Text("To: ${ride.destination}")
            Text("Time: ${ride.departureTime}", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onBook, modifier = Modifier.align(Alignment.End)) {
                Text("Book Ride")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferRideScreen(onPostRide: (String, String, String, String) -> Unit, onBack: () -> Unit) {
    var origin by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offer a Ride") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = origin, onValueChange = { origin = it }, label = { Text("Origin") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = destination, onValueChange = { destination = it }, label = { Text("Destination") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (e.g. $20)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Departure Time") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onPostRide(origin, destination, price, time) },
                modifier = Modifier.fillMaxWidth(),
                enabled = origin.isNotBlank() && destination.isNotBlank() && price.isNotBlank() && time.isNotBlank()
            ) {
                Text("Post Ride")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RideShareAppPreview() {
    RideShareTheme {
        RideShareApp()
    }
}