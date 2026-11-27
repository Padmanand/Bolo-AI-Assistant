package com.scaler.hackos.bolo.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.scaler.hackos.bolo.data.model.Product
import com.scaler.hackos.bolo.data.model.Customer
import com.scaler.hackos.bolo.data.model.Transaction
import com.scaler.hackos.bolo.data.model.OrderItem
import com.scaler.hackos.bolo.data.model.CivicComplaint
import com.scaler.hackos.bolo.data.model.LearningLesson
import com.scaler.hackos.bolo.data.model.QuizQuestion
import com.scaler.hackos.bolo.data.model.VocabularyWord
import com.scaler.hackos.bolo.data.model.SyncRecord
import com.google.gson.Gson

class BoloDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val gson = Gson()

    companion object {
        private const val DATABASE_NAME = "bolo_assistant.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_PRODUCTS = "products"
        const val TABLE_CUSTOMERS = "customers"
        const val TABLE_TRANSACTIONS = "transactions"
        const val TABLE_CIVIC = "civic_complaints"
        const val TABLE_LEARNING = "learning_lessons"
        const val TABLE_VOCABULARY = "vocabulary_words"
        const val TABLE_SYNC = "sync_queue"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_PRODUCTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                name_regional TEXT NOT NULL,
                price REAL NOT NULL,
                unit TEXT NOT NULL,
                stock_quantity REAL NOT NULL,
                category TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CUSTOMERS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT NOT NULL,
                udhar_balance REAL NOT NULL,
                last_transaction_date TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_TRANSACTIONS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                customer_id INTEGER,
                customer_name TEXT NOT NULL,
                items_json TEXT NOT NULL,
                total_amount REAL NOT NULL,
                payment_mode TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                is_synced INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CIVIC (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                category TEXT NOT NULL,
                description TEXT NOT NULL,
                location TEXT NOT NULL,
                landmark TEXT NOT NULL,
                photo_uri TEXT,
                severity TEXT NOT NULL,
                status TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                is_synced INTEGER NOT NULL,
                ai_action TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_LEARNING (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject TEXT NOT NULL,
                topic TEXT NOT NULL,
                explanation TEXT NOT NULL,
                indian_example TEXT NOT NULL,
                quiz_json TEXT NOT NULL,
                difficulty TEXT NOT NULL,
                timestamp TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_VOCABULARY (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                english_word TEXT NOT NULL,
                regional_word TEXT NOT NULL,
                meaning TEXT NOT NULL,
                example_sentence TEXT NOT NULL,
                pronunciation_hint TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_SYNC (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                type TEXT NOT NULL,
                payload_json TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                status TEXT NOT NULL
            )
            """.trimIndent()
        )

        preloadDemoData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CUSTOMERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CIVIC")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LEARNING")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VOCABULARY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SYNC")
        onCreate(db)
    }

    private fun preloadDemoData(db: SQLiteDatabase) {
        // Preload Products
        val products = listOf(
            Product(1, "Rice", "चावल / ಅಕ್ಕಿ", 60.0, "kg", 50.0, "Grains"),
            Product(2, "Sugar", "चीनी / ಸಕ್ಕರೆ", 42.0, "kg", 30.0, "Essentials"),
            Product(3, "Milk", "दूध / ಹಾಲು", 30.0, "L", 20.0, "Dairy"),
            Product(4, "Cooking Oil", "तेल / ಎಣ್ಣೆ", 140.0, "L", 15.0, "Oil"),
            Product(5, "Biscuits", "बिस्कुट / ಬಿಸ್ಕತ್ತು", 20.0, "pack", 40.0, "Snacks")
        )
        for (p in products) {
            val cv = ContentValues()
            cv.put("name", p.name)
            cv.put("name_regional", p.nameRegional)
            cv.put("price", p.price)
            cv.put("unit", p.unit)
            cv.put("stock_quantity", p.stockQuantity)
            cv.put("category", p.category)
            db.insert(TABLE_PRODUCTS, null, cv)
        }

        // Preload Customers
        val customers = listOf(
            Customer(1, "Ramesh Kumar", "+91 9876543210", 350.0, "2026-03-01"),
            Customer(2, "Sunita Devi", "+91 9812345678", 120.0, "2026-03-02"),
            Customer(3, "Suresh Patel", "+91 9988776655", 0.0, "2026-02-28"),
            Customer(4, "Anita Rao", "+91 9765432109", 500.0, "2026-03-03")
        )
        for (c in customers) {
            val cv = ContentValues()
            cv.put("name", c.name)
            cv.put("phone", c.phone)
            cv.put("udhar_balance", c.udharBalance)
            cv.put("last_transaction_date", c.lastTransactionDate)
            db.insert(TABLE_CUSTOMERS, null, cv)
        }

        // Preload Initial Transaction
        val sampleItems = listOf(
            OrderItem("Sugar", 2.0, "kg", 42.0, 84.0),
            OrderItem("Milk", 1.0, "L", 30.0, 30.0)
        )
        val cvTx = ContentValues()
        cvTx.put("customer_id", 1)
        cvTx.put("customer_name", "Ramesh Kumar")
        cvTx.put("items_json", gson.toJson(sampleItems))
        cvTx.put("total_amount", 114.0)
        cvTx.put("payment_mode", "CREDIT")
        cvTx.put("timestamp", "2026-03-03 10:30 AM")
        cvTx.put("is_synced", 1)
        db.insert(TABLE_TRANSACTIONS, null, cvTx)

        // Preload Civic Complaints
        val cvCivic1 = ContentValues()
        cvCivic1.put("category", "Water Supply")
        cvCivic1.put("description", "Morning water supply pressure is very low in Ward 12 Main Street.")
        cvCivic1.put("location", "Ward 12, Main Market")
        cvCivic1.put("landmark", "Near Kirana Store")
        cvCivic1.put("severity", "High")
        cvCivic1.put("status", "Local Draft")
        cvCivic1.put("timestamp", "2026-03-02 09:15 AM")
        cvCivic1.put("is_synced", 0)
        cvCivic1.put("ai_action", "Forward draft complaint to Municipal Water Works Officer.")
        db.insert(TABLE_CIVIC, null, cvCivic1)

        val cvCivic2 = ContentValues()
        cvCivic2.put("category", "Broken Streetlight")
        cvCivic2.put("description", "Streetlight near Bus Stand pole #4 is flickering and completely off at night.")
        cvCivic2.put("location", "Central Bus Stand Road")
        cvCivic2.put("landmark", "Pole #4")
        cvCivic2.put("severity", "Medium")
        cvCivic2.put("status", "Local Draft")
        cvCivic2.put("timestamp", "2026-03-01 07:45 PM")
        cvCivic2.put("is_synced", 0)
        cvCivic2.put("ai_action", "Submit draft notification to Electricity Board maintenance team.")
        db.insert(TABLE_CIVIC, null, cvCivic2)

        // Preload Learning Lessons
        val quiz1 = listOf(
            QuizQuestion("If an auto covers 30 km in 1 hour, how far will it go in 2 hours?", listOf("30 km", "60 km", "90 km", "120 km"), 1, "Speed x Time = 30 x 2 = 60 km")
        )
        val cvLearn1 = ContentValues()
        cvLearn1.put("subject", "Mathematics")
        cvLearn1.put("topic", "Speed, Distance & Time")
        cvLearn1.put("explanation", "Speed measures how fast something travels. Distance equals speed multiplied by travel time.")
        cvLearn1.put("indianExample", "An auto-rickshaw traveling at 30 km/hr covers 30 km in one hour.")
        cvLearn1.put("quiz_json", gson.toJson(quiz1))
        cvLearn1.put("difficulty", "Beginner")
        cvLearn1.put("timestamp", "2026-03-03 08:00 AM")
        db.insert(TABLE_LEARNING, null, cvLearn1)

        // Preload Vocabulary Words
        val vocabList = listOf(
            VocabularyWord(1, "Receipt", "रसीद (Raseed) / ರಸೀದಿ", "Proof of payment given to a customer", "Here is your digital bill receipt.", "Ree-seet"),
            VocabularyWord(2, "Balance", "बकाया (Bakaya) / ಬಾಕಿ", "Remaining money owed or unpaid", "Ramesh has an Udhar balance of ₹350.", "Bal-ans"),
            VocabularyWord(3, "Citizen", "नागरिक (Nagrik) / ನಾಗರಿಕ", "A member of a city or country", "Every citizen can submit civic feedback.", "Sit-i-zen")
        )
        for (v in vocabList) {
            val cvV = ContentValues()
            cvV.put("english_word", v.englishWord)
            cvV.put("regional_word", v.regionalWord)
            cvV.put("meaning", v.meaning)
            cvV.put("example_sentence", v.exampleSentence)
            cvV.put("pronunciation_hint", v.pronunciationHint)
            db.insert(TABLE_VOCABULARY, null, cvV)
        }
    }
}
