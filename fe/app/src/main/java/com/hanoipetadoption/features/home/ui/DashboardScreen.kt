package com.hanoipetadoption.features.home.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hanoipetadoption.R
import com.hanoipetadoption.core.utils.UserPreferences
import com.hanoipetadoption.features.profile.ui.ProfileScreen
import com.hanoipetadoption.ui.theme.SafePawsTheme

// Custom Colors matching design
private val OrangePrimary = Color(0xFFFF6B00)
private val OrangeGradientStart = Color(0xFFFF5E00)
private val OrangeGradientEnd = Color(0xFFFF9E00)
private val BackgroundColor = Color(0xFFFAF8F5)
private val DarkText = Color(0xFF1F1A17)
private val SubtitleText = Color(0xFF8C857B)
private val MaleTagBg = Color(0xFFFFF6D6)
private val MaleTagText = Color(0xFFB45309)
private val FemaleTagBg = Color(0xFFFCE7F3)
private val FemaleTagText = Color(0xFFBE185D)
private val EmergencyBadgeBg = Color(0xFFEF4444)
private val VaccinatedBadgeBg = Color(0xFFE6F4EA)
private val VaccinatedBadgeText = Color(0xFF16A34A)

// Data Models
data class RecommendedPetItem(
    val id: String,
    val name: String,
    val breedAndAge: String,
    val location: String,
    val gender: String, // "Đực" or "Cái"
    val imageUrl: String,
    val isFavorite: Boolean = false
)

data class NearbyPetItem(
    val id: String,
    val name: String,
    val breedAndAge: String,
    val locationWithDistance: String,
    val imageUrl: String,
    val emergencyBadge: String? = null,
    val vaccinatedBadge: String? = null,
    val isFavorite: Boolean = false
)

