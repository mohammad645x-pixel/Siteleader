package com.example.sitelead

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.ApartmentEntity

@Composable
internal fun ApartmentSelectionScreen(floorName: String?, apartments: List<ApartmentEntity>, activeApartmentId: String?, arabic: Boolean, onSelect: (ApartmentEntity) -> Unit, onAdd: (String) -> Unit, feedback: String?) {
    var number by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SiteLeadSection(if (arabic) "اختيار الشقة" else "Apartment Selection", "${if (arabic) "الطابق المحدد" else "Selected floor"}: ${floorName ?: "—"}")
        if (apartments.isEmpty()) Text(if (arabic) "لا توجد شقق مسجلة في هذا الطابق." else "No apartments are registered on this floor.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        apartments.forEach { apartment -> SiteLeadSelectCard("${if (arabic) "الشقة" else "Apartment"} ${apartment.unitNumber}", if (activeApartmentId == apartment.id) if (arabic) "الشقة النشطة" else "Active apartment" else if (arabic) "اضغط لفتح أعمال HVAC" else "Select to open HVAC works", activeApartmentId == apartment.id, arabic) { onSelect(apartment) } }
        OutlinedTextField(number, { number = it }, Modifier.fillMaxWidth(), label = { Text(if (arabic) "رقم الشقة" else "Apartment number") }, singleLine = true)
        Button(onClick = { if (number.isNotBlank()) { onAdd(number.trim()); number = "" } }, enabled = number.isNotBlank(), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (arabic) "إضافة شقة" else "Add Apartment") }
        SiteLeadFeedback(feedback)
    }
}
