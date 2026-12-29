package kr.stonecold.myheritage.data

import android.content.Context
import android.net.Uri
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

interface DataRepository {
    // Individual
    fun getAllIndividuals(): Flow<List<IndividualEntity>>
    suspend fun getAllIndividualsDirect(): List<IndividualEntity>
    suspend fun getIndividualById(id: Long): IndividualEntity?
    fun getIndividualByIdFlow(id: Long): Flow<IndividualEntity?>
    suspend fun getIndividualsByRelativeId(relativeId: Long): List<IndividualEntity>
    suspend fun getIndividualsByRelation(relativeId: Long, relation: Int): List<IndividualEntity>
    suspend fun getIndividualsByFamilyIdChild(familyId: Long): List<IndividualEntity>
    suspend fun getSiblings(familyIdChild: Long, excludeId: Long): List<IndividualEntity>
    suspend fun insertIndividual(individual: IndividualEntity): Long
    suspend fun updateIndividual(individual: IndividualEntity): Int
    suspend fun deleteIndividual(individual: IndividualEntity): Int

    // Family
    fun getAllFamilies(): Flow<List<FamilyEntity>>
    suspend fun getFamilyById(id: Long): FamilyEntity?
    fun getFamilyByIdFlow(id: Long): Flow<FamilyEntity?>
    suspend fun getSpouseFamilies(personId: Long, excludeFamilyId: Long): List<FamilyEntity>
    suspend fun insertFamily(family: FamilyEntity): Long
    suspend fun updateFamily(family: FamilyEntity): Int
    suspend fun deleteFamily(family: FamilyEntity): Int

    // Facts
    fun getAllFactsFlow(): Flow<List<FactEntity>>
    fun getAllNonRepeatedFacts(): Flow<List<FactEntity>>
    suspend fun getFactsByPossessId(possessId: String): List<FactEntity>
    fun getFactsByPossessIdFlow(possessId: String): Flow<List<FactEntity>>
    suspend fun getFactById(id: Long): FactEntity?
    suspend fun getFactByPossessIdAndType(possessId: String, type: Int): FactEntity?
    suspend fun insertFact(fact: FactEntity): Long
    suspend fun updateFact(fact: FactEntity): Int
    suspend fun deleteFact(fact: FactEntity): Int

    // Notes
    fun getNotesByPossessId(possessId: String): Flow<List<NoteEntity>>
    suspend fun getNotesByPossessIdDirect(possessId: String): List<NoteEntity>
    suspend fun getNoteById(id: Long): NoteEntity?
    suspend fun getNotesByPossessIdAndKind(possessId: String, kind: Int): List<NoteEntity>
    suspend fun insertNote(note: NoteEntity): Long
    suspend fun updateNote(note: NoteEntity): Int
    suspend fun deleteNote(note: NoteEntity): Int

    // Resources
    fun getResourcesByPossessId(possessId: String): Flow<List<ResourceEntity>>
    suspend fun getResourceById(id: Long): ResourceEntity?
    suspend fun insertResource(resource: ResourceEntity): Long
    suspend fun updateResource(resource: ResourceEntity): Int
    suspend fun deleteResource(resource: ResourceEntity): Int

    // Database Utilities
    suspend fun clearDatabase()
    fun backupDatabase(): Boolean
    fun restoreDatabase(): Boolean
    fun backupDatabaseToUri(uri: Uri): Boolean
    fun restoreDatabaseFromUri(uri: Uri): Boolean
}

class DefaultDataRepository(private val context: Context) : DataRepository {
    private val database get() = MyHeritageDatabase.getDatabase(context)
    private val individualDao get() = database.individualDao()
    private val familyDao get() = database.familyDao()
    private val factDao get() = database.factDao()
    private val noteDao get() = database.noteDao()
    private val resourceDao get() = database.resourceDao()

    // Individual
    override fun getAllIndividuals(): Flow<List<IndividualEntity>> = individualDao.getAllByName()
    override suspend fun getAllIndividualsDirect(): List<IndividualEntity> = individualDao.getAllByNameDirect()
    override suspend fun getIndividualById(id: Long): IndividualEntity? = individualDao.getById(id)
    override fun getIndividualByIdFlow(id: Long): Flow<IndividualEntity?> = individualDao.getByIdFlow(id)
    override suspend fun getIndividualsByRelativeId(relativeId: Long): List<IndividualEntity> = individualDao.getByRelativeId(relativeId)
    override suspend fun getIndividualsByRelation(relativeId: Long, relation: Int): List<IndividualEntity> = individualDao.getByRelation(relativeId, relation)
    override suspend fun getIndividualsByFamilyIdChild(familyId: Long): List<IndividualEntity> = individualDao.getByFamilyIdChild(familyId)
    override suspend fun getSiblings(familyIdChild: Long, excludeId: Long): List<IndividualEntity> = individualDao.getSiblings(familyIdChild, excludeId)
    override suspend fun insertIndividual(individual: IndividualEntity): Long = individualDao.insert(individual).also { notifyWidgetUpdate() }
    override suspend fun updateIndividual(individual: IndividualEntity): Int = individualDao.update(individual).also { notifyWidgetUpdate() }
    override suspend fun deleteIndividual(individual: IndividualEntity): Int = individualDao.delete(individual).also { notifyWidgetUpdate() }

