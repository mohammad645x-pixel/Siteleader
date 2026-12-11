package com.example.sitelead.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
  val upgraded=Room.databaseBuilder(context,AppDatabase::class.java,name).addMigrations(MIGRATION_1_2,MIGRATION_2_3).addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()
  try{
   upgraded.openHelper.readableDatabase.query("SELECT name FROM sites WHERE id='legacy'").use{c->assertEquals(true,c.moveToFirst());assertEquals("Legacy Site",c.getString(0))}
   assertEquals(1,upgraded.openHelper.readableDatabase.query("SELECT * FROM workers WHERE id='legacy-worker'").count)
   assertEquals(0,upgraded.openHelper.readableDatabase.query("SELECT * FROM app_state").count)
   upgraded.appState().save(AppStateEntity(activeSiteId="legacy"));assertEquals("legacy",upgraded.appState().get()?.activeSiteId)
  }finally{upgraded.close();context.deleteDatabase(name)}
 }
 @Test fun towerSummaryAndWorkerWorkLogAreReadOnlyRoomProjections()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"))
  db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  db.worker().insert(WorkerEntity("w","s","W1","Worker"))
  db.task().insert(HvacWorkTaskEntity("task","a","FCU","FCU",status=HvacTaskStatus.COMPLETED,scheduledDate=20000L,assignedWorkerId="w"))
  val tower=db.tower().summaries("s").first().single()
  assertEquals(1,tower.floorCount);assertEquals(1,tower.apartmentCount);assertEquals(1,tower.taskCount);assertEquals(1,tower.completedTaskCount)
  val log=db.worker().workLogForSite("s").first().single()
  assertEquals("Worker",log.workerName);assertEquals("101",log.apartmentNumber);assertEquals("FCU",log.taskTitle)
 }
 @Test fun apartmentProgressAndTowerSummaryUseTheSameAllDateRoomTasks()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"))
  db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  repeat(4){index->
   db.task().insert(HvacWorkTaskEntity(
    id="task-$index",apartmentId="a",title="Task $index",taskCode="TASK_$index",
    status=if(index==0) HvacTaskStatus.COMPLETED else HvacTaskStatus.PENDING,
    scheduledDate=20_000L
   ))
  }

  val apartmentTasks=db.task().forApartment("a").first()
  val apartmentProgress=TaskProgress.from(apartmentTasks)
  val tower=db.tower().summaries("s").first().single()
  assertEquals(1,apartmentProgress.completed);assertEquals(4,apartmentProgress.total)
  assertEquals(apartmentProgress.completed,tower.completedTaskCount)
  assertEquals(apartmentProgress.total,tower.taskCount)

  // The dashboard query is deliberately day-scoped; this proves why it cannot
  // be mixed with the all-date apartment and tower progress counters.
  val anotherDay=db.dashboard().stats(20_001L).first()
  assertEquals(0,anotherDay.completedTasksToday);assertEquals(0,anotherDay.totalTasksToday)
 }

 @Test fun hvacCompletionUpdatesDashboardAndCanReopen()=runBlocking{
  db.site().insert(SiteEntity("s","Site","S"));db.tower().insert(TowerEntity("t","s","Tower","T"));db.floor().insert(FloorEntity("f","t",null,"GF","Ground"));db.apartment().insert(ApartmentEntity("a","f","101"))
  val repo=RoomSiteleaderRepository(db);val day=LocalDate.now().toEpochDay()
  repo.addTask(HvacWorkTaskEntity("task","a","FCU","FCU",scheduledDate=day));repo.updateTaskStatus("task",HvacTaskStatus.COMPLETED)
  assertEquals(HvacTaskStatus.COMPLETED,db.task().forApartment("a").first().single().status)
  assertEquals(100,db.dashboard().stats(day).first().progressPercent)
  repo.updateTaskStatus("task",HvacTaskStatus.PENDING);assertEquals(null,db.task().forApartment("a").first().single().completedAt)
 }
}
@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,HvacWorkTaskEntity::class,AttendanceRecordEntity::class],version=1,exportSchema=false)
abstract class LegacyV1Database:RoomDatabase(){abstract fun site():SiteDao;abstract fun worker():WorkerDao}
