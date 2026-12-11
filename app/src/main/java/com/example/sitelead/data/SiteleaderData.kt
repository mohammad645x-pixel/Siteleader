package com.example.sitelead.data
import android.database.sqlite.SQLiteConstraintException
import androidx.room.*
import androidx.room.withTransaction
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.sitelead.dashboard.DashboardStats
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

object AttendanceStatus {
 const val PRESENT="PRESENT"; const val ABSENT="ABSENT"; const val LATE="LATE"; const val LEAVE="LEAVE"
 val all=setOf(PRESENT,ABSENT,LATE,LEAVE)
}
object HvacTaskStatus {
 const val PENDING="PENDING"; const val IN_PROGRESS="IN_PROGRESS"; const val ON_HOLD="ON_HOLD"; const val COMPLETED="COMPLETED"
 val all=setOf(PENDING,IN_PROGRESS,ON_HOLD,COMPLETED)
 fun next(status:String)=when(status){PENDING->IN_PROGRESS;IN_PROGRESS->COMPLETED;COMPLETED->PENDING;ON_HOLD->IN_PROGRESS;else->PENDING}
}
fun LocalDate.toSiteleaderDay():Long=toEpochDay()

/** Progress for one explicitly selected apartment scope; independent of scheduled day. */
data class TaskProgress(val completed: Int, val total: Int) {
    val percent: Int get() = if (total == 0) 0 else (completed * 100) / total

    companion object {
        fun from(tasks: List<HvacWorkTaskEntity>) =
            TaskProgress(
                completed = tasks.count { it.status == HvacTaskStatus.COMPLETED },
                total = tasks.size
            )
    }
}

