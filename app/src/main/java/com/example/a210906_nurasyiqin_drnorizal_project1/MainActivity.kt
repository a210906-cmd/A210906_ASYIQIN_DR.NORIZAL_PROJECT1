package com.example.a210906_nurasyiqin_drnorizal_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a210906_nurasyiqin_drnorizal_project1.ui.theme.EarthlyGoTheme

// Shown in the app header (project requirement: project name visible on screen)
const val PROJECT_NAME = "A210906_NurAsyiqin_DrNorizal_Project1"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EarthlyGoTheme {
                EarthlyGoApp()
            }
        }
    }
}

// ================= ROUTES (one name per screen) =================
enum class EarthlyGoScreen {
    Home,
    Recycle,
    Progress,
    History,
    Detail
}

// ================= SMALL HELPERS =================
@Composable
fun AppIcon(
    icon: ImageVector,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Image(
        imageVector = icon,
        contentDescription = null,
        colorFilter = ColorFilter.tint(color),
        modifier = modifier.size(size)
    )
}

@Composable
fun CircleIcon(
    icon: ImageVector,
    iconColor: Color,
    backgroundColor: Color,
    circleSize: Dp,
    iconSize: Dp
) {
    Box(
        modifier = Modifier
            .size(circleSize)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        AppIcon(icon, iconColor, iconSize)
    }
}

@Composable
fun SoftDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    )
}

// Picks an icon for each material
fun materialIcon(material: String): ImageVector = when (material) {
    "Plastic" -> Icons.Filled.LocalDrink
    "Paper" -> Icons.Filled.Description
    "Metal" -> Icons.Filled.Build
    else -> Icons.Filled.Recycling
}

// ================= MAIN APP: NavController + ViewModel =================
@Composable
fun EarthlyGoApp(
    navController: NavHostController = rememberNavController(),
    viewModel: RecycleViewModel = viewModel()
) {
    // Watch the ViewModel: every screen redraws when the data changes
    val uiState by viewModel.uiState.collectAsState()

    // Which route is showing right now?
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: EarthlyGoScreen.Home.name

    // Hide the bottom bar on the Detail screen
    val showBottomBar = !currentRoute.startsWith(EarthlyGoScreen.Detail.name)

    // Switch between the four main tabs
    fun goToTab(screen: EarthlyGoScreen) {
        navController.navigate(screen.name) {
            popUpTo(EarthlyGoScreen.Home.name)
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // HEADER (on every screen)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIcon(
                icon = Icons.Filled.Public,
                iconColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                circleSize = 46.dp,
                iconSize = 28.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "EarthlyGo",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Small steps, greener planet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = PROJECT_NAME,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        // NAVHOST: shows the screen that matches the current route
        NavHost(
            navController = navController,
            startDestination = EarthlyGoScreen.Home.name,
            modifier = Modifier.weight(1f)
        ) {

            // SCREEN 1: Home
            composable(route = EarthlyGoScreen.Home.name) {
                HomeScreen(
                    itemList = uiState.items,
                    onStartRecycling = { goToTab(EarthlyGoScreen.Recycle) }
                )
            }

            // SCREEN 2: Recycle (form). Adding an item saves it in the ViewModel,
            // then navigates to History so you can see it.
            composable(route = EarthlyGoScreen.Recycle.name) {
                RecycleScreen(
                    onAddItem = { material, weight, location ->
                        viewModel.addItem(material, weight, location)
                        goToTab(EarthlyGoScreen.History)
                    }
                )
            }

            // SCREEN 3: Progress (goal + latest recycling)
            composable(route = EarthlyGoScreen.Progress.name) {
                ProgressScreen(
                    itemList = uiState.items,
                    goalKg = uiState.goalKg,
                    onGoalChange = { viewModel.setGoal(it) }
                )
            }

            // SCREEN 4: History (list). Tapping an item sends its id in the route.
            composable(route = EarthlyGoScreen.History.name) {
                HistoryScreen(
                    itemList = uiState.items,
                    onItemClick = { id ->
                        navController.navigate("${EarthlyGoScreen.Detail.name}/$id")
                    }
                )
            }

            // SCREEN 5: Detail. The route has an argument: Detail/{itemId}
            composable(
                route = "${EarthlyGoScreen.Detail.name}/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
            ) { entry ->
                // Retrieve the id from the route, then find the item in the ViewModel data
                val itemId = entry.arguments?.getInt("itemId") ?: -1
                val item = uiState.items.find { it.id == itemId }

                DetailScreen(
                    item = item,
                    onBack = { navController.popBackStack() },
                    onDelete = {
                        viewModel.removeItem(itemId)
                        navController.popBackStack()
                    }
                )
            }
        }

        // BOTTOM NAVIGATION (hidden on Detail)
        if (showBottomBar) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavigationItem(
                        Icons.Filled.Home, "Home",
                        currentRoute == EarthlyGoScreen.Home.name
                    ) { goToTab(EarthlyGoScreen.Home) }

                    NavigationItem(
                        Icons.Filled.Recycling, "Recycle",
                        currentRoute == EarthlyGoScreen.Recycle.name
                    ) { goToTab(EarthlyGoScreen.Recycle) }

                    NavigationItem(
                        Icons.Filled.BarChart, "Progress",
                        currentRoute == EarthlyGoScreen.Progress.name
                    ) { goToTab(EarthlyGoScreen.Progress) }

                    NavigationItem(
                        Icons.Filled.History, "History",
                        currentRoute == EarthlyGoScreen.History.name
                    ) { goToTab(EarthlyGoScreen.History) }
                }
            }
        }
    }
}

