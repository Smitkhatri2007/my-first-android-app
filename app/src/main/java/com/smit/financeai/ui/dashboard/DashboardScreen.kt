package com.smit.financeai.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.yml.charts.axis.AxisData
import co.yml.charts.common.model.Point
import co.yml.charts.ui.linechart.LineChart
import co.yml.charts.ui.linechart.model.GridLines
import co.yml.charts.ui.linechart.model.IntersectionPoint
import co.yml.charts.ui.linechart.model.Line
import co.yml.charts.ui.linechart.model.LineChartData
import co.yml.charts.ui.linechart.model.LinePlotData
import co.yml.charts.ui.linechart.model.LineStyle
import co.yml.charts.ui.linechart.model.SelectionHighlightPoint
import co.yml.charts.ui.linechart.model.SelectionHighlightPopUp
import co.yml.charts.ui.linechart.model.ShadowUnderLine
import com.smit.financeai.data.model.Category
import com.smit.financeai.data.model.Transaction
import com.smit.financeai.data.model.TransactionType
import com.smit.financeai.ui.theme.AccentOrange
import com.smit.financeai.ui.theme.CardIndigo
import com.smit.financeai.ui.theme.FinanceAITheme
import com.smit.financeai.ui.theme.IncomeGreen
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private enum class DashboardVisualState {
    Loading, Error, Empty, Success
}

private enum class MetricType(val label: String) {
    Income("Income"),
    Expenses("Expenses")
}

private enum class TimeRange(val label: String) {
    Day("Day"),
    Week("Week"),
    Month("Month"),
    Year("Year")
}

