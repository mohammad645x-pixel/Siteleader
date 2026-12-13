package com.example.sitelead.data

import android.database.sqlite.SQLiteConstraintException
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class RoomHardeningTest{
 private lateinit var context:Context;private lateinit var db:AppDatabase
 @Before fun setUp(){context=ApplicationProvider.getApplicationContext();db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()}
 @After fun tearDown(){db.close()}

 @Test fun populatedV4DatabaseMigratesToV5AndPreservesLegacyRowsAndAssignmentRules()=runBlocking{
  val name="siteleader-v4-to-v5.db";context.deleteDatabase(name)
  val old=Room.databaseBuilder(context,LegacyV4Database::class.java,name).allowMainThreadQueries().build()
  val legacy=old.openHelper.writableDatabase
  legacy.execSQL("INSERT INTO sites(id,name,code) VALUES('s1','Site One','S1')")
  legacy.execSQL("INSERT INTO towers(id,siteId,name,code) VALUES('t1','s1','Tower One','T1')")
  legacy.execSQL("INSERT INTO service_areas(id,siteId,name,code) VALUES('area1','s1','Pump Room','P1')")
  legacy.execSQL("INSERT INTO floors(id,towerId,serviceAreaId,floorCode,displayName) VALUES('f1','t1',NULL,'GF','Ground')")
  legacy.execSQL("INSERT INTO apartments(id,floorId,unitNumber) VALUES('a1','f1','101')")
  legacy.execSQL("INSERT INTO workers(id,siteId,employeeCode,fullName,active) VALUES('w1','s1','W1','Worker One',1)")
  legacy.execSQL("INSERT INTO workers(id,siteId,employeeCode,fullName,active) VALUES('w2','s1','W2','Worker Two',1)")
  legacy.execSQL("INSERT INTO hvac_work_tasks(id,apartmentId,title,taskCode,status,scheduledDate,holdReason,completedAt) VALUES('legacy-task','a1','Legacy FCU','FCU','IN_PROGRESS',20000,NULL,NULL)")
  legacy.execSQL("INSERT INTO hvac_work_tasks(id,apartmentId,title,taskCode,status,scheduledDate,holdReason,completedAt) VALUES('legacy-task-2','a1','Legacy Testing','TEST','PENDING',20000,NULL,NULL)")
  legacy.execSQL("INSERT INTO task_worker_assignments(taskId,workerId,assignedAt) VALUES('legacy-task','w1',100)")
  legacy.execSQL("INSERT INTO attendance_records(id,workerId,siteId,workDate,status) VALUES('att-w1','w1','s1',${LocalDate.now().toEpochDay()},'PRESENT')")
  legacy.execSQL("INSERT INTO attendance_records(id,workerId,siteId,workDate,status) VALUES('att-w2','w2','s1',${LocalDate.now().toEpochDay()},'LATE')")
  legacy.execSQL("INSERT INTO app_state(id,activeSiteId,activeParentId,activeParentType,activeFloorId,activeApartmentId) VALUES(1,'s1','t1','TOWER','f1','a1')")
  old.close()

  val upgraded=Room.databaseBuilder(context,AppDatabase::class.java,name)
   .addMigrations(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4,MIGRATION_4_5)
   .addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()
  try{
   val sql=upgraded.openHelper.writableDatabase
   assertEquals(1,sql.query("SELECT * FROM sites WHERE id='s1'").count)
   assertEquals(1,sql.query("SELECT * FROM hvac_work_tasks WHERE id='legacy-task'").count)
   assertEquals(1,sql.query("SELECT * FROM task_worker_assignments WHERE taskId='legacy-task' AND workerId='w1'").count)
   assertEquals(1,sql.query("SELECT * FROM attendance_records WHERE workerId='w1'").count)
   assertEquals("a1",upgraded.appState().get()?.activeApartmentId)
   val expectedTables=listOf("site_work_templates","work_template_items","work_template_options","work_executions","work_execution_units","work_execution_workers")
   expectedTables.forEach{table->assertEquals(1,sql.query("SELECT 1 FROM sqlite_master WHERE type='table' AND name='$table'").count)}

   sql.execSQL("INSERT INTO site_work_templates(id,siteId,targetType) VALUES('tpl-a','s1','apartment')")
   sql.execSQL("INSERT INTO site_work_templates(id,siteId,targetType) VALUES('tpl-s','s1','service_area')")
   sql.execSQL("INSERT INTO work_template_items(id,templateId,itemKey,displayOrder,title,itemType,defaultUnitsCount) VALUES('item-a','tpl-a','duct',0,'Duct','unit_counter',0)")
   sql.execSQL("INSERT INTO work_template_items(id,templateId,itemKey,displayOrder,title,itemType,defaultUnitsCount) VALUES('item-s','tpl-s','pump',0,'Pump','status_only',0)")
   sql.execSQL("INSERT INTO work_template_options(id,itemId,optionKey,title,displayOrder) VALUES('opt-a','item-a','installed','Installed',0)")
   assertThrows(SQLiteConstraintException::class.java){sql.execSQL("INSERT INTO work_executions(id,apartmentId,serviceAreaId,templateItemId,state,updatedAt) VALUES('invalid-none',NULL,NULL,'item-a','active',1)")}
   assertThrows(SQLiteConstraintException::class.java){sql.execSQL("INSERT INTO work_executions(id,apartmentId,serviceAreaId,templateItemId,state,updatedAt) VALUES('invalid-both','a1','area1','item-a','active',1)")}
   sql.execSQL("INSERT INTO work_executions(id,apartmentId,serviceAreaId,templateItemId,state,updatedAt) VALUES('exec-a','a1',NULL,'item-a','not_started',1)")
   sql.execSQL("INSERT INTO work_executions(id,apartmentId,serviceAreaId,templateItemId,state,updatedAt) VALUES('exec-s',NULL,'area1','item-s','active',1)")
   assertThrows(SQLiteConstraintException::class.java){sql.execSQL("INSERT INTO work_execution_units(id,executionId,optionId,unitLabel,quantity) VALUES('bad-qty','exec-a',NULL,'duct',-1)")}
   sql.execSQL("INSERT INTO work_execution_units(id,executionId,optionId,unitLabel,quantity) VALUES('unit-1','exec-a','opt-a','duct',3)")

   val repo=RoomSiteleaderRepository(upgraded)
   assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignExecutionToWorker("exec-a","w1","s1")}}
   sql.execSQL("UPDATE hvac_work_tasks SET status='COMPLETED',completedAt=2 WHERE id='legacy-task'")
   repo.assignExecutionToWorker("exec-a","w1","s1")
   repo.assignExecutionToWorker("exec-a","w2","s1")
   assertEquals(2,sql.query("SELECT * FROM work_execution_workers WHERE executionId='exec-a'").count)
   assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignExecutionToWorker("exec-s","w1","s1")}}
   assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignTaskToWorker("legacy-task-2","w2","s1")}}
   repo.unassignExecutionWorker("exec-a","w1","s1")
   repo.assignExecutionToWorker("exec-s","w1","s1")
   assertEquals(1,sql.query("SELECT * FROM work_execution_workers WHERE executionId='exec-s' AND workerId='w1'").count)
  }finally{upgraded.close();context.deleteDatabase(name)}
 }

 @Test fun duplicateWorkerDateIsMappedWithoutCrash()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.worker().insert(WorkerEntity("w","s","W1","Worker"));val repo=RoomSiteleaderRepository(db)
  val a=AttendanceRecordEntity("a1","w","s",20000L,AttendanceStatus.PRESENT)
  assertEquals(AttendanceInsertResult.Saved,repo.addAttendance(a));assertEquals(AttendanceInsertResult.DuplicateWorkerDay,repo.addAttendance(a.copy(id="a2",status=AttendanceStatus.LATE)))
  assertEquals(1,db.openHelper.readableDatabase.query("SELECT * FROM attendance_records").count)
  repo.updateAttendanceStatus("w",20000L,AttendanceStatus.LATE)
  assertEquals(AttendanceStatus.LATE,db.attendance().forDay("s",20000L).first().single().status)
 }
 @Test fun floorRequiresExactlyOneParentAtRepositoryAndDatabase()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"));val repo=RoomSiteleaderRepository(db)
  assertThrows(IllegalArgumentException::class.java){runBlocking{repo.addFloor(FloorEntity("f0",null,null,"GF","Ground"))}}
  assertThrows(IllegalArgumentException::class.java){runBlocking{repo.addFloor(FloorEntity("f1","t","a","GF","Ground"))}}
  assertThrows(android.database.sqlite.SQLiteConstraintException::class.java){runBlocking{db.floor().insert(FloorEntity("f2",null,null,"GF","Ground"))}}
  repo.addFloor(FloorEntity("f3","t",null,"GF","Ground"))
 }
 @Test fun migrationOneToThreePreservesRowsAndAddsActiveState()=runBlocking{
  val name="siteleader-migration-test.db";context.deleteDatabase(name)
  val old=Room.databaseBuilder(context,LegacyV1Database::class.java,name).allowMainThreadQueries().build()
  old.site().insert(SiteEntity("legacy","Legacy Site","LS"));old.worker().insert(WorkerEntity("legacy-worker","legacy","LW1","Legacy Worker"));old.close()
  val upgraded=Room.databaseBuilder(context,AppDatabase::class.java,name).addMigrations(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4,MIGRATION_4_5).addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()
  try{
   upgraded.openHelper.readableDatabase.query("SELECT name FROM sites WHERE id='legacy'").use{c->assertEquals(true,c.moveToFirst());assertEquals("Legacy Site",c.getString(0))}
   assertEquals(1,upgraded.openHelper.readableDatabase.query("SELECT * FROM workers WHERE id='legacy-worker'").count)
   assertEquals(0,upgraded.openHelper.readableDatabase.query("SELECT * FROM app_state").count)
   upgraded.appState().save(AppStateEntity(activeSiteId="legacy"));assertEquals("legacy",upgraded.appState().get()?.activeSiteId)
  }finally{upgraded.close();context.deleteDatabase(name)}
 }
 @Test fun realV3ToV4MigrationPreservesValidAssignmentsAndRemovesLegacyColumn()=runBlocking{
  val name="siteleader-v3-to-v4.db";context.deleteDatabase(name)
  val legacy=Room.databaseBuilder(context,LegacyV3Database::class.java,name).allowMainThreadQueries().build()
  val sql=legacy.openHelper.writableDatabase
  sql.execSQL("INSERT INTO sites(id,name,code) VALUES('s1','Site One','S1')")
  sql.execSQL("INSERT INTO sites(id,name,code) VALUES('s2','Site Two','S2')")
  sql.execSQL("INSERT INTO towers(id,siteId,name,code) VALUES('t1','s1','Tower One','T1')")
  sql.execSQL("INSERT INTO floors(id,towerId,serviceAreaId,floorCode,displayName) VALUES('f1','t1',NULL,'GF','Ground')")
  sql.execSQL("INSERT INTO apartments(id,floorId,unitNumber) VALUES('a1','f1','101')")
  sql.execSQL("INSERT INTO workers(id,siteId,employeeCode,fullName,active) VALUES('w1','s1','W1','Worker One',1)")
  sql.execSQL("INSERT INTO workers(id,siteId,employeeCode,fullName,active) VALUES('w2','s2','W2','Worker Two',1)")
  sql.execSQL("INSERT INTO hvac_work_tasks(id,apartmentId,title,taskCode,status,scheduledDate,assignedWorkerId,holdReason,completedAt) VALUES('task1','a1','FCU','FCU','IN_PROGRESS',20000,'w1',NULL,NULL)")
  sql.execSQL("INSERT INTO hvac_work_tasks(id,apartmentId,title,taskCode,status,scheduledDate,assignedWorkerId,holdReason,completedAt) VALUES('task2','a1','Testing','TEST','PENDING',20000,'w2',NULL,NULL)")
  sql.execSQL("UPDATE room_master_table SET identity_hash='siteleader-room-v3-pending-ksp' WHERE id=42")
  legacy.close()
  val upgraded=Room.databaseBuilder(context,AppDatabase::class.java,name).addMigrations(MIGRATION_3_4,MIGRATION_4_5).addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()
  try{
   assertEquals(2,upgraded.task().forApartment("a1").first().size)
   val migrated=upgraded.taskAssignments().forTask("task1").first()
   assertEquals(1,migrated.size);assertEquals("w1",migrated.single().workerId)
   assertEquals(0,upgraded.taskAssignments().forTask("task2").first().size)
   var legacyColumnExists=false
   upgraded.openHelper.readableDatabase.query("PRAGMA table_info(hvac_work_tasks)").use{cursor->
    val index=cursor.getColumnIndex("name")
    while(cursor.moveToNext()) if(cursor.getString(index)=="assignedWorkerId") legacyColumnExists=true
   }
   assertEquals(false,legacyColumnExists)
  }finally{upgraded.close();context.deleteDatabase(name)}
 }
 @Test fun towerSummaryAndWorkerWorkLogAreReadOnlyRoomProjections()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"))
  db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  db.worker().insert(WorkerEntity("w","s","W1","Worker"))
  db.task().insert(HvacWorkTaskEntity("task","a","FCU","FCU",status=HvacTaskStatus.COMPLETED,scheduledDate=20000L,))
  db.taskAssignments().insert(TaskWorkerAssignmentEntity("task","w",1L))
  val tower=db.tower().summaries("s").first().first { it.id=="t" }
  assertEquals(1,tower.floorCount);assertEquals(1,tower.apartmentCount);assertEquals(1,tower.taskCount);assertEquals(1,tower.completedTaskCount)
  val log=db.taskAssignments().workLogForSite("s").first().single()
  assertEquals("Worker",log.workerName);assertEquals("101",log.apartmentNumber);assertEquals("FCU",log.taskTitle)
 }
 @Test fun apartmentProgressAndTowerSummaryUseTheSameAllDateRoomTasks()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"))
  db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  db.tower().insert(TowerEntity("t2","s","Tower Two","T2"));db.floor().insert(FloorEntity("f2","t2",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a2","f2","102"))
  db.site().insert(SiteEntity("other","Other Site","O"));db.tower().insert(TowerEntity("to","other","Other Tower","TO"));db.floor().insert(FloorEntity("fo","to",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("ao","fo","901"))
  db.worker().insert(WorkerEntity("present-s","s","P1","Present in Site"))
  db.worker().insert(WorkerEntity("present-other","other","P2","Present in Other Site"))
  db.attendance().insert(AttendanceRecordEntity("att-s","present-s","s",20_001L,AttendanceStatus.PRESENT))
  db.attendance().insert(AttendanceRecordEntity("att-other","present-other","other",20_001L,AttendanceStatus.PRESENT))
  repeat(4){index->
   db.task().insert(HvacWorkTaskEntity(
    id="task-$index",apartmentId="a",title="Task $index",taskCode="TASK_$index",
    status=if(index==0) HvacTaskStatus.COMPLETED else HvacTaskStatus.PENDING,
    scheduledDate=20_000L
   ))
  }

  val apartmentTasks=db.task().forApartment("a").first()
  val apartmentProgress=TaskProgress.from(apartmentTasks)
  val tower=db.tower().summaries("s").first().first { it.id=="t" }
  assertEquals(1,apartmentProgress.completed);assertEquals(4,apartmentProgress.total)
  assertEquals(apartmentProgress.completed,tower.completedTaskCount)
  assertEquals(apartmentProgress.total,tower.taskCount)

  // The dashboard query is deliberately day-scoped; this proves why it cannot
  // be mixed with the all-date apartment and tower progress counters.
  db.task().insert(HvacWorkTaskEntity("task-other-apartment","a2","Duct","DUCT",status=HvacTaskStatus.COMPLETED,scheduledDate=20_000L))
  db.task().insert(HvacWorkTaskEntity("task-other-apartment-2","a2","Testing","TEST",scheduledDate=20_000L))
  db.task().insert(HvacWorkTaskEntity("task-other-site","ao","Other","OTHER",scheduledDate=20_000L))
  val anotherDay=db.dashboard().stats("s",20_001L).first()
  assertEquals(0,anotherDay.completedTasksToday);assertEquals(0,anotherDay.totalTasksToday)
  assertEquals(6,anotherDay.totalTaskCount);assertEquals(2,anotherDay.completedTaskCount)
  assertEquals(2,anotherDay.towerCount);assertEquals(2,anotherDay.apartmentCount)
  assertEquals(1,anotherDay.workersPresentToday)
 }

 @Test fun savedProjectContextIsRestoredAndValidatedAgainstRoomHierarchy()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"))
  db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  val repo=RoomSiteleaderRepository(db)
  repo.restoreAppState()
  // Each update reads the latest Room row inside a transaction, not a captured Compose snapshot.
  repo.updateAppState{it.copy(activeSiteId="s")}
  repo.updateAppState{it.copy(activeParentId="t",activeParentType="TOWER")}
  repo.updateAppState{it.copy(activeFloorId="f")}
  repo.updateAppState{it.copy(activeApartmentId="a")}
  val restored=repo.restoreAppState()
  assertEquals("s",restored.activeSiteId);assertEquals("t",restored.activeParentId)
  assertEquals("TOWER",restored.activeParentType);assertEquals("f",restored.activeFloorId)
  assertEquals("a",restored.activeApartmentId)
  // A stale/deleted child selection is cleared without losing the valid site.
  repo.saveAppState(restored.copy(activeApartmentId="missing"))
  val repaired=repo.restoreAppState()
  assertEquals("s",repaired.activeSiteId);assertEquals("t",repaired.activeParentId)
  assertEquals("f",repaired.activeFloorId);assertEquals(null,repaired.activeApartmentId)
 }
 @Test fun multipleWorkersAreAllowedOnOneTaskButWorkerCannotHaveTwoUnfinishedTasks()=runBlocking{
  db.site().insert(SiteEntity("s1","Site One","S1"));db.site().insert(SiteEntity("s2","Site Two","S2"))
  db.tower().insert(TowerEntity("t1","s1","Tower One","T1"));db.tower().insert(TowerEntity("t2","s2","Tower Two","T2"))
  db.floor().insert(FloorEntity("f1","t1",null,"GF","Ground"));db.floor().insert(FloorEntity("f2","t2",null,"GF","Ground"))
  db.apartment().insert(ApartmentEntity("a1","f1","101"));db.apartment().insert(ApartmentEntity("a2","f2","201"))
  db.worker().insert(WorkerEntity("w1","s1","W1","Worker One"));db.worker().insert(WorkerEntity("w2","s1","W2","Worker Two"));db.worker().insert(WorkerEntity("w3","s2","W3","Other Site Worker"))
  db.task().insert(HvacWorkTaskEntity("task1","a1","FCU Installation","FCU_INSTALL",scheduledDate=20_000L))
  db.task().insert(HvacWorkTaskEntity("task2","a1","Testing","TEST",scheduledDate=20_000L))
  val today=LocalDate.now().toEpochDay()
  db.attendance().insert(AttendanceRecordEntity("att1","w1","s1",today,AttendanceStatus.PRESENT))
  db.attendance().insert(AttendanceRecordEntity("att2","w2","s1",today,AttendanceStatus.LATE))
  val repo=RoomSiteleaderRepository(db)
  repo.assignTaskToWorker("task1","w1","s1")
  repo.assignTaskToWorker("task1","w2","s1")
  assertEquals(2,db.taskAssignments().forTask("task1").first().size)
  assertEquals(2,db.taskAssignments().workLogForSite("s1").first().count { it.taskId=="task1" })
  assertThrows(IllegalStateException::class.java){runBlocking{repo.assignTaskToWorker("task1","w1","s1")}}
  assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignTaskToWorker("task2","w1","s1")}}
  assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignTaskToWorker("task1","w3","s1")}}
  repo.unassignTask("task1","w1","s1")
  assertEquals(listOf("w2"),db.taskAssignments().forTask("task1").first().map{it.workerId})
  assertEquals(1,repo.updateAttendanceStatus("w2",today,AttendanceStatus.ABSENT))
  assertEquals(1,db.taskAssignments().forTask("task1").first().size)
  assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignTaskToWorker("task2","w2","s1")}}
  repo.unassignTask("task1","w2","s1")
  assertEquals(0,db.taskAssignments().forTask("task1").first().size)
  repo.updateTaskStatus("task1",HvacTaskStatus.COMPLETED)
  repo.assignTaskToWorker("task2","w1","s1")
  assertEquals(listOf("w1"),db.taskAssignments().forTask("task2").first().map { it.workerId })
 }
 @Test fun absentLeaveAndMissingAttendanceCannotBeAssigned()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"))
  db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  db.worker().insert(WorkerEntity("absent","s","A","Absent"));db.worker().insert(WorkerEntity("leave","s","L","On Leave"));db.worker().insert(WorkerEntity("missing","s","M","No Attendance"))
  db.task().insert(HvacWorkTaskEntity("task","a","FCU","FCU",scheduledDate=LocalDate.now().toEpochDay()))
  val today=LocalDate.now().toEpochDay()
  db.attendance().insert(AttendanceRecordEntity("a1","absent","s",today,AttendanceStatus.ABSENT))
  db.attendance().insert(AttendanceRecordEntity("a2","leave","s",today,AttendanceStatus.LEAVE))
  val repo=RoomSiteleaderRepository(db)
  for(worker in listOf("absent","leave","missing")) {
   assertThrows(IllegalArgumentException::class.java){runBlocking{repo.assignTaskToWorker("task",worker,"s")}}
  }
 }
 @Test fun hvacCompletionUpdatesDashboardAndCanReopen()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"));db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  val repo=RoomSiteleaderRepository(db);val day=LocalDate.now().toEpochDay()
  repo.addTask(HvacWorkTaskEntity("task","a","FCU","FCU",scheduledDate=day));repo.updateTaskStatus("task",HvacTaskStatus.COMPLETED)
  assertEquals(HvacTaskStatus.COMPLETED,db.task().forApartment("a").first().single().status)
  assertEquals(100,db.dashboard().stats("s",day).first().progressPercent)
  repo.updateTaskStatus("task",HvacTaskStatus.PENDING);assertEquals(null,db.task().forApartment("a").first().single().completedAt)
 }
}
@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,HvacWorkTaskEntity::class,AttendanceRecordEntity::class],version=1,exportSchema=false)
abstract class LegacyV1Database:RoomDatabase(){abstract fun site():SiteDao;abstract fun worker():WorkerDao}

@Entity(tableName="hvac_work_tasks",foreignKeys=[
 ForeignKey(entity=ApartmentEntity::class,parentColumns=["id"],childColumns=["apartmentId"],onDelete=ForeignKey.CASCADE),
 ForeignKey(entity=WorkerEntity::class,parentColumns=["id"],childColumns=["assignedWorkerId"],onDelete=ForeignKey.SET_NULL)
],indices=[Index("apartmentId"),Index("assignedWorkerId"),Index(value=["scheduledDate","status"])])
data class LegacyV3HvacWorkTaskEntity(
 @PrimaryKey val id:String,val apartmentId:String,val title:String,val taskCode:String,
 val status:String,val scheduledDate:Long,val assignedWorkerId:String?,val holdReason:String?,val completedAt:Long?
)
@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,LegacyV3HvacWorkTaskEntity::class,AttendanceRecordEntity::class,AppStateEntity::class],version=3,exportSchema=false)
abstract class LegacyV3Database:RoomDatabase()

@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,HvacWorkTaskEntity::class,AttendanceRecordEntity::class,AppStateEntity::class,TaskWorkerAssignmentEntity::class],version=4,exportSchema=false)
abstract class LegacyV4Database:RoomDatabase()
