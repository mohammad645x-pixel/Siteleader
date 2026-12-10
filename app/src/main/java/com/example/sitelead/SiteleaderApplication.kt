package com.example.sitelead
import android.app.Application
import androidx.room.Room
import com.example.sitelead.data.AppDatabase
import com.example.sitelead.data.RoomSiteleaderRepository
class SiteleaderApplication:Application() { private val db by lazy { Room.databaseBuilder(applicationContext,AppDatabase::class.java,"siteleader.db").build() }; val repository by lazy { RoomSiteleaderRepository(db) } }
