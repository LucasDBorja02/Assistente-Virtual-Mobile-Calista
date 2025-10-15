package com.radium.calista.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

// Conversores para salvar datas, horas e listas (midias)
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromDate(date: LocalDate?): String? = date?.toString()

    @TypeConverter
    fun toDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromTime(time: LocalTime?): String? = time?.toString()

    @TypeConverter
    fun toTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it) }

    // Lista de MidiaEntity (com nome opcional + uri)
    @TypeConverter
    fun fromMidiaList(midias: List<MidiaEntity>?): String {
        return gson.toJson(midias)
    }

    @TypeConverter
    fun toMidiaList(json: String?): List<MidiaEntity> {
        if (json.isNullOrEmpty()) return emptyList()
        val listType = object : TypeToken<List<MidiaEntity>>() {}.type
        return gson.fromJson(json, listType)
    }
}

@Database(
    entities = [
        EventoEntity::class,
        ChatMessageEntity::class,
        NotaEntity::class,
        FinanceEntity::class,
        InvestmentEntity::class // 👈 nova entidade
    ],
    version = 7, // 🚀 incrementado para incluir investimentos
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventoDao(): EventoDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun notaDao(): NotaDao
    abstract fun financeDao(): FinanceDao
    abstract fun investmentDao(): InvestmentDao // 👈 novo DAO

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // MIGRATION 1 → 2 (chat_messages)
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        role TEXT NOT NULL,
                        content TEXT NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // MIGRATION 2 → 3 (eventos com id autoincrement)
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS eventos_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        titulo TEXT NOT NULL,
                        descricao TEXT,
                        data TEXT NOT NULL,
                        hora TEXT,
                        urgencia TEXT
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    """
                    INSERT INTO eventos_new (titulo, descricao, data, hora, urgencia)
                    SELECT titulo, descricao, data, hora, urgencia FROM eventos
                    """.trimIndent()
                )
                database.execSQL("DROP TABLE eventos")
                database.execSQL("ALTER TABLE eventos_new RENAME TO eventos")
            }
        }

        // MIGRATION 3 → 4 (notas multimídia com JSON)
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notas_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        titulo TEXT NOT NULL,
                        conteudo TEXT,
                        midias TEXT NOT NULL,
                        desenho TEXT
                    )
                    """.trimIndent()
                )

                try {
                    database.execSQL(
                        """
                        INSERT INTO notas_new (id, titulo, conteudo, midias, desenho)
                        SELECT id, titulo, conteudo, COALESCE(midias, '[]'), desenho
                        FROM notas
                        """.trimIndent()
                    )
                    database.execSQL("DROP TABLE notas")
                } catch (_: Exception) {
                    // se não existia tabela notas, ignora
                }

                database.execSQL("ALTER TABLE notas_new RENAME TO notas")
            }
        }

        // MIGRATION 4 → 5 (financas)
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS financas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tipo TEXT NOT NULL,
                        descricao TEXT NOT NULL,
                        valor REAL NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // MIGRATION 5 → 6 (adiciona categoria em financas)
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    ALTER TABLE financas ADD COLUMN categoria TEXT NOT NULL DEFAULT 'Outros'
                    """.trimIndent()
                )
            }
        }

        // 🚀 MIGRATION 6 → 7 (investimentos)
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS investimentos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        titulo TEXT NOT NULL,
                        valor REAL NOT NULL,
                        dataAplicacao TEXT NOT NULL,
                        dataLucro TEXT,
                        lucroPrevisto REAL,
                        finalizado INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "calista_agenda.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7 // 👈 adicionada migration de investimentos
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
