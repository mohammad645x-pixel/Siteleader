package com.example.sitelead
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sitelead.dashboard.DashboardStats
import com.example.sitelead.data.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val repo=(application as SiteleaderApplication).repository;setContent{FieldApp(repo)}}
}
private enum class Screen(val en:String,val ar:String){
 DASHBOARD("Dashboard","لوحة التحكم"),SITE("Site Selection","اختيار الموقع"),TOWERS("Towers & Service Areas","الأبراج ومناطق الخدمات"),
 FLOORS("Floor Selection","اختيار الطابق"),APARTMENTS("Apartment Selection","اختيار الشقة"),HVAC("Apartment HVAC Works","أعمال HVAC داخل الشقة"),
 ATTENDANCE("Attendance","الحضور"),REPORTS("Daily Report","التقرير اليومي"),IMPORT("Excel Import","استيراد Excel")
}
private fun uid()=UUID.randomUUID().toString()
private val brand=Color(0xFF2457D6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun FieldApp(repo:SiteleaderRepository){
 var screen by remember{mutableStateOf(Screen.DASHBOARD)};var arabic by remember{mutableStateOf(false)};var dark by remember{mutableStateOf(false)}
 val scope= rememberCoroutineScope();val today= remember{LocalDate.now().toEpochDay()}
 val stats by repo.observeDashboard(today).collectAsState(initial=DashboardStats())
 val sites by repo.observeSites().collectAsState(initial=emptyList())
 val state by repo.observeAppState().collectAsState(initial=null)
 val siteId=state?.activeSiteId;val parentId=state?.activeParentId;val parentType=state?.activeParentType;val floorId=state?.activeFloorId;val apartmentId=state?.activeApartmentId
 val towers by (if(siteId==null)flowOf(emptyList<TowerEntity>()) else repo.observeTowers(siteId)).collectAsState(initial=emptyList())
 val areas by (if(siteId==null)flowOf(emptyList<ServiceAreaEntity>()) else repo.observeServiceAreas(siteId)).collectAsState(initial=emptyList())
 val floors by (if(parentId==null)flowOf(emptyList<FloorEntity>()) else repo.observeFloors(parentId)).collectAsState(initial=emptyList())
 val apartments by (if(floorId==null)flowOf(emptyList<ApartmentEntity>()) else repo.observeApartments(floorId)).collectAsState(initial=emptyList())
 val tasks by (if(apartmentId==null)flowOf(emptyList<HvacWorkTaskEntity>()) else repo.observeTasks(apartmentId)).collectAsState(initial=emptyList())
 fun saveState(change:(AppStateEntity)->AppStateEntity){scope.launch{repo.saveAppState(change(state?:AppStateEntity()))}}
 val scheme=if(dark)darkColorScheme(primary=Color(0xFF78A4FF),background=Color(0xFF0D1420),surface=Color(0xFF172235),onSurface=Color(0xFFEAF0FA))else lightColorScheme(primary=brand,background=Color(0xFFF3F6FB),surface=Color.White)
 CompositionLocalProvider(LocalLayoutDirection provides if(arabic)LayoutDirection.Rtl else LayoutDirection.Ltr){
  MaterialTheme(colorScheme=scheme){
   Scaffold(topBar={TopAppBar(navigationIcon={if(screen!=Screen.DASHBOARD)IconButton(onClick={screen=Screen.DASHBOARD}){Icon(Icons.AutoMirrored.Filled.ArrowBack,"Back")}},title={Column{Text("SiteLeader",fontWeight=FontWeight.Bold);Text("Build #${BuildConfig.BUILD_NUMBER} • v${BuildConfig.VERSION_NAME}",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)}},actions={TextButton(onClick={arabic=!arabic}){Text(if(arabic)"EN" else "عربي")};IconButton(onClick={dark=!dark}){Icon(if(dark)Icons.Default.LightMode else Icons.Default.DarkMode,"Theme")}})}){padding->
    LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal=16.dp),contentPadding=PaddingValues(vertical=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
     item{Text(if(arabic)screen.ar else screen.en,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)}
     when(screen){
      Screen.DASHBOARD->{
       item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric(if(arabic)"الأبراج" else "Towers",stats.towerCount.toString(),Modifier.weight(1f));Metric(if(arabic)"الشقق" else "Apartments",stats.apartmentCount.toString(),Modifier.weight(1f))}}
       item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){Metric(if(arabic)"عمال اليوم" else "Workers today",stats.workersPresentToday.toString(),Modifier.weight(1f));Metric(if(arabic)"إنجاز اليوم" else "Daily progress","${stats.progressPercent}%",Modifier.weight(1f))}}
       items(listOf(Screen.SITE,Screen.TOWERS,Screen.FLOORS,Screen.APARTMENTS,Screen.HVAC,Screen.ATTENDANCE,Screen.REPORTS,Screen.IMPORT)){dest->Card(Modifier.fillMaxWidth().clickable{screen=dest},border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Row(Modifier.padding(16.dp),verticalAlignment=Alignment.CenterVertically){Text(if(arabic)dest.ar else dest.en,Modifier.weight(1f),fontWeight=FontWeight.SemiBold);Icon(Icons.Default.ChevronRight,null)}}}
      }
      Screen.SITE->{
       item{Text(if(arabic)"اختر الموقع النشط" else "Choose active site")}
       items(sites,key={it.id}){site->SelectRow("${site.name} • ${site.code}",siteId==site.id){saveState{it.copy(activeSiteId=site.id,activeParentId=null,activeParentType=null,activeFloorId=null,activeApartmentId=null)};screen=Screen.TOWERS}}
       item{var name by remember{mutableStateOf("")};var code by remember{mutableStateOf("")};EntryCard("Add site",name,{name=it},code,{code=it}){if(name.isNotBlank()&&code.isNotBlank())scope.launch{repo.addSite(SiteEntity(uid(),name.trim(),code.trim().uppercase()));name="";code=""}}}
      }
      Screen.TOWERS->{
       item{ContextLine("Active site",sites.firstOrNull{it.id==siteId}?.name?: "—")}
       item{Text("Towers",fontWeight=FontWeight.Bold)}
       items(towers,key={it.id}){tower->SelectRow("${tower.name} • ${tower.code}",parentId==tower.id){saveState{it.copy(activeParentId=tower.id,activeParentType="TOWER",activeFloorId=null,activeApartmentId=null)};screen=Screen.FLOORS}}
       item{var name by remember{mutableStateOf("")};var code by remember{mutableStateOf("")};EntryCard("Add tower",name,{name=it},code,{code=it}){if(siteId!=null&&name.isNotBlank()&&code.isNotBlank())scope.launch{repo.addTower(TowerEntity(uid(),siteId,name.trim(),code.trim().uppercase()));name="";code=""}}}
       item{Divider();Text("Service areas",fontWeight=FontWeight.Bold)}
       items(areas,key={it.id}){area->SelectRow("${area.name} • ${area.code}",parentId==area.id){saveState{it.copy(activeParentId=area.id,activeParentType="SERVICE_AREA",activeFloorId=null,activeApartmentId=null)};screen=Screen.FLOORS}}
       item{var name by remember{mutableStateOf("")};var code by remember{mutableStateOf("")};EntryCard("Add service area",name,{name=it},code,{code=it}){if(siteId!=null&&name.isNotBlank()&&code.isNotBlank())scope.launch{repo.addServiceArea(ServiceAreaEntity(uid(),siteId,name.trim(),code.trim().uppercase()));name="";code=""}}}
      }
      Screen.FLOORS->{
       item{ContextLine("Selected parent",parentId?.let{id->towers.firstOrNull{it.id==id}?.name?:areas.firstOrNull{it.id==id}?.name}?: "—")}
       items(floors,key={it.id}){f->SelectRow("${f.displayName} • ${f.floorCode}",floorId==f.id){saveState{it.copy(activeFloorId=f.id,activeApartmentId=null)};screen=Screen.APARTMENTS}}
       item{Text("Quick floor",fontWeight=FontWeight.Bold)}
       item{QuickChips(listOf("GF","P1","F1","F2")){code->if(parentId!=null)scope.launch{repo.addFloor(FloorEntity(uid(),if(parentType=="TOWER")parentId else null,if(parentType=="SERVICE_AREA")parentId else null,code,when(code){"GF"->"Ground Floor";"P1"->"Podium 1";else->"Floor $code"}))}}}
       item{var custom by remember{mutableStateOf("")};OutlinedTextField(custom,{custom=it},Modifier.fillMaxWidth(),label={Text("Custom floor code")},singleLine=true);Button(onClick={if(parentId!=null&&custom.isNotBlank())scope.launch{repo.addFloor(FloorEntity(uid(),if(parentType=="TOWER")parentId else null,if(parentType=="SERVICE_AREA")parentId else null,custom.trim().uppercase(),custom.trim()));custom=""}},enabled=parentId!=null&&custom.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Add floor")}}
      }
      Screen.APARTMENTS->{
       item{ContextLine("Selected floor",floors.firstOrNull{it.id==floorId}?.displayName?: "—")}
       items(apartments,key={it.id}){apt->SelectRow("Apartment ${apt.unitNumber}",apartmentId==apt.id){saveState{it.copy(activeApartmentId=apt.id)};screen=Screen.HVAC}}
       item{var number by remember{mutableStateOf("")};OutlinedTextField(number,{number=it},Modifier.fillMaxWidth(),label={Text("Apartment number")},singleLine=true);Button(onClick={if(floorId!=null&&number.isNotBlank())scope.launch{repo.addApartment(ApartmentEntity(uid(),floorId,number.trim()));number=""}},enabled=floorId!=null&&number.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Add apartment")}}
      }
      Screen.HVAC->{
       item{ContextLine("Active apartment",apartments.firstOrNull{it.id==apartmentId}?.unitNumber?: "—")}
       item{Text("Quick HVAC task",fontWeight=FontWeight.Bold)}
       item{QuickChips(listOf("FCU","Chilled Water Piping","Valve Package","Testing")){title->if(apartmentId!=null)scope.launch{repo.addTask(HvacWorkTaskEntity(uid(),apartmentId,title,title.uppercase().replace(" ","_"),scheduledDate=today))}}}
       item{var custom by remember{mutableStateOf("")};OutlinedTextField(custom,{custom=it},Modifier.fillMaxWidth(),label={Text("Custom task")},singleLine=true);Button(onClick={if(apartmentId!=null&&custom.isNotBlank())scope.launch{repo.addTask(HvacWorkTaskEntity(uid(),apartmentId,custom.trim(),custom.trim().uppercase().replace(" ","_"),scheduledDate=today));custom=""}},enabled=apartmentId!=null&&custom.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Add task")}}
       items(tasks,key={it.id}){task->TaskRow(task){scope.launch{repo.updateTaskStatus(task.id,HvacTaskStatus.next(task.status))}}}
      }
      Screen.ATTENDANCE->item{InfoPanel("Attendance","Attendance capture remains outside this phase; no placeholder records are written.")}
      Screen.REPORTS->item{InfoPanel("Daily report","Reports will use persisted work records in the reporting phase.")}
      Screen.IMPORT->item{InfoPanel("Excel import","Import remains gated until workbook validation is delivered.")}
     }
    }
   }}
  }
 }
}
@Composable private fun Metric(label:String,value:String,modifier:Modifier=Modifier){Card(modifier,border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant),shape=RoundedCornerShape(16.dp)){Column(Modifier.padding(14.dp)){Text(label,color=MaterialTheme.colorScheme.onSurfaceVariant,style=MaterialTheme.typography.labelMedium);Text(value,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)}}}
@Composable private fun SelectRow(label:String,selected:Boolean,onClick:()->Unit){Card(Modifier.fillMaxWidth().clickable(onClick=onClick),border=BorderStroke(1.dp,if(selected)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),colors=CardDefaults.cardColors(containerColor=if(selected)MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)){Row(Modifier.padding(14.dp),verticalAlignment=Alignment.CenterVertically){Text(label,Modifier.weight(1f));if(selected)Icon(Icons.Default.CheckCircle,"Selected")else Icon(Icons.Default.ChevronRight,null)}}}
@Composable private fun ContextLine(label:String,value:String){Text("$label: $value",style=MaterialTheme.typography.bodyMedium,color=MaterialTheme.colorScheme.onSurfaceVariant)}
@Composable private fun QuickChips(values:List<String>,onPick:(String)->Unit){Column(verticalArrangement=Arrangement.spacedBy(6.dp)){values.chunked(2).forEach{line->Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){line.forEach{v->AssistChip(onClick={onPick(v)},label={Text(v)},modifier=Modifier.weight(1f))};if(line.size==1)Spacer(Modifier.weight(1f))}}}}
@Composable private fun EntryCard(title:String,first:String,onFirst:(String)->Unit,second:String,onSecond:(String)->Unit,onSave:()->Unit){Card(Modifier.fillMaxWidth(),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(title,fontWeight=FontWeight.Bold);OutlinedTextField(first,onFirst,Modifier.fillMaxWidth(),label={Text("Name")},singleLine=true);OutlinedTextField(second,onSecond,Modifier.fillMaxWidth(),label={Text("Code")},singleLine=true);Button(onClick=onSave,enabled=first.isNotBlank()&&second.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Save")}}}}
@Composable private fun TaskRow(task:HvacWorkTaskEntity,onAdvance:()->Unit){val label=when(task.status){HvacTaskStatus.PENDING->"Pending";HvacTaskStatus.IN_PROGRESS->"In progress";HvacTaskStatus.ON_HOLD->"On hold";else->"Completed"};Card(Modifier.fillMaxWidth(),border=BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(task.title,fontWeight=FontWeight.SemiBold);Text(label,color=MaterialTheme.colorScheme.onSurfaceVariant)};Button(onClick=onAdvance){Text(if(task.status==HvacTaskStatus.COMPLETED)"Reopen" else "Next")}}}}
@Composable private fun InfoPanel(title:String,body:String){Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text(title,fontWeight=FontWeight.Bold);Text(body,color=MaterialTheme.colorScheme.onSurfaceVariant)}}}
