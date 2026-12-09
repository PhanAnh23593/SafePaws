package com.hanoipetadoption.features.admin.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hanoipetadoption.R
import com.hanoipetadoption.core.data.model.DongVat
import java.util.Locale
import com.hanoipetadoption.features.admin.model.AnimalRecordInput
import com.hanoipetadoption.features.admin.model.RecordPetItem
import com.hanoipetadoption.features.admin.validation.parseAnimalWeight
import com.hanoipetadoption.features.admin.validation.validateAnimalRecord
import com.hanoipetadoption.ui.components.DatePickerBottomSheet
import com.hanoipetadoption.ui.components.PrimaryButton
import com.hanoipetadoption.ui.theme.*
import java.util.Calendar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnimalRecordForm(
    onBack: () -> Unit,
    initialRecord: RecordPetItem? = null,
    onUpdate: (RecordPetItem) -> Unit = {},
    newRecordNumber: Int = 1,
    onCreate: ((RecordPetItem) -> Unit)? = null,
) {
    val pet = initialRecord?.pet
    val today = remember { Calendar.getInstance() }
    val initialDateParts = pet?.ngayTiepNhan?.split("-")
    val initialDay = initialDateParts?.getOrNull(2)?.toIntOrNull() ?: today.get(Calendar.DAY_OF_MONTH)
    val initialMonth = initialDateParts?.getOrNull(1)?.toIntOrNull() ?: (today.get(Calendar.MONTH) + 1)
    val initialYear = initialDateParts?.getOrNull(0)?.toIntOrNull() ?: today.get(Calendar.YEAR)
    var healthNote by rememberSaveable { mutableStateOf(pet?.tinhTrangSucKhoe.orEmpty()) }
    var personalityNote by rememberSaveable { mutableStateOf(initialRecord?.personalityNote.orEmpty()) }
    var healthFlags by rememberSaveable { mutableStateOf(initialRecord?.healthFlags ?: emptyList<String>()) }
    val rescueCode by rememberSaveable { mutableStateOf(pet?.maYeuCau.orEmpty()) }
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf(pet?.ten.orEmpty()) }
    var breed by rememberSaveable { mutableStateOf(pet?.giong.orEmpty()) }
    var age by rememberSaveable { mutableStateOf(pet?.tuoi.orEmpty()) }
    var weight by rememberSaveable { mutableStateOf(pet?.canNang?.toString().orEmpty()) }
    var coat by rememberSaveable { mutableStateOf(pet?.mauSac.orEmpty()) }
    val errors = remember { mutableStateMapOf<String, String>() }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    fun clearError(key: String) { errors.remove(key) }
    var source by rememberSaveable { mutableStateOf(
        when {
            pet == null -> "Người dân bàn giao"
            pet.maYeuCau != null -> "Ca cứu hộ"
            else -> pet.nguonTiepNhan
        }
    ) }
    var status by rememberSaveable { mutableIntStateOf(listOf("Sẵn sàng nhận nuôi", "Đang điều trị", "Chờ bàn giao", "Đang cách ly", "Chờ xét duyệt đơn").indexOf(initialRecord?.statusTag).coerceAtLeast(0)) }
    var species by rememberSaveable { mutableIntStateOf(when (pet?.loai) { null, "Cho", "Chó" -> 0; "Meo", "Mèo" -> 1; else -> 2 }) }
    var gender by rememberSaveable { mutableIntStateOf(if (pet?.gioiTinh in listOf("Cai", "Cái")) 1 else 0) }
    var rating by rememberSaveable { mutableIntStateOf(initialRecord?.ratingText?.substringBefore("/")?.toIntOrNull()?.coerceIn(1, 5) ?: 3) }
    var photo by rememberSaveable { mutableStateOf(pet?.hinhAnh?.takeIf { it.isNotBlank() }) }
    var date by rememberSaveable { mutableStateOf(if (pet == null) "" else "%02d/%02d/%04d".format(initialDay, initialMonth, initialYear)) }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var day by rememberSaveable { mutableIntStateOf(initialDay) }
    var month by rememberSaveable { mutableIntStateOf(initialMonth) }
    var year by rememberSaveable { mutableIntStateOf(initialYear) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            photo = uri.toString()
            clearError("photo")
        }
    }
    val statuses = listOf("Sẵn sàng nhận nuôi", "Đang điều trị", "Chờ bàn giao", "Đang cách ly", "Chờ xét duyệt đơn")
    val statusIcons = listOf(R.drawable.verify, R.drawable.bandage, R.drawable.clock, R.drawable.shield_user)
    val statusColors = listOf(AnimalReadyGreen, AnimalTreatmentGold, Brown, AnimalIsolationRed)
    BackHandler(onBack = onBack)
    Scaffold(
        containerColor = NeutralBackground,
        topBar = {
            TopAppBar(
                title = { Text(if (pet == null) "Thêm hồ sơ động vật" else "Sửa hồ sơ động vật", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AnimalFormText) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Quay lại", tint = AnimalFormText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NeutralBackground)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(scrollState).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            RecordSection {
                Text("MÃ HỒ SƠ ĐỘNG VẬT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AnimalFormMuted)
                Surface(shape = RoundedCornerShape(24.dp), color = AnimalFormCode) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.lock), null, Modifier.size(18.dp), tint = AnimalFormMuted)
                        Spacer(Modifier.width(6.dp))
                        Text(initialRecord?.code ?: "Cấp tự động khi lưu", fontWeight = FontWeight.SemiBold, color = AnimalFormText)
                    }
                }
                HorizontalDivider(color = AnimalFormDivider, modifier = Modifier.padding(vertical = 4.dp))
                Text("Thay đổi tình trạng hiện tại (Trạng thái):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AnimalFormMuted)
                if (status == 4) Text("Trạng thái hiện tại: Chờ xét duyệt đơn", color = Brown, fontSize = 13.sp)
                (0..1).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        (0..1).forEach { col ->
                            val index = row * 2 + col
                            RecordPill(statuses[index], status == index, { status = index },
                                Modifier.weight(1f), statusIcons[index], statusColors[index], fontSize = 12)
                        }
                    }
                }
            }
            RecordSection {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RecordHeading("Ảnh đại diện *", R.drawable.profile_circle, Modifier.weight(1f))
                    Surface(shape = CircleShape, color = AnimalFormCode) {
                        Text("Bắt buộc", Modifier.padding(horizontal = 9.dp, vertical = 4.dp), fontSize = 10.sp, color = AnimalFormMuted, fontWeight = FontWeight.Bold)
                    }
                }
                RecordError(errors["photo"])
                Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(142.dp)) {
                        if (photo != null) {
                            AsyncImage(photo, "Ảnh đại diện động vật", Modifier.fillMaxSize().clip(CircleShape).clickable { picker.launch("image/*") }, contentScale = ContentScale.Crop)
                        } else {
                            Box(Modifier.fillMaxSize().clip(CircleShape).background(AnimalFormField).clickable { picker.launch("image/*") }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Pets, "Chọn ảnh đại diện", Modifier.size(52.dp), tint = AnimalFormPlaceholder)
                            }
                        }
                        FilledIconButton(onClick = { picker.launch("image/*") }, modifier = Modifier.align(Alignment.BottomEnd).size(42.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrimaryOrange, contentColor = Color.White)) {
                            Icon(Icons.Default.PhotoCamera, "Thay đổi ảnh")
                        }
                    }
                }
            }
            RecordSection {
                RecordHeading("Thông tin nhận dạng cơ bản", R.drawable.id_card)
                RecordField("Tên bé (Tên) *", "Ví dụ: Milo, Bơ, Đậu Phộng...", editIcon = true,
                    value = name, onValueChange = { name = it; clearError("name") }, errorMessage = errors["name"])
                RecordLabel("Loài động vật *")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Chó", "Mèo", "Khác").forEachIndexed { index, label ->
                        RecordPill(label, species == index, { species = index }, Modifier.weight(1f),
                            listOf(R.drawable.dog, R.drawable.cat, R.drawable.category)[index])
                    }
                }
                RecordField("Giống loài (Giống) *", "Ví dụ: Corgi lai, Mèo ta, Poodle...",
                    value = breed, onValueChange = { breed = it; clearError("breed") }, errorMessage = errors["breed"])
                RecordLabel("Giới tính *")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Đực ♂", "Cái ♀").forEachIndexed { index, label ->
                        RecordPill(label, gender == index, { gender = index }, Modifier.weight(1f),
                            selectedColor = AnimalFormCode, selectedText = Brown)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RecordField("Tuổi *", "1 tuổi/3 th", Modifier.weight(1f), value = age,
                        onValueChange = { age = it; clearError("age") }, errorMessage = errors["age"])
                    RecordField("Cân nặng *", "3.5", Modifier.weight(1f), numeric = true, suffix = "kg", value = weight,
                        onValueChange = { weight = it; clearError("weight") }, errorMessage = errors["weight"])
                    RecordField("Màu sắc *", "Vàng kem...", Modifier.weight(1f), value = coat,
                        onValueChange = { coat = it; clearError("coat") }, errorMessage = errors["coat"])
                }
            }
            RecordSection {
                RecordHeading("Nguồn gốc & Tiếp nhận", R.drawable.task)
                RecordLabel("Ngày tiếp nhận *")
                Surface(onClick = { showDate = true }, shape = CircleShape, color = AnimalFormField, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.birthday), null, Modifier.size(22.dp), tint = Brown)
                        Spacer(Modifier.width(12.dp))
                        Text(date.ifEmpty { "Chọn ngày tiếp nhận" }, color = AnimalFormText)
                    }
                }
                RecordError(errors["date"])
                RecordLabel("Nguồn tiếp nhận *")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Ca cứu hộ", "Người dân bàn giao", "Trạm tiếp nhận trực tiếp").forEach { option ->
                        RecordPill(option, source == option, { source = option; clearError("rescue") }, selectedColor = AnimalFormSource,
                            selectedText = AnimalFormMuted, fontSize = 11, compact = true)
                    }
                }
                if (source == "Ca cứu hộ") {
                    Surface(shape = RoundedCornerShape(20.dp), color = AnimalFormField) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Chọn ca cứu hộ", fontWeight = FontWeight.SemiBold, color = AnimalFormText)
                            Text(if (rescueCode.isNotBlank()) "Ca cứu hộ #$rescueCode" else "Chưa có dữ liệu ca cứu hộ để lựa chọn.", fontSize = 12.sp, color = AnimalFormMuted)
                            RecordError(errors["rescue"])
                        }
                    }
                }
            }
            RecordSection {
                RecordHeading("Sức khỏe & Tính cách", R.drawable.vaccine)
                RecordLabel("Tình trạng sức khỏe & Tiêm phòng *")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Đã tiêm vắc-xin", "Đã tẩy giun", "Đã triệt sản", "Âm tính Care/Parvo", "Đang điều trị ngoài da").forEach { label ->
                        val checked = label in healthFlags
                        RecordPill(label, checked, { healthFlags = if (checked) healthFlags - label else healthFlags + label }, icon = if (checked) R.drawable.verify else null,
                            selectedColor = AnimalReadyGreen, fontSize = 12, compact = true, checkbox = !checked)
                    }
                }
                Surface(shape = RoundedCornerShape(28.dp), color = AnimalFormField) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            RecordLabel("Mức độ thân thiện *", Modifier.weight(1f))
                            Text("$rating/5 – " + listOf("Cần không gian riêng", "Còn dè dặt", "Đang làm quen", "Thân thiện", "Rất quấn người")[rating - 1],
                                Modifier.weight(1f), color = Brown, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row {
                            (1..5).forEach { value ->
                                IconButton(onClick = { rating = value }, modifier = Modifier.size(44.dp)) {
                                    Icon(Icons.Default.Star, "Mức thân thiện $value trên 5", Modifier.size(34.dp),
                                        tint = if (value <= rating) TertiaryYellow else AnimalFormPlaceholder)
                                }
                            }
                        }
                    }
                }
                RecordField("Ghi chú sức khỏe", "Tình trạng hoặc lưu ý chăm sóc", singleLine = false, value = healthNote, onValueChange = { healthNote = it })
                RecordField("Ghi chú tính cách", "Thói quen, sở thích của bé", singleLine = false, value = personalityNote, onValueChange = { personalityNote = it })
            }
            if (errors.isNotEmpty()) {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.errorContainer) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, null, tint = AnimalIsolationRed)
                        Spacer(Modifier.width(10.dp))
                        Text("Vui lòng kiểm tra các thông tin được đánh dấu.", color = AnimalIsolationRed, fontSize = 13.sp)
                    }
                }
            }
            PrimaryButton(
                text = if (pet == null) "Lưu hồ sơ bé" else "Sửa hồ sơ bé",
                onClick = {
                    errors.clear()
                    errors.putAll(validateAnimalRecord(AnimalRecordInput(
                        name = name, breed = breed, age = age, weight = weight, coat = coat,
                        photo = photo, date = date, source = source, rescueCode = rescueCode,
                    )))
                    val weightNumber = parseAnimalWeight(weight)
                    val selectedPhoto = photo
                    if (errors.isNotEmpty()) {
                        scope.launch { scrollState.animateScrollTo(0) }
                    } else if (weightNumber != null && selectedPhoto != null) {
                        val currentYear = today.get(Calendar.YEAR)
                        val receptionSource = if (source == "Ca cứu hộ") "Ca cứu hộ #$rescueCode" else source
                        val savedPet = DongVat(
                            maDongVat = pet?.maDongVat ?: String.format(Locale.ROOT, "DV%03d", newRecordNumber),
                            maYeuCau = if (source == "Ca cứu hộ") rescueCode else null,
                            ten = name.trim(),
                            loai = listOf("Cho", "Meo", "Khac")[species],
                            giong = breed.trim(),
                            gioiTinh = if (gender == 0) "Duc" else "Cai",
                            tuoi = age.trim(),
                            mauSac = coat.trim(),
                            canNang = weightNumber,
                            ngayTiepNhan = String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day),
                            nguonTiepNhan = receptionSource,
                            tinhTrangSucKhoe = healthNote,
                            thanThienVoiNguoi = pet?.thanThienVoiNguoi,
                            thanThienVoiCho = pet?.thanThienVoiCho,
                            thanThienVoiMeo = pet?.thanThienVoiMeo,
                            trangThaiNhanNuoi = pet?.trangThaiNhanNuoi ?: "Chua nhan nuoi",
                            hinhAnh = selectedPhoto,
                            tinhTrangHoSo = pet?.tinhTrangHoSo ?: "Day du",
                        )
                        val savedRecord = RecordPetItem(
                            code = initialRecord?.code ?: String.format(Locale.ROOT, "HDV-%04d-%04d", currentYear, newRecordNumber),
                            pet = savedPet,
                            daysAtStation = initialRecord?.daysAtStation ?: "Mới tiếp nhận",
                            statusTag = statuses[status],
                            medicalNote = healthNote,
                            ratingText = "$rating/5",
                            rescueLocationNote = receptionSource,
                            personalityNote = personalityNote,
                            healthFlags = healthFlags,
                        )
                        if (initialRecord != null) {
                            onUpdate(savedRecord)
                        } else if (onCreate != null) {
                            onCreate(savedRecord)
                        } else {
                            Toast.makeText(context, "Chức năng lưu hồ sơ chưa được kết nối.", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                leadingIcon = R.drawable.paw_print,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    if (showDate) DatePickerBottomSheet(
        initialDay = day, initialMonth = month, initialYear = year,
        title = "Chọn ngày tiếp nhận", onDismiss = { showDate = false },
        onDateConfirm = { d, m, y ->
            day = d
            month = m
            year = y
            date = "%02d/%02d/%04d".format(d, m, y)
            clearError("date")
            showDate = false
        }
    )
}

@Composable
private fun RecordSection(content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(32.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
private fun RecordLabel(label: String, modifier: Modifier = Modifier, heading: Boolean = false) {
    Text(buildAnnotatedString {
        label.forEach { char ->
            withStyle(SpanStyle(color = if (char == '*') AnimalIsolationRed else AnimalFormText)) { append(char) }
        }
    }, modifier, fontSize = if (heading) 18.sp else 13.sp, fontWeight = if (heading) FontWeight.Bold else FontWeight.SemiBold)
}

@Composable
private fun RecordHeading(title: String, icon: Int, modifier: Modifier = Modifier) {
    Row(modifier.padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(icon), null, Modifier.size(22.dp), tint = Brown)
        Spacer(Modifier.width(7.dp))
        RecordLabel(title, heading = true)
    }
}

@Composable
private fun RecordPill(
    label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier,
    icon: Int? = null, selectedColor: Color = PrimaryOrange, selectedText: Color = Color.White,
    fontSize: Int = 14, compact: Boolean = false, checkbox: Boolean = false
) {
    Surface(onClick = onClick, modifier = modifier, shape = CircleShape,
        color = if (selected) selectedColor else AnimalFormField,
        contentColor = if (selected) selectedText else AnimalFormMuted) {
        Row(Modifier.defaultMinSize(minHeight = if (compact) 32.dp else 42.dp).padding(horizontal = if (compact) 10.dp else 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(painterResource(icon), null, Modifier.size(if (compact) 16.dp else 20.dp))
                Spacer(Modifier.width(5.dp))
            } else if (checkbox) {
                Icon(Icons.Default.CheckBoxOutlineBlank, null, Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(label, fontSize = fontSize.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun RecordField(
    label: String, placeholder: String, modifier: Modifier = Modifier, singleLine: Boolean = true,
    numeric: Boolean = false, suffix: String? = null, editIcon: Boolean = false,
    value: String? = null, onValueChange: ((String) -> Unit)? = null, errorMessage: String? = null
) {
    var localValue by rememberSaveable { mutableStateOf("") }
    val fieldValue = value ?: localValue
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        RecordLabel(label)
        BasicTextField(fieldValue, { if (onValueChange != null) onValueChange(it) else localValue = it }, modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine, minLines = if (singleLine) 1 else 3,
            keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = AnimalFormText, fontSize = 14.sp),
            decorationBox = { inner ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(AnimalFormField).then(if (errorMessage != null) Modifier.border(1.dp, AnimalIsolationRed, RoundedCornerShape(24.dp)) else Modifier).padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (fieldValue.isEmpty()) Text(placeholder, color = AnimalFormPlaceholder, fontSize = 14.sp, maxLines = if (singleLine) 1 else 3)
                        inner()
                    }
                    if (suffix != null) Text(suffix, color = AnimalFormMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (editIcon) Icon(Icons.Default.Edit, null, Modifier.size(18.dp), tint = AnimalFormPlaceholder)
                }
            })
        RecordError(errorMessage)
    }
}

@Composable
private fun RecordError(message: String?) {
    if (message != null) Text(message, color = AnimalIsolationRed, style = MaterialTheme.typography.labelSmall)
}
