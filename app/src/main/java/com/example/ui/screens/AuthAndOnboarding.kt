package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BloodlyneViewModel
import com.example.ui.theme.*

@Composable
fun AuthScreen(
    viewModel: BloodlyneViewModel,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground)
            .drawBehind {
                // Background radial glow representing "blood pulse" from the bottom center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x3BBA0000), Color.Transparent),
                        center = Offset(size.width / 2f, size.height * 1.1f),
                        radius = size.width * 0.9f
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cyber logo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color.Black, shape = RoundedCornerShape(20.dp))
                    .border(3.dp, BloodRedPrimary, shape = RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.ic_bloodlyne_logo),
                    contentDescription = "Bloodlyne Core",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = "BLOODLYNE",
                style = Typography.displayMedium,
                color = BloodRedPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("app_logo")
            )

            Text(
                text = "SHATTER THE BIOLOGICAL CELL LIMITS",
                style = Typography.labelSmall,
                color = TextGray,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Glassmorphism login container card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DarkGrayBorder, shape = RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = if (isSignUp) "CREATE SYNDICATE PROFILE" else "MONARCH AUTHENTICATION",
                        style = Typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    errorMessage?.let {
                        Text(
                            text = it,
                            color = NeonRedGlow,
                            style = Typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Hash", color = TextGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BloodRedPrimary,
                            unfocusedBorderColor = DarkGrayBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF060606),
                            unfocusedContainerColor = Color(0x13FFFFFF)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Access Password", color = TextGray) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BloodRedPrimary,
                            unfocusedBorderColor = DarkGrayBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF060606),
                            unfocusedContainerColor = Color(0x13FFFFFF)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("password_input")
                    )

                    Button(
                        onClick = {
                            if (isSignUp) {
                                viewModel.signUp(email, password)
                            } else {
                                viewModel.login(email, password)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .background(Brush.linearGradient(BloodGradient), shape = RoundedCornerShape(12.dp))
                            .testTag("submit_button")
                    ) {
                        Text(
                            text = if (isSignUp) "INITIALIZE AVATAR" else "CONNECT VESSEL",
                            style = Typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { isSignUp = !isSignUp }
                        ) {
                            Text(
                                text = if (isSignUp) "Existing Vessel Log" else "Create New Vessel",
                                color = TextGray,
                                style = Typography.bodyMedium
                            )
                        }
                        
                        TextButton(
                            onClick = { 
                                // Simulated password recovery
                                viewModel.login(email, "default_recovery_123")
                            }
                        ) {
                            Text(
                                text = "Forgot Key?",
                                color = TextGray,
                                style = Typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Text(
                text = "OR CHOOSE DIRECT LINKAGE",
                style = Typography.labelSmall,
                color = TextGray
            )

            // Simulated Google Login button
            OutlinedButton(
                onClick = { viewModel.googleLoginSimulation() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                    .testTag("google_login_button"),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Adjust,
                        contentDescription = "Simulated Google Sign In",
                        tint = BloodRedPrimary,
                        modifier = Modifier.size(24.dp).padding(end = 8.dp)
                    )
                    Text(
                        text = "LINK VIA GOOGLE BIOMETRICS",
                        style = Typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    viewModel: BloodlyneViewModel,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(1) }
    
    // Captured state
    var username by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("22") }
    var height by remember { mutableStateOf(175f) }
    var weight by remember { mutableStateOf(72f) }
    var gender by remember { mutableStateOf("Male") }
    var fitnessGoal by remember { mutableStateOf("Strength") } // Strength, Hypertrophy, Endurance

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Screen Headings
            Text(
                text = "VESSEL INITIALIZATION",
                style = Typography.displayLarge,
                fontSize = 24.sp,
                color = BloodRedPrimary,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            LinearProgressIndicator(
                progress = { step / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = BloodRedPrimary,
                trackColor = DarkGrayBorder
            )

            Text(
                text = "PHASE $step OF 3",
                style = Typography.labelSmall,
                color = TextGray
            )

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                },
                label = "OnboardingStep"
            ) { targetStep ->
                when (targetStep) {
                    1 -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Define your biological identity name",
                                style = Typography.titleMedium,
                                color = Color.White
                            )

                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Codename / Username", color = TextGray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = DarkGrayBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("username_input")
                            )

                            Text(
                                text = "Enter age bracket",
                                style = Typography.titleMedium,
                                color = Color.White
                            )

                            OutlinedTextField(
                                value = age,
                                onValueChange = { age = it },
                                label = { Text("Biological Age (Years)", color = TextGray) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BloodRedPrimary,
                                    unfocusedBorderColor = DarkGrayBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("age_input")
                            )

                            Text(
                                text = "Select Molecular Shell Gender",
                                style = Typography.titleMedium,
                                color = Color.White
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val genders = listOf("Male", "Female", "Non-Binary")
                                genders.forEach { g ->
                                    val isSelected = gender == g
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                if (isSelected) BloodRedPrimary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(1.dp, BloodRedPrimary, shape = RoundedCornerShape(8.dp))
                                            .clickable { gender = g }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = g,
                                            style = Typography.bodyMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Calibrate Shell Stature",
                                style = Typography.titleMedium,
                                color = Color.White
                            )

                            Text(
                                text = "Height: ${height.toInt()} cm",
                                style = Typography.bodyLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Slider(
                                value = height,
                                onValueChange = { height = it },
                                valueRange = 100f..220f,
                                colors = SliderDefaults.colors(
                                    thumbColor = BloodRedPrimary,
                                    activeTrackColor = BloodRedPrimary,
                                    inactiveTrackColor = DarkGrayBorder
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Weight: ${weight.toInt()} kg",
                                style = Typography.bodyLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Slider(
                                value = weight,
                                onValueChange = { weight = it },
                                valueRange = 30f..150f,
                                colors = SliderDefaults.colors(
                                    thumbColor = BloodRedPrimary,
                                    activeTrackColor = BloodRedPrimary,
                                    inactiveTrackColor = DarkGrayBorder
                                )
                            )
                        }
                    }
                    3 -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Select DNA Evolution Target Focus",
                                style = Typography.titleMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            val goals = listOf(
                                Triple(
                                    "Strength", 
                                    "Low Reps + Maximum Load", 
                                    Icons.Default.FitnessCenter
                                ),
                                Triple(
                                    "Hypertrophy", 
                                    "Moderate Reps + Hard Muscle Volume", 
                                    Icons.Default.AddCircle
                                ),
                                Triple(
                                    "Endurance", 
                                    "High Volume conditioning & Speed sprints", 
                                    Icons.Default.DirectionsRun
                                )
                            )

                            goals.forEach { (g, desc, icon) ->
                                val isSelected = fitnessGoal == g
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isSelected) Color(0x3BBA0000) else DarkCardBg,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) BloodRedPrimary else DarkGrayBorder,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .clickable { fitnessGoal = g }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = g,
                                        tint = if (isSelected) NeonRedGlow else TextGray,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = g.uppercase(),
                                            style = Typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = desc,
                                            style = Typography.bodyMedium,
                                            color = TextGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BloodRedPrimary)
                    ) {
                        Text("PREVIOUS", style = Typography.labelLarge)
                    }
                }

                Button(
                    onClick = {
                        if (step < 3) {
                            if (step == 1 && username.isBlank()) return@Button // Require username
                            step += 1
                        } else {
                            viewModel.completeOnboarding(
                                username = username.ifBlank { "Unbound Warrior" },
                                age = age.toIntOrNull() ?: 22,
                                gender = gender,
                                height = height.toDouble(),
                                weight = weight.toDouble(),
                                goal = fitnessGoal
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(Brush.linearGradient(BloodGradient), shape = RoundedCornerShape(12.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (step == 3) "LINK DNA NODE" else "CONTINUE",
                        style = Typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
