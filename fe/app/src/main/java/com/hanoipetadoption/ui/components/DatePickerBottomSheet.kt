package com.hanoipetadoption.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hanoipetadoption.R
import com.hanoipetadoption.core.utils.daysInMonth
import com.hanoipetadoption.core.utils.validDayOfMonth
import com.hanoipetadoption.ui.components.PrimaryButton
import com.hanoipetadoption.ui.theme.DarkBrownText
import com.hanoipetadoption.ui.theme.PrimaryOrange
import java.util.Calendar
import kotlinx.coroutines.launch

/**
 * Modal Bottom Sheet chọn ngày sinh (Hiển thị đầy đủ skipPartiallyExpanded = true)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DatePickerBottomSheet(
    initialDay: Int,
    initialMonth: Int,
    initialYear: Int,
    onDismiss: () -> Unit,
    title: String = "Chọn ngày sinh",
    onDateConfirm: (day: Int, month: Int, year: Int) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(validDayOfMonth(initialDay, initialMonth, initialYear)) }
    var selectedMonth by remember { mutableIntStateOf(initialMonth) }
    var selectedYear by remember { mutableIntStateOf(initialYear) }

    var isWheelView by remember { mutableStateOf(false) }
    var slideDirection by remember { mutableIntStateOf(1) }

    fun goToNextMonth() {
        slideDirection = 1
        if (selectedMonth < 12) {
            selectedMonth++
        } else {
            selectedMonth = 1
            selectedYear++
        }
        selectedDay = validDayOfMonth(selectedDay, selectedMonth, selectedYear)
    }

    fun goToPreviousMonth() {
        slideDirection = -1
        if (selectedMonth > 1) {
            selectedMonth--
        } else {
            selectedMonth = 12
            selectedYear--
        }
        selectedDay = validDayOfMonth(selectedDay, selectedMonth, selectedYear)
    }

    // Dùng sheetState với skipPartiallyExpanded = true để hiện MỞ RỘNG HOÀN TOÀN
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFE0E0E0))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            // Header Row: Icon + Tiêu đề "Chọn ngày sinh" + Nút Đóng
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.birthday),
                        contentDescription = null,
                        tint = PrimaryOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkBrownText,
                            fontSize = 16.sp
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF2F0EB))
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Đóng",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-Header Row: <  Tháng X, YYYY ▼  > (Ẩn nút mũi tên khi ở màn hình cuộn)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (!isWheelView) Arrangement.SpaceBetween else Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isWheelView) {
                    IconButton(
                        onClick = { goToPreviousMonth() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Tháng trước",
                            tint = DarkBrownText
                        )
                    }
                }

                // Nút Pill chuyển đổi giữa Calendar View và Wheel View
                Surface(
                    onClick = { isWheelView = !isWheelView },
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF5F3F0)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tháng $selectedMonth, $selectedYear",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkBrownText,
                                fontSize = 14.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isWheelView) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (!isWheelView) {
                    IconButton(
                        onClick = { goToNextMonth() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Tháng sau",
                            tint = DarkBrownText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hiển thị Lưới Lịch (vuốt ngang chuyển tháng) hoặc Giao diện Cuộn Wheel
            if (!isWheelView) {
                AnimatedContent(
                    targetState = Pair(selectedMonth, selectedYear),
                    transitionSpec = {
                        if (slideDirection > 0) {
                            (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -width } + fadeOut()
                            )
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> width } + fadeOut()
                            )
                        }
                    },
                    label = "calendarSlide"
                ) { (m, y) ->
                    CalendarGridView(
                        selectedDay = selectedDay,
                        selectedMonth = m,
                        selectedYear = y,
                        onDaySelected = { day -> selectedDay = day },
                        onNextMonth = { goToNextMonth() },
                        onPreviousMonth = { goToPreviousMonth() }
                    )
                }
            } else {
                WheelPickerView(
                    selectedDay = selectedDay,
                    selectedMonth = selectedMonth,
                    selectedYear = selectedYear,
                    onDateChanged = { d, m, y ->
                        selectedDay = validDayOfMonth(d, m, y)
                        selectedMonth = m
                        selectedYear = y
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Hàng Nút Bấm: Hủy & Xác nhận
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Nút Hủy
                Surface(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(50.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE0E0E0))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Hủy",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = DarkBrownText,
                                fontSize = 14.sp
                            )
                        )
                    }
                }

                // Nút Xác nhận
                PrimaryButton(
                    leadingIcon = R.drawable.verify,
                    text = "Xác nhận",
                    containerColor = PrimaryOrange,
                    contentColor = Color.White,
                    shadowColor = PrimaryOrange,
                    onClick = {
                        onDateConfirm(selectedDay, selectedMonth, selectedYear)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * View Lịch Dạng Lưới (Hỗ trợ vuốt vuốt ngang chuyển tháng)
 */