private enum class OperationFilter(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val categories: Set<Category>
) {
    All(
        label = "All",
        icon = Icons.Default.Home,
        tint = CardIndigo,
        categories = emptySet()
    ),
    Health(
        label = "Health",
        icon = Icons.Default.Favorite,
        tint = Color(0xFFE0538D),
        categories = setOf(Category.HEALTH)
    ),
    Travel(
        label = "Travel",
        icon = Icons.Default.Flight,
        tint = Color(0xFF5D63F1),
        categories = setOf(Category.TRANSPORT)
    ),
    Food(
        label = "Food",
        icon = Icons.Default.Fastfood,
        tint = AccentOrange,
        categories = setOf(Category.FOOD)
    )
}

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToTransactions: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    DashboardContent(
        uiState = uiState,
        viewModel = viewModel,
        onNavigateToTransactions = onNavigateToTransactions
    )
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    viewModel: DashboardViewModel,
    onNavigateToTransactions: () -> Unit
) {
    val visualState = when {
        uiState.isLoading -> DashboardVisualState.Loading
        uiState.error != null -> DashboardVisualState.Error
        uiState.recentTransactions.isEmpty() && uiState.monthlyIncome == 0.0 && uiState.monthlyExpenses == 0.0 -> DashboardVisualState.Empty
        else -> DashboardVisualState.Success
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToTransactions,
                containerColor = AccentOrange,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add transaction"
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CardIndigo.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = visualState,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.98f) togetherWith
                        fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 0.98f)
                },
                label = "dashboard_state_transition",
                modifier = Modifier.fillMaxSize()
            ) { state ->
                when (state) {
                    DashboardVisualState.Loading -> LoadingState()
                    DashboardVisualState.Error -> ErrorState(message = uiState.error ?: "Unable to load dashboard")
                    DashboardVisualState.Empty -> EmptyState(onNavigateToTransactions = onNavigateToTransactions)
                    DashboardVisualState.Success -> DashboardSuccessContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigateToTransactions = onNavigateToTransactions,
                        onQuickAction = { message ->
                            scope.launch { snackbarHostState.showSnackbar(message) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardSuccessContent(
    uiState: DashboardUiState,
    viewModel: DashboardViewModel,
    onNavigateToTransactions: () -> Unit,
    onQuickAction: (String) -> Unit
) {
    var selectedMetric by rememberSaveable { mutableStateOf(MetricType.Income) }
    var selectedRange by rememberSaveable { mutableStateOf(TimeRange.Month) }
    var selectedOperation by rememberSaveable { mutableStateOf(OperationFilter.All) }
    var showQuickFilters by rememberSaveable { mutableStateOf(false) }
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    val trendData = remember(selectedRange, uiState.dailyTrend, uiState.weeklyTrend, uiState.monthlyTrend, uiState.yearlyTrend) {
        when (selectedRange) {
            TimeRange.Day -> uiState.dailyTrend
            TimeRange.Week -> uiState.weeklyTrend
            TimeRange.Month -> uiState.monthlyTrend
            TimeRange.Year -> uiState.yearlyTrend
        }
    }
    val filteredTransactions = remember(uiState.recentTransactions, selectedOperation) {
        if (selectedOperation == OperationFilter.All) {
            uiState.recentTransactions
        } else {
            uiState.recentTransactions.filter { transaction ->
                transaction.category in selectedOperation.categories
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AnimatedSection(visible = startAnimation) {
                TopBar(
                    selectedRange = selectedRange,
                    onPreviousRange = {
                        selectedRange = previousRange(selectedRange)
                        onQuickAction("Moved to ${selectedRange.label.lowercase()} view")
                    },
                    onOpenFilters = { showQuickFilters = true }
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 40) {
                BalanceHero(
                    balance = uiState.totalBalance,
                    safeToSpend = uiState.safeToSpend,
                    selectedRange = selectedRange,
                    selectedOperation = selectedOperation
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 80) {
                MetricSegmentSelector(
                    selectedMetric = selectedMetric,
                    onMetricSelected = { selectedMetric = it },
                    income = uiState.monthlyIncome,
                    expenses = uiState.monthlyExpenses
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 120) {
                RangeSelector(
                    selectedRange = selectedRange,
                    onRangeSelected = { selectedRange = it }
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 160) {
                TrendChartCard(
                    trendData = trendData,
                    selectedMetric = selectedMetric
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 200) {
                CreditUsageCard(
                    monthlyIncome = uiState.monthlyIncome,
                    monthlyExpenses = uiState.monthlyExpenses,
                    onOpenDetails = onNavigateToTransactions
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 240) {
                AiInsightCard(
                    insight = uiState.aiInsight,
                    isLoading = uiState.isAiInsightLoading,
                    onRefresh = { viewModel.refreshAiInsight() }
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 260) {
                SpendingBreakdownSection(categorySpending = uiState.categorySpending)
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 280) {
                PopularOperationsSection(
                    selectedOperation = selectedOperation,
                    onOperationSelected = { operation ->
                        selectedOperation = operation
                    }
                )
            }
        }

        item {
            AnimatedSection(visible = startAnimation, delay = 320) {
                TransactionsPanel(
                    transactions = filteredTransactions,
                    selectedOperation = selectedOperation,
                    onClearFilter = { selectedOperation = OperationFilter.All },
                    onNavigateToTransactions = onNavigateToTransactions
                )
            }
        }

        item { Spacer(modifier = Modifier.height(96.dp)) }
    }

    if (showQuickFilters) {
        QuickFiltersSheet(
            selectedMetric = selectedMetric,
            onMetricSelected = { selectedMetric = it },
            selectedRange = selectedRange,
            onRangeSelected = { selectedRange = it },
            selectedOperation = selectedOperation,
            onOperationSelected = { selectedOperation = it },
            onDismiss = { showQuickFilters = false }
        )
    }
}

private fun previousRange(currentRange: TimeRange): TimeRange {
    val allRanges = TimeRange.entries
    val previousIndex = (allRanges.indexOf(currentRange) - 1 + allRanges.size) % allRanges.size
    return allRanges[previousIndex]
}

@Composable
private fun AnimatedSection(
    visible: Boolean,
    delay: Int = 0,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(durationMillis = 500, delayMillis = delay, easing = FastOutSlowInEasing)) +
            slideInVertically(tween(durationMillis = 500, delayMillis = delay, easing = FastOutSlowInEasing)) { it / 4 },
        exit = ExitTransition.None
    ) {
        content()
    }
}

@Composable
private fun TopBar(
    selectedRange: TimeRange,
    onPreviousRange: () -> Unit,
    onOpenFilters: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onPreviousRange,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous range"
                )
            }
        }
        Text(
            text = "Overview • ${selectedRange.label}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            onClick = onOpenFilters,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Open filters"
                )
            }
        }
    }
}

@Composable
private fun BalanceHero(
    balance: Double,
    safeToSpend: Double,
    selectedRange: TimeRange,
    selectedOperation: OperationFilter
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CardIndigo,
                            CardIndigo.copy(alpha = 0.86f),
                            AccentOrange.copy(alpha = 0.72f)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Total balance",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                AnimatedContent(
                    targetState = formatCurrency(balance),
                    transitionSpec = {
                        slideInVertically { it / 2 } + fadeIn() togetherWith
                            slideOutVertically { -it / 2 } + fadeOut()
                    },
                    label = "balance_value_animation"
                ) { amount ->
                    Text(
                        text = amount,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                
                if (safeToSpend > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Safe to spend: ${formatCurrency(safeToSpend)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${selectedRange.label} • ${selectedOperation.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun MetricSegmentSelector(
    selectedMetric: MetricType,
    onMetricSelected: (MetricType) -> Unit,
    income: Double,
    expenses: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetricChip(
                    label = MetricType.Income.label,
                    selected = selectedMetric == MetricType.Income,
                    onClick = { onMetricSelected(MetricType.Income) },
                    modifier = Modifier.weight(1f)
                )
                MetricChip(
                    label = MetricType.Expenses.label,
                    selected = selectedMetric == MetricType.Expenses,
                    onClick = { onMetricSelected(MetricType.Expenses) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val selectedAmount = if (selectedMetric == MetricType.Income) income else expenses
            AnimatedContent(
                targetState = selectedAmount,
                transitionSpec = {
                    fadeIn(tween(260)) togetherWith fadeOut(tween(120))
                },
                label = "metric_amount_transition"
            ) { amount ->
                Text(
                    text = "${selectedMetric.label}: ${formatCurrency(amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MetricChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background by animateColorAsState(
        targetValue = if (selected) CardIndigo else Color.Transparent,
        animationSpec = tween(220),
        label = "metric_chip_bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "metric_chip_text"
    )

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = background
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = textColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun RangeSelector(
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TimeRange.entries.forEach { range ->
            val selected = range == selectedRange
            val color by animateColorAsState(
                targetValue = if (selected) AccentOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(200),
                label = "range_color"
            )
            val weight = if (selected) FontWeight.Bold else FontWeight.Normal
            TextButton(onClick = { onRangeSelected(range) }) {
                Text(
                    text = range.label,
                    color = color,
                    fontWeight = weight
                )
            }
        }
    }
}

@Composable
private fun TrendChartCard(
    trendData: List<TrendDataPoint>,
    selectedMetric: MetricType
) {
    val safeTrendData = if (trendData.isNotEmpty()) {
        trendData
    } else {
        listOf(
            TrendDataPoint("A", 0.0, 0.0),
            TrendDataPoint("B", 0.0, 0.0)
        )
    }

    val primaryColor = if (selectedMetric == MetricType.Income) CardIndigo else AccentOrange
    val secondaryColor = if (selectedMetric == MetricType.Income) AccentOrange else CardIndigo

    val primaryPoints = safeTrendData
        .mapIndexed { index, point ->
            Point(
                x = index.toFloat(),
                y = if (selectedMetric == MetricType.Income) point.income.toFloat() else point.expense.toFloat()
            )
        }
    val secondaryPoints = safeTrendData
        .mapIndexed { index, point ->
            Point(
                x = index.toFloat(),
                y = if (selectedMetric == MetricType.Income) point.expense.toFloat() else point.income.toFloat()
            )
        }

    val maxY = (
        maxOf(
            primaryPoints.maxOfOrNull { it.y } ?: 0f,
            secondaryPoints.maxOfOrNull { it.y } ?: 0f
        )
        .coerceAtLeast(100f) * 1.15f
        )

    val xAxisData = AxisData.Builder()
        .axisStepSize(36.dp)
        .steps((safeTrendData.size - 1).coerceAtLeast(1))
        .labelData { i -> safeTrendData.getOrNull(i)?.label ?: "" }
        .axisLineColor(MaterialTheme.colorScheme.outlineVariant)
        .axisLabelColor(MaterialTheme.colorScheme.onSurfaceVariant)
        .backgroundColor(Color.Transparent)
        .build()

    val yAxisData = AxisData.Builder()
        .steps(4)
        .labelData { index ->
            formatCompactCurrency((maxY / 4f) * index)
        }
        .axisLineColor(MaterialTheme.colorScheme.outlineVariant)
        .axisLabelColor(MaterialTheme.colorScheme.onSurfaceVariant)
        .backgroundColor(Color.Transparent)
        .build()

    val chartData = LineChartData(
        linePlotData = LinePlotData(
            lines = listOf(
                Line(
                    dataPoints = primaryPoints,
                    lineStyle = LineStyle(
                        color = primaryColor,
                        width = 4f
                    ),
                    intersectionPoint = IntersectionPoint(
                        color = primaryColor,
                        radius = 4.dp
                    ),
                    selectionHighlightPoint = SelectionHighlightPoint(color = primaryColor),
                    shadowUnderLine = ShadowUnderLine(
                        color = primaryColor.copy(alpha = 0.2f)
                    ),
                    selectionHighlightPopUp = SelectionHighlightPopUp()
                ),
                Line(
                    dataPoints = secondaryPoints,
                    lineStyle = LineStyle(
                        color = secondaryColor.copy(alpha = 0.9f),
                        width = 3f
                    ),
                    intersectionPoint = IntersectionPoint(
                        color = secondaryColor,
                        radius = 3.dp
                    ),
                    selectionHighlightPoint = SelectionHighlightPoint(color = secondaryColor),
                    shadowUnderLine = ShadowUnderLine(
                        color = secondaryColor.copy(alpha = 0.12f)
                    ),
                    selectionHighlightPopUp = SelectionHighlightPopUp()
                )
            )
        ),
        xAxisData = xAxisData,
        yAxisData = yAxisData,
        backgroundColor = MaterialTheme.colorScheme.surface,
        gridLines = GridLines(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .shadow(10.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Trend analysis",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LineChart(
                    modifier = Modifier.fillMaxSize(),
                    lineChartData = chartData
                )
            }
        }
    }
}

@Composable
private fun CreditUsageCard(
    monthlyIncome: Double,
    monthlyExpenses: Double,
    onOpenDetails: () -> Unit
) {
    val limit = monthlyIncome.coerceAtLeast(1.0)
    val usage = (monthlyExpenses / limit).toFloat().coerceIn(0f, 1f)
    val animatedUsage by animateFloatAsState(
        targetValue = usage,
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "usage_progress"
    )
    val percentage = (animatedUsage * 100).roundToInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardIndigo)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = animatedUsage,
                    modifier = Modifier.size(48.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    strokeWidth = 4.dp
                )
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Monthly expense usage",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = "${formatCurrency(monthlyExpenses)} of ${formatCurrency(limit)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                onClick = onOpenDetails,
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.18f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open details",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AiInsightCard(
    insight: String,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✨ AI insight",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading,
                    modifier = Modifier.size(24.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            Text(
                text = insight,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
private fun SpendingBreakdownSection(
    categorySpending: Map<Category, Double>
) {
    if (categorySpending.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Spending Breakdown",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        
        val totalSpending = categorySpending.values.sum()
        
        categorySpending.entries.sortedByDescending { it.value }.take(4).forEach { (category, amount) ->
            val progress = (amount / totalSpending).toFloat()
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = category.getIcon(),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        text = formatCurrency(amount),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
            }
        }
    }
}


@Composable
private fun PopularOperationsSection(
    selectedOperation: OperationFilter,
    onOperationSelected: (OperationFilter) -> Unit
) {

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Popular operations",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OperationFilter.entries.forEach { item ->
                val selected = selectedOperation == item
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1f else 0.95f,
                    animationSpec = tween(220),
                    label = "operation_scale_${item.label}"
                )
                val containerColor by animateColorAsState(
                    targetValue = if (selected) item.tint.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                    animationSpec = tween(220),
                    label = "operation_bg_${item.label}"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (selected) item.tint.copy(alpha = 0.9f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    animationSpec = tween(220),
                    label = "operation_border_${item.label}"
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = { onOperationSelected(item) },
                        modifier = Modifier
                            .size(56.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = containerColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = item.tint
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) item.tint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionsPanel(
    transactions: List<Transaction>,
    selectedOperation: OperationFilter,
    onClearFilter: () -> Unit,
    onNavigateToTransactions: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CardIndigo,
                            CardIndigo.copy(alpha = 0.9f)
                        )
                    )
                )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    TextButton(onClick = onNavigateToTransactions) {
                        Text(
                            text = "All",
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                if (selectedOperation != OperationFilter.All) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Filtered by ${selectedOperation.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                        TextButton(onClick = onClearFilter) {
                            Text(
                                text = "Reset",
                                color = Color.White
                            )
                        }
                    }
                }

                if (transactions.isEmpty()) {
                    Text(
                        text = if (selectedOperation == OperationFilter.All) {
                            "No recent transactions yet"
                        } else {
                            "No ${selectedOperation.label.lowercase()} transactions in this view"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                } else {
                    transactions.take(3).forEach { transaction ->
                        Spacer(modifier = Modifier.height(10.dp))
                        TransactionRow(transaction = transaction)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickFiltersSheet(
    selectedMetric: MetricType,
    onMetricSelected: (MetricType) -> Unit,
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit,
    selectedOperation: OperationFilter,
    onOperationSelected: (OperationFilter) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Quick filters",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Metric",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricType.entries.forEach { metric ->
                    FilterChip(
                        selected = selectedMetric == metric,
                        onClick = { onMetricSelected(metric) },
                        label = { Text(metric.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CardIndigo.copy(alpha = 0.2f),
                            selectedLabelColor = CardIndigo
                        )
                    )
                }
            }
            Text(
                text = "Range",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeRange.entries.forEach { range ->
                    FilterChip(
                        selected = selectedRange == range,
                        onClick = { onRangeSelected(range) },
                        label = { Text(range.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentOrange.copy(alpha = 0.22f),
                            selectedLabelColor = AccentOrange
                        )
                    )
                }
            }
            Text(
                text = "Operations",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OperationFilter.entries.forEach { operation ->
                    FilterChip(
                        selected = selectedOperation == operation,
                        onClick = { onOperationSelected(operation) },
                        label = { Text(operation.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = operation.tint.copy(alpha = 0.18f),
                            selectedLabelColor = operation.tint
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction) {
    val amountColor = if (transaction.type == TransactionType.EXPENSE) Color.White else IncomeGreen
    val sign = if (transaction.type == TransactionType.EXPENSE) "-" else "+"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = transaction.category.getIcon(),
                    contentDescription = null,
                    tint = CardIndigo,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Text(
                    text = formatTransactionDate(transaction.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
        Text(
            text = "$sign${formatCurrency(transaction.amount)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = amountColor
        )
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = CardIndigo)
    }
}

@Composable
private fun EmptyState(onNavigateToTransactions: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "No transactions yet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Add your first transaction to unlock animated insights and trends.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onNavigateToTransactions) {
                Text("Add transaction")
            }
        }
    }
}

@Composable
private fun ErrorState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return format.format(amount)
}

private fun formatCompactCurrency(amount: Float): String {
    return when {
        amount >= 1_00_000f -> "₹${(amount / 1_00_000f).roundToInt()}L"
        amount >= 1_000f -> "₹${(amount / 1_000f).roundToInt()}K"
        else -> "₹${amount.roundToInt()}"
    }
}

private fun formatTransactionDate(timestamp: Long): String {
    return SimpleDateFormat("d MMM, h:mm a", Locale("en", "IN")).format(Date(timestamp))
}

@Preview(showBackground = true)
@Composable
private fun DashboardContentPreview() {
    FinanceAITheme {
        DashboardSuccessContent(
            uiState = DashboardUiState(
                totalBalance = 13250.0,
                monthlyIncome = 55000.0,
                monthlyExpenses = 21400.0,
                safeToSpend = 15000.0,
                categorySpending = mapOf(
                    Category.FOOD to 5400.0,
                    Category.TRANSPORT to 3200.0,
                    Category.SHOPPING to 8000.0,
                    Category.BILLS to 4800.0
                ),
                recentTransactions = listOf(
                    Transaction(
                        id = 1,
                        amount = 680.0,
                        category = Category.FOOD,
                        description = "Invision",
                        date = System.currentTimeMillis(),
                        type = TransactionType.EXPENSE
                    ),
                    Transaction(
                        id = 2,
                        amount = 215.0,
                        category = Category.FOOD,
                        description = "McDonald's",
                        date = System.currentTimeMillis() - 86_400_000L,
                        type = TransactionType.EXPENSE
                    ),
                    Transaction(
                        id = 3,
                        amount = 3850.0,
                        category = Category.HEALTH,
                        description = "Medical Center",
                        date = System.currentTimeMillis() - 172_800_000L,
                        type = TransactionType.EXPENSE
                    )
                ),
                dailyTrend = listOf(
                    TrendDataPoint("10 Apr", 0.0, 500.0),
                    TrendDataPoint("11 Apr", 1200.0, 700.0),
                    TrendDataPoint("12 Apr", 1000.0, 850.0),
                    TrendDataPoint("13 Apr", 1500.0, 600.0),
                    TrendDataPoint("14 Apr", 800.0, 950.0),
                    TrendDataPoint("15 Apr", 1700.0, 1100.0),
                    TrendDataPoint("16 Apr", 1300.0, 920.0)
                ),
                weeklyTrend = listOf(
                    TrendDataPoint("W12", 12000.0, 7000.0),
                    TrendDataPoint("W13", 14500.0, 8300.0),
                    TrendDataPoint("W14", 13100.0, 7900.0),
                    TrendDataPoint("W15", 15200.0, 9300.0),
                    TrendDataPoint("W16", 14100.0, 9900.0),
                    TrendDataPoint("W17", 15400.0, 8700.0)
                ),
                monthlyTrend = listOf(
                    TrendDataPoint("Jun", 42000.0, 21000.0),
                    TrendDataPoint("Jul", 45000.0, 26000.0),
                    TrendDataPoint("Aug", 47000.0, 23000.0),
                    TrendDataPoint("Sep", 50000.0, 25000.0),
                    TrendDataPoint("Oct", 49000.0, 24000.0),
                    TrendDataPoint("Nov", 55000.0, 21400.0)
                ),
                yearlyTrend = listOf(
                    TrendDataPoint("2022", 320000.0, 210000.0),
                    TrendDataPoint("2023", 380000.0, 250000.0),
                    TrendDataPoint("2024", 430000.0, 290000.0),
                    TrendDataPoint("2025", 470000.0, 315000.0),
                    TrendDataPoint("2026", 520000.0, 341000.0)
                ),
                aiInsight = "You reduced food expenses this month. Redirect that difference to your Goa goal for a faster win.",
                isAiInsightLoading = false,
                isLoading = false
            ),
            viewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
            onNavigateToTransactions = {},
            onQuickAction = {}
        )
    }
}
