package com.hanoipetadoption.features.admin.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.hanoipetadoption.R
import com.hanoipetadoption.core.data.mock.MockPetDatabase
import com.hanoipetadoption.core.data.model.DongVat
import com.hanoipetadoption.core.utils.pageWindow
import com.hanoipetadoption.features.admin.data.mock.sampleAnimalRecords
import com.hanoipetadoption.features.admin.model.RecordPetItem
import com.hanoipetadoption.ui.theme.SafePawsTheme

// Colors
private val ScreenBg = Color(0xFFFAF8F5)
private val DarkText = Color(0xFF1F1A17)
private val SubtitleText = Color(0xFF8C857B)
private val OrangePrimary = Color(0xFFFF6B00)
private val TagReadyBg = Color(0xFFDCFCE7)
private val TagReadyText = Color(0xFF15803D)
private val TagTreatBg = Color(0xFFFEF3C7)
private val TagTreatText = Color(0xFFB45309)
private val TagReviewBg = Color(0xFFFFEDD5)
private val TagReviewText = Color(0xFFC2410C)
private val TagTransferBg = Color(0xFFFED7AA)
private val TagTransferText = Color(0xFF9A3412)
private val BtnEditBg = Color(0xFFF4F0EA)
private val BtnDeleteBg = Color(0xFFFEE2E2)
private val BtnDeleteText = Color(0xFFDC2626)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalRecordManagementScreen(
    onBackClick: () -> Unit = {},
    onAddPetClick: () -> Unit = {},
    onEditPetClick: (DongVat) -> Unit = {}
) {
    val context = LocalContext.current
    var showAdd by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryIndex by rememberSaveable { mutableIntStateOf(0) } // 0: Tất cả, 1: Chó, 2: Mèo

    var currentPage by rememberSaveable { mutableIntStateOf(1) }
    val pageSize = 4
    val listState = rememberLazyListState()

    var itemToDelete by remember { mutableStateOf<RecordPetItem?>(null) }

    // System Back
    BackHandler {
        onBackClick()
    }

    // Danh sách dữ liệu Mock lấy từ Core
    val baseList = remember { MockPetDatabase.getAllPets() }

    val recordList = remember(baseList) {
        sampleAnimalRecords(baseList).toMutableStateList()
    }

    var nextRecordNumber by rememberSaveable {
        mutableIntStateOf(
            maxOf(
                recordList.maxOfOrNull { it.code.substringAfterLast("-").toIntOrNull() ?: 0 } ?: 0,
                baseList.maxOfOrNull { it.maDongVat.removePrefix("DV").toIntOrNull() ?: 0 } ?: 0,
            ) + 1
        )
    }
    var editingCode by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    if (showAdd) {
        AddAnimalRecordScreen(
            onBack = { showAdd = false },
            newRecordNumber = nextRecordNumber,
            onCreate = { created ->
                recordList.add(0, created)
                nextRecordNumber++
                searchQuery = ""
                selectedCategoryIndex = 0
                currentPage = 1
                showAdd = false
                Toast.makeText(context, "Đã thêm hồ sơ bé ${created.pet.ten} thành công.", Toast.LENGTH_SHORT).show()
            },
        )
        return
    }
    val editingRecord = recordList.firstOrNull { it.code == editingCode }
    if (editingRecord != null) {
        androidx.compose.runtime.key(editingRecord.code) {
            EditAnimalRecordScreen(
                record = editingRecord,
                onBack = { editingCode = null },
                onUpdate = { updated ->
                    val index = recordList.indexOfFirst { it.code == updated.code }
                    if (index >= 0) {
                        recordList[index] = updated
                        editingCode = null
                        Toast.makeText(
                            context,
                            "Đã sửa hồ sơ bé ${updated.pet.ten} thành công.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Không tìm thấy hồ sơ cần sửa. Vui lòng thử lại.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }
        return
    }

    // Hộp thoại xác nhận xóa hồ sơ
    itemToDelete?.let { record ->
        DeleteConfirmationDialog(
            item = record,
            onConfirmDelete = {
                val deleted = recordList.remove(record)
                itemToDelete = null
                val message = if (deleted) {
                    "Đã xóa hồ sơ bé ${record.pet.ten} thành công."
                } else {
                    "Không tìm thấy hồ sơ cần xóa. Vui lòng thử lại."
                }
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            },
            onDismiss = { itemToDelete = null }
        )
    }

    // Thống kê số lượng thực tế từ cơ sở dữ liệu
    val records = recordList.toList()
    val totalCount = records.size
    val dogCount = records.count { it.pet.loai.equals("Cho", ignoreCase = true) }
    val catCount = records.count { it.pet.loai.equals("Meo", ignoreCase = true) }
    val readyCount = records.count { it.statusTag == "Sẵn sàng nhận nuôi" }
    val treatCount = records.count { it.statusTag == "Đang điều trị" }
    val reviewCount = records.count { it.statusTag == "Chờ xét duyệt đơn" || it.statusTag == "Chờ bàn giao" }

    // Lọc danh sách theo từ khóa tìm kiếm và danh mục
    val filteredList = remember(searchQuery, selectedCategoryIndex, records) {
        records.filter { item ->
            val matchCategory = when (selectedCategoryIndex) {
                1 -> item.pet.loai.equals("Cho", ignoreCase = true)
                2 -> item.pet.loai.equals("Meo", ignoreCase = true)
                else -> true
            }
            val matchQuery = searchQuery.isEmpty() ||
                    item.pet.ten.contains(searchQuery, ignoreCase = true) ||
                    item.code.contains(searchQuery, ignoreCase = true) ||
                    item.pet.giong.contains(searchQuery, ignoreCase = true)

            matchCategory && matchQuery
        }
    }

    val totalItems = filteredList.size
    val page = pageWindow(totalItems, currentPage, pageSize)
    val pagedList = filteredList.subList(page.fromIndex, page.toIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Quản Lý Hồ Sơ động vật",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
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
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(OrangePrimary)
                            .clickable { showAdd = true; onAddPetClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Thêm mới",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBg)
            )
        },
        containerColor = ScreenBg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // 1. Top Overview Stats Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverviewStatBadge(
                    modifier = Modifier.weight(1f),
                    number = "$totalCount",
                    label = "Tổng số bé",
                    bgColor = Color.White,
                    textColor = DarkText
                )
                OverviewStatBadge(
                    modifier = Modifier.weight(1f),
                    number = "• $readyCount",
                    label = "Sẵn sàng",
                    bgColor = TagReadyBg,
                    textColor = TagReadyText
                )
                OverviewStatBadge(
                    modifier = Modifier.weight(1f),
                    number = "• $treatCount",
                    label = "Điều trị",
                    bgColor = TagTreatBg,
                    textColor = TagTreatText
                )
                OverviewStatBadge(
                    modifier = Modifier.weight(1f),
                    number = "• $reviewCount",
                    label = "Chờ giao",
                    bgColor = TagReviewBg,
                    textColor = TagReviewText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Search Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .shadow(1.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = SubtitleText,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Tìm theo mã DV, tên bé, giống loài...",
                                color = SubtitleText,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it; currentPage = 1 },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(
                                color = DarkText,
                                fontSize = 13.5.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Filter Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(1.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Filter",
                        tint = DarkText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Filter Category Chips (LazyRow)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                val categories = listOf("Tất cả ($totalCount)", "Chó ($dogCount)", "Mèo ($catCount)")
                items(categories.size, key = { it }, contentType = { "category" }) { index ->
                    val isSelected = selectedCategoryIndex == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) OrangePrimary else Color.White)
                            .border(
                                1.dp,
                                if (isSelected) OrangePrimary else Color(0xFFEFECE6),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedCategoryIndex = index; currentPage = 1 }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Pets,
                                contentDescription = "Category",
                                tint = if (isSelected) Color.White else SubtitleText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = categories[index],
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else DarkText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Animal Record Cards List
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(pagedList, key = { it.code }, contentType = { "animal_record" }) { item ->
                    AnimalRecordCard(
                        item = item,
                        onEditClick = { editingCode = item.code; onEditPetClick(item.pet) },
                        onDeleteClick = { itemToDelete = item }
                    )
                }

                // 5. Pagination Footer (Conditional: <= 1 page -> hidden)
                item(key = "pagination", contentType = "pagination") {
                    Spacer(modifier = Modifier.height(8.dp))
                    PaginationFooter(
                        totalItems = totalItems,
                        pageSize = pageSize,
                        currentPage = page.page,
                        onPageChanged = { currentPage = it }
                    )
                }
            }
        }
    }
}

// ---------------------- SUB-COMPONENTS ---------------------- //

@Composable
private fun OverviewStatBadge(
    modifier: Modifier = Modifier,
    number: String,
    label: String,
    bgColor: Color,
    textColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, Color(0xFFF2ECE6), RoundedCornerShape(16.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = number,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = SubtitleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnimalRecordCard(
    item: RecordPetItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Bar: ID Code + Days at station + Status Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // ID Code Tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF4F0EA))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.code,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "• ${item.daysAtStation}",
                        fontSize = 11.sp,
                        color = SubtitleText
                    )
                }

                // Status Tag
                val (tagBg, tagText) = when (item.statusTag) {
                    "Sẵn sàng nhận nuôi" -> Pair(TagReadyBg, TagReadyText)
                    "Đang điều trị" -> Pair(TagTreatBg, TagTreatText)
                    "Chờ xét duyệt đơn" -> Pair(TagReviewBg, TagReviewText)
                    else -> Pair(TagTransferBg, TagTransferText)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(tagBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "• ${item.statusTag}",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tagText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Details Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pet Photo
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = item.pet.hinhAnh.takeIf { it.isNotBlank() } ?: "https://images.unsplash.com/photo-1543466835-00a7907e9de1?q=80&w=400&auto=format&fit=crop",
                        contentDescription = item.pet.ten,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Detail Column
                Column(modifier = Modifier.weight(1f)) {
                    // Name & Age Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.pet.ten,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = item.pet.tuoi,
                            fontSize = 12.sp,
                            color = SubtitleText
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    // Breed, Gender, Weight
                    Text(
                        text = "${item.pet.giong} • ${item.pet.gioiTinh} • ${item.pet.canNang} kg • ${item.pet.mauSac}",
                        fontSize = 11.5.sp,
                        color = SubtitleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Location / Rescue Source
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = OrangePrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = item.rescueLocationNote,
                            fontSize = 11.sp,
                            color = SubtitleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Medical Note Tag & Rating
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF3EFEA))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.medicalNote,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = item.ratingText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Edit Button
                Button(
                    onClick = onEditClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BtnEditBg,
                        contentColor = DarkText
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = DarkText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chỉnh sửa",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Delete Button
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BtnDeleteBg)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = BtnDeleteText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ---------------------- DELETE CONFIRMATION DIALOG ---------------------- //

@Composable
private fun DeleteConfirmationDialog(
    item: RecordPetItem,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Top Trash Icon Header
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF2F2)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.trash_delete),
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Title
                Text(
                    text = "Xác nhận xóa hồ sơ?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3. Description text with annotated string
                val annotatedString = buildAnnotatedString {
                    append("Bạn có chắc chắn muốn xóa hồ sơ của bé ")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = DarkText)) {
                        append(item.pet.ten)
                    }
                    append(" (")
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = com.hanoipetadoption.ui.theme.Brown)) {
                        append("#${item.pet.maDongVat}")
                    }
                    append(") khỏi hệ thống? Dữ liệu trong bảng ")

                    pushStyle(SpanStyle(background = Color(0xFFF4F0EA), fontWeight = FontWeight.Medium, color = DarkText))
                    append(" DONG_VAT ")
                    pop()
                    append(" sẽ bị gỡ bỏ vĩnh viễn và không thể khôi phục.")
                }

                Text(
                    text = annotatedString,
                    fontSize = 14.sp,
                    color = com.hanoipetadoption.ui.theme.AnimalFormMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 4. Action Buttons Row (Hủy bỏ & Xác nhận xóa)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF5F5F5),
                            contentColor = Color(0xFF3D2E24)
                        ),
                        shape = RoundedCornerShape(25.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Hủy bỏ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3D2E24)
                        )
                    }

                    Button(
                        onClick = onConfirmDelete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEF4444),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(25.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.trash_can),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Xác nhận xóa",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- PAGINATION FOOTER ---------------------- //

