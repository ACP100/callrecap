package com.example.callrecap.ui.screen

import android.icu.util.Calendar
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.callrecap.viewmodel.CallLogViewModel
import kotlinx.coroutines.delay
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.EaseInOut
import kotlinx.coroutines.launch


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RecapScreen(onClose: () -> Unit) {
    val viewModel: CallLogViewModel = hiltViewModel()
    val yearRecap by viewModel.yearRecap.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val selectedYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val pagerState = rememberPagerState(pageCount = { 12 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedYear) {
        viewModel.loadYearRecap(selectedYear)
    }

    // Auto-advance with pause on last page
    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (pagerState.currentPage < 11 && !pagerState.isScrollInProgress) {
            delay(4000)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> {
                RecapLoadingState()
            }
            yearRecap != null -> {
                val data = yearRecap!!

                // Main Content
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    RecapPageContent(page, data, pagerState)
                }

                // Progress indicators
                ProgressIndicators(
                    currentPage = pagerState.currentPage,
                    pageCount = 12,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp)
                )

                // Close button
                CloseButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 48.dp, end = 16.dp)
                )
            }
        }
    }
}

@Composable
fun RecapPageContent(
    page: Int,
    data: com.example.callrecap.data.model.YearRecap,
    pagerState: PagerState
) {
    Box(modifier = Modifier.fillMaxSize()) {
        DynamicGradientBackground(page)
        AnimatedDecorativeElements(page)
        AnimatedContentSection(page, data, pagerState)
    }
}
@Composable
fun DynamicGradientBackground(page: Int) {
    val gradients = listOf(
        listOf(Color(0xFF667eea), Color(0xFF764ba2)),
        listOf(Color(0xFFf093fb), Color(0xFFf5576c)),
        listOf(Color(0xFF4facfe), Color(0xFF00f2fe)),
        listOf(Color(0xFFfa709a), Color(0xFFfee140)),
        listOf(Color(0xFF30cfd0), Color(0xFF330867)),
        listOf(Color(0xFFa8edea), Color(0xFFfed6e3)),
        listOf(Color(0xFFff9a9e), Color(0xFFfecfef)),
        listOf(Color(0xFFffecd2), Color(0xFFfcb69f)),
        listOf(Color(0xFFff6e7f), Color(0xFFbfe9ff)),
        listOf(Color(0xFFe0c3fc), Color(0xFF8ec5fc)),
        listOf(Color(0xFFfbc2eb), Color(0xFFa6c1ee)),
        listOf(Color(0xFF667eea), Color(0xFF764ba2))
    )

    val currentGradient = gradients[page % gradients.size]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = currentGradient + Color.Black,
                    startY = 0f,
                    endY = 2000f
                )
            )
    )
}

@Composable
fun AnimatedDecorativeElements(page: Int) {
    val infiniteTransition = rememberInfiniteTransition(label = "decoration")

    val offset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset1"
    )

    val offset2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset2"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .size(250.dp)
                .offset(x = (-50).dp, y = offset1.dp)
                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                .blur(80.dp)
                .align(Alignment.TopStart)
        )

        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = 100.dp, y = offset2.dp)
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .blur(100.dp)
                .align(Alignment.BottomEnd)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnimatedContentSection(
    page: Int,
    data: com.example.callrecap.data.model.YearRecap,
    pagerState: PagerState
) {
    val isCurrentPage = pagerState.settledPage == page

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(
            visible = isCurrentPage,
            enter = fadeIn(tween(400)) + scaleIn(tween(400, easing = EaseOutBack)),
            exit = fadeOut(tween(200))
        ) {
            when (page) {
                0 -> WelcomePage(data.year)
                1 -> StatPage("Total Calls", "${data.totalCalls}", "📞", "Conversations that mattered")
                2 -> DifferentPeopleCalledPage(data)
                3 -> MissedCallsPage(data)
                4 -> CallDirectionSummaryPage(data)
//                5 -> IncomingCallsPage(data)
                5 -> TotalHoursPage(data)
                6 -> TopCallerIntroPage()
                7 -> TopCallersRankingPage(data)
//                9 -> StatPage("Minutes", "${data.totalDuration / 60}", "⏱️", "Time well spent")
                9 -> BusiestDayPage(data)
                10 -> LongestCallPage(data)
                8-> FinalPage(data)
                11 -> ClosingCTAPage(onClose = {})

            }
        }
    }
}

