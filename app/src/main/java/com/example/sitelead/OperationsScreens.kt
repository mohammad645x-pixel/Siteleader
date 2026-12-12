package com.example.sitelead

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sitelead.data.*
import com.example.sitelead.ui.theme.SiteLeadCardShape

private fun attendanceStatusLabel(status: String, arabic: Boolean): String = when (status) {
    AttendanceStatus.PRESENT -> if (arabic) "حاضر" else "Present"
    AttendanceStatus.ABSENT -> if (arabic) "غائب" else "Absent"
    AttendanceStatus.LATE -> if (arabic) "متأخر" else "Late"
    AttendanceStatus.LEAVE -> if (arabic) "إجازة" else "Leave"
    else -> status
}

private fun taskStatusLabel(status: String, arabic: Boolean): String = when (status) {
    HvacTaskStatus.PENDING -> if (arabic) "لم يبدأ" else "Not Started"
    HvacTaskStatus.IN_PROGRESS -> if (arabic) "قيد التنفيذ" else "In Progress"
    HvacTaskStatus.ON_HOLD -> if (arabic) "متوقف" else "On Hold"
    HvacTaskStatus.COMPLETED -> if (arabic) "مكتمل" else "Completed"
    else -> status
}

@Composable
internal fun AttendanceScreen(
    workers: List<WorkerEntity>,
    attendance: List<AttendanceRecordEntity>,
    arabic: Boolean,
    feedback: String?,
    tasks: List<HvacWorkTaskEntity>,
    workerWorkLog: List<WorkerWorkLogRow>,
    siteSelected: Boolean,
    onAssignTask: (HvacWorkTaskEntity, String) -> Unit,
    onUnassignTask: (HvacWorkTaskEntity, String) -> Unit,
    onAddWorker: (String, String) -> Unit,
    onMark: (WorkerEntity, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    val statusLabels = listOf(
        AttendanceStatus.PRESENT to if (arabic) "حاضر" else "Present",
        AttendanceStatus.ABSENT to if (arabic) "غائب" else "Absent",
        AttendanceStatus.LATE to if (arabic) "متأخر" else "Late",
        AttendanceStatus.LEAVE to if (arabic) "إجازة" else "Leave"
    )
    val recordsByWorker = attendance.associateBy { it.workerId }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SiteLeadPageHeader(if (arabic) "إدارة الفريق" else "TEAM MANAGEMENT", if (arabic) "حضور العمال" else "Worker attendance", if (arabic) "${attendance.size} سجل حضور من أصل ${workers.size} عامل" else "${attendance.size} attendance records · ${workers.size} workers")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SiteLeadCountCard(if (arabic) "إجمالي العمال" else "Workers", workers.size.toString(), Modifier.weight(1f))
            SiteLeadCountCard(if (arabic) "سجلات اليوم" else "Marked today", attendance.size.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.tertiary)
        }
        if (!siteSelected) {
            Text(if (arabic) "اختر موقعاً أولاً لإدارة العمال والحضور." else "Select a site first to manage workers and attendance.", color = MaterialTheme.colorScheme.error)
        }
        if (workers.isEmpty()) {
            Text(
                if (arabic) "لا يوجد عمال في الموقع الحالي. أضف العامل الأول أدناه." else "No workers are registered for the active site. Add the first worker below.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        workers.forEach { worker ->
            val currentStatus = recordsByWorker[worker.id]?.status
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(worker.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${worker.employeeCode} · ${currentStatus?.let { attendanceStatusLabel(it, arabic) } ?: if (arabic) "لم يسجل بعد" else "Not marked"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    statusLabels.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { (status, label) ->
                                FilterChip(
                                    selected = currentStatus == status,
                                    onClick = { onMark(worker, status) },
                                    label = { Text(label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider()
        Text(if (arabic) "إضافة عامل" else "Add Worker", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
            value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text(if (arabic) "اسم العامل" else "Worker name") }, singleLine = true
        )
        OutlinedTextField(
            value = code, onValueChange = { code = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text(if (arabic) "الرقم الوظيفي" else "Employee code") }, singleLine = true
        )
        Button(
            onClick = { onAddWorker(name.trim(), code.trim()); name = ""; code = "" },
            enabled = siteSelected && name.isNotBlank() && code.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) { Text(if (arabic) "حفظ العامل" else "Save worker") }
        HorizontalDivider()
        Text(if (arabic) "إسناد مهام الشقة المحددة" else "Assign tasks in the selected apartment", style = MaterialTheme.typography.titleLarge)
        Text(
            if (arabic) "اختر العامل لكل مهمة. يمكن تغيير الإسناد أو إلغاؤه، وسيظهر التغيير مباشرة في سجل العمل." else "Choose a worker for each task. Assignments can be changed or removed and are reflected in the live work log.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (tasks.isEmpty()) {
            Text(if (arabic) "لا توجد مهام في الشقة المحددة لإسنادها. اختر شقة وأضف مهام HVAC أولاً." else "There are no tasks in the selected apartment to assign. Select an apartment and add HVAC tasks first.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            tasks.forEach { task ->
                var menuExpanded by remember(task.id) { mutableStateOf(false) }
                var selectedWorkerId by remember(task.id) { mutableStateOf("") }
                val assignedWorkers = workerWorkLog.filter { it.taskId == task.id }
                val assignedWorkerIds = assignedWorkers.mapTo(mutableSetOf()) { it.workerId }
                val busyWorkerIds = workerWorkLog.asSequence()
                    .filter { it.taskId != task.id && it.taskStatus in setOf(HvacTaskStatus.PENDING, HvacTaskStatus.IN_PROGRESS, HvacTaskStatus.ON_HOLD) }
                    .map { it.workerId }
                    .toSet()
                val taskCanReceiveWorkers = task.status in setOf(HvacTaskStatus.PENDING, HvacTaskStatus.IN_PROGRESS, HvacTaskStatus.ON_HOLD)
                val eligibleWorkers = workers.filter { worker ->
                    taskCanReceiveWorkers &&
                        recordsByWorker[worker.id]?.status in setOf(AttendanceStatus.PRESENT, AttendanceStatus.LATE) &&
                        worker.id !in assignedWorkerIds &&
                        worker.id !in busyWorkerIds
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = SiteLeadCardShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (arabic) "الحالة: ${taskStatusLabel(task.status, true)}" else "Status: ${taskStatusLabel(task.status, false)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            if (assignedWorkers.isEmpty()) {
                                if (arabic) "لا يوجد عمال مسندون" else "No workers assigned"
                            } else {
                                (if (arabic) "العمال المسندون: " else "Assigned workers: ") +
                                    assignedWorkers.joinToString { it.workerName }
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Box {
                            OutlinedButton(onClick = { menuExpanded = true }, enabled = siteSelected && taskCanReceiveWorkers && eligibleWorkers.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text(workers.firstOrNull { it.id == selectedWorkerId }?.let { "${it.fullName} · ${it.employeeCode}" } ?: if (arabic) "اختر العامل" else "Choose worker")
                            }
                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                eligibleWorkers.forEach { worker ->
                                    DropdownMenuItem(
                                        text = { Text("${worker.fullName} · ${worker.employeeCode}") },
                                        onClick = { selectedWorkerId = worker.id; menuExpanded = false }
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { onAssignTask(task, selectedWorkerId); selectedWorkerId = "" },
                            enabled = siteSelected && taskCanReceiveWorkers && eligibleWorkers.any { it.id == selectedWorkerId },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) { Text(if (arabic) "إضافة عامل للمهمة" else "Add worker to task") }
                        if (!taskCanReceiveWorkers) {
                            Text(if (arabic) "لا يمكن إسناد عمال إلى مهمة مكتملة." else "Completed tasks cannot receive new worker assignments.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        } else if (eligibleWorkers.isEmpty()) {
                            Text(
                                if (arabic) "لا يوجد عامل متاح: يجب أن يكون حاضراً أو متأخراً، وألا تكون لديه مهمة أخرى غير مكتملة." else "No available worker: attendance must be Present or Late, and the worker must not have another unfinished task.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        assignedWorkers.forEach { assignment ->
                            OutlinedButton(
                                onClick = { onUnassignTask(task, assignment.workerId) },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text(if (arabic) "إزالة ${assignment.workerName}" else "Remove ${assignment.workerName}") }
                        }
                    }
                }
            }
        }
        Text(if (arabic) "سجل إسناد الأعمال للعمال" else "Worker Assignment & Work Log", style = MaterialTheme.typography.titleLarge)
        if (workerWorkLog.isEmpty()) {
            Text(if (arabic) "لا توجد أعمال مسندة إلى عمال هذا الموقع بعد." else "No work tasks are assigned to workers at this site yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            workerWorkLog.forEach { entry ->
                Card(modifier = Modifier.fillMaxWidth(), shape = SiteLeadCardShape, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(entry.taskTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${entry.workerName} · ${entry.employeeCode}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${if (arabic) "الشقة" else "Apartment"} ${entry.apartmentNumber} · ${taskStatusLabel(entry.taskStatus, arabic)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        if (!feedback.isNullOrBlank()) {
            Text(feedback, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun DailyReportScreen(workers: List<WorkerEntity>, attendance: List<AttendanceRecordEntity>, tasks: List<HvacWorkTaskEntity>, arabic: Boolean) {
    val present = attendance.count { it.status == AttendanceStatus.PRESENT }
    val absent = attendance.count { it.status == AttendanceStatus.ABSENT }
    val late = attendance.count { it.status == AttendanceStatus.LATE }
    val leave = attendance.count { it.status == AttendanceStatus.LEAVE }
    val taskProgress = TaskProgress.from(tasks)
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SiteLeadPageHeader(if (arabic) "تقارير الموقع" else "SITE REPORTING", if (arabic) "تقرير التقدم اليومي" else "Daily progress report", if (arabic) "ملخص الحضور وحالة أعمال الشقة النشطة." else "Attendance snapshot and active-apartment work progress.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SiteLeadCountCard(if (arabic) "حاضر" else "Present", present.toString(), Modifier.weight(1f))
            SiteLeadCountCard(if (arabic) "متأخر" else "Late", late.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.tertiary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SiteLeadCountCard(if (arabic) "غائب" else "Absent", absent.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.error)
            SiteLeadCountCard(if (arabic) "إجازة" else "Leave", leave.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SiteLeadSectionCard(if (arabic) "إنجاز أعمال الشقة النشطة" else "Active apartment work progress") {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text(if (arabic) "المهام المكتملة" else "Completed tasks", modifier = Modifier.weight(1f))
                Text(taskProgress.completed.toString() + " / " + taskProgress.total, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = taskProgress.percent / 100f, modifier = Modifier.fillMaxWidth().height(8.dp))
        }
        SiteLeadSectionCard(if (arabic) "تفاصيل الحضور" else "Attendance details", if (arabic) "سجلات اليوم المحفوظة في الموقع النشط." else "Today's persisted attendance records for the active site.") {
            if (attendance.isEmpty()) SiteLeadEmptyState(if (arabic) "لا توجد سجلات اليوم" else "No attendance records today", if (arabic) "سجّل حضور العمال من شاشة الحضور." else "Record worker attendance from the Attendance screen.")
            attendance.forEach { record ->
                val worker = workers.firstOrNull { it.id == record.workerId }
                Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(worker?.fullName ?: record.workerId, style = MaterialTheme.typography.titleSmall)
                        Text(worker?.employeeCode.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(attendanceStatusLabel(record.status, arabic), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider()
            }
        }
        Text(if (arabic) "الحضور يخص الموقع النشط لهذا اليوم، بينما تقدم HVAC يخص جميع مهام الشقة النشطة بغض النظر عن تاريخ الجدولة. لا توجد بيانات تقديرية أو سجلات وهمية." else "Attendance is scoped to the active site for today. HVAC progress includes all tasks in the active apartment regardless of scheduled date. No estimated or fabricated records are included.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun ImportStatusScreen(siteName: String?, siteCount: Int, towerCount: Int, serviceAreaCount: Int, floorCount: Int, apartmentCount: Int, arabic: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        SiteLeadPageHeader(if (arabic) "بيانات المشروع" else "PROJECT DATA", if (arabic) "استيراد Excel" else "Excel project import", (if (arabic) "الموقع النشط: " else "Active site: ") + (siteName ?: "—"))
        SiteLeadSectionCard(if (arabic) "نطاق البيانات الحالي" else "Current project scope", if (arabic) "أرقام مباشرة من قاعدة Room" else "Live counts from the Room database") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SiteLeadCountCard(if (arabic) "المواقع" else "Sites", siteCount.toString(), Modifier.weight(1f))
                SiteLeadCountCard(if (arabic) "الأبراج" else "Towers", towerCount.toString(), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SiteLeadCountCard(if (arabic) "مناطق الخدمات" else "Service areas", serviceAreaCount.toString(), Modifier.weight(1f))
                SiteLeadCountCard(if (arabic) "الطوابق" else "Floors", floorCount.toString(), Modifier.weight(1f))
                SiteLeadCountCard(if (arabic) "الشقق" else "Apartments", apartmentCount.toString(), Modifier.weight(1f))
            }
        }
        SiteLeadSectionCard(if (arabic) "حالة الاستيراد" else "Import availability") {
            Text(if (arabic) "استيراد المصنف غير مفعّل بعد" else "Workbook import is not enabled yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Text(if (arabic) "لن يتم تعديل قاعدة البيانات قبل تنفيذ معاينة الأعمدة والتحقق من التكرارات واستيراد ذري يحافظ على تقدم العمل الحالي. تعرض هذه الشاشة بيانات Room الحية فقط ولا تدّعي استيراد ملف." else "The database will not be changed until column preview, duplicate validation and an atomic import preserving existing work progress are implemented. This screen displays live Room data only and does not claim that a workbook was imported.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