@Composable
private fun PaginationFooter(
    totalItems: Int,
    pageSize: Int,
    currentPage: Int,
    onPageChanged: (Int) -> Unit
) {
    val totalPages = (totalItems + pageSize - 1) / pageSize

    // Nếu chỉ có 1 trang hoặc 0 trang -> Không hiện thanh chọn trang
    if (totalPages <= 1) return

    val startIndex = ((currentPage - 1) * pageSize) + 1
    val endIndex = minOf(currentPage * pageSize, totalItems)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Trang $currentPage / $totalPages (Hiển thị $startIndex – $endIndex trên $totalItems hồ sơ)",
            fontSize = 11.5.sp,
            color = SubtitleText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nếu có >= 3 trang thì hiển thị nút về trang đầu (|<) và lùi (<)
            if (totalPages >= 3) {
                PaginationIconButton(
                    iconRes = R.drawable.back_to_first_page,
                    enabled = currentPage > 1,
                    onClick = { onPageChanged(1) }
                )
                PaginationIconButton(
                    iconRes = R.drawable.back,
                    enabled = currentPage > 1,
                    onClick = { if (currentPage > 1) onPageChanged(currentPage - 1) }
                )
            }

            // Hiển thị số trang tùy theo tổng số trang
            when {
                totalPages == 2 -> {
                    PaginationNumberButton(text = "1", isSelected = currentPage == 1, onClick = { onPageChanged(1) })
                    PaginationNumberButton(text = "2", isSelected = currentPage == 2, onClick = { onPageChanged(2) })
                }
                totalPages >= 3 -> {
                    val pagesToShow = listOf(1, 2)
                    for (p in pagesToShow) {
                        if (p <= totalPages) {
                            PaginationNumberButton(
                                text = p.toString(),
                                isSelected = currentPage == p,
                                onClick = { onPageChanged(p) }
                            )
                        }
                    }
                    if (totalPages > 2) {
                        Text(
                            text = "...",
                            fontSize = 12.sp,
                            color = SubtitleText,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }

            // Nếu có >= 3 trang thì hiển thị nút tiến (>) và đến cuối (>|)
            if (totalPages >= 3) {
                PaginationIconButton(
                    iconRes = R.drawable.next,
                    enabled = currentPage < totalPages,
                    onClick = { if (currentPage < totalPages) onPageChanged(currentPage + 1) }
                )
                PaginationIconButton(
                    iconRes = R.drawable.skip_to_last_page,
                    enabled = currentPage < totalPages,
                    onClick = { onPageChanged(totalPages) }
                )
            }
        }
    }
}

@Composable
private fun PaginationIconButton(
    iconRes: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (enabled) Color(0xFFF4F0EA) else Color(0xFFFAF8F5))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = if (enabled) DarkText else SubtitleText.copy(alpha = 0.3f),
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun PaginationNumberButton(
    text: String,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (isSelected) OrangePrimary else Color(0xFFF4F0EA))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else DarkText
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AnimalRecordManagementScreenPreview() {
    SafePawsTheme {
        AnimalRecordManagementScreen()
    }
}
