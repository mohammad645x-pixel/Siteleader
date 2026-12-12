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
@Entity(tableName="hvac_work_tasks",foreignKeys=[ForeignKey(entity=ApartmentEntity::class,parentColumns=["id"],childColumns=["apartmentId"],onDelete=ForeignKey.CASCADE)],indices=[Index("apartmentId"),Index(value=["scheduledDate","status"])])
data class HvacWorkTaskEntity(@PrimaryKey val id:String,val apartmentId:String,val title:String,val taskCode:String,val status:String=HvacTaskStatus.PENDING,val scheduledDate:Long,val holdReason:String?=null,val completedAt:Long?=null)
@Entity(tableName="task_worker_assignments",primaryKeys=["taskId","workerId"],foreignKeys=[ForeignKey(entity=HvacWorkTaskEntity::class,parentColumns=["id"],childColumns=["taskId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=WorkerEntity::class,parentColumns=["id"],childColumns=["workerId"],onDelete=ForeignKey.CASCADE)],indices=[Index("workerId")])
data class TaskWorkerAssignmentEntity(val taskId:String,val workerId:String,val assignedAt:Long=System.currentTimeMillis())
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


@Entity(tableName="site_work_templates",foreignKeys=[ForeignKey(entity=SiteEntity::class,parentColumns=["id"],childColumns=["siteId"],onDelete=ForeignKey.CASCADE)],indices=[Index("siteId"),Index(value=["siteId","targetType"],unique=true)])
data class SiteWorkTemplateEntity(@PrimaryKey val id:String,val siteId:String,val targetType:String)
@Entity(tableName="work_template_items",foreignKeys=[ForeignKey(entity=SiteWorkTemplateEntity::class,parentColumns=["id"],childColumns=["templateId"],onDelete=ForeignKey.CASCADE)],indices=[Index("templateId"),Index(value=["templateId","itemKey"],unique=true)])
data class WorkTemplateItemEntity(@PrimaryKey val id:String,val templateId:String,val itemKey:String,val displayOrder:Int,val title:String,val itemType:String,val defaultUnitsCount:Int=0)
@Entity(tableName="work_template_options",foreignKeys=[ForeignKey(entity=WorkTemplateItemEntity::class,parentColumns=["id"],childColumns=["itemId"],onDelete=ForeignKey.CASCADE)],indices=[Index("itemId"),Index(value=["itemId","optionKey"],unique=true)])
data class WorkTemplateOptionEntity(@PrimaryKey val id:String,val itemId:String,val optionKey:String,val title:String,val displayOrder:Int)
@Entity(tableName="work_executions",foreignKeys=[ForeignKey(entity=ApartmentEntity::class,parentColumns=["id"],childColumns=["apartmentId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=ServiceAreaEntity::class,parentColumns=["id"],childColumns=["serviceAreaId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=WorkTemplateItemEntity::class,parentColumns=["id"],childColumns=["templateItemId"],onDelete=ForeignKey.RESTRICT)],indices=[Index("apartmentId"),Index("serviceAreaId"),Index("templateItemId")])
data class WorkExecutionEntity(@PrimaryKey val id:String,val apartmentId:String?,val serviceAreaId:String?,val templateItemId:String,val state:String,val updatedAt:Long)
@Entity(tableName="work_execution_units",foreignKeys=[ForeignKey(entity=WorkExecutionEntity::class,parentColumns=["id"],childColumns=["executionId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=WorkTemplateOptionEntity::class,parentColumns=["id"],childColumns=["optionId"],onDelete=ForeignKey.SET_NULL)],indices=[Index("executionId"),Index("optionId")])
data class WorkExecutionUnitEntity(@PrimaryKey val id:String,val executionId:String,val optionId:String?,val unitLabel:String,val quantity:Int)
@Entity(tableName="work_execution_workers",primaryKeys=["executionId","workerId"],foreignKeys=[ForeignKey(entity=WorkExecutionEntity::class,parentColumns=["id"],childColumns=["executionId"],onDelete=ForeignKey.CASCADE),ForeignKey(entity=WorkerEntity::class,parentColumns=["id"],childColumns=["workerId"],onDelete=ForeignKey.CASCADE)],indices=[Index("workerId")])
data class WorkExecutionWorkerEntity(val executionId:String,val workerId:String,val assignedAt:Long=System.currentTimeMillis())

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
 @Query("SELECT * FROM workers WHERE id=:id") suspend fun byId(id:String):WorkerEntity?
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:WorkerEntity)
}
@Dao interface TaskWorkerAssignmentDao {
 @Query("SELECT * FROM task_worker_assignments WHERE taskId=:taskId ORDER BY assignedAt,workerId") fun forTask(taskId:String):Flow<List<TaskWorkerAssignmentEntity>>
 @Query("""SELECT task.id AS taskId,worker.id AS workerId,worker.fullName AS workerName,worker.employeeCode AS employeeCode,task.title AS taskTitle,task.status AS taskStatus,apartment.unitNumber AS apartmentNumber,task.scheduledDate AS scheduledDate
 FROM task_worker_assignments assignment INNER JOIN hvac_work_tasks task ON task.id=assignment.taskId
 INNER JOIN workers worker ON worker.id=assignment.workerId INNER JOIN apartments apartment ON apartment.id=task.apartmentId
 INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId
 LEFT JOIN service_areas area ON area.id=floor.serviceAreaId
 WHERE worker.siteId=:siteId AND (tower.siteId=:siteId OR area.siteId=:siteId)
 ORDER BY task.scheduledDate DESC,worker.fullName,apartment.unitNumber""")
 fun workLogForSite(siteId:String):Flow<List<WorkerWorkLogRow>>
 @Query("""SELECT EXISTS(SELECT 1 FROM task_worker_assignments assignment INNER JOIN hvac_work_tasks task ON task.id=assignment.taskId WHERE assignment.workerId=:workerId AND assignment.taskId!=:taskId AND task.status IN ('PENDING','IN_PROGRESS','ON_HOLD'))""")
 suspend fun hasOtherUnfinishedTask(workerId:String,taskId:String):Boolean
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insert(v:TaskWorkerAssignmentEntity):Long
 @Query("SELECT COUNT(*) FROM task_worker_assignments assignment INNER JOIN hvac_work_tasks task ON task.id=assignment.taskId WHERE assignment.workerId=:workerId AND task.status IN ('PENDING','IN_PROGRESS','ON_HOLD')") suspend fun unfinishedAssignmentCount(workerId:String):Int
 @Query("""DELETE FROM task_worker_assignments WHERE taskId=:taskId AND workerId=:workerId AND EXISTS(SELECT 1 FROM hvac_work_tasks task INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE task.id=:taskId AND (tower.siteId=:siteId OR area.siteId=:siteId))""")
 suspend fun remove(taskId:String,workerId:String,siteId:String):Int
}
@Dao interface TaskDao {
 @Query("SELECT * FROM hvac_work_tasks WHERE apartmentId=:id ORDER BY scheduledDate,taskCode") fun forApartment(id:String):Flow<List<HvacWorkTaskEntity>>
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:HvacWorkTaskEntity)
 @Query("UPDATE hvac_work_tasks SET status=:status,completedAt=:completedAt WHERE id=:id") suspend fun updateStatus(id:String,status:String,completedAt:Long?)
 @Query("""SELECT CASE WHEN tower.siteId IS NOT NULL THEN tower.siteId ELSE area.siteId END FROM hvac_work_tasks task INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE task.id=:taskId""") suspend fun siteIdForTask(taskId:String):String?
 @Query("SELECT status FROM hvac_work_tasks WHERE id=:taskId") suspend fun statusForTask(taskId:String):String?
}
@Dao interface AttendanceDao { @Query("SELECT * FROM attendance_records WHERE siteId=:site AND workDate=:date ORDER BY workerId") fun forDay(site:String,date:Long):Flow<List<AttendanceRecordEntity>>; @Query("SELECT * FROM attendance_records WHERE workerId=:workerId AND siteId=:siteId AND workDate=:date LIMIT 1") suspend fun byWorkerAndDay(workerId:String,siteId:String,date:Long):AttendanceRecordEntity?; @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:AttendanceRecordEntity); @Query("UPDATE attendance_records SET status=:status WHERE workerId=:workerId AND workDate=:date") suspend fun updateStatus(workerId:String,date:Long,status:String) }
@Dao interface AppStateDao { @Query("SELECT * FROM app_state WHERE id=1") fun observe():Flow<AppStateEntity?>; @Query("SELECT * FROM app_state WHERE id=1") suspend fun get():AppStateEntity?; @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun save(v:AppStateEntity) }
@Dao interface DashboardDao {
 @Query("""SELECT (SELECT COUNT(*) FROM towers WHERE siteId=:siteId) towerCount,
 (SELECT COUNT(*) FROM apartments apartment INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE tower.siteId=:siteId OR area.siteId=:siteId) apartmentCount,
 (SELECT COUNT(*) FROM attendance_records WHERE siteId=:siteId AND workDate=:day AND status='PRESENT') workersPresentToday,
 (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE (tower.siteId=:siteId OR area.siteId=:siteId) AND task.scheduledDate=:day AND task.status='COMPLETED') completedTasksToday,
 (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE (tower.siteId=:siteId OR area.siteId=:siteId) AND task.scheduledDate=:day) totalTasksToday,
 (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE (tower.siteId=:siteId OR area.siteId=:siteId) AND task.status='COMPLETED') completedTaskCount,
 (SELECT COUNT(*) FROM hvac_work_tasks task INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId WHERE tower.siteId=:siteId OR area.siteId=:siteId) totalTaskCount""")
 fun stats(siteId:String?,day:Long):Flow<DashboardStats>
}

@Dao interface WorkExecutionDao {
 @Query("SELECT * FROM work_executions WHERE id=:id") suspend fun byId(id:String):WorkExecutionEntity?
 @Query("SELECT state FROM work_executions WHERE id=:id") suspend fun stateForExecution(id:String):String?
 @Query("""SELECT CASE WHEN tower.siteId IS NOT NULL THEN tower.siteId ELSE area.siteId END FROM work_executions execution LEFT JOIN apartments apartment ON apartment.id=execution.apartmentId LEFT JOIN floors floor ON floor.id=apartment.floorId LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=execution.serviceAreaId WHERE execution.id=:executionId""") suspend fun siteIdForExecution(executionId:String):String?
 @Query("""SELECT EXISTS(SELECT 1 FROM work_execution_workers assignment INNER JOIN work_executions execution ON execution.id=assignment.executionId WHERE assignment.workerId=:workerId AND assignment.executionId!=:executionId AND execution.state IN ('not_started','active'))""") suspend fun hasOtherUnfinishedExecution(workerId:String,executionId:String):Boolean
 @Insert(onConflict=OnConflictStrategy.ABORT) suspend fun insert(v:WorkExecutionEntity)
}
@Dao interface WorkExecutionWorkerDao {
 @Query("""SELECT EXISTS(SELECT 1 FROM work_execution_workers assignment INNER JOIN work_executions execution ON execution.id=assignment.executionId WHERE assignment.workerId=:workerId AND execution.state IN ('not_started','active'))""") suspend fun hasUnfinishedAssignment(workerId:String):Boolean
 @Insert(onConflict=OnConflictStrategy.IGNORE) suspend fun insert(v:WorkExecutionWorkerEntity):Long
 @Query("DELETE FROM work_execution_workers WHERE executionId=:executionId AND workerId=:workerId") suspend fun remove(executionId:String,workerId:String):Int
 @Query("SELECT COUNT(*) FROM work_execution_workers assignment INNER JOIN work_executions execution ON execution.id=assignment.executionId WHERE assignment.workerId=:workerId AND execution.state IN ('not_started','active')") suspend fun unfinishedAssignmentCount(workerId:String):Int
}

private const val FLOOR_INSERT_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_floor_parent_insert BEFORE INSERT ON floors FOR EACH ROW WHEN ((NEW.towerId IS NULL) = (NEW.serviceAreaId IS NULL)) BEGIN SELECT RAISE(ABORT, 'Floor must belong to exactly one tower or service area'); END"""
private const val FLOOR_UPDATE_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_floor_parent_update BEFORE UPDATE OF towerId,serviceAreaId ON floors FOR EACH ROW WHEN ((NEW.towerId IS NULL) = (NEW.serviceAreaId IS NULL)) BEGIN SELECT RAISE(ABORT, 'Floor must belong to exactly one tower or service area'); END"""
private fun installFloorTriggers(db:SupportSQLiteDatabase){db.execSQL(FLOOR_INSERT_TRIGGER);db.execSQL(FLOOR_UPDATE_TRIGGER)}
val MIGRATION_1_2:Migration=object:Migration(1,2){override fun migrate(db:SupportSQLiteDatabase){installFloorTriggers(db)}}
val MIGRATION_2_3:Migration=object:Migration(2,3){override fun migrate(db:SupportSQLiteDatabase){db.execSQL("CREATE TABLE IF NOT EXISTS app_state (id INTEGER NOT NULL, activeSiteId TEXT, activeParentId TEXT, activeParentType TEXT, activeFloorId TEXT, activeApartmentId TEXT, PRIMARY KEY(id))")}}
val MIGRATION_3_4:Migration=object:Migration(3,4){override fun migrate(db:SupportSQLiteDatabase){
 var hasLegacyAssignment=false
 db.query("PRAGMA table_info(hvac_work_tasks)").use{cursor->
  val nameIndex=cursor.getColumnIndex("name")
  while(cursor.moveToNext()) if(nameIndex>=0 && cursor.getString(nameIndex)=="assignedWorkerId") hasLegacyAssignment=true
 }
 if(hasLegacyAssignment) db.execSQL("CREATE TEMP TABLE legacy_task_worker_assignments AS SELECT id AS taskId,assignedWorkerId AS workerId FROM hvac_work_tasks WHERE assignedWorkerId IS NOT NULL")
 else db.execSQL("CREATE TEMP TABLE legacy_task_worker_assignments (taskId TEXT NOT NULL,workerId TEXT)")
 db.execSQL("CREATE TABLE hvac_work_tasks_new (id TEXT NOT NULL, apartmentId TEXT NOT NULL, title TEXT NOT NULL, taskCode TEXT NOT NULL, status TEXT NOT NULL, scheduledDate INTEGER NOT NULL, holdReason TEXT, completedAt INTEGER, PRIMARY KEY(id), FOREIGN KEY(apartmentId) REFERENCES apartments(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
 db.execSQL("INSERT INTO hvac_work_tasks_new (id,apartmentId,title,taskCode,status,scheduledDate,holdReason,completedAt) SELECT id,apartmentId,title,taskCode,status,scheduledDate,holdReason,completedAt FROM hvac_work_tasks")
 db.execSQL("DROP TABLE hvac_work_tasks")
 db.execSQL("ALTER TABLE hvac_work_tasks_new RENAME TO hvac_work_tasks")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_hvac_work_tasks_apartmentId ON hvac_work_tasks(apartmentId)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_hvac_work_tasks_scheduledDate_status ON hvac_work_tasks(scheduledDate,status)")
 db.execSQL("CREATE TABLE task_worker_assignments (taskId TEXT NOT NULL, workerId TEXT NOT NULL, assignedAt INTEGER NOT NULL, PRIMARY KEY(taskId,workerId), FOREIGN KEY(taskId) REFERENCES hvac_work_tasks(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(workerId) REFERENCES workers(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_task_worker_assignments_workerId ON task_worker_assignments(workerId)")
 db.execSQL("""INSERT OR IGNORE INTO task_worker_assignments(taskId,workerId,assignedAt)
 SELECT legacy.taskId,legacy.workerId,0 FROM legacy_task_worker_assignments legacy
 INNER JOIN workers worker ON worker.id=legacy.workerId INNER JOIN hvac_work_tasks task ON task.id=legacy.taskId
 INNER JOIN apartments apartment ON apartment.id=task.apartmentId INNER JOIN floors floor ON floor.id=apartment.floorId
 LEFT JOIN towers tower ON tower.id=floor.towerId LEFT JOIN service_areas area ON area.id=floor.serviceAreaId
 WHERE worker.siteId=tower.siteId OR worker.siteId=area.siteId""")
 db.execSQL("DROP TABLE legacy_task_worker_assignments")
}}

val MIGRATION_4_5:Migration=object:Migration(4,5){override fun migrate(db:SupportSQLiteDatabase){
 db.execSQL("CREATE TABLE IF NOT EXISTS site_work_templates (id TEXT NOT NULL, siteId TEXT NOT NULL, targetType TEXT NOT NULL, PRIMARY KEY(id), FOREIGN KEY(siteId) REFERENCES sites(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_site_work_templates_siteId ON site_work_templates(siteId)")
 db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_site_work_templates_siteId_targetType ON site_work_templates(siteId,targetType)")
 db.execSQL("CREATE TABLE IF NOT EXISTS work_template_items (id TEXT NOT NULL, templateId TEXT NOT NULL, itemKey TEXT NOT NULL, displayOrder INTEGER NOT NULL, title TEXT NOT NULL, itemType TEXT NOT NULL, defaultUnitsCount INTEGER NOT NULL, PRIMARY KEY(id), FOREIGN KEY(templateId) REFERENCES site_work_templates(id) ON UPDATE NO ACTION ON DELETE CASCADE, CHECK(defaultUnitsCount >= 0))")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_template_items_templateId ON work_template_items(templateId)")
 db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_work_template_items_templateId_itemKey ON work_template_items(templateId,itemKey)")
 db.execSQL("CREATE TABLE IF NOT EXISTS work_template_options (id TEXT NOT NULL, itemId TEXT NOT NULL, optionKey TEXT NOT NULL, title TEXT NOT NULL, displayOrder INTEGER NOT NULL, PRIMARY KEY(id), FOREIGN KEY(itemId) REFERENCES work_template_items(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_template_options_itemId ON work_template_options(itemId)")
 db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_work_template_options_itemId_optionKey ON work_template_options(itemId,optionKey)")
 db.execSQL("CREATE TABLE IF NOT EXISTS work_executions (id TEXT NOT NULL, apartmentId TEXT, serviceAreaId TEXT, templateItemId TEXT NOT NULL, state TEXT NOT NULL, updatedAt INTEGER NOT NULL, PRIMARY KEY(id), FOREIGN KEY(apartmentId) REFERENCES apartments(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(serviceAreaId) REFERENCES service_areas(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(templateItemId) REFERENCES work_template_items(id) ON UPDATE NO ACTION ON DELETE RESTRICT, CHECK ((apartmentId IS NOT NULL AND serviceAreaId IS NULL) OR (apartmentId IS NULL AND serviceAreaId IS NOT NULL)), CHECK(state IN ('done','active','not_started')))")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_executions_apartmentId ON work_executions(apartmentId)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_executions_serviceAreaId ON work_executions(serviceAreaId)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_executions_templateItemId ON work_executions(templateItemId)")
 db.execSQL("CREATE TABLE IF NOT EXISTS work_execution_units (id TEXT NOT NULL, executionId TEXT NOT NULL, optionId TEXT, unitLabel TEXT NOT NULL, quantity INTEGER NOT NULL, PRIMARY KEY(id), FOREIGN KEY(executionId) REFERENCES work_executions(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(optionId) REFERENCES work_template_options(id) ON UPDATE NO ACTION ON DELETE SET NULL, CHECK(quantity >= 0))")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_execution_units_executionId ON work_execution_units(executionId)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_execution_units_optionId ON work_execution_units(optionId)")
 db.execSQL("CREATE TABLE IF NOT EXISTS work_execution_workers (executionId TEXT NOT NULL, workerId TEXT NOT NULL, assignedAt INTEGER NOT NULL, PRIMARY KEY(executionId,workerId), FOREIGN KEY(executionId) REFERENCES work_executions(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(workerId) REFERENCES workers(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
 db.execSQL("CREATE INDEX IF NOT EXISTS index_work_execution_workers_workerId ON work_execution_workers(workerId)")
 installWorkExecutionTriggers(db)
}}
private const val WORK_EXECUTION_INSERT_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_work_execution_parent_insert BEFORE INSERT ON work_executions FOR EACH ROW WHEN ((NEW.apartmentId IS NULL) = (NEW.serviceAreaId IS NULL)) BEGIN SELECT RAISE(ABORT, 'Work execution must belong to exactly one apartment or service area'); END"""
private const val WORK_EXECUTION_UPDATE_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_work_execution_parent_update BEFORE UPDATE OF apartmentId,serviceAreaId ON work_executions FOR EACH ROW WHEN ((NEW.apartmentId IS NULL) = (NEW.serviceAreaId IS NULL)) BEGIN SELECT RAISE(ABORT, 'Work execution must belong to exactly one apartment or service area'); END"""
private const val WORK_EXECUTION_STATE_INSERT_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_work_execution_state_insert BEFORE INSERT ON work_executions FOR EACH ROW WHEN NEW.state NOT IN ('done','active','not_started') BEGIN SELECT RAISE(ABORT, 'Unsupported work execution state'); END"""
private const val WORK_EXECUTION_STATE_UPDATE_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_work_execution_state_update BEFORE UPDATE OF state ON work_executions FOR EACH ROW WHEN NEW.state NOT IN ('done','active','not_started') BEGIN SELECT RAISE(ABORT, 'Unsupported work execution state'); END"""
private const val WORK_EXECUTION_UNIT_INSERT_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_work_execution_unit_quantity_insert BEFORE INSERT ON work_execution_units FOR EACH ROW WHEN NEW.quantity < 0 BEGIN SELECT RAISE(ABORT, 'Execution quantity cannot be negative'); END"""
private const val WORK_EXECUTION_UNIT_UPDATE_TRIGGER="""CREATE TRIGGER IF NOT EXISTS validate_work_execution_unit_quantity_update BEFORE UPDATE OF quantity ON work_execution_units FOR EACH ROW WHEN NEW.quantity < 0 BEGIN SELECT RAISE(ABORT, 'Execution quantity cannot be negative'); END"""
private fun installWorkExecutionTriggers(db:SupportSQLiteDatabase){db.execSQL(WORK_EXECUTION_INSERT_TRIGGER);db.execSQL(WORK_EXECUTION_UPDATE_TRIGGER);db.execSQL(WORK_EXECUTION_STATE_INSERT_TRIGGER);db.execSQL(WORK_EXECUTION_STATE_UPDATE_TRIGGER);db.execSQL(WORK_EXECUTION_UNIT_INSERT_TRIGGER);db.execSQL(WORK_EXECUTION_UNIT_UPDATE_TRIGGER)}

@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,HvacWorkTaskEntity::class,AttendanceRecordEntity::class,AppStateEntity::class,TaskWorkerAssignmentEntity::class,SiteWorkTemplateEntity::class,WorkTemplateItemEntity::class,WorkTemplateOptionEntity::class,WorkExecutionEntity::class,WorkExecutionUnitEntity::class,WorkExecutionWorkerEntity::class],version=5,exportSchema=true)
abstract class AppDatabase:RoomDatabase(){
 abstract fun site():SiteDao; abstract fun tower():TowerDao; abstract fun serviceArea():ServiceAreaDao; abstract fun floor():FloorDao
 abstract fun apartment():ApartmentDao; abstract fun worker():WorkerDao; abstract fun task():TaskDao; abstract fun taskAssignments():TaskWorkerAssignmentDao; abstract fun attendance():AttendanceDao
 abstract fun dashboard():DashboardDao; abstract fun appState():AppStateDao; abstract fun workExecution():WorkExecutionDao; abstract fun workExecutionWorkers():WorkExecutionWorkerDao
 companion object{val CALLBACK=object:RoomDatabase.Callback(){override fun onCreate(db:SupportSQLiteDatabase){installFloorTriggers(db);installWorkExecutionTriggers(db)}}}
}
sealed interface AttendanceInsertResult{data object Saved:AttendanceInsertResult;data object DuplicateWorkerDay:AttendanceInsertResult}
interface SiteleaderRepository{
 fun observeDashboard(siteId:String?,day:Long):Flow<DashboardStats>; fun observeSites():Flow<List<SiteEntity>>
 fun observeTowers(site:String):Flow<List<TowerEntity>>; fun observeTowerSummaries(site:String):Flow<List<TowerSummaryRow>>; fun observeWorkerWorkLog(site:String):Flow<List<WorkerWorkLogRow>>; fun observeServiceAreas(site:String):Flow<List<ServiceAreaEntity>>
 fun observeFloors(parent:String):Flow<List<FloorEntity>>; fun observeApartments(floor:String):Flow<List<ApartmentEntity>>
 fun observeWorkers(site:String):Flow<List<WorkerEntity>>; fun observeAttendance(site:String,date:Long):Flow<List<AttendanceRecordEntity>>; fun observeApartment(id:String):Flow<ApartmentEntity?>
 fun observeTasks(apartment:String):Flow<List<HvacWorkTaskEntity>>; fun observeAppState():Flow<AppStateEntity?>
 suspend fun saveAppState(v:AppStateEntity); suspend fun updateAppState(change:(AppStateEntity)->AppStateEntity):AppStateEntity; suspend fun restoreAppState():AppStateEntity
 fun observeTaskAssignments(taskId:String):Flow<List<TaskWorkerAssignmentEntity>>; suspend fun assignTaskToWorker(taskId:String,workerId:String,siteId:String); suspend fun unassignTask(taskId:String,workerId:String,siteId:String); suspend fun addWorkExecution(v:WorkExecutionEntity); suspend fun assignExecutionToWorker(executionId:String,workerId:String,siteId:String); suspend fun unassignExecutionWorker(executionId:String,workerId:String,siteId:String)
 suspend fun addSite(v:SiteEntity); suspend fun addTower(v:TowerEntity)
 suspend fun addServiceArea(v:ServiceAreaEntity); suspend fun addFloor(v:FloorEntity); suspend fun addApartment(v:ApartmentEntity)
 suspend fun addWorker(v:WorkerEntity); suspend fun addTask(v:HvacWorkTaskEntity); suspend fun updateTaskStatus(id:String,status:String)
 suspend fun addAttendance(v:AttendanceRecordEntity):AttendanceInsertResult; suspend fun updateAttendanceStatus(workerId:String,date:Long,status:String):Int
}
class RoomSiteleaderRepository(private val db:AppDatabase):SiteleaderRepository{
 override fun observeDashboard(siteId:String?,day:Long)=db.dashboard().stats(siteId,day); override fun observeSites()=db.site().all()
 override fun observeTowers(site:String)=db.tower().forSite(site); override fun observeTowerSummaries(site:String)=db.tower().summaries(site); override fun observeWorkerWorkLog(site:String)=db.taskAssignments().workLogForSite(site); override fun observeServiceAreas(site:String)=db.serviceArea().forSite(site)
 override fun observeFloors(parent:String)=db.floor().forParent(parent); override fun observeApartments(floor:String)=db.apartment().forFloor(floor)
 override fun observeWorkers(site:String)=db.worker().forSite(site); override fun observeAttendance(site:String,date:Long)=db.attendance().forDay(site,date); override fun observeApartment(id:String)=db.apartment().byId(id)
 override fun observeTasks(apartment:String)=db.task().forApartment(apartment); override fun observeAppState()=db.appState().observe(); override fun observeTaskAssignments(taskId:String)=db.taskAssignments().forTask(taskId)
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
 override suspend fun assignTaskToWorker(taskId:String,workerId:String,siteId:String) = db.withTransaction {
  require(db.task().siteIdForTask(taskId)==siteId) { "Task does not belong to the active site." }
  val taskStatus=db.task().statusForTask(taskId)
  require(taskStatus in setOf(HvacTaskStatus.PENDING,HvacTaskStatus.IN_PROGRESS,HvacTaskStatus.ON_HOLD)) { "Completed or missing tasks cannot receive worker assignments." }
  val worker=db.worker().byId(workerId)
  require(worker!=null && worker.siteId==siteId && worker.active) { "Worker does not belong to the active site or is inactive." }
  val today=LocalDate.now().toEpochDay()
  val record=db.attendance().byWorkerAndDay(workerId,siteId,today)
  require(record!=null && record.status in setOf(AttendanceStatus.PRESENT,AttendanceStatus.LATE)) { "Worker must have Present or Late attendance recorded for today before assignment." }
  require(!db.taskAssignments().hasOtherUnfinishedTask(workerId,taskId) && !db.workExecutionWorkers().hasUnfinishedAssignment(workerId)) { "Worker is already assigned to another unfinished task or execution." }
  val insertedRows=db.taskAssignments().insert(TaskWorkerAssignmentEntity(taskId,workerId))
  check(insertedRows!=-1L) { "Worker is already assigned to this task." }
  Unit
 }
 override suspend fun unassignTask(taskId:String,workerId:String,siteId:String) {
  require(db.taskAssignments().remove(taskId,workerId,siteId)==1) { "Worker assignment was not found in the active site." }
 }
 override suspend fun addWorkExecution(v:WorkExecutionEntity){
  require((v.apartmentId==null) xor (v.serviceAreaId==null)){"A work execution must belong to exactly one apartment or service area."}
  require(v.state in setOf("done","active","not_started")){"Unsupported work execution state: ${v.state}"}
  db.workExecution().insert(v)
 }
 override suspend fun assignExecutionToWorker(executionId:String,workerId:String,siteId:String)=db.withTransaction{
  require(db.workExecution().siteIdForExecution(executionId)==siteId){"Execution does not belong to the active site."}
  require(db.workExecution().stateForExecution(executionId) in setOf("not_started","active")){"Completed or missing executions cannot receive worker assignments."}
  val worker=db.worker().byId(workerId)
  require(worker!=null && worker.siteId==siteId && worker.active){"Worker does not belong to the active site or is inactive."}
  val today=LocalDate.now().toEpochDay()
  val attendance=db.attendance().byWorkerAndDay(workerId,siteId,today)
  require(attendance!=null && attendance.status in setOf(AttendanceStatus.PRESENT,AttendanceStatus.LATE)){"Worker must have Present or Late attendance recorded for today before assignment."}
  require(!db.taskAssignments().hasOtherUnfinishedTask(workerId,"") && !db.workExecution().hasOtherUnfinishedExecution(workerId,executionId)){"Worker is already assigned to another unfinished task or execution."}
  check(db.workExecutionWorkers().insert(WorkExecutionWorkerEntity(executionId,workerId))!=-1L){"Worker is already assigned to this execution."}
  Unit
 }
 override suspend fun unassignExecutionWorker(executionId:String,workerId:String,siteId:String){
  require(db.workExecution().siteIdForExecution(executionId)==siteId){"Execution does not belong to the active site."}
  require(db.workExecutionWorkers().remove(executionId,workerId)==1){"Worker assignment was not found in the active site."}
 }
 override suspend fun addSite(v:SiteEntity)=db.site().insert(v); override suspend fun addTower(v:TowerEntity)=db.tower().insert(v)
 override suspend fun addServiceArea(v:ServiceAreaEntity)=db.serviceArea().insert(v)
 override suspend fun addFloor(v:FloorEntity){require((v.towerId==null) xor (v.serviceAreaId==null)){"A floor must belong to exactly one tower or service area."};db.floor().insert(v)}
 override suspend fun addApartment(v:ApartmentEntity)=db.apartment().insert(v); override suspend fun addWorker(v:WorkerEntity)=db.worker().insert(v)
 override suspend fun addTask(v:HvacWorkTaskEntity){require(v.status in HvacTaskStatus.all){"Unsupported HVAC task status: ${v.status}"};db.task().insert(v)}
 override suspend fun updateTaskStatus(id:String,status:String){require(status in HvacTaskStatus.all){"Unsupported HVAC task status: $status"};db.task().updateStatus(id,status,if(status==HvacTaskStatus.COMPLETED)System.currentTimeMillis() else null)}
 override suspend fun updateAttendanceStatus(workerId:String,date:Long,status:String):Int{require(status in AttendanceStatus.all){"Unsupported attendance status: $status"};db.attendance().updateStatus(workerId,date,status);return db.taskAssignments().unfinishedAssignmentCount(workerId)+db.workExecutionWorkers().unfinishedAssignmentCount(workerId)}
 override suspend fun addAttendance(v:AttendanceRecordEntity):AttendanceInsertResult{
  require(v.status in AttendanceStatus.all){"Unsupported attendance status: ${v.status}"}
  try{db.attendance().insert(v);return AttendanceInsertResult.Saved}catch(e:SQLiteConstraintException){
   val m=e.message.orEmpty()
   if(m.contains("UNIQUE constraint failed: attendance_records.workerId")&&m.contains("attendance_records.workDate"))return AttendanceInsertResult.DuplicateWorkerDay
   throw e
  }
 }
}
