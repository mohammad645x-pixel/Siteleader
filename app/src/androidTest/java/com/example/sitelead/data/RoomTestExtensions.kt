package com.example.sitelead.data
import android.database.Cursor
internal val Cursor.count:Int get()=use { c -> var n=0; while(c.moveToNext()) n++; n }
