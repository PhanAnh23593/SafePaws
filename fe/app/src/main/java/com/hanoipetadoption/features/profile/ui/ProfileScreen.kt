package com.hanoipetadoption.features.profile.ui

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hanoipetadoption.R
import com.hanoipetadoption.core.utils.UserPreferences
import com.hanoipetadoption.ui.theme.SafePawsTheme

// Custom Colors matching design
private val ProfileBg = Color(0xFFFAF8F5)
private val DarkText = Color(0xFF1F1A17)
private val SubtitleText = Color(0xFF8C857B)
private val AdminCardBorder = Color(0xFFFFD4B2)
private val AdminBadgeBg = Color(0xFFFF6B00)
private val AdminBtnBg = Color(0xFF943700)
private val ItemIconCircleBg = Color(0xFFF4F0EA)
private val LogoutBg = Color(0xFFFDF2F2)
private val LogoutText = Color(0xFFDC2626)

@Composable
fun ProfileScreen(
    userName: String = "Nguyễn Minh Trang",
    userEmail: String = "trang.nguyen@hanoipetadoption.com",
    isAdmin: Boolean = true, // Phân quyền: true = Hiện Admin Ops Center, false = Ẩn
    onChangePassword: () -> Unit = {},
    onNavigateToAdminOps: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Hộp thoại xác nhận đăng xuất thiết kế mới
    if (showLogoutDialog) {
        LogoutDialog(
            userName = userName,
            onConfirmLogout = {
                showLogoutDialog = false
                UserPreferences.setLoggedIn(context, false)
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Title "Cá Nhân"
        Text(
            text = "Cá Nhân",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 2. Logo SafePaws cắt tròn ở trên cùng
        Box(
            modifier = Modifier
                .size(80.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xFFFFF3E0))
                .border(2.dp, Color(0xFFFFE0B2), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "SafePaws Logo",
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. User Name & Email
        Text(
            text = userName,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = userEmail,
            fontSize = 14.sp,
            color = SubtitleText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. PHÂN QUYỀN: Nếu tài khoản có quyền Admin -> Hiện Trung tâm Quản trị HPA Ops
        if (isAdmin) {
            AdminOpsCard(onNavigateToAdminOps = onNavigateToAdminOps)
            Spacer(modifier = Modifier.height(24.dp))
        }

        // 5. Section Header: CÀI ĐẶT & TIỆN ÍCH CÁ NHÂN
        Text(
            text = "CÀI ĐẶT & TIỆN ÍCH CÁ NHÂN",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        // Menu Items Container
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                // Item 1: Đăng ký TNV & Foster
                ProfileMenuItem(
                    icon = Icons.Default.AssignmentInd,
                    title = "Đăng ký TNV & Foster",
                    subtitle = "Gửi hồ sơ tham gia đội ngũ hoặc nhận tạm thời...",
                    onClick = { }
                )

                HorizontalDivider(color = Color(0xFFF6F3EE), thickness = 1.dp)

                // Item 2: Đổi mật khẩu
                ProfileMenuItem(
                    icon = Icons.Default.LockReset,
                    title = "Đổi mật khẩu",
                    subtitle = "Bảo mật tài khoản cá nhân",
                    onClick = onChangePassword
                )

                HorizontalDivider(color = Color(0xFFF6F3EE), thickness = 1.dp)

                // Item 3: Thông báo ứng dụng
                ProfileMenuItem(
                    icon = Icons.Default.Notifications,
                    title = "Thông báo ứng dụng",
                    subtitle = "Quản lý lịch tiêm, cập nhật đơn nhận nuôi",
                    onClick = { }
                )

                HorizontalDivider(color = Color(0xFFF6F3EE), thickness = 1.dp)

                // Item 4: Hỗ trợ & Hotline HPA
                ProfileMenuItem(
                    icon = Icons.Default.HeadsetMic,
                    title = "Hỗ trợ & Hotline HPA",
                    subtitle = "0912.889.xxx (Cứu trợ 24/7)",
                    onClick = { }
                )

                HorizontalDivider(color = Color(0xFFF6F3EE), thickness = 1.dp)

                // Item 5: Điều khoản & Chính sách nhận nuôi
                ProfileMenuItem(
                    icon = Icons.Default.Shield,
                    title = "Điều khoản & Chính sách nhận nuôi",
                    subtitle = "Quy định và cam kết bảo trợ trạm HPA",
                    onClick = { }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 6. Nút Đăng xuất tài khoản (Có Box hỏi muốn đăng xuất?)
        Button(
            onClick = { showLogoutDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = LogoutBg,
                contentColor = LogoutText
            ),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Đăng xuất",
                    tint = LogoutText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Đăng xuất tài khoản",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = LogoutText
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 7. Footer Version Info
        Text(
            text = "Phiên bản 0.1 • SafePaws",
            fontSize = 12.sp,
            color = SubtitleText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Lan tỏa tình yêu thương đến từng bạn nhỏ 🐾",
            fontSize = 12.sp,
            color = SubtitleText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ---------------------- SUB-COMPONENTS ---------------------- //

@Composable
private fun AdminOpsCard(onNavigateToAdminOps: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = androidx.compose.foundation.BorderStroke(1.dp, AdminCardBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFFF3EB), Color(0xFFFFEAD9))
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                // Header Row: Icon + Title + Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Admin Setting Icon Circle
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AdminBadgeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Admin Ops",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Trung tâm Quản trị HPA Ops",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        }
                    }

                    // Top Right Badge OPS & TNV
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(AdminBadgeBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "OPS & TNV",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Description
                Text(
                    text = "Quản lý hồ sơ động vật, sổ y tế, xét duyệt nhận nuôi & điều phối cứu hộ khẩn cấp.",
                    fontSize = 12.5.sp,
                    color = SubtitleText,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Row: Warning text + Button "Truy cập ngay ➔"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = "Admin Only",
                            tint = AdminBtnBg,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Dành riêng cho Quản trị viên",
                            fontSize = 11.5.sp,
                            color = AdminBtnBg,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Button Truy cập ngay
                    Button(
                        onClick = onNavigateToAdminOps,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AdminBtnBg,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Truy cập ngay",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Circle
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(ItemIconCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = DarkText,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Title & Subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = SubtitleText
            )
        }

        // Chevron Arrow Right
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Go",
            tint = Color(0xFFC4BEB4),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenAdminPreview() {
    SafePawsTheme {
        ProfileScreen(isAdmin = true)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenUserPreview() {
    SafePawsTheme {
        ProfileScreen(isAdmin = false)
    }
}

// ---------------------- LOGOUT DIALOG COMPONENT ---------------------- //

@Composable
private fun LogoutDialog(
    userName: String,
    onConfirmLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Top Icon Header with Red Circle & Paw badge
                Box(
                    modifier = Modifier.size(76.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Soft pink outer halo
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFCE8E8)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Dark red inner circle
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFB91C1C)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Logout",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Paw badge overlay at bottom right
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(24.dp)
                            .shadow(2.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = "Paw",
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Title Text
                Text(
                    text = "Đăng xuất tài khoản?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Description with bold username
                val annotatedString = buildAnnotatedString {
                    append("Bạn có chắc chắn muốn rời khỏi tài khoản ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = DarkText)) {
                        append(userName)
                    }
                    append("?")
                }

                Text(
                    text = annotatedString,
                    fontSize = 13.5.sp,
                    color = SubtitleText,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Info Banner Box (Warning message)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFAF3E8))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Amber Clock Circle
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFDE68A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.timer),
                                contentDescription = "Timer",
                                tint = Color(0xFF92400E),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = "Bạn sẽ cần đăng nhập lại để nhận thông báo ca trực cứu hộ và xác nhận hồ sơ nhận nuôi.",
                            fontSize = 11.5.sp,
                            color = Color(0xFF78350F),
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Primary Button: Đăng xuất ngay
                Button(
                    onClick = onConfirmLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB91C1C),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout Now",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Đăng xuất ngay",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 6. Secondary Button: Ở lại với các bé
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF3EFEA),
                        contentColor = Color(0xFF3D2E24)
                    ),
                    shape = RoundedCornerShape(25.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Stay",
                            tint = Color(0xFF78350F),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hủy bỏ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3D2E24)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 7. Bottom Backup Note
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Backup",
                        tint = SubtitleText,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Dữ liệu ca trực và cứu hộ của bạn đã được sao lưu an toàn",
                        fontSize = 10.5.sp,
                        color = SubtitleText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