@Composable
private fun CalendarGridView(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    onDaySelected: (Int) -> Unit,
    onNextMonth: () -> Unit,
    onPreviousMonth: () -> Unit
) {
    var totalDragX by remember { mutableFloatStateOf(0f) }
    val weekDays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    val calendar = remember(selectedMonth, selectedYear) {
        Calendar.getInstance().apply {
            clear()
            set(selectedYear, selectedMonth - 1, 1)
        }
    }
    val nextMonth by rememberUpdatedState(onNextMonth)
    val previousMonth by rememberUpdatedState(onPreviousMonth)
    val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
    val firstDayOffset = (dayOfWeek + 5) % 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { totalDragX = 0f },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        totalDragX += dragAmount
                    },
                    onDragEnd = {
                        if (totalDragX < -40f) {
                            nextMonth()
                        } else if (totalDragX > 40f) {
                            previousMonth()
                        }
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            weekDays.forEach { dayName ->
                Text(
                    text = dayName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8C7263),
                        fontSize = 12.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val totalCells = firstDayOffset + maxDays
        val rows = (totalCells + 6) / 7

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (rowIndex in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (colIndex in 0 until 7) {
                        val cellIndex = rowIndex * 7 + colIndex
                        val dayNumber = cellIndex - firstDayOffset + 1

                        if (dayNumber in 1..maxDays) {
                            val isSelected = (dayNumber == selectedDay)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PrimaryOrange else Color.Transparent)
                                    .clickable { onDaySelected(dayNumber) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else DarkBrownText,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .size(38.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val prevOrNextDay = if (dayNumber <= 0) (28 + dayNumber + firstDayOffset) else (dayNumber - maxDays)
                                Text(
                                    text = if (prevOrNextDay in 1..31) prevOrNextDay.toString() else "",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color(0xFFC0B8B0),
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * View Cuộn Wheel Ngày/Tháng/Năm tự động Snap định vị vào giữa
 */
@Composable
private fun WheelPickerView(
    selectedDay: Int,
    selectedMonth: Int,
    selectedYear: Int,
    onDateChanged: (day: Int, month: Int, year: Int) -> Unit
) {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = remember(currentYear, selectedYear) { (minOf(1940, selectedYear)..maxOf(currentYear, selectedYear)).map(Int::toString) }
    val months = remember { (1..12).map { "Tháng $it" } }
    val maxDaysInMonth = daysInMonth(selectedMonth, selectedYear)
    val days = remember(maxDaysInMonth) { (1..maxDaysInMonth).map(Int::toString) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center
    ) {
        // Thanh Highlight màu cam nhạt trải dài 3 cột như trong ảnh
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFFFFEAD8))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WheelColumn(
                items = days,
                selectedItem = selectedDay.toString(),
                onItemSelected = { dayStr ->
                    onDateChanged(dayStr.toInt(), selectedMonth, selectedYear)
                },
                modifier = Modifier.weight(1f)
            )

            WheelColumn(
                items = months,
                selectedItem = "Tháng $selectedMonth",
                onItemSelected = { monthStr ->
                    val m = monthStr.replace("Tháng ", "").toInt()
                    onDateChanged(selectedDay, m, selectedYear)
                },
                modifier = Modifier.weight(1.2f)
            )

            WheelColumn(
                items = years,
                selectedItem = selectedYear.toString(),
                onItemSelected = { yearStr ->
                    onDateChanged(selectedDay, selectedMonth, yearStr.toInt())
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val coroutineScope = rememberCoroutineScope()

    // Cuộn ban đầu đến item selected ở vị trí chính giữa
    LaunchedEffect(selectedIndex) {
        if (!listState.isScrollInProgress) {
            listState.scrollToItem(selectedIndex)
        }
    }

    // Xác định phần tử ở ĐÚNG TRUNG TÂM theo thời gian thực (Real-time frame-by-frame) khi cuộn
    val currentCenteredIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            val closest = layoutInfo.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - viewportCenter)
            }
            closest?.index ?: selectedIndex
        }
    }

    // Tự động định vị phần tử trung tâm khi người dùng dừng cuộn
    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress && currentCenteredIndex in items.indices) {
            if (items[currentCenteredIndex] != selectedItem) {
                onItemSelected(items[currentCenteredIndex])
            }
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = snapFlingBehavior,
        contentPadding = PaddingValues(vertical = 58.dp),
        modifier = modifier.height(160.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        itemsIndexed(items, key = { _, item -> item }, contentType = { _, _ -> "date_option" }) { index, item ->
            val isCentered = (index == currentCenteredIndex)

            // Đổi màu và kích thước chữ mượt mà theo thời gian thực khi di chuyển vào/ra khỏi box cam
            val textColor by animateColorAsState(
                targetValue = if (isCentered) PrimaryOrange else Color(0xFFB0A8A0),
                animationSpec = tween(durationMillis = 150),
                label = "textColor"
            )

            val textScale by animateFloatAsState(
                targetValue = if (isCentered) 1.1f else 0.95f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "textScale"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 15.sp
                    ),
                    color = textColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = textScale
                            scaleY = textScale
                        }
                        .clip(RoundedCornerShape(32.dp))
                        .clickable {
                            onItemSelected(item)
                            coroutineScope.launch {
                                listState.animateScrollToItem(index)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

