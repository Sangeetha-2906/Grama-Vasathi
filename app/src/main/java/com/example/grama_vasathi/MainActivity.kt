package com.example.grama_vasathi

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            LoginScreen()
        }
    }
}

@Composable
fun LoginScreen() {

    val context = LocalContext.current

    var username by remember {
        mutableStateOf("")
    }

    var selectedRole by remember {
        mutableStateOf("Guest")
    }

    var screen by remember {
        mutableStateOf("login")
    }

    when (screen) {

        "login" -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1B5E20),
                                Color(0xFF81C784)
                            )
                        )
                    )
            ) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .align(Alignment.Center),

                    shape = RoundedCornerShape(25.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(25.dp),

                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🌿 Grama Vasathi",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Rural Homestays Across Karnataka"
                        )

                        Spacer(modifier = Modifier.height(30.dp))

                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                            },

                            label = {
                                Text("Username")
                            },

                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(25.dp))

                        Text(
                            text = "Login As",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(15.dp))

                        Row {

                            Button(
                                onClick = {
                                    selectedRole = "Guest"
                                }
                            ) {

                                Text("Guest")
                            }

                            Spacer(modifier = Modifier.width(20.dp))

                            Button(
                                onClick = {
                                    selectedRole = "Host"
                                }
                            ) {

                                Text("Host")
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Button(
                            onClick = {

                                if (username.isEmpty()) {

                                    Toast.makeText(
                                        context,
                                        "Username Required",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    return@Button
                                }

                                val db = FirebaseFirestore.getInstance()

                                db.collection("users")
                                    .document(username)
                                    .get()
                                    .addOnSuccessListener { document ->

                                        if (document.exists()) {

                                            Toast.makeText(
                                                context,
                                                "Username Already Exists",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {

                                            val user = hashMapOf(

                                                "username" to username,
                                                "role" to selectedRole
                                            )

                                            db.collection("users")
                                                .document(username)
                                                .set(user)

                                            if (selectedRole == "Guest") {

                                                screen = "guest"
                                            } else {

                                                screen = "host"
                                            }
                                        }
                                    }
                            },

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Login")
                        }
                    }
                }
            }
        }

        "guest" -> {

            GuestHomeScreen()
        }

        "host" -> {

            HostScreen()
        }
    }
}