@Entity(tableName="sites",indices=[Index(value=["code"],unique=true)])
data class SiteEntity(@PrimaryKey val id:String,val name:String,val code:String)
@Entity(tableName="towers",foreignKeys=[ForeignKey(entity=SiteEntity::class,parentColumns=["id"],childColumns=["siteId"],onDelete=ForeignKey.CASCADE)],indices=[Index("siteId"),Index(value=["siteId","code"],unique=true)])
data class TowerEntity(@PrimaryKey val id:String,val siteId:String,val name:String,val code:String)
@Entity(tableName="service_areas",foreignKeys=[ForeignKey(entity=SiteEntity::class,parentColumns=["id"],childColumns=["siteId"],onDelete=ForeignKey.CASCADE)],indices=[Index("siteId"),Index(value=["siteId","code"],unique=true)])
data class ServiceAreaEntity(@PrimaryKey val id:String,val siteId:String,val name:String,val code:String)
@Entity(tableName="floors",foreignKeys=[ForeignKey(entity=TowerEntity::class,parentColumns=["id"],childColumns=["towerId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=ServiceAreaEntity::class,parentColumns=["id"],childColumns=["serviceAreaId"],onDelete=ForeignKey.CASCADE)],indices=[Index("towerId"),Index("serviceAreaId")])
data class FloorEntity(@PrimaryKey val id:String,val towerId:String?,val serviceAreaId:String?,val floorCode:String,val displayName:String)
@Entity(tableName="apartments",foreignKeys=[ForeignKey(entity=FloorEntity::class,parentColumns=["id"],childColumns=["floorId"],onDelete=ForeignKey.CASCADE)],indices=[Index("floorId"),Index(value=["floorId","unitNumber"],unique=true)])
data class ApartmentEntity(@PrimaryKey val id:String,val floorId:String,val unitNumber:String)
@Entity(tableName="workers",foreignKeys=[ForeignKey(entity=SiteEntity::class,parentColumns=["id"],childColumns=["siteId"],onDelete=ForeignKey.CASCADE)],indices=[Index("siteId"),Index(value=["siteId","employeeCode"],unique=true)])
data class WorkerEntity(@PrimaryKey val id:String,val siteId:String,val employeeCode:String,val fullName:String,val active:Boolean=true)
@Entity(tableName="hvac_work_tasks",foreignKeys=[ForeignKey(entity=ApartmentEntity::class,parentColumns=["id"],childColumns=["apartmentId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=WorkerEntity::class,parentColumns=["id"],childColumns=["assignedWorkerId"],onDelete=ForeignKey.SET_NULL)],indices=[Index("apartmentId"),Index("assignedWorkerId"),Index(value=["scheduledDate","status"])])
data class HvacWorkTaskEntity(@PrimaryKey val id:String,val apartmentId:String,val title:String,val taskCode:String,val status:String=HvacTaskStatus.PENDING,val scheduledDate:Long,val assignedWorkerId:String?=null,val holdReason:String?=null,val completedAt:Long?=null)
@Entity(tableName="attendance_records",foreignKeys=[ForeignKey(entity=WorkerEntity::class,parentColumns=["id"],childColumns=["workerId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=SiteEntity::class,parentColumns=["id"],childColumns=["siteId"],onDelete=ForeignKey.CASCADE)],indices=[Index("siteId"),Index("workDate"),Index(value=["workerId","workDate"],unique=true),Index(value=["siteId","workDate","status"])])
data class AttendanceRecordEntity(@PrimaryKey val id:String,val workerId:String,val siteId:String,val workDate:Long,val status:String)
@Entity(tableName="app_state")
data class AppStateEntity(@PrimaryKey val id:Int=1,val activeSiteId:String?=null,val activeParentId:String?=null,val activeParentType:String?=null,val activeFloorId:String?=null,val activeApartmentId:String?=null)

data class TowerSummaryRow(
 val id:String,val name:String,val code:String,val floorCount:Int,
 val apartmentCount:Int,val taskCount:Int,val completedTaskCount:Int,val onHoldTaskCount:Int
)
data class WorkerWorkLogRow(
 val taskId:String,val workerId:String,val workerName:String,val employeeCode:String,
 val taskTitle:String,val taskStatus:String,val apartmentNumber:String,val scheduledDate:Long
)

@Dao interface SiteDao { @Query("SELECT * FROM sites ORDER BY name") fun all():Flow<List<SiteEntity>>; @Query("SELECT * FROM sites WHERE id=:id") suspend fun byId(id:String):SiteEntity?; @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:SiteEntity) }
@Dao interface TowerDao {
 @Query("SELECT * FROM towers WHERE siteId=:id ORDER BY name") fun forSite(id:String):Flow<List<TowerEntity>>
 @Query("SELECT * FROM towers WHERE id=:id") suspend fun byId(id:String):TowerEntity?
 @Query("""SELECT t.id AS id,t.name AS name,t.code AS code,
  (SELECT COUNT(*) FROM floors f WHERE f.towerId=t.id) AS floorCount,
  (SELECT COUNT(*) FROM apartments a INNER JOIN floors f ON f.id=a.floorId WHERE f.towerId=t.id) AS apartmentCount,
  (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments a ON a.id=task.apartmentId INNER JOIN floors f ON f.id=a.floorId WHERE f.towerId=t.id) AS taskCount,
  (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments a ON a.id=task.apartmentId INNER JOIN floors f ON f.id=a.floorId WHERE f.towerId=t.id AND task.status='COMPLETED') AS completedTaskCount,
  (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments a ON a.id=task.apartmentId INNER JOIN floors f ON f.id=a.floorId WHERE f.towerId=t.id AND task.status='ON_HOLD') AS onHoldTaskCount
  FROM towers t WHERE t.siteId=:siteId ORDER BY t.name""")
 fun summaries(siteId:String):Flow<List<TowerSummaryRow>>
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:TowerEntity)
}
@Dao interface ServiceAreaDao { @Query("SELECT * FROM service_areas WHERE siteId=:id ORDER BY name") fun forSite(id:String):Flow<List<ServiceAreaEntity>>; @Query("SELECT * FROM service_areas WHERE id=:id") suspend fun byId(id:String):ServiceAreaEntity?; @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:ServiceAreaEntity) }
@Dao interface FloorDao { @Query("SELECT * FROM floors WHERE towerId=:id OR serviceAreaId=:id ORDER BY floorCode") fun forParent(id:String):Flow<List<FloorEntity>>; @Query("SELECT * FROM floors WHERE id=:id") suspend fun byId(id:String):FloorEntity?; @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:FloorEntity) }
@Dao interface ApartmentDao { @Query("SELECT * FROM apartments WHERE floorId=:id ORDER BY unitNumber") fun forFloor(id:String):Flow<List<ApartmentEntity>>; @Query("SELECT * FROM apartments WHERE id=:id") fun byId(id:String):Flow<ApartmentEntity?>; @Query("SELECT * FROM apartments WHERE id=:id") suspend fun getById(id:String):ApartmentEntity?; @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:ApartmentEntity) }
@Dao interface WorkerDao {
 @Query("SELECT * FROM workers WHERE siteId=:id ORDER BY fullName") fun forSite(id:String):Flow<List<WorkerEntity>>
 @Query("""SELECT task.id AS taskId,worker.id AS workerId,worker.fullName AS workerName,
  worker.employeeCode AS employeeCode,task.title AS taskTitle,task.status AS taskStatus,
  apartment.unitNumber AS apartmentNumber,task.scheduledDate AS scheduledDate
  FROM hvac_work_tasks task
  INNER JOIN workers worker ON worker.id=task.assignedWorkerId
  INNER JOIN apartments apartment ON apartment.id=task.apartmentId
  INNER JOIN floors floor ON floor.id=apartment.floorId
  WHERE worker.siteId=:siteId
  ORDER BY task.scheduledDate DESC,worker.fullName,apartment.unitNumber""")
 fun workLogForSite(siteId:String):Flow<List<WorkerWorkLogRow>>
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:WorkerEntity)
}
@Dao interface TaskDao {
 @Query("SELECT * FROM hvac_work_tasks WHERE apartmentId=:id ORDER BY scheduledDate,taskCode") fun forApartment(id:String):Flow<List<HvacWorkTaskEntity>>
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:HvacWorkTaskEntity)
 @Query("UPDATE hvac_work_tasks SET status=:status,completedAt=:completedAt WHERE id=:id") suspend fun updateStatus(id:String,status:String,completedAt:Long?)
 @Query("""UPDATE hvac_work_tasks SET assignedWorkerId=:workerId WHERE id=:taskId AND EXISTS (SELECT 1 FROM apartments a INNER JOIN floors f ON f.id=a.floorId LEFT JOIN towers t ON t.id=f.towerId LEFT JOIN service_areas sa ON sa.id=f.serviceAreaId WHERE a.id=hvac_work_tasks.apartmentId AND (t.siteId=:siteId OR sa.siteId=:siteId)) AND EXISTS (SELECT 1 FROM workers w WHERE w.id=:workerId AND w.siteId=:siteId)""") suspend fun assignToWorker(taskId:String,workerId:String,siteId:String):Int
 @Query("""UPDATE hvac_work_tasks SET assignedWorkerId=NULL WHERE id=:taskId AND EXISTS (SELECT 1 FROM apartments a INNER JOIN floors f ON f.id=a.floorId LEFT JOIN towers t ON t.id=f.towerId LEFT JOIN service_areas sa ON sa.id=f.serviceAreaId WHERE a.id=hvac_work_tasks.apartmentId AND (t.siteId=:siteId OR sa.siteId=:siteId))""") suspend fun unassignFromWorker(taskId:String,siteId:String):Int
}
@Dao interface AttendanceDao { @Query("SELECT * FROM attendance_records WHERE siteId=:site AND workDate=:date ORDER BY workerId") fun forDay(site:String,date:Long):Flow<List<AttendanceRecordEntity>>; @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:AttendanceRecordEntity); @Query("UPDATE attendance_records SET status=:status WHERE workerId=:workerId AND workDate=:date") suspend fun updateStatus(workerId:String,date:Long,status:String) }
@Dao interface AppStateDao { @Query("SELECT * FROM app_state WHERE id=1") fun observe():Flow<AppStateEntity?>; @Query("SELECT * FROM app_state WHERE id=1") suspend fun get():AppStateEntity?; @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun save(v:AppStateEntity) }
@Dao interface DashboardDao {
 @Query("SELECT (SELECT COUNT(*) FROM towers) towerCount,(SELECT COUNT(*) FROM apartments) apartmentCount,(SELECT COUNT(*) FROM attendance_records WHERE workDate=:day AND status='PRESENT') workersPresentToday,(SELECT COUNT(*) FROM hvac_work_tasks WHERE scheduledDate=:day AND status='COMPLETED') completedTasksToday,(SELECT COUNT(*) FROM hvac_work_tasks WHERE scheduledDate=:day) totalTasksToday")
 fun stats(day:Long):Flow<DashboardStats>
}
private const val FLOOR_INSERT_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_floor_parent_insert BEFORE INSERT ON floors FOR EACH ROW WHEN ((NEW.towerId IS NULL) = (NEW.serviceAreaId IS NULL)) BEGIN SELECT RAISE(ABORT, 'Floor must belong to exactly one tower or service area'); END"""
private const val FLOOR_UPDATE_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_floor_parent_update BEFORE UPDATE OF towerId,serviceAreaId ON floors FOR EACH ROW WHEN ((NEW.towerId IS NULL) = (NEW.serviceAreaId IS NULL)) BEGIN SELECT RAISE(ABORT, 'Floor must belong to exactly one tower or service area'); END"""
private fun installFloorTriggers(db:SupportSQLiteDatabase){db.execSQL(FLOOR_INSERT_TRIGGER);db.execSQL(FLOOR_UPDATE_TRIGGER)}
val MIGRATION_1_2:Migration=object:Migration(1,2){override fun migrate(db:SupportSQLiteDatabase){installFloorTriggers(db)}}
val MIGRATION_2_3:Migration=object:Migration(2,3){override fun migrate(db:SupportSQLiteDatabase){db.execSQL("CREATE TABLE IF NOT EXISTS app_state (id INTEGER NOT NULL, activeSiteId TEXT, activeParentId TEXT, activeParentType TEXT, activeFloorId TEXT, activeApartmentId TEXT, PRIMARY KEY(id))")}}
@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,HvacWorkTaskEntity::class,AttendanceRecordEntity::class,AppStateEntity::class],version=3,exportSchema=true)
abstract class AppDatabase:RoomDatabase(){
 abstract fun site():SiteDao; abstract fun tower():TowerDao; abstract fun serviceArea():ServiceAreaDao; abstract fun floor():FloorDao
 abstract fun apartment():ApartmentDao; abstract fun worker():WorkerDao; abstract fun task():TaskDao; abstract fun attendance():AttendanceDao
 abstract fun dashboard():DashboardDao; abstract fun appState():AppStateDao
 companion object{val CALLBACK=object:RoomDatabase.Callback(){override fun onCreate(db:SupportSQLiteDatabase){installFloorTriggers(db)}}}
}
sealed interface AttendanceInsertResult{data object Saved:AttendanceInsertResult;data object DuplicateWorkerDay:AttendanceInsertResult}
interface SiteleaderRepository{
 fun observeDashboard(day:Long):Flow<DashboardStats>; fun observeSites():Flow<List<SiteEntity>>
 fun observeTowers(site:String):Flow<List<TowerEntity>>; fun observeTowerSummaries(site:String):Flow<List<TowerSummaryRow>>; fun observeWorkerWorkLog(site:String):Flow<List<WorkerWorkLogRow>>; fun observeServiceAreas(site:String):Flow<List<ServiceAreaEntity>>
 fun observeFloors(parent:String):Flow<List<FloorEntity>>; fun observeApartments(floor:String):Flow<List<ApartmentEntity>>
 fun observeWorkers(site:String):Flow<List<WorkerEntity>>; fun observeAttendance(site:String,date:Long):Flow<List<AttendanceRecordEntity>>; fun observeApartment(id:String):Flow<ApartmentEntity?>
 fun observeTasks(apartment:String):Flow<List<HvacWorkTaskEntity>>; fun observeAppState():Flow<AppStateEntity?>
 suspend fun saveAppState(v:AppStateEntity); suspend fun updateAppState(change:(AppStateEntity)->AppStateEntity):AppStateEntity; suspend fun restoreAppState():AppStateEntity
 suspend fun assignTaskToWorker(taskId:String,workerId:String,siteId:String); suspend fun unassignTask(taskId:String,siteId:String)
 suspend fun addSite(v:SiteEntity); suspend fun addTower(v:TowerEntity)
 suspend fun addServiceArea(v:ServiceAreaEntity); suspend fun addFloor(v:FloorEntity); suspend fun addApartment(v:ApartmentEntity)
 suspend fun addWorker(v:WorkerEntity); suspend fun addTask(v:HvacWorkTaskEntity); suspend fun updateTaskStatus(id:String,status:String)
 suspend fun addAttendance(v:AttendanceRecordEntity):AttendanceInsertResult; suspend fun updateAttendanceStatus(workerId:String,date:Long,status:String)
}
class RoomSiteleaderRepository(private val db:AppDatabase):SiteleaderRepository{
 override fun observeDashboard(day:Long)=db.dashboard().stats(day); override fun observeSites()=db.site().all()
 override fun observeTowers(site:String)=db.tower().forSite(site); override fun observeTowerSummaries(site:String)=db.tower().summaries(site); override fun observeWorkerWorkLog(site:String)=db.worker().workLogForSite(site); override fun observeServiceAreas(site:String)=db.serviceArea().forSite(site)
 override fun observeFloors(parent:String)=db.floor().forParent(parent); override fun observeApartments(floor:String)=db.apartment().forFloor(floor)
 override fun observeWorkers(site:String)=db.worker().forSite(site); override fun observeAttendance(site:String,date:Long)=db.attendance().forDay(site,date); override fun observeApartment(id:String)=db.apartment().byId(id)
 override fun observeTasks(apartment:String)=db.task().forApartment(apartment); override fun observeAppState()=db.appState().observe()
 override suspend fun saveAppState(v:AppStateEntity)=db.appState().save(v)
 override suspend fun updateAppState(change:(AppStateEntity)->AppStateEntity):AppStateEntity = db.withTransaction {
  val latest=db.appState().get() ?: AppStateEntity()
  val validated=validateAppState(change(latest))
  db.appState().save(validated)
  validated
 }
 override suspend fun restoreAppState():AppStateEntity = db.withTransaction {
  val latest=db.appState().get() ?: AppStateEntity()
  val validated=validateAppState(latest)
  db.appState().save(validated)
  validated
 }
 private suspend fun validateAppState(state:AppStateEntity):AppStateEntity {
  val siteId=state.activeSiteId ?: return AppStateEntity()
  if(db.site().byId(siteId)==null) return AppStateEntity()
  val parentId=state.activeParentId
  val parentValid=when(state.activeParentType) {
   "TOWER" -> parentId!=null && db.tower().byId(parentId)?.siteId==siteId
   "SERVICE_AREA" -> parentId!=null && db.serviceArea().byId(parentId)?.siteId==siteId
   else -> parentId==null && state.activeParentType==null
  }
  if(!parentValid) return state.copy(activeParentId=null,activeParentType=null,activeFloorId=null,activeApartmentId=null)
  val floorId=state.activeFloorId
  if(floorId==null) return state.copy(activeApartmentId=null)
  val floor=db.floor().byId(floorId)
  val floorValid=floor!=null && when(state.activeParentType) {
   "TOWER" -> floor.towerId==parentId && floor.serviceAreaId==null
   "SERVICE_AREA" -> floor.serviceAreaId==parentId && floor.towerId==null
   else -> false
  }
  if(!floorValid) return state.copy(activeFloorId=null,activeApartmentId=null)
  val apartmentId=state.activeApartmentId
  if(apartmentId!=null && db.apartment().getById(apartmentId)?.floorId!=floorId) return state.copy(activeApartmentId=null)
  return state
 }
 override suspend fun assignTaskToWorker(taskId:String,workerId:String,siteId:String) {
  require(db.task().assignToWorker(taskId,workerId,siteId)==1) { "Task and worker must both belong to the active site." }
 }
 override suspend fun unassignTask(taskId:String,siteId:String) {
  require(db.task().unassignFromWorker(taskId,siteId)==1) { "Task does not belong to the active site." }
 }
 override suspend fun addSite(v:SiteEntity)=db.site().insert(v); override suspend fun addTower(v:TowerEntity)=db.tower().insert(v)
 override suspend fun addServiceArea(v:ServiceAreaEntity)=db.serviceArea().insert(v)
 override suspend fun addFloor(v:FloorEntity){require((v.towerId==null) xor (v.serviceAreaId==null)){"A floor must belong to exactly one tower or service area."};db.floor().insert(v)}
 override suspend fun addApartment(v:ApartmentEntity)=db.apartment().insert(v); override suspend fun addWorker(v:WorkerEntity)=db.worker().insert(v)
 override suspend fun addTask(v:HvacWorkTaskEntity){require(v.status in HvacTaskStatus.all){"Unsupported HVAC task status: ${v.status}"};db.task().insert(v)}
 override suspend fun updateTaskStatus(id:String,status:String){require(status in HvacTaskStatus.all){"Unsupported HVAC task status: $status"};db.task().updateStatus(id,status,if(status==HvacTaskStatus.COMPLETED)System.currentTimeMillis() else null)}
 override suspend fun updateAttendanceStatus(workerId:String,date:Long,status:String){require(status in AttendanceStatus.all){"Unsupported attendance status: $status"};db.attendance().updateStatus(workerId,date,status)}
 override suspend fun addAttendance(v:AttendanceRecordEntity):AttendanceInsertResult{
  require(v.status in AttendanceStatus.all){"Unsupported attendance status: ${v.status}"}
  try{db.attendance().insert(v);return AttendanceInsertResult.Saved}catch(e:SQLiteConstraintException){
   val m=e.message.orEmpty()
   if(m.contains("UNIQUE constraint failed: attendance_records.workerId")&&m.contains("attendance_records.workDate"))return AttendanceInsertResult.DuplicateWorkerDay
   throw e
  }
 }
}