    // Family
    override fun getAllFamilies(): Flow<List<FamilyEntity>> = familyDao.getAllByKind()
    override suspend fun getFamilyById(id: Long): FamilyEntity? = familyDao.getById(id)
    override fun getFamilyByIdFlow(id: Long): Flow<FamilyEntity?> = familyDao.getByIdFlow(id)
    override suspend fun getSpouseFamilies(personId: Long, excludeFamilyId: Long): List<FamilyEntity> = familyDao.getSpouseFamilies(personId, excludeFamilyId)
    override suspend fun insertFamily(family: FamilyEntity): Long = familyDao.insert(family).also { notifyWidgetUpdate() }
    override suspend fun updateFamily(family: FamilyEntity): Int = familyDao.update(family).also { notifyWidgetUpdate() }
    override suspend fun deleteFamily(family: FamilyEntity): Int = familyDao.delete(family).also { notifyWidgetUpdate() }

    // Facts
    override fun getAllFactsFlow(): Flow<List<FactEntity>> = factDao.getAllFactsFlow()
    override fun getAllNonRepeatedFacts(): Flow<List<FactEntity>> = factDao.getAllNonRepeated()
    override suspend fun getFactsByPossessId(possessId: String): List<FactEntity> = factDao.getByPossessId(possessId)
    override fun getFactsByPossessIdFlow(possessId: String): Flow<List<FactEntity>> = factDao.getByPossessIdFlow(possessId)
    override suspend fun getFactById(id: Long): FactEntity? = factDao.getById(id)
    override suspend fun getFactByPossessIdAndType(possessId: String, type: Int): FactEntity? = factDao.getByPossessIdAndType(possessId, type)
    override suspend fun insertFact(fact: FactEntity): Long = factDao.insert(fact).also { notifyWidgetUpdate() }
    override suspend fun updateFact(fact: FactEntity): Int = factDao.update(fact).also { notifyWidgetUpdate() }
    override suspend fun deleteFact(fact: FactEntity): Int = factDao.delete(fact).also { notifyWidgetUpdate() }

    // Notes
    override fun getNotesByPossessId(possessId: String): Flow<List<NoteEntity>> = noteDao.getByPossessId(possessId)
    override suspend fun getNotesByPossessIdDirect(possessId: String): List<NoteEntity> = noteDao.getByPossessIdDirect(possessId)
    override suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getById(id)
    override suspend fun getNotesByPossessIdAndKind(possessId: String, kind: Int): List<NoteEntity> = noteDao.getByPossessIdAndKind(possessId, kind)
    override suspend fun insertNote(note: NoteEntity): Long = noteDao.insert(note)
    override suspend fun updateNote(note: NoteEntity): Int = noteDao.update(note)
    override suspend fun deleteNote(note: NoteEntity): Int = noteDao.delete(note)

    // Resources
    override fun getResourcesByPossessId(possessId: String): Flow<List<ResourceEntity>> = resourceDao.getByPossessId(possessId)
    override suspend fun getResourceById(id: Long): ResourceEntity? = resourceDao.getById(id)
    override suspend fun insertResource(resource: ResourceEntity): Long = resourceDao.insert(resource)
    override suspend fun updateResource(resource: ResourceEntity): Int = resourceDao.update(resource)
    override suspend fun deleteResource(resource: ResourceEntity): Int = resourceDao.delete(resource)

    // Database Utilities
    override suspend fun clearDatabase() = withContext(Dispatchers.IO) {
        database.clearAllTables()
        notifyWidgetUpdate()
    }

