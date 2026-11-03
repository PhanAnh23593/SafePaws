package com.hanoipetadoption.features.admin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hanoipetadoption.R
import com.hanoipetadoption.core.utils.UserPreferences
import com.hanoipetadoption.ui.theme.SafePawsTheme

// Colors matching design
private val AdminBg = Color(0xFFFAF8F5)
private val DarkText = Color(0xFF1F1A17)
private val SubtitleText = Color(0xFF8C857B)
private val OrangePrimary = Color(0xFFFF6B00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOpsScreen(
    onBackClick: () -> Unit = {},
    onNavigateToAnimalRecords: () -> Unit = {}
) {
    val context = LocalContext.current
    val userName = UserPreferences.getUserName(context)

    // Xử lý nút Back hệ thống
    BackHandler {
        onBackClick()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF3E0))
                                .border(1.dp, Color(0xFFFFE0B2), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = "Logo",
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Trung tâm quản trị",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Text(
                                text = "Hanoi Pet Adoption",
                                fontSize = 12.sp,
                                color = SubtitleText
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkText
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFEDD5))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "ADMIN OPS",
                            color = Color(0xFFC2410C),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AdminBg)
            )
        },
        containerColor = AdminBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // 1. Greeting Header
            Text(
                text = "Xin chào, $userName 👏",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Quick Stats Grid (2x2)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stat 1: Cứu hộ khẩn cấp
                    QuickStatCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.emergency,
                        iconBg = Color(0xFFFEE2E2),
                        iconTint = Color(0xFFDC2626),
                        badgeText = "• 2 GẤP",
                        badgeBg = Color(0xFFFCE8E8),
                        badgeTextColor = Color(0xFFDC2626),
                        number = "04",
                        numberColor = Color(0xFFDC2626),
                        title = "Cứu hộ khẩn cấp",
                        subtitle = "Chờ phân công TNV"
                    )

                    // Stat 2: Đơn nhận nuôi
                    QuickStatCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.task,
                        iconBg = Color(0xFFFFEDD5),
                        iconTint = Color(0xFFC2410C),
                        badgeText = "+3 mới",
                        badgeBg = Color(0xFFFFEDD5),
                        badgeTextColor = Color(0xFFC2410C),
                        number = "08",
                        numberColor = Color(0xFFC2410C),
                        title = "Đơn nhận nuôi",
                        subtitle = "Chờ duyệt điều kiện"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stat 3: Lịch khám & tiêm
                    QuickStatCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.vaccine,
                        iconBg = Color(0xFFFEF3C7),
                        iconTint = Color(0xFFD97706),
                        badgeText = "Hôm nay",
                        badgeBg = Color(0xFFF3EFEA),
                        badgeTextColor = Color(0xFF78350F),
                        number = "14",
                        numberColor = DarkText,
                        title = "Lịch khám & tiêm",
                        subtitle = ""
                    )

                    // Stat 4: Trạm & Foster
                    QuickStatCard(
                        modifier = Modifier.weight(1f),
                        iconRes = null, // uses paw icon
                        iconBg = Color(0xFFDCFCE7),
                        iconTint = Color(0xFF16A34A),
                        badgeText = "Ổn định",
                        badgeBg = Color(0xFFDCFCE7),
                        badgeTextColor = Color(0xFF15803D),
                        number = "42 bé",
                        numberColor = Color(0xFF16A34A),
                        title = "Trạm & Foster",
                        subtitle = "28 trạm • 14 Foster"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Section Title: Trung tâm Nghiệp vụ Điều hành
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Grid",
                        tint = OrangePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Trung tâm Nghiệp vụ Điều hành",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }

                Text(
                    text = "8 Phân hệ",
                    fontSize = 12.5.sp,
                    color = SubtitleText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Operations Feature Grid (2 columns)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Feature 1: Hồ sơ động vật
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = null,
                        iconBg = Color(0xFFFFEDD5),
                        iconTint = Color(0xFFC2410C),
                        badgeText = "42 Hồ sơ",
                        title = "Hồ sơ động vật",
                        subtitle = "Thêm mới, theo dõi trạng thái, cập nhật ảnh & nơi ở...",
                        footerText = "42 hồ sơ",
                        footerTextColor = DarkText,
                        onClick = onNavigateToAnimalRecords
                    )

                    // Feature 2: Sổ khám & Vắc xin
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.vaccine,
                        iconBg = Color(0xFFFEF3C7),
                        iconTint = Color(0xFFD97706),
                        badgeText = "14 Lịch",
                        title = "Sổ khám & Vắc xin",
                        subtitle = "Nhắc lịch tiêm, tẩy giun, triệt sản & viện phí thú y",
                        footerText = "14 lịch hẹn",
                        footerTextColor = DarkText
                    )
                }

                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Feature 3: Xét duyệt hồ sơ
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.task,
                        iconBg = Color(0xFFFFEDD5),
                        iconTint = Color(0xFFC2410C),
                        badgeText = "8 đơn",
                        badgeBg = Color(0xFFFF6B00),
                        badgeTextColor = Color.White,
                        title = "Xét duyệt hồ sơ",
                        subtitle = "Thẩm định điều kiện nhận nuôi, phỏng vấn ứng viên",
                        footerText = "Chờ duyệt",
                        footerTextColor = Color(0xFFFF6B00)
                    )

                    // Feature 4: Điều phối cứu hộ
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.emergency,
                        iconBg = Color(0xFFFEE2E2),
                        iconTint = Color(0xFFDC2626),
                        badgeText = "4 ca",
                        badgeBg = Color(0xFFDC2626),
                        badgeTextColor = Color.White,
                        title = "Điều phối cứu hộ",
                        subtitle = "Tiếp nhận tin báo nạn, phân đội TNV ra hiện trường",
                        footerText = "",
                        footerTextColor = DarkText
                    )
                }

                // Row 3
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Feature 5: Hậu kiểm & Check-in
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.donate,
                        iconBg = Color(0xFFFEF3C7),
                        iconTint = Color(0xFFD97706),
                        badgeText = "N ca",
                        title = "Hậu kiểm & Check-in",
                        subtitle = "Theo dõi định kỳ 1 - 3 - 6 tháng sau khi về nhà mới",
                        footerText = "19 bé cần thăm",
                        footerTextColor = DarkText
                    )

                    // Feature 6: Quản lý TNV
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = R.drawable.group,
                        iconBg = Color(0xFFFFEDD5),
                        iconTint = Color(0xFFC2410C),
                        badgeText = "10 TNV",
                        title = "Quản lý TNV",
                        subtitle = "Hồ sơ tình nguyện viên, Xét duyệt hồ sơ đăng ký",
                        footerText = "10 đang hoạt động",
                        footerTextColor = DarkText
                    )
                }

                // Row 4
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Feature 7: Quản lý liên hệ
                    FeatureCard(
                        modifier = Modifier.weight(1f),
                        iconRes = null,
                        useHeadset = true,
                        iconBg = Color(0xFFFEF3C7),
                        iconTint = Color(0xFFD97706),
                        badgeText = "5 tin mới",
                        badgeBg = Color(0xFFD97706),
                        badgeTextColor = Color.White,
                        title = "Quản lý liên hệ",
                        subtitle = "Tin nhắn người dân, yêu cầu hỗ trợ, phản hồi & góp ý",
                        footerText = "5 tin chờ xử lý",
                        footerTextColor = DarkText
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ---------------------- SUB-COMPONENTS ---------------------- //

@Composable
private fun QuickStatCard(
    modifier: Modifier = Modifier,
    iconRes: Int?,
    iconBg: Color,
    iconTint: Color,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
    number: String,
    numberColor: Color,
    title: String,
    subtitle: String
) {
    Card(
        modifier = modifier.height(148.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Icon + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (iconRes != null) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeTextColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column {
                // Number
                Text(
                    text = number,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = numberColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Title
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Subtitle (giữ khoảng trống đồng nhất ngay cả khi rỗng)
                Text(
                    text = subtitle.ifEmpty { " " },
                    fontSize = 11.sp,
                    color = SubtitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    useHeadset: Boolean = false,
    iconBg: Color,
    iconTint: Color,
    badgeText: String,
    badgeBg: Color = Color(0xFFF3EFEA),
    badgeTextColor: Color = SubtitleText,
    title: String,
    subtitle: String,
    footerText: String,
    footerTextColor: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .height(168.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                // Top Row: Icon + Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (useHeadset) {
                            Icon(
                                imageVector = Icons.Default.HeadsetMic,
                                contentDescription = title,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (iconRes != null) {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = title,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = title,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeTextColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Title
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Subtitle
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = SubtitleText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
            }

            // Footer Row: Footer text + Chevron right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = footerText.ifEmpty { " " },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = footerTextColor
                )

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Chevron",
                    tint = Color(0xFFC4BEB4),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AdminOpsScreenPreview() {
    SafePawsTheme {
        AdminOpsScreen()
    }
}
