//package com.example.callrecap.ui.screen
//
//import androidx.compose.animation.*
//import androidx.compose.animation.core.*
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.itemsIndexed
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.draw.scale
//import androidx.compose.ui.graphics.Brush
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.graphics.vector.ImageVector
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextOverflow
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.util.fastForEachIndexed
//import androidx.glance.preview.Preview
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.lifecycle.compose.collectAsStateWithLifecycle
//import com.example.callrecap.data.model.TopContact
//import com.example.callrecap.data.model.YearRecap
//import com.example.callrecap.viewmodel.CallLogViewModel
//import java.util.*
//
//
//
//@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)
//@Composable
//fun CallLogScreen(     onOpenRecap: () -> Unit) {
//
//    val viewModel: CallLogViewModel = hiltViewModel()
//
//    val yearRecap by viewModel.yearRecap.collectAsStateWithLifecycle()
//    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
//    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
//
//    var selectedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
//
//    LaunchedEffect(selectedYear) {
//        viewModel.loadYearRecap(selectedYear)
//    }
//
//    // Animated gradient background
//    val infiniteTransition = rememberInfiniteTransition(label = "background")
//    val animatedOffset by infiniteTransition.animateFloat(
//        initialValue = 0f,
//        targetValue = 1f,
//        animationSpec = infiniteRepeatable(
//            animation = tween(3000, easing = LinearEasing),
//            repeatMode = RepeatMode.Reverse
//        ),
//        label = "gradient"
//    )
//
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(
//                Brush.verticalGradient(
//                    colors = listOf(
//                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
//                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
//                        MaterialTheme.colorScheme.background
//                    ),
//                    startY = animatedOffset * 200f
//                )
//            )
//    ) {
//        Scaffold(
//            containerColor = Color.Transparent,
//        ) { paddingValues ->
//            Box(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(paddingValues)
//            ) {
//                when {
//                    isLoading -> LoadingState()
//                    !errorMessage.isNullOrEmpty() -> ErrorState(errorMessage ?: "Unknown error") {
//                        viewModel.loadYearRecap(selectedYear)
//                    }
//                    yearRecap != null -> ContentState(
//                        recap = yearRecap!!,
//                        selectedYear = selectedYear,
//                        onYearChanged = { selectedYear = it }
//                    )
//                    else -> EmptyState { viewModel.loadYearRecap(selectedYear) }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun LoadingState() {
//    var visible by remember { mutableStateOf(false) }
//    LaunchedEffect(Unit) { visible = true }
//
//    AnimatedVisibility(
//        visible = visible,
//        enter = fadeIn() + scaleIn()
//    ) {
//        Column(
//            modifier = Modifier.fillMaxSize(),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            CircularProgressIndicator(
//                modifier = Modifier.size(64.dp),
//                strokeWidth = 6.dp
//            )
//            Spacer(modifier = Modifier.height(24.dp))
//            Text(
//                "Analyzing your calls...",
//                style = MaterialTheme.typography.titleMedium,
//                color = MaterialTheme.colorScheme.primary
//            )
//        }
//    }
//}
//
//@Composable
//fun ErrorState(errorMessage: String, onRetry: () -> Unit) {
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(24.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Icon(
//            imageVector = Icons.Default.Warning,
//            contentDescription = null,
//            modifier = Modifier.size(80.dp),
//            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
//        )
//        Spacer(modifier = Modifier.height(16.dp))
//        Text(
//            text = errorMessage,
//            style = MaterialTheme.typography.bodyLarge,
//            color = MaterialTheme.colorScheme.error
//        )
//        Spacer(modifier = Modifier.height(24.dp))
//        Button(
//            onClick = onRetry,
//            modifier = Modifier.fillMaxWidth(0.6f)
//        ) {
//            Icon(Icons.Default.Refresh, contentDescription = null)
//            Spacer(modifier = Modifier.width(8.dp))
//            Text("Retry")
//        }
//    }
//}
//
//@Composable
//fun EmptyState(onLoad: () -> Unit) {
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(24.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Icon(
//            imageVector = Icons.Default.Phone,
//            contentDescription = null,
//            modifier = Modifier.size(120.dp),
//            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
//        )
//        Spacer(modifier = Modifier.height(24.dp))
//        Text(
//            "No call data yet",
//            style = MaterialTheme.typography.headlineSmall,
//            fontWeight = FontWeight.Bold
//        )
//        Spacer(modifier = Modifier.height(8.dp))
//        Text(
//            "Let's discover your calling patterns",
//            style = MaterialTheme.typography.bodyMedium,
//            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
//        )
//        Spacer(modifier = Modifier.height(32.dp))
//        Button(
//            onClick = onLoad,
//            modifier = Modifier.fillMaxWidth(0.7f)
//        ) {
//            Text("Load Call Logs", style = MaterialTheme.typography.titleMedium)
//        }
//    }
//}
//
//@Composable
//fun ContentState(
//    recap: YearRecap,
//    selectedYear: Int,
//    onYearChanged: (Int) -> Unit
//) {
//    var contentVisible by remember { mutableStateOf(false) }
//    LaunchedEffect(recap) { contentVisible = true }
//
//    // Tab state for different contact lists
//    var selectedTab by remember { mutableStateOf(0) }
//    val tabs = listOf("All Calls", "People You Called", "People Who Called You")
//
//    AnimatedVisibility(
//        visible = contentVisible,
//        enter = fadeIn(tween(500)) + slideInVertically { it / 4 }
//    ) {
//        LazyColumn(
//            modifier = Modifier.fillMaxSize(),
//            contentPadding = PaddingValues(bottom = 20.dp),
//            verticalArrangement = Arrangement.spacedBy(20.dp)
//        ) {
//            item {
//                AnimatedYearSelector(
//                    selectedYear = selectedYear,
//                    onYearChanged = onYearChanged
//                )
//            }
//
//            item {
//                HeroStatsCard(yearRecap = recap)
//            }
//
//            item {
//                Button(
//                    onClick = onOpenRecap,
//                    modifier = Modifier
//                        .padding(horizontal = 24.dp)
//                        .fillMaxWidth()
//                        .height(56.dp),
//                    shape = RoundedCornerShape(28.dp)
//                ) {
//                    Icon(Icons.Default.PlayArrow, contentDescription = null)
//                    Spacer(Modifier.width(8.dp))
//                    Text(
//                        "View Your Call Recap",
//                        style = MaterialTheme.typography.titleMedium
//                    )
//                }
//            }
//
//
//            item {
//                CallDistributionCard(yearRecap = recap)
//            }
//
//            // Top Contacts Section with Tabs
//            item {
//                Column {
//                    Text(
//                        text = "🌟 Your Top Connections",
//                        style = MaterialTheme.typography.titleLarge.copy(
//                            fontWeight = FontWeight.Bold
//                        ),
//                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
//                    )
//
//                    // Tab Row
//                    TabRow(
//                        selectedTabIndex = selectedTab,
//                        modifier = Modifier.padding(horizontal = 16.dp),
//                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
//                        contentColor = MaterialTheme.colorScheme.primary
//                    ) {
//                        tabs.forEachIndexed { index, title ->
//                            Tab(
//                                selected = selectedTab == index,
//                                onClick = { selectedTab = index },
//                                text = {
//                                    Text(
//                                        text = title,
//                                        style = MaterialTheme.typography.labelMedium,
//                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
//                                    )
//                                }
//                            )
//                        }
//                    }
//                }
//            }
//
//            // Display contacts based on selected tab
//            when (selectedTab) {
//                0 -> { // All Calls
//                    if (recap.topContactsOverall.isNotEmpty()) {
//                        itemsIndexed(recap.topContactsOverall.take(10)) { index, contact ->
//                            AnimatedContactCard(
//                                contact = contact,
//                                rank = index + 1,
//                                callType = null,
//                                modifier = Modifier.padding(horizontal = 16.dp)
//                            )
//                        }
//                    } else {
//                        item {
//                            EmptyContactsMessage("No calls found for $selectedYear")
//                        }
//                    }
//                }
//                1 -> { // People You Called
//                    if (recap.topCalledContacts.isNotEmpty()) {
//                        itemsIndexed(recap.topCalledContacts.take(10)) { index, contact ->
//                            AnimatedContactCard(
//                                contact = contact,
//                                rank = index + 1,
//                                callType = Icons.Default.CallMade,
//                                modifier = Modifier.padding(horizontal = 16.dp)
//                            )
//                        }
//                    } else {
//                        item {
//                            EmptyContactsMessage("No outgoing calls found for $selectedYear")
//                        }
//                    }
//                }
//                2 -> { // People Who Called You
//                    if (recap.topReceivedContacts.isNotEmpty()) {
//                        itemsIndexed(recap.topReceivedContacts.take(10)) { index, contact ->
//                            AnimatedContactCard(
//                                contact = contact,
//                                rank = index + 1,
//                                callType = Icons.Default.CallReceived,
//                                modifier = Modifier.padding(horizontal = 16.dp)
//                            )
//                        }
//                    } else {
//                        item {
//                            EmptyContactsMessage("No incoming calls found for $selectedYear")
//                        }
//                    }
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun EmptyContactsMessage(message: String) {
//    Column(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(32.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        Icon(
//            imageVector = Icons.Default.PersonOff,
//            contentDescription = null,
//            modifier = Modifier.size(64.dp),
//            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
//        )
//        Spacer(modifier = Modifier.height(16.dp))
//        Text(
//            text = message,
//            style = MaterialTheme.typography.bodyMedium,
//            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
//            textAlign = androidx.compose.ui.text.style.TextAlign.Center
//        )
//    }
//}
//@Composable
//fun RecapPage(
//    title: String,
//    value: String,
//    subtitle: String
//) {
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(32.dp),
//        verticalArrangement = Arrangement.Center
//    ) {
//        Text(
//            title,
//            style = MaterialTheme.typography.headlineMedium,
//            color = Color.White
//        )
//        Spacer(Modifier.height(16.dp))
//        Text(
//            value,
//            style = MaterialTheme.typography.displayLarge.copy(
//                fontWeight = FontWeight.Black
//            ),
//            color = Color.Red
//        )
//        Spacer(Modifier.height(16.dp))
//        Text(
//            subtitle,
//            style = MaterialTheme.typography.bodyLarge,
//            color = Color.White.copy(alpha = 0.7f)
//        )
//    }
//}
//
//@Composable
//fun AnimatedYearSelector(selectedYear: Int, onYearChanged: (Int) -> Unit) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(24.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
//        )
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            IconButton(
//                onClick = { onYearChanged(selectedYear - 1) },
//                modifier = Modifier
//                    .size(48.dp)
//                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
//            ) {
//                Icon(Icons.Default.KeyboardArrowLeft, "Previous year", tint = MaterialTheme.colorScheme.primary)
//            }
//
//            Text(
//                text = selectedYear.toString(),
//                style = MaterialTheme.typography.displaySmall.copy(
//                    fontWeight = FontWeight.ExtraBold
//                ),
//                color = MaterialTheme.colorScheme.primary
//            )
//
//            IconButton(
//                onClick = { onYearChanged(selectedYear + 1) },
//                modifier = Modifier
//                    .size(48.dp)
//                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
//            ) {
//                Icon(Icons.Default.KeyboardArrowRight, "Next year", tint = MaterialTheme.colorScheme.primary)
//            }
//        }
//    }
//}
//
//@Composable
//fun HeroStatsCard(yearRecap: YearRecap) {
//    val scale = remember { Animatable(0.8f) }
//    LaunchedEffect(Unit) {
//        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
//    }
//
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .scale(scale.value),
//        shape = RoundedCornerShape(28.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
//        )
//    ) {
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .background(
//                    Brush.horizontalGradient(
//                        colors = listOf(
//                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
//                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
//                        )
//                    )
//                )
//        ) {
//            Column(
//                modifier = Modifier.padding(20.dp)
//            ) {
//                Text(
//                    text = "${yearRecap.year} Wrapped",
//                    style = MaterialTheme.typography.headlineLarge.copy(
//                        fontWeight = FontWeight.Black
//                    ),
//                    color = MaterialTheme.colorScheme.primary
//                )
//                Spacer(modifier = Modifier.height(20.dp))
//
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.SpaceEvenly
//                ) {
//                    AnimatedStatPill(
//                        icon = Icons.Default.Phone,
//                        label = "Total Calls",
//                        value = yearRecap.totalCalls.toString(),
//                        delay = 0
//                    )
//                    AnimatedStatPill(
//                        icon = Icons.Default.AccountCircle,
//                        label = "Minutes",
//                        value = "${yearRecap.totalDuration / 60}",
//                        delay = 100
//                    )
//                    AnimatedStatPill(
//                        icon = Icons.Default.People,
//                        label = "Contacts",
//                        value = yearRecap.totalUniqueContacts.toString(),
//                        delay = 200
//                    )
//                }
//            }
//        }
//    }
//}
//
//
//@Composable
//fun AnimatedStatPill(
//    icon: ImageVector,
//    label: String,
//    value: String,
//    delay: Int
//) {
//    var visible by remember { mutableStateOf(false) }
//    LaunchedEffect(Unit) {
//        kotlinx.coroutines.delay(delay.toLong())
//        visible = true
//    }
//
//    AnimatedVisibility(
//        visible = visible,
//        enter = fadeIn() + expandVertically()
//    ) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            modifier = Modifier
//                .background(
//                    MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
//                    RoundedCornerShape(20.dp)
//                )
//                .padding(16.dp)
//        ) {
//            Icon(
//                imageVector = icon,
//                contentDescription = null,
//                modifier = Modifier.size(32.dp),
//                tint = MaterialTheme.colorScheme.primary
//            )
//            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                text = value,
//                style = MaterialTheme.typography.headlineMedium.copy(
//                    fontWeight = FontWeight.Bold
//                ),
//                color = MaterialTheme.colorScheme.onSurface
//            )
//            Text(
//                text = label,
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
//            )
//        }
//    }
//}
//
//@Composable
//fun CallDistributionCard(yearRecap: YearRecap) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(28.dp),
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
//        )
//    ) {
//        Column(
//            modifier = Modifier.padding(24.dp)
//        ) {
//            Text(
//                text = "📊 Call Breakdown",
//                style = MaterialTheme.typography.titleLarge.copy(
//                    fontWeight = FontWeight.Bold
//                )
//            )
//            Spacer(modifier = Modifier.height(20.dp))
//
//            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
//                CallTypeBar(
//                    icon = Icons.Default.Call,
//                    label = "Incoming",
//                    count = yearRecap.incomingCalls,
//                    total = yearRecap.totalCalls,
//                    color = Color(0xFF4ADE80),
//                    delay = 0
//                )
//                CallTypeBar(
//                    icon = Icons.Default.Send,
//                    label = "Outgoing",
//                    count = yearRecap.outgoingCalls,
//                    total = yearRecap.totalCalls,
//                    color = Color(0xFF4CC9F0),
//                    delay = 100
//                )
//                CallTypeBar(
//                    icon = Icons.Default.Close,
//                    label = "Missed",
//                    count = yearRecap.missedCalls,
//                    total = yearRecap.totalCalls,
//                    color = Color(0xFFEF4444),
//                    delay = 200
//                )
//            }
//        }
//    }
//}
//
//@Composable
//fun CallTypeBar(
//    icon: ImageVector,
//    label: String,
//    count: Int,
//    total: Int,
//    color: Color,
//    delay: Int
//) {
//    val progress = if (total > 0) count.toFloat() / total else 0f
//    var animatedProgress by remember { mutableStateOf(0f) }
//
//    LaunchedEffect(progress) {
//        kotlinx.coroutines.delay(delay.toLong())
//        animate(0f, progress, animationSpec = tween(800, easing = EaseOutCubic)) { value, _ ->
//            animatedProgress = value
//        }
//    }
//
//    Column {
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            horizontalArrangement = Arrangement.SpaceBetween,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Icon(
//                    imageVector = icon,
//                    contentDescription = null,
//                    modifier = Modifier
//                        .size(24.dp)
//                        .background(color.copy(alpha = 0.2f), CircleShape)
//                        .padding(4.dp),
//                    tint = color
//                )
//                Spacer(modifier = Modifier.width(12.dp))
//                Text(
//                    text = label,
//                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
//                )
//            }
//            Text(
//                text = "$count",
//                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
//                color = color
//            )
//        }
//        Spacer(modifier = Modifier.height(8.dp))
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(12.dp)
//                .clip(RoundedCornerShape(6.dp))
//                .background(MaterialTheme.colorScheme.surfaceVariant)
//        ) {
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth(animatedProgress)
//                    .fillMaxHeight()
//                    .clip(RoundedCornerShape(6.dp))
//                    .background(
//                        Brush.horizontalGradient(
//                            colors = listOf(color, color.copy(alpha = 0.7f))
//                        )
//                    )
//            )
//        }
//    }
//}
//
//@Composable
//fun AnimatedContactCard(
//    contact: TopContact,
//    rank: Int,
//    callType: ImageVector?,
//    modifier: Modifier = Modifier
//) {
//    var visible by remember { mutableStateOf(false) }
//    LaunchedEffect(contact) { visible = true }
//
//    // Determine display name and number
//    val displayName = contact.contactName ?: contact.phoneNumber
//    val displayNumber = if (contact.contactName != null) contact.phoneNumber else null
//
//    // Determine gradient color based on rank
//    val gradientColors = when (rank) {
//        1 -> listOf(Color(0xFFFFD700), Color(0xFFFFA500)) // Gold
//        2 -> listOf(Color(0xFFC0C0C0), Color(0xFFA0A0A0)) // Silver
//        3 -> listOf(Color(0xFFCD7F32), Color(0xFF8B5A2B)) // Bronze
//        else -> listOf(
//            MaterialTheme.colorScheme.primary,
//            MaterialTheme.colorScheme.tertiary
//        )
//    }
//
//    AnimatedVisibility(
//        visible = visible,
//        enter = fadeIn() + slideInHorizontally { it / 2 }
//    ) {
//        Card(
//            modifier = modifier.fillMaxWidth(),
//            shape = RoundedCornerShape(20.dp),
//            colors = CardDefaults.cardColors(
//                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
//            )
//        ) {
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(16.dp),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Row(
//                    verticalAlignment = Alignment.CenterVertically,
//                    modifier = Modifier.weight(1f)
//                ) {
//                    // Rank circle with gradient based on position
//                    Box(
//                        modifier = Modifier
//                            .size(56.dp)
//                            .background(
//                                Brush.linearGradient(colors = gradientColors),
//                                CircleShape
//                            ),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Column(
//                            horizontalAlignment = Alignment.CenterHorizontally
//                        ) {
//                            Text(
//                                text = rank.toString(),
//                                style = MaterialTheme.typography.titleLarge.copy(
//                                    fontWeight = FontWeight.ExtraBold,
//                                    color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onPrimary
//                                )
//                            )
//                            // Small call type icon for outgoing/incoming tabs
//                            if (callType != null) {
//                                Icon(
//                                    imageVector = callType,
//                                    contentDescription = null,
//                                    modifier = Modifier.size(12.dp),
//                                    tint = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onPrimary
//                                )
//                            }
//                        }
//                    }
//                    Spacer(modifier = Modifier.width(16.dp))
//                    Column {
//                        // Display name prominently in larger font
//                        Text(
//                            text = displayName,
//                            style = MaterialTheme.typography.titleLarge.copy(
//                                fontWeight = FontWeight.SemiBold
//                            ),
//                            maxLines = 1,
//                            overflow = TextOverflow.Ellipsis
//                        )
//                        // Display phone number below in smaller font if name exists
//                        if (displayNumber != null) {
//                            Text(
//                                text = displayNumber,
//                                style = MaterialTheme.typography.bodyMedium,
//                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
//                            )
//                        }
//                    }
//                }
//                Column(
//                    horizontalAlignment = Alignment.End
//                ) {
//                    Text(
//                        text = "${contact.callCount}",
//                        style = MaterialTheme.typography.headlineSmall.copy(
//                            fontWeight = FontWeight.Bold
//                        ),
//                        color = MaterialTheme.colorScheme.primary
//                    )
//                    Text(
//                        text = "calls",
//                        style = MaterialTheme.typography.bodySmall,
//                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//                    )
//                }
//            }
//        }
//    }
//}
//



package com.example.callrecap.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.callrecap.data.model.TopContact
import com.example.callrecap.data.model.YearRecap
import com.example.callrecap.viewmodel.CallLogViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallLogScreen(onOpenRecap: () -> Unit) {
    val viewModel: CallLogViewModel = hiltViewModel()

    val yearRecap by viewModel.yearRecap.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    var selectedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }

    LaunchedEffect(selectedYear) {
        viewModel.loadYearRecap(selectedYear)
    }

    // Animated gradient background
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val animatedOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f),
                        MaterialTheme.colorScheme.background
                    ),
                    startY = animatedOffset * 200f
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when {
                    isLoading -> LoadingState()
                    !errorMessage.isNullOrEmpty() -> ErrorState(errorMessage ?: "Unknown error") {
                        viewModel.loadYearRecap(selectedYear)
                    }
                    yearRecap != null -> ContentState(
                        recap = yearRecap!!,
                        selectedYear = selectedYear,
                        onYearChanged = { selectedYear = it },
                        onOpenRecap = onOpenRecap
                    )
                    else -> EmptyState { viewModel.loadYearRecap(selectedYear) }
                }
            }
        }
    }
}

@Composable
fun LoadingState() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                strokeWidth = 6.dp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Analyzing your calls...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun ErrorState(errorMessage: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Retry")
        }
    }
}

@Composable
fun EmptyState(onLoad: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Phone,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "No call data yet",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Let's discover your calling patterns",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onLoad,
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Load Call Logs", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun ContentState(
    recap: YearRecap,
    selectedYear: Int,
    onYearChanged: (Int) -> Unit,
    onOpenRecap: () -> Unit
) {
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(recap) { contentVisible = true }

    // Tab state for different contact lists
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("All Calls", "People You Called", "People Who Called You")

    AnimatedVisibility(
        visible = contentVisible,
        enter = fadeIn(tween(500)) + slideInVertically { it / 4 }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                AnimatedYearSelector(
                    selectedYear = selectedYear,
                    onYearChanged = onYearChanged
                )
            }

            item {
                HeroStatsCard(yearRecap = recap)
            }

            item {
                Button(
                    onClick = onOpenRecap,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "View Your Call Recap",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            item {
                CallDistributionCard(yearRecap = recap)
            }

            // Top Contacts Section with Tabs
            item {
                Column {
                    Text(
                        text = "🌟 Your Top Connections",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    // Tab Row
                    TabRow(
                        selectedTabIndex = selectedTab,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Display contacts based on selected tab
            when (selectedTab) {
                0 -> { // All Calls
                    if (recap.topContactsOverall.isNotEmpty()) {
                        itemsIndexed(recap.topContactsOverall.take(10)) { index, contact ->
                            AnimatedContactCard(
                                contact = contact,
                                rank = index + 1,
                                callType = null,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        item {
                            EmptyContactsMessage("No calls found for $selectedYear")
                        }
                    }
                }
                1 -> { // People You Called
                    if (recap.topCalledContacts.isNotEmpty()) {
                        itemsIndexed(recap.topCalledContacts.take(10)) { index, contact ->
                            AnimatedContactCard(
                                contact = contact,
                                rank = index + 1,
                                callType = Icons.Default.CallMade,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        item {
                            EmptyContactsMessage("No outgoing calls found for $selectedYear")
                        }
                    }
                }
                2 -> { // People Who Called You
                    if (recap.topReceivedContacts.isNotEmpty()) {
                        itemsIndexed(recap.topReceivedContacts.take(10)) { index, contact ->
                            AnimatedContactCard(
                                contact = contact,
                                rank = index + 1,
                                callType = Icons.Default.CallReceived,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        item {
                            EmptyContactsMessage("No incoming calls found for $selectedYear")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyContactsMessage(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PersonOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun RecapPage(
    title: String,
    value: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Spacer(Modifier.height(16.dp))
        Text(
            value,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Black
            ),
            color = Color.Red
        )
        Spacer(Modifier.height(16.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun AnimatedYearSelector(selectedYear: Int, onYearChanged: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onYearChanged(selectedYear - 1) },
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.KeyboardArrowLeft, "Previous year", tint = MaterialTheme.colorScheme.primary)
            }

            Text(
                text = selectedYear.toString(),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(
                onClick = { onYearChanged(selectedYear + 1) },
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
            ) {
                Icon(Icons.Default.KeyboardArrowRight, "Next year", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun HeroStatsCard(yearRecap: YearRecap) {
    val scale = remember { Animatable(0.8f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale.value),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "${yearRecap.year} Wrapped",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AnimatedStatPill(
                        icon = Icons.Default.Phone,
                        label = "Total Calls",
                        value = yearRecap.totalCalls.toString(),
                        delay = 0
                    )
                    AnimatedStatPill(
                        icon = Icons.Default.AccountCircle,
                        label = "Minutes",
                        value = "${yearRecap.totalDuration / 60}",
                        delay = 100
                    )
                    AnimatedStatPill(
                        icon = Icons.Default.People,
                        label = "Contacts",
                        value = yearRecap.totalUniqueContacts.toString(),
                        delay = 200
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedStatPill(
    icon: ImageVector,
    label: String,
    value: String,
    delay: Int
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CallDistributionCard(yearRecap: YearRecap) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "📊 Call Breakdown",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CallTypeBar(
                    icon = Icons.Default.Call,
                    label = "Incoming",
                    count = yearRecap.incomingCalls,
                    total = yearRecap.totalCalls,
                    color = Color(0xFF4ADE80),
                    delay = 0
                )
                CallTypeBar(
                    icon = Icons.Default.Send,
                    label = "Outgoing",
                    count = yearRecap.outgoingCalls,
                    total = yearRecap.totalCalls,
                    color = Color(0xFF4CC9F0),
                    delay = 100
                )
                CallTypeBar(
                    icon = Icons.Default.Close,
                    label = "Missed",
                    count = yearRecap.missedCalls,
                    total = yearRecap.totalCalls,
                    color = Color(0xFFEF4444),
                    delay = 200
                )
            }
        }
    }
}

@Composable
fun CallTypeBar(
    icon: ImageVector,
    label: String,
    count: Int,
    total: Int,
    color: Color,
    delay: Int
) {
    val progress = if (total > 0) count.toFloat() / total else 0f
    var animatedProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(progress) {
        kotlinx.coroutines.delay(delay.toLong())
        animate(0f, progress, animationSpec = tween(800, easing = EaseOutCubic)) { value, _ ->
            animatedProgress = value
        }
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp)
                        .background(color.copy(alpha = 0.2f), CircleShape)
                        .padding(4.dp),
                    tint = color
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                )
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(color, color.copy(alpha = 0.7f))
                        )
                    )
            )
        }
    }
}

@Composable
fun AnimatedContactCard(
    contact: TopContact,
    rank: Int,
    callType: ImageVector?,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(contact) { visible = true }

    // Determine display name and number
    val displayName = contact.contact_name ?: contact.phone_number
    val displayNumber = if (contact.contact_name != null) contact.phone_number else null

    // Determine gradient color based on rank
    val gradientColors = when (rank) {
        1 -> listOf(Color(0xFFFFD700), Color(0xFFFFA500)) // Gold
        2 -> listOf(Color(0xFFC0C0C0), Color(0xFFA0A0A0)) // Silver
        3 -> listOf(Color(0xFFCD7F32), Color(0xFF8B5A2B)) // Bronze
        else -> listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInHorizontally { it / 2 }
    ) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Rank circle with gradient based on position
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Brush.linearGradient(colors = gradientColors),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = rank.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            // Small call type icon for outgoing/incoming tabs
                            if (callType != null) {
                                Icon(
                                    imageVector = callType,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = if (rank <= 3) Color.White else MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        // Display name prominently in larger font
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Display phone number below in smaller font if name exists
                        if (displayNumber != null) {
                            Text(
                                text = displayNumber,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${contact.call_count}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "calls",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}