    override fun backupDatabase(): Boolean {
        // 백업 전 최신 트랜잭션 데이터를 물리 DB 파일에 완전 병합
        triggerDbCheckpoint()

        val dbFile = context.getDatabasePath("myHeritage.db")
        if (!dbFile.exists()) return false

        val backupDir = context.getExternalFilesDir("backup") ?: return false
        if (!backupDir.exists()) {
            backupDir.mkdirs()
        }
        val backupFile = File(backupDir, "myHeritage_backup.db")

        return try {
            if (backupFile.exists()) {
                backupFile.delete()
            }
            backupFile.createNewFile()
            copyFile(dbFile, backupFile)
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }

    override fun restoreDatabase(): Boolean {
        val file = context.getExternalFilesDir("backup")?.resolve("myHeritage_backup.db") ?: return false
        return try { file.inputStream().use { restoreFromStream(it) } } catch (_: Exception) { false }
    }

    override fun backupDatabaseToUri(uri: Uri): Boolean {
        // 백업 전 최신 트랜잭션 데이터를 물리 DB 파일에 완전 병합
        triggerDbCheckpoint()

        val dbFile = context.getDatabasePath("myHeritage.db")
        if (!dbFile.exists()) return false

        return try {
            val stream = context.contentResolver.openOutputStream(uri) ?: return false
            stream.use { outputStream ->
                FileInputStream(dbFile).use { inputStream ->
                    val buffer = ByteArray(1024)
                    var bytesRead: Int
                    while (inputStream.read(buffer).also { bytesRead = it } > 0) {
                        outputStream.write(buffer, 0, bytesRead)
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun restoreDatabaseFromUri(uri: Uri): Boolean = try {
        val stream = context.contentResolver.openInputStream(uri) ?: return false
        stream.use { restoreFromStream(it) }
    } catch (_: Exception) { false }

    private fun restoreFromStream(input: java.io.InputStream): Boolean {
        val dbFile = context.getDatabasePath("myHeritage.db")
        val parent = dbFile.parentFile ?: return false
        if (!parent.exists() && !parent.mkdirs()) return false
        val staged = File.createTempFile("heritage-restore-", ".db", parent)
        val previous = File(parent, "heritage-before-restore.db")
        try {
            staged.outputStream().use { output ->
                val buffer = ByteArray(8192)
                var total = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    require(total <= 256L * 1024 * 1024) { "Backup is too large" }
                    output.write(buffer, 0, count)
                }
                output.fd.sync()
            }
            // Reject corrupt, foreign and unsupported databases before touching the live database.
            SQLiteDatabase.openDatabase(staged.path, null, SQLiteDatabase.OPEN_READONLY).use { sqlite ->
                sqlite.rawQuery("PRAGMA quick_check", null).use { check(it.moveToFirst() && it.getString(0) == "ok") }
                sqlite.rawQuery("PRAGMA user_version", null).use { check(it.moveToFirst() && it.getInt(0) in 3..4) }
            }
            val validation = Room.databaseBuilder(context.applicationContext, MyHeritageDatabase::class.java, staged.name)
                .addMigrations(MyHeritageDatabase.MIGRATION_3_4)
                .build()
            try {
                val db = validation.openHelper.writableDatabase
                db.query("PRAGMA wal_checkpoint(TRUNCATE)").use { cursor ->
                    check(cursor.moveToFirst() && cursor.getInt(0) == 0)
                }
            } finally { validation.close() }
            // Never overwrite a previous recovery copy if one exists.
            check(!previous.exists()) { "Previous recovery copy exists" }
            database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { cursor ->
                check(cursor.moveToFirst() && cursor.getInt(0) == 0)
            }
            MyHeritageDatabase.resetDatabase()
            var movedOriginal = false
            try {
                if (dbFile.exists()) {
                    check(dbFile.renameTo(previous))
                    movedOriginal = true
                }
                check(staged.renameTo(dbFile))
                MyHeritageDatabase.getDatabase(context).openHelper.writableDatabase
                notifyWidgetUpdate()
                if (movedOriginal) previous.delete()
            } catch (e: Exception) {
                MyHeritageDatabase.resetDatabase()
                if (movedOriginal) {
                    dbFile.delete()
                    check(previous.renameTo(dbFile)) { "Recovery copy remains at ${previous.path}" }
                }
                throw e
            }
            return true
        } catch (_: Exception) {
            return false
        } finally {
            staged.delete()
            File(staged.path + "-wal").delete()
            File(staged.path + "-shm").delete()
        }
    }

    private fun copyFile(source: File, dest: File) {
        FileInputStream(source).use { inStream ->
            FileOutputStream(dest).use { outStream ->
                val buffer = ByteArray(1024)
                var bytesRead: Int
                while (inStream.read(buffer).also { bytesRead = it } > 0) {
                    outStream.write(buffer, 0, bytesRead)
                }
            }
        }
    }

    private fun triggerDbCheckpoint() {
        try {
            database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { cursor ->
                if (cursor.moveToFirst()) {
                    // checkpoint success
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun notifyWidgetUpdate() {
        try {
            kr.stonecold.myheritage.widget.updateAllWidgets(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
