package cz.utb.meteodenik.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import cz.utb.meteodenik.data.local.MeteoDatabaze
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModul {

    @Provides
    @Singleton
    fun poskytniDatabazi(
        @ApplicationContext context: Context
    ): MeteoDatabaze {
        return Room.databaseBuilder(
            context,
            MeteoDatabaze::class.java,
            "meteodenik.db"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)

                    UKAZKOVA_MESTA.forEach { mesto ->
                        db.execSQL(
                            "INSERT INTO mesta (_id, nazev, sirka, delka, teplota) VALUES (?, ?, ?, ?, ?)",
                            arrayOf(
                                mesto.id,
                                mesto.nazev,
                                mesto.sirka,
                                mesto.delka,
                                mesto.teplotaC
                            )
                        )
                    }
                }
            })
            .build()
    }

    @Provides
    fun poskytniMestoDao(
        databaze: MeteoDatabaze
    ): MestoDao = databaze.mestoDao()
}