@Composable
fun WelcomePage(year: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "YOUR YEAR",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 6.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "$year",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 96.sp,
                fontWeight = FontWeight.Black
            ),
            color = Color.White
        )

        Text(
            text = "IN CONVERSATIONS",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = FontWeight.Light,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "SWIPE TO EXPLORE",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.5f),
            letterSpacing = 3.sp
        )
    }
}
@Composable
fun StatPage(title: String, value: String, emoji: String, subtitle: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = emoji,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 80.sp,
                fontWeight = FontWeight.Black
            ),
            color = Color.White
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f),
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}
@Composable
fun DifferentPeopleCalledPage(data: com.example.callrecap.data.model.YearRecap) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🗣️",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "YOU TALKED WITH",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "${data.totalUniqueContacts}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 80.sp,
                fontWeight = FontWeight.Black
            ),
            color = Color.White
        )

        Text(
            text = "different people in ${data.year}",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f),
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}
@Composable
fun MissedCallsPage(data: com.example.callrecap.data.model.YearRecap) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "📵",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "YOU MISSED",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "${data.missedCalls}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 80.sp,
                fontWeight = FontWeight.Black
            ),
            color = Color.White
        )

        Text(
            text = if (data.missedCalls > 50) "Maybe check those notifications?"
            else "Not bad at staying connected!",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f),
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}
@Composable
fun TotalHoursPage(data: com.example.callrecap.data.model.YearRecap) {
    val hours = data.totalDuration / 3600
    val days = hours / 24.0

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "⏰",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "TIME TALKING",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "${hours}",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 80.sp,
                fontWeight = FontWeight.Black
            ),
            color = Color.White
        )

        Text(
            text = "hours on the phone",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f),
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center
        )

        Text(
            text = "That's ${String.format("%.1f", days)} days of conversation!",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.6f),
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center
        )
    }
}
@Composable
fun TopCallerIntroPage() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "🥁",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Text(
            text = "DRUM ROLL PLEASE...",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Let's see who called\nyou the most",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp
        )
    }
}
@Composable
fun TopCallersRankingPage(data: com.example.callrecap.data.model.YearRecap) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "🏆",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp)
        )

        Text(
            text = "TOP CALLERS",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.15f)
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (data.topCallers.isEmpty()) {
                    Text(
                        text = "No incoming calls recorded",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    data.topCallers.take(5).forEachIndexed { index, contact ->
                        TopCallerRow(
                            rank = index + 1,
                            contact = contact,
                            isTopThree = index < 3
                        )
                        if (index < minOf(4, data.topCallers.size - 1)) {
                            Divider(color = Color.White.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun TopCallerRow(rank: Int, contact: com.example.callrecap.data.model.TopContact, isTopThree: Boolean) {
    val medal = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "$rank."
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = medal,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (isTopThree) 28.sp else 20.sp
                ),
                modifier = Modifier.width(40.dp)
            )
            Text(
                text = contact.contact_name ?: "Unknown",  // FIXED: Changed from contact.name to contact.contact_name
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = if (isTopThree) 1f else 0.85f),
                fontWeight = if (isTopThree) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1
            )
        }
        Text(
            text = "${contact.call_count} calls",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
        )
    }
}


@Composable
fun FinalPage(data: com.example.callrecap.data.model.YearRecap) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Text(
            text = "✨",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Text(
            text = "YOUR STORY",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White.copy(alpha = 0.9f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.15f)
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryRow("${data.totalCalls}", "Calls")
                Divider(color = Color.White.copy(alpha = 0.2f))
                SummaryRow("${data.totalDuration / 60}m", "Minutes")
                Divider(color = Color.White.copy(alpha = 0.2f))
                SummaryRow("${data.totalUniqueContacts}", "Contacts")
            }
        }

        Text(
            text = "Every conversation\nwas a moment that mattered",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Light,
            lineHeight = 28.sp
        )
    }
}
@Composable
fun SummaryRow(value: String, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Normal
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
@Composable
fun ProgressIndicators(currentPage: Int, pageCount: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(pageCount) { index ->
            val isActive = index <= currentPage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (isActive) Color.White
                        else Color.White.copy(alpha = 0.3f)
                    )
            )
        }
    }
}
@Composable
fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(40.dp)
            .background(Color.White.copy(alpha = 0.2f), CircleShape)
    ) {
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Close",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}
@Composable
fun RecapLoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF667eea), Color(0xFF764ba2), Color.Black)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Preparing your story...",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Light
            )
        }
    }
}
@Composable
fun CallDirectionSummaryPage(data: com.example.callrecap.data.model.YearRecap) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "📞",
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp)
        )

        Text(
            text = "YOUR CONNECTIONS",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "You called ${data.differentPeopleCalled} different people",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Text(
            text = "and  ${data.differentPeopleCalledYou} different people called you",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BusiestDayPage(data: com.example.callrecap.data.model.YearRecap) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("📅", style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp))

        Text(
            text = "YOUR BUSIEST DAY",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp
        )

        Text(
            text = data.busiestDay,
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontWeight = FontWeight.Black
        )

        Text(
            text = "${data.busiestDayCallCount} calls",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}


@Composable
fun LongestCallPage(data: com.example.callrecap.data.model.YearRecap) {
    val minutes = data.longestCallDuration / 60  // FIXED: Changed from longestCallDurationSec to longestCallDuration
    val hours = minutes / 60
    val remainingMinutes = minutes % 60

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("🕰️", style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp))

        Text(
            text = "LONGEST CONVERSATION",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.7f),
            letterSpacing = 5.sp
        )

        Text(
            text = "${hours}h ${remainingMinutes}m",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontWeight = FontWeight.Black
        )

        Text(
            text = "with ${data.longestCallContact ?: "someone special"}",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}
@Composable
fun ClosingCTAPage(onClose: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Text("✨", style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp))

        Text(
            text = "THAT WAS YOUR YEAR",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Every call helped shape your story",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
//
//        Button(
//            onClick = onClose,
//            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
//        ) {
//            Text("Done", color = Color.Black, fontWeight = FontWeight.Bold)
//        }
    }
}