@Composable
fun DashboardScreen(
    initialTab: Int = 0,
    userName: String = "Hưng ✨",
    onPetClick: (String) -> Unit = {},
    onSeeAllRecommendedClick: () -> Unit = {},
    onSeeAllNearbyClick: () -> Unit = {},
    onChangePassword: () -> Unit = {},
    onNavigateToAdminOps: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var searchText by rememberSaveable { mutableStateOf("") }
    var selectedBottomTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }

    // Xử lý nút Back hệ thống: Nếu đang ở tab khác Trang chủ (tab 0) thì về Trang chủ
    BackHandler(enabled = selectedBottomTab != 0) {
        selectedBottomTab = 0
    }

    // Mock Data cho "Gợi ý dành cho bạn"
    val recommendedPets = remember {
        listOf(
            RecommendedPetItem(
                id = "DV001",
                name = "Coco (Mít Mật)",
                breedAndAge = "Corgi • 2 Tuổi",
                location = "Cầu Giấy, Hà Nội",
                gender = "Đực",
                imageUrl = "https://images.unsplash.com/photo-1612536057832-2ff7ead7819c?q=80&w=600&auto=format&fit=crop",
                isFavorite = false
            ),
            RecommendedPetItem(
                id = "DV002",
                name = "Milo (Bông)",
                breedAndAge = "Persian • 1 Tuổi",
                location = "Ba Đình, Hà Nội",
                gender = "Cái",
                imageUrl = "https://images.unsplash.com/photo-1574144611937-0df059b5ef3e?q=80&w=600&auto=format&fit=crop",
                isFavorite = true
            ),
            RecommendedPetItem(
                id = "DV003",
                name = "Bông",
                breedAndAge = "Mèo Xiêm • 3 Tháng",
                location = "Đống Đa, Hà Nội",
                gender = "Đực",
                imageUrl = "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?q=80&w=600&auto=format&fit=crop",
                isFavorite = false
            )
        )
    }

    // Mock Data cho "Gần bạn nhất" (Hiển thị 1 động vật)
    val nearbyPet = remember {
        NearbyPetItem(
            id = "DV004",
            name = "Luna (Gấu Bông)",
            breedAndAge = "Samoyed thuần chủng • 3 Tuổi",
            locationWithDistance = "Tây Hồ, Hà Nội (1.2 km)",
            imageUrl = "https://images.unsplash.com/photo-1537151608828-ea2b11777ee8?q=80&w=600&auto=format&fit=crop",
            emergencyBadge = "Khẩn cấp",
            vaccinatedBadge = "Đã tiêm chủng",
            isFavorite = false
        )
    }

    val context = LocalContext.current
    val isAdmin = remember(context) { UserPreferences.isAdmin(context) }
    val currentUserName = remember(context) { UserPreferences.getUserName(context) }
    val currentUserEmail = remember(context) { UserPreferences.getUserEmail(context) }

    Scaffold(
        bottomBar = {
            DashboardBottomNavigation(
                selectedTab = selectedBottomTab,
                onTabSelected = { selectedBottomTab = it }
            )
        },
        containerColor = BackgroundColor
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedBottomTab) {
                3 -> {
                    ProfileScreen(
                        userName = currentUserName,
                        userEmail = currentUserEmail,
                        isAdmin = isAdmin,
                        onChangePassword = onChangePassword,
                        onNavigateToAdminOps = onNavigateToAdminOps,
                        onLogout = onLogout
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        // 1. Header Bar
                        DashboardHeader(userName = userName)

                        Spacer(modifier = Modifier.height(16.dp))

                        // 2. Search & Filter Bar
                        DashboardSearchBar(
                            query = searchText,
                            onQueryChange = { searchText = it }
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // 3. Promotional Banner Card
                        DashboardBanner()

                        Spacer(modifier = Modifier.height(24.dp))

                        // 4. Section: Gợi ý dành cho bạn
                        SectionHeader(
                            title = "Gợi ý dành cho bạn",
                            onSeeAllClick = onSeeAllRecommendedClick
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(recommendedPets, key = { it.id }, contentType = { "recommended_pet" }) { pet ->
                                RecommendedPetCard(
                                    pet = pet,
                                    onClick = { onPetClick(pet.id) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // 5. Section: Gần bạn nhất 🔴 (Hiển thị 1 động vật)
                        SectionHeaderWithRedDot(
                            title = "Gần bạn nhất",
                            onSeeAllClick = onSeeAllNearbyClick
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        NearbyPetCard(
                            pet = nearbyPet,
                            onClick = { onPetClick(nearbyPet.id) }
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ---------------------- SUB-COMPONENTS ---------------------- //

@Composable
private fun DashboardHeader(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Avatar Logo Box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF3E0))
                    .border(1.5.dp, Color(0xFFFFE0B2), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "App Logo",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Chào buổi sáng,",
                    fontSize = 13.sp,
                    color = SubtitleText,
                    fontWeight = FontWeight.Normal
                )
                Text(
                    text = userName,
                    fontSize = 19.sp,
                    color = DarkText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Bell Notification Button
        Box(
            modifier = Modifier
                .size(44.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Thông báo",
                tint = DarkText,
                modifier = Modifier.size(22.dp)
            )

            // Red Dot Indicator
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .align(Alignment.TopEnd)
                    .padding(end = 10.dp, top = 10.dp)
                    .background(Color(0xFFEF4444), CircleShape)
            )
        }
    }
}

@Composable
private fun DashboardSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Search Input Box
        Box(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .shadow(1.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = SubtitleText,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                if (query.isEmpty()) {
                    Text(
                        text = "Tìm kiếm bé cún, bé mèo, giống loài...",
                        color = SubtitleText,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(
                        color = DarkText,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Filter Button
        Box(
            modifier = Modifier
                .size(52.dp)
                .shadow(1.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = "Filter",
                tint = DarkText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun DashboardBanner() {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(OrangeGradientStart, OrangeGradientEnd)
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cột bên trái: Badge & Tiêu đề
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Tag Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "CỨU TRỢ & NHẬN NUÔI",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(
                        text = "Mỗi bé boss đều xứng đáng có một mái ấm 🏠",
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Hơn 45+ bé đang tìm chủ tại trạm Hà Nội",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }
            }

            // Nút "Tìm hiểu" bên phải (Bấm để mở trình duyệt dẫn đến link website)
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://hanoipetadoption.com/"))
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = DarkText
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Tìm hiểu",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Text(
            text = "Xem tất cả",
            fontSize = 13.sp,
            color = SubtitleText,
            modifier = Modifier.clickable { onSeeAllClick() }
        )
    }
}

@Composable
private fun SectionHeaderWithRedDot(
    title: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color(0xFFEF4444), CircleShape)
            )
        }

        Text(
            text = "Xem tất cả",
            fontSize = 13.sp,
            color = SubtitleText,
            modifier = Modifier.clickable { onSeeAllClick() }
        )
    }
}

@Composable
private fun RecommendedPetCard(
    pet: RecommendedPetItem,
    onClick: () -> Unit
) {
    var isFav by rememberSaveable(pet.id) { mutableStateOf(pet.isFavorite) }

    Card(
        modifier = Modifier
            .width(180.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Image Box with Heart Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                AsyncImage(
                    model = pet.imageUrl,
                    contentDescription = pet.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Heart Overlay Button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.85f))
                        .clickable { isFav = !isFav },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFav) Color(0xFFEF4444) else SubtitleText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Name & Gender Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pet.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Gender Badge
                val isMale = pet.gender.equals("Đực", ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isMale) MaleTagBg else FemaleTagBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = pet.gender,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isMale) MaleTagText else FemaleTagText
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Breed & Age
            Text(
                text = pet.breedAndAge,
                fontSize = 12.sp,
                color = SubtitleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Location
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location",
                    tint = OrangePrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = pet.location,
                    fontSize = 12.sp,
                    color = SubtitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NearbyPetCard(
    pet: NearbyPetItem,
    onClick: () -> Unit
) {
    var isFav by rememberSaveable(pet.id) { mutableStateOf(pet.isFavorite) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Image Container with "Khẩn cấp" Badge
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                AsyncImage(
                    model = pet.imageUrl,
                    contentDescription = pet.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                pet.emergencyBadge?.let { badgeText ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(EmergencyBadgeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Right Detail Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Name & Favorite Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pet.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFav) Color(0xFFEF4444) else SubtitleText,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { isFav = !isFav }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Breed & Age
                Text(
                    text = pet.breedAndAge,
                    fontSize = 12.5.sp,
                    color = SubtitleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Location with Distance
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = OrangePrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = pet.locationWithDistance,
                        fontSize = 12.sp,
                        color = SubtitleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Vaccinated Badge Tag
                pet.vaccinatedBadge?.let { badge ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(VaccinatedBadgeBg)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badge,
                            color = VaccinatedBadgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // 1. White Navigation Bar Surface at bottom
        Surface(
            shadowElevation = 10.dp,
            color = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab 0: Trang chủ
                BottomNavItem(
                    icon = Icons.Default.Home,
                    label = "Trang chủ",
                    isSelected = selectedTab == 0,
                    onClick = { onTabSelected(0) }
                )

                // Tab 1: Khám phá
                BottomNavItem(
                    icon = Icons.Outlined.Search,
                    label = "Khám phá",
                    isSelected = selectedTab == 1,
                    onClick = { onTabSelected(1) }
                )

                // Placeholder for Center Floating Button
                Spacer(modifier = Modifier.width(60.dp))

                // Tab 2: Yêu thích
                BottomNavItem(
                    icon = Icons.Outlined.FavoriteBorder,
                    label = "Yêu thích",
                    isSelected = selectedTab == 2,
                    onClick = { onTabSelected(2) }
                )

                // Tab 3: Cá nhân
                BottomNavItem(
                    icon = Icons.Outlined.Person,
                    label = "Cá nhân",
                    isSelected = selectedTab == 3,
                    onClick = { onTabSelected(3) }
                )
            }
        }

        // 2. Center Floating Camera Button floating prominent above the bar
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(62.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(OrangeGradientStart, OrangeGradientEnd)
                    )
                )
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = "Camera",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) OrangePrimary else SubtitleText,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) OrangePrimary else SubtitleText
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    SafePawsTheme {
        DashboardScreen()
    }
}