// ================= SCREEN 1: HOME =================
@Composable
fun HomeScreen(
    itemList: List<RecycleItem>,
    onStartRecycling: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val totalKg = itemList.sumOf { it.weightKg }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // MAIN BANNER
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
            ) {
                AppIcon(
                    icon = Icons.Filled.Recycling,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f),
                    size = 120.dp,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Make Every Waste Count!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Start recycling today for a better tomorrow.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Button(
                        onClick = onStartRecycling,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text("Start Recycling", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // CATEGORIES
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Recycling Categories",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryCard(Icons.Filled.LocalDrink, "Plastic", Modifier.weight(1f))
                CategoryCard(Icons.Filled.Description, "Paper", Modifier.weight(1f))
                CategoryCard(Icons.Filled.Build, "Metal", Modifier.weight(1f))
            }
        }

        // YOUR GREEN JOURNEY (expandable, shows real data from the ViewModel)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Your Green Journey",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .clickable { expanded = !expanded }
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircleIcon(
                            icon = Icons.Filled.Eco,
                            iconColor = MaterialTheme.colorScheme.secondary,
                            backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                            circleSize = 48.dp,
                            iconSize = 28.dp
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (itemList.isEmpty()) "Keep it up!" else "Great job!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (itemList.isEmpty()) {
                                    "Go to the Recycle tab to log your first item."
                                } else {
                                    "${itemList.size} item(s) logged, ${"%.1f".format(totalKg)} kg in total"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AppIcon(
                            if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            MaterialTheme.colorScheme.onSurfaceVariant,
                            28.dp
                        )
                    }

                    if (expanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SoftDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        val latest = itemList.lastOrNull()
                        Text(
                            text = if (latest == null) {
                                "Log what you recycle and see your progress grow."
                            } else {
                                "Latest: ${latest.material}, ${"%.1f".format(latest.weightKg)} kg at ${latest.location}."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ECO TIP
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIcon(
                    icon = Icons.Filled.Lightbulb,
                    iconColor = MaterialTheme.colorScheme.primary,
                    backgroundColor = MaterialTheme.colorScheme.surface,
                    circleSize = 44.dp,
                    iconSize = 24.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Eco Tip of the Day",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Reuse your shopping bags to reduce plastic waste.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

// ================= SCREEN 2: RECYCLE (form input) =================
@Composable
fun RecycleScreen(
    onAddItem: (String, Double, String) -> Unit
) {
    // Draft form values. rememberSaveable keeps them when the device rotates.
    var selectedMaterial by rememberSaveable { mutableStateOf("") }
    var weightInput by rememberSaveable { mutableStateOf("") }
    var locationInput by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf("") }

    val materials = listOf("Plastic", "Paper", "Metal")
    val centres = listOf(
        "Central Recycling Hub",
        "Green Point Centre",
        "Community Drop-off Point",
        "Bangi recycle",
        "Universiti Kebangsaan Malaysia",
        "UKM"
    )

    // Suggestions that match what the user typed
    val suggestions = if (locationInput.isBlank()) {
        emptyList()
    } else {
        centres.filter {
            it.contains(locationInput, ignoreCase = true) &&
                    !it.equals(locationInput.trim(), ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Log Your Recycling",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // 1. Material (choose one)
                Text(
                    text = "1. What are you recycling?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    materials.forEach { material ->
                        MaterialChip(
                            label = material,
                            selected = material == selectedMaterial,
                            onClick = {
                                selectedMaterial =
                                    if (selectedMaterial == material) "" else material
                            }
                        )
                    }
                }

                SoftDivider()

                // 2. Weight
                Text(
                    text = "2. How heavy is it?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Weight in kg") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = MaterialTheme.shapes.small,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                SoftDivider()

                // 3. Location
                Text(
                    text = "3. Where will you drop it off?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextField(
                    value = locationInput,
                    onValueChange = { locationInput = it },
                    label = { Text("Search location") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                suggestions.forEach { place ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .clickable { locationInput = place }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(
                            Icons.Filled.LocationOn,
                            MaterialTheme.colorScheme.onSecondaryContainer,
                            18.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = place,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // ADD BUTTON: validate, then pass the data up (the ViewModel saves it)
        Button(
            onClick = {
                val weight = weightInput.toDoubleOrNull()
                val matchedLocation = centres.firstOrNull {
                    it.equals(locationInput.trim(), ignoreCase = true)
                }

                if (selectedMaterial.isEmpty()) {
                    errorMessage = "Please choose a material."
                } else if (weight == null || weight <= 0.0) {
                    errorMessage = "Please enter a valid weight in kg."
                } else if (matchedLocation == null) {
                    errorMessage = "Please choose a location from the list."
                } else {
                    errorMessage = ""
                    onAddItem(selectedMaterial, weight, matchedLocation)
                    selectedMaterial = ""
                    weightInput = ""
                    locationInput = ""
                }
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Add Item", style = MaterialTheme.typography.labelLarge)
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// ================= SCREEN 3: PROGRESS (goal + latest recycling) =================
@Composable
fun ProgressScreen(
    itemList: List<RecycleItem>,
    goalKg: Double,
    onGoalChange: (Double) -> Unit
) {
    // CALCULATIONS: all from the real list in the ViewModel
    val totalKg = itemList.sumOf { it.weightKg }
    val fraction = (totalKg / goalKg).toFloat().coerceIn(0f, 1f)
    val percent = (fraction * 100).toInt()
    val remainingKg = (goalKg - totalKg).coerceAtLeast(0.0)
    val goalReached = totalKg >= goalKg

    val goalOptions = listOf(5.0, 10.0, 20.0)

    // the 3 newest items (newest first)
    val latestItems = itemList.reversed().take(3)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Your Progress",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // ----- GOAL CARD -----
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Recycling goal",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "${"%.1f".format(totalKg)} / ${"%.0f".format(goalKg)} kg",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    // progress bar made from two Boxes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        )
                    }

                    Text(
                        text = if (goalReached) {
                            "$percent% complete - Goal reached! Great job."
                        } else {
                            "$percent% complete - ${"%.1f".format(remainingKg)} kg to go"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // ----- CHANGE GOAL (saved in the ViewModel) -----
        Text(
            text = "Change goal",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            goalOptions.forEach { option ->
                MaterialChip(
                    label = "${option.toInt()} kg",
                    selected = option == goalKg,
                    onClick = { onGoalChange(option) }
                )
            }
        }

        // ----- LATEST RECYCLING -----
        Text(
            text = "Latest recycling",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (latestItems.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = "Nothing yet. Log an item on the Recycle tab to see it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    latestItems.forEachIndexed { index, item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircleIcon(
                                icon = materialIcon(item.material),
                                iconColor = MaterialTheme.colorScheme.primary,
                                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                                circleSize = 48.dp,
                                iconSize = 28.dp
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "${item.material} - ${"%.1f".format(item.weightKg)} kg",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = item.date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // divider between rows, not after the last one
                        if (index < latestItems.lastIndex) {
                            SoftDivider()
                        }
                    }
                }
            }
        }
    }
}

// ================= SCREEN 4: HISTORY (list) =================
@Composable
fun HistoryScreen(
    itemList: List<RecycleItem>,
    onItemClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Recycling History",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (itemList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = "No items yet. Go to the Recycle tab to log your first item.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            // newest item first
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemList.reversed(), key = { it.id }) { item ->
                    HistoryCard(item = item, onClick = { onItemClick(item.id) })
                }
            }
        }
    }
}

@Composable
fun HistoryCard(
    item: RecycleItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable { onClick() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleIcon(
                icon = materialIcon(item.material),
                iconColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                circleSize = 48.dp,
                iconSize = 28.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.material} - ${"%.1f".format(item.weightKg)} kg",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = item.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AppIcon(
                Icons.Filled.KeyboardArrowRight,
                MaterialTheme.colorScheme.onSurfaceVariant,
                28.dp
            )
        }
    }
}

// ================= SCREEN 5: DETAIL =================
@Composable
fun DetailScreen(
    item: RecycleItem?,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Item Details",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (item == null) {
            Text(
                text = "This item no longer exists.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SummaryRow(materialIcon(item.material), "Material", item.material)
                    SoftDivider()
                    SummaryRow(Icons.Filled.Eco, "Weight", "${"%.1f".format(item.weightKg)} kg")
                    SoftDivider()
                    SummaryRow(Icons.Filled.LocationOn, "Drop-off location", item.location)
                    SoftDivider()
                    SummaryRow(Icons.Filled.History, "Logged on", item.date)
                }
            }

            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Delete Item", style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedButton(
            onClick = onBack,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Back to History", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun SummaryRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleIcon(
            icon = icon,
            iconColor = MaterialTheme.colorScheme.primary,
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
            circleSize = 44.dp,
            iconSize = 24.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ================= SHARED COMPONENTS =================
@Composable
fun MaterialChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.primaryContainer
    val textColor = if (selected) MaterialTheme.colorScheme.onPrimary
    else MaterialTheme.colorScheme.onPrimaryContainer

    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = textColor,
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .background(background)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 8.dp)
    )
}

@Composable
fun CategoryCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircleIcon(
                icon = icon,
                iconColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                circleSize = 52.dp,
                iconSize = 28.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun NavigationItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

    val background = if (selected) MaterialTheme.colorScheme.primaryContainer
    else Color.Transparent

    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .background(background)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AppIcon(icon, color, 24.dp)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

// ================= PREVIEWS (one per screen, with sample data) =================
private val sampleItems = listOf(
    RecycleItem(1, "Plastic", 2.5, "Universiti Kebangsaan Malaysia", "17 Nov 2026, 10:30 AM"),
    RecycleItem(2, "Paper", 1.2, "Campus Recycling Station", "17 Nov 2026, 11:15 AM"),
    RecycleItem(3, "Metal", 0.8, "Green Point Centre", "17 Nov 2026, 12:00 PM")
)

@Composable
fun PreviewBox(content: @Composable () -> Unit) {
    EarthlyGoTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(20.dp)
        ) {
            content()
        }
    }
}

@Preview(showBackground = true, name = "1 Home")
@Composable
fun HomePreview() {
    PreviewBox { HomeScreen(itemList = sampleItems, onStartRecycling = {}) }
}

@Preview(showBackground = true, name = "2 Recycle")
@Composable
fun RecyclePreview() {
    PreviewBox { RecycleScreen(onAddItem = { _, _, _ -> }) }
}

@Preview(showBackground = true, name = "3 Progress")
@Composable
fun ProgressPreview() {
    PreviewBox {
        ProgressScreen(itemList = sampleItems, goalKg = 10.0, onGoalChange = {})
    }
}

@Preview(showBackground = true, name = "4 History")
@Composable
fun HistoryPreview() {
    PreviewBox { HistoryScreen(itemList = sampleItems, onItemClick = {}) }
}

@Preview(showBackground = true, name = "5 Detail")
@Composable
fun DetailPreview() {
    PreviewBox { DetailScreen(item = sampleItems[0], onBack = {}, onDelete = {}) }
}