package com.example.sitelead
import android.app.Application
import androidx.room.Room
import com.example.sitelead.data.AppDatabase
import com.example.sitelead.data.MIGRATION_1_2
import com.example.sitelead.data.MIGRATION_2_3
import com.example.sitelead.data.MIGRATION_3_4
import com.example.sitelead.data.MIGRATION_4_5
import com.example.sitelead.data.RoomSiteleaderRepository
class SiteleaderApplication:Application(){
 private val db by lazy{Room.databaseBuilder(applicationContext,AppDatabase::class.java,"siteleader.db").addMigrations(MIGRATION_1_2,MIGRATION_2_3,MIGRATION_3_4,MIGRATION_4_5).addCallback(AppDatabase.CALLBACK).build()}
 val repository by lazy{RoomSiteleaderRepository(db)}
}