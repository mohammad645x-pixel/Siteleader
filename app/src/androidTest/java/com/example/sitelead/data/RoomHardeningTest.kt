package com.example.sitelead.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomHardeningTest {
 private lateinit var context:Context
 private lateinit var db:AppDatabase

 @Before fun setUp() {
  context=ApplicationProvider.getApplicationContext()
  db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()
 }
 @After fun tearDown(){ db.close() }

 @Test fun duplicateWorkerDateIsMappedWithoutCrash()=runBlocking {
  db.site().insert(SiteEntity("s","Site","S"))
  db.worker().insert(WorkerEntity("w","s","W1","Worker"))
  val repo=RoomSiteleaderRepository(db)
  val attendance=AttendanceRecordEntity("a1","w","s",20000L,AttendanceStatus.PRESENT)
  assertEquals(AttendanceInsertResult.Saved,repo.addAttendance(attendance))
  assertEquals(AttendanceInsertResult.DuplicateWorkerDay,repo.addAttendance(attendance.copy(id="a2",status=AttendanceStatus.LATE)))
  assertEquals(1,db.openHelper.readableDatabase.query("SELECT * FROM attendance_records").count)
 }

 @Test fun floorRequiresExactlyOneParentAtRepositoryAndDatabase()=runBlocking {
  db.site().insert(SiteEntity("s","Site","S"))
  db.tower().insert(TowerEntity("t","s","Tower","T"))
  val repo=RoomSiteleaderRepository(db)
  assertThrows(IllegalArgumentException::class.java){ runBlocking { repo.addFloor(FloorEntity("f0",null,null,"GF","Ground")) } }
  assertThrows(IllegalArgumentException::class.java){ runBlocking { repo.addFloor(FloorEntity("f1","t","a","GF","Ground")) } }
  assertThrows(android.database.sqlite.SQLiteConstraintException::class.java){ runBlocking { db.floor().insert(FloorEntity("f2",null,null,"GF","Ground")) } }
  repo.addFloor(FloorEntity("f3","t",null,"GF","Ground"))
 }

 @Test fun migrationOneToTwoPreservesStoredRows()=runBlocking {
  val name="siteleader-migration-test.db"
  context.deleteDatabase(name)
  val old=Room.databaseBuilder(context,LegacyV1Database::class.java,name).allowMainThreadQueries().build()
  old.site().insert(SiteEntity("legacy","Legacy Site","LS"))
  old.worker().insert(WorkerEntity("legacy-worker","legacy","LW1","Legacy Worker"))
  old.close()
  val upgraded=Room.databaseBuilder(context,AppDatabase::class.java,name)
   .addMigrations(MIGRATION_1_2).addCallback(AppDatabase.CALLBACK).allowMainThreadQueries().build()
  try {
   val site=upgraded.openHelper.readableDatabase.query("SELECT name FROM sites WHERE id='legacy'")
   site.use { assertEquals(true,it.moveToFirst()); assertEquals("Legacy Site",it.getString(0)) }
   assertEquals(1,upgraded.openHelper.readableDatabase.query("SELECT * FROM workers WHERE id='legacy-worker'").count)
  } finally { upgraded.close(); context.deleteDatabase(name) }
 }
}

@Database(entities=[SiteEntity::class,TowerEntity::class,ServiceAreaEntity::class,FloorEntity::class,ApartmentEntity::class,WorkerEntity::class,HvacWorkTaskEntity::class,AttendanceRecordEntity::class],version=1,exportSchema=false)
abstract class LegacyV1Database:RoomDatabase(){ abstract fun site():SiteDao; abstract fun worker():WorkerDao }