@Composable
fun GuestHomeScreen() {

    val db = FirebaseFirestore.getInstance()

    var farms by remember {
        mutableStateOf(listOf<Farm>())
    }

    var selectedFarm by remember {
        mutableStateOf<Farm?>(null)
    }

    var showBooking by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {

        db.collection("farms")
            .get()
            .addOnSuccessListener { result ->

                val farmList = mutableListOf<Farm>()

                result.documents.forEachIndexed { index, document ->

                    val imageType =
                        document.getString("imageType") ?: "barekal"

                    val imageList = when(imageType) {

                        "barekal" -> listOf(
                            R.drawable.barekal1,
                            R.drawable.barekal2,
                            R.drawable.barekal3,
                            R.drawable.barekal4
                        )

                        else -> listOf(
                            R.drawable.barekal1
                        )
                    }

                    val farm = Farm(

                        name = document.getString("farmName") ?: "",

                        location = document.getString("Location") ?: "",

                        activities = document.getString("activities") ?: "",

                        price = document.getString("price") ?: "",

                        guests = document.getString("guests") ?: "",

                        hygiene = document.getString("hygiene") ?: "",

                        bathroom = document.getString("bathroom") ?: "",

                        images = imageList
                    )

                    farmList.add(farm)
                }

                farms = farmList
            }
    }

    if (showBooking && selectedFarm != null) {

        BookingScreen(selectedFarm!!)
    } else {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            items(farms) { farm ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF1F8E9)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                        ) {

                            farm.images.forEach { image ->

                                Image(
                                    painter = painterResource(id = image),
                                    contentDescription = null,

                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .width(240.dp)
                                        .height(180.dp),

                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = farm.name,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("📍 ${farm.location}")

                        Text("🌿 ${farm.activities}")

                        Text("💰 ₹${farm.price} / person")

                        Text("👥 ${farm.guests}")

                        Text("✨ ${farm.hygiene}")

                        Text("🚿 ${farm.bathroom}")

                        Spacer(modifier = Modifier.height(15.dp))

                        Button(
                            onClick = {

                                selectedFarm = farm
                                showBooking = true
                            },

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Book Now")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingScreen(farm: Farm) {

    val db = FirebaseFirestore.getInstance()

    val context = LocalContext.current

    var Name by remember {
        mutableStateOf("")
    }

    var phone by remember {
        mutableStateOf("")
    }

    var guests by remember {
        mutableStateOf("")
    }

    val calendar = Calendar.getInstance()

    var checkIn by remember {
        mutableStateOf("")
    }

    var checkOut by remember {
        mutableStateOf("")
    }

    val guestCount =
        guests.toIntOrNull() ?: 0

    val pricePerNight =
        farm.price.toIntOrNull() ?: 0

    val dateFormat =
        java.text.SimpleDateFormat("dd/MM/yyyy")

    val checkInDate =
        if(checkIn.isNotEmpty())
            dateFormat.parse(checkIn)
        else null

    val checkOutDate =
        if(checkOut.isNotEmpty())
            dateFormat.parse(checkOut)
        else null

    val totalDays =
        if(checkInDate != null && checkOutDate != null) {

            val diff =
                checkOutDate.time - checkInDate.time

            ((diff / (1000 * 60 * 60 * 24)).toInt()).coerceAtLeast(1)
        }

        else {

            1
        }

    val totalPrice =
        guestCount * pricePerNight * totalDays
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = farm.name,
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = Name,
            onValueChange = {
                Name = it
            },

            label = {
                Text("Full Name")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it
            },

            label = {
                Text("Phone Number")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = guests,
            onValueChange = {
                guests = it
            },

            label = {
                Text("Number of Guests")
            },

            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                DatePickerDialog(
                    context,

                    { _, year, month, day ->

                        checkIn =
                            "$day/${month + 1}/$year"
                    },

                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            if (checkIn.isEmpty()) {

                Text("Select Check-In Date")
            } else {

                Text(checkIn)
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {

                DatePickerDialog(
                    context,

                    { _, year, month, day ->

                        checkOut =
                            "$day/${month + 1}/$year"
                    },

                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            if (checkOut.isEmpty()) {

                Text("Select Check-Out Date")
            } else {

                Text(checkOut)
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Total Price for $totalDays days : ₹$totalPrice",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {

                if (
                    Name.isEmpty() ||
                    phone.isEmpty() ||
                    guests.isEmpty() ||
                    checkIn.isEmpty() ||
                    checkOut.isEmpty()
                ) {

                    Toast.makeText(
                        context,
                        "Fill All Fields",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@Button
                }

                val booking = hashMapOf(

                    "farmName" to farm.name,
                    "customerName" to Name,
                    "phone" to phone,
                    "guests" to guests,
                    "checkIn" to checkIn,
                    "checkOut" to checkOut,
                    "totalPrice" to totalPrice
                )

                db.collection("bookings")
                    .add(booking)
                    .addOnSuccessListener {

                        Toast.makeText(
                            context,
                            "Booking Confirmed!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Confirm Booking")
        }
    }
}

@Composable
fun HostScreen() {

    val context = LocalContext.current

    val db = FirebaseFirestore.getInstance()

    var farmName by remember {
        mutableStateOf("")
    }

    var Location by remember {
        mutableStateOf("")
    }

    var activities by remember {
        mutableStateOf("")
    }

    var price by remember {
        mutableStateOf("")
    }

    var hygiene by remember {
        mutableStateOf("")
    }

    var bathroom by remember {
        mutableStateOf("")
    }

    var guests by remember {
        mutableStateOf("")
    }

    var imageType by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Host Registration",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = farmName,
            onValueChange = {
                farmName = it
            },
            label = {
                Text("Farm Name")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = Location,
            onValueChange = {
                Location = it
            },
            label = {
                Text("Location")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = activities,
            onValueChange = {
                activities = it
            },
            label = {
                Text("Activities")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = price,
            onValueChange = {
                price = it
            },
            label = {
                Text("Price Per Person")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = guests,
            onValueChange = {
                guests = it
            },
            label = {
                Text("Guest Capacity")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = hygiene,
            onValueChange = {
                hygiene = it
            },
            label = {
                Text("Hygiene")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = bathroom,
            onValueChange = {
                bathroom = it
            },
            label = {
                Text("Bathroom Type")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = imageType,
            onValueChange = {
                imageType = it
            },
            label = {
                Text("Image Type (barekal)")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {

                if (
                    farmName.isEmpty() ||
                    Location.isEmpty() ||
                    activities.isEmpty() ||
                    price.isEmpty()
                ) {

                    Toast.makeText(
                        context,
                        "Fill All Fields",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@Button
                }

                val farm = hashMapOf(

                    "farmName" to farmName,
                    "Location" to Location,
                    "activities" to activities,
                    "price" to price,
                    "guests" to guests,
                    "hygiene" to hygiene,
                    "bathroom" to bathroom,
                    "imageType" to imageType
                )

                db.collection("farms")
                    .add(farm)
                    .addOnSuccessListener {

                        Toast.makeText(
                            context,
                            "Farm Added!",
                            Toast.LENGTH_SHORT
                        ).show()

                        farmName = ""
                        Location = ""
                        activities = ""
                        price = ""
                    }

                    .addOnFailureListener {

                        Toast.makeText(
                            context,
                            "Failed!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Add Farm Stay")
        }
    }
}