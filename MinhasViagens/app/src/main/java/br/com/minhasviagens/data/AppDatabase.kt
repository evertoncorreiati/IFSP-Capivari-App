package br.com.minhasviagens.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Banco de dados local do aplicativo (Room / SQLite). */
@Database(
    entities = [Viagem::class, ItemChecklist::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun viagemDao(): ViagemDao

    companion object {
        @Volatile
        private var instancia: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "minhas_viagens.db"
                ).build().also { instancia = it }
            }
    }
}
