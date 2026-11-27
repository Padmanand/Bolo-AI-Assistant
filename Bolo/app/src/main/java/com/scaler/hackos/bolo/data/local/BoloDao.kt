package com.scaler.hackos.bolo.data.local

import android.content.ContentValues
import android.database.Cursor
import com.scaler.hackos.bolo.data.model.Product
import com.scaler.hackos.bolo.data.model.Customer
import com.scaler.hackos.bolo.data.model.Transaction
import com.scaler.hackos.bolo.data.model.OrderItem
import com.scaler.hackos.bolo.data.model.CivicComplaint
import com.scaler.hackos.bolo.data.model.LearningLesson
import com.scaler.hackos.bolo.data.model.QuizQuestion
import com.scaler.hackos.bolo.data.model.VocabularyWord
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.collections.emptyList
import kotlin.collections.mutableListOf
import kotlin.arrayOf

class BoloDao(private val dbHelper: BoloDatabaseHelper) {

    private val gson = Gson()

    private val _productsFlow = MutableStateFlow<List<Product>>(emptyList())
    val productsFlow: StateFlow<List<Product>> = _productsFlow.asStateFlow()

    private val _customersFlow = MutableStateFlow<List<Customer>>(emptyList())
    val customersFlow: StateFlow<List<Customer>> = _customersFlow.asStateFlow()

    private val _transactionsFlow = MutableStateFlow<List<Transaction>>(emptyList())
    val transactionsFlow: StateFlow<List<Transaction>> = _transactionsFlow.asStateFlow()

    private val _civicFlow = MutableStateFlow<List<CivicComplaint>>(emptyList())
    val civicFlow: StateFlow<List<CivicComplaint>> = _civicFlow.asStateFlow()

    private val _learningFlow = MutableStateFlow<List<LearningLesson>>(emptyList())
    val learningFlow: StateFlow<List<LearningLesson>> = _learningFlow.asStateFlow()

    private val _vocabularyFlow = MutableStateFlow<List<VocabularyWord>>(emptyList())
    val vocabularyFlow: StateFlow<List<VocabularyWord>> = _vocabularyFlow.asStateFlow()

    init {
        refreshAllData()
    }

    fun refreshAllData() {
        refreshProducts()
        refreshCustomers()
        refreshTransactions()
        refreshCivicComplaints()
        refreshLearningLessons()
        refreshVocabulary()
    }

    private fun refreshProducts() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(BoloDatabaseHelper.TABLE_PRODUCTS, null, null, null, null, null, "name ASC")
        val list = mutableListOf<Product>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val nameRegional = cursor.getString(cursor.getColumnIndexOrThrow("name_regional"))
            val price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"))
            val unit = cursor.getString(cursor.getColumnIndexOrThrow("unit"))
            val stock = cursor.getDouble(cursor.getColumnIndexOrThrow("stock_quantity"))
            val cat = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            list.add(Product(id, name, nameRegional, price, unit, stock, cat))
        }
        cursor.close()
        _productsFlow.value = list
    }

    private fun refreshCustomers() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(BoloDatabaseHelper.TABLE_CUSTOMERS, null, null, null, null, null, "name ASC")
        val list = mutableListOf<Customer>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"))
            val balance = cursor.getDouble(cursor.getColumnIndexOrThrow("udhar_balance"))
            val date = cursor.getString(cursor.getColumnIndexOrThrow("last_transaction_date"))
            list.add(Customer(id, name, phone, balance, date))
        }
        cursor.close()
        _customersFlow.value = list
    }

    private fun refreshTransactions() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(BoloDatabaseHelper.TABLE_TRANSACTIONS, null, null, null, null, null, "id DESC")
        val list = mutableListOf<Transaction>()
        val itemType = object : TypeToken<List<OrderItem>>() {}.type
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val cId = if (cursor.isNull(cursor.getColumnIndexOrThrow("customer_id"))) null else cursor.getLong(cursor.getColumnIndexOrThrow("customer_id"))
            val cName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"))
            val itemsJson = cursor.getString(cursor.getColumnIndexOrThrow("items_json"))
            val total = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"))
            val mode = cursor.getString(cursor.getColumnIndexOrThrow("payment_mode"))
            val ts = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"))
            val synced = cursor.getInt(cursor.getColumnIndexOrThrow("is_synced")) == 1

            val items: List<OrderItem> = gson.fromJson(itemsJson, itemType) ?: emptyList()
            list.add(Transaction(id, cId, cName, items, total, mode, ts, synced))
        }
        cursor.close()
        _transactionsFlow.value = list
    }

    private fun refreshCivicComplaints() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(BoloDatabaseHelper.TABLE_CIVIC, null, null, null, null, null, "id DESC")
        val list = mutableListOf<CivicComplaint>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val cat = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow("description"))
            val loc = cursor.getString(cursor.getColumnIndexOrThrow("location"))
            val lm = cursor.getString(cursor.getColumnIndexOrThrow("landmark"))
            val photo = cursor.getString(cursor.getColumnIndexOrThrow("photo_uri"))
            val sev = cursor.getString(cursor.getColumnIndexOrThrow("severity"))
            val stat = cursor.getString(cursor.getColumnIndexOrThrow("status"))
            val ts = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"))
            val synced = cursor.getInt(cursor.getColumnIndexOrThrow("is_synced")) == 1
            val action = cursor.getString(cursor.getColumnIndexOrThrow("ai_action"))
            list.add(CivicComplaint(id, cat, desc, loc, lm, photo, sev, stat, ts, synced, action))
        }
        cursor.close()
        _civicFlow.value = list
    }

    private fun refreshLearningLessons() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(BoloDatabaseHelper.TABLE_LEARNING, null, null, null, null, null, "id DESC")
        val list = mutableListOf<LearningLesson>()
        val quizType = object : TypeToken<List<QuizQuestion>>() {}.type
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val subj = cursor.getString(cursor.getColumnIndexOrThrow("subject"))
            val topic = cursor.getString(cursor.getColumnIndexOrThrow("topic"))
            val exp = cursor.getString(cursor.getColumnIndexOrThrow("explanation"))
            val ex = cursor.getString(cursor.getColumnIndexOrThrow("indian_example"))
            val quizJson = cursor.getString(cursor.getColumnIndexOrThrow("quiz_json"))
            val diff = cursor.getString(cursor.getColumnIndexOrThrow("difficulty"))
            val ts = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"))

            val quizList: List<QuizQuestion> = gson.fromJson(quizJson, quizType) ?: emptyList()
            list.add(LearningLesson(id, subj, topic, exp, ex, quizList, diff, ts))
        }
        cursor.close()
        _learningFlow.value = list
    }

    private fun refreshVocabulary() {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query(BoloDatabaseHelper.TABLE_VOCABULARY, null, null, null, null, null, "id ASC")
        val list = mutableListOf<VocabularyWord>()
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val eng = cursor.getString(cursor.getColumnIndexOrThrow("english_word"))
            val reg = cursor.getString(cursor.getColumnIndexOrThrow("regional_word"))
            val mean = cursor.getString(cursor.getColumnIndexOrThrow("meaning"))
            val ex = cursor.getString(cursor.getColumnIndexOrThrow("example_sentence"))
            val pron = cursor.getString(cursor.getColumnIndexOrThrow("pronunciation_hint"))
            list.add(VocabularyWord(id, eng, reg, mean, ex, pron))
        }
        cursor.close()
        _vocabularyFlow.value = list
    }

    // CRUD Actions
    fun insertTransaction(transaction: Transaction): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("customer_id", transaction.customerId)
        cv.put("customer_name", transaction.customerName)
        cv.put("items_json", gson.toJson(transaction.items))
        cv.put("total_amount", transaction.totalAmount)
        cv.put("payment_mode", transaction.paymentMode)
        cv.put("timestamp", transaction.timestamp)
        cv.put("is_synced", if (transaction.isSynced) 1 else 0)

        val id = db.insert(BoloDatabaseHelper.TABLE_TRANSACTIONS, null, cv)

        // Deduct inventory stock for each order item
        val currentProducts = _productsFlow.value
        for (item in transaction.items) {
            val product = currentProducts.firstOrNull { it.name.equals(item.productName, ignoreCase = true) }
            if (product != null) {
                val newStock = (product.stockQuantity - item.quantity).coerceAtLeast(0.0)
                updateProductStock(product.id, newStock)
            }
        }

        // If Udhar (Credit) payment, update customer's Udhar balance in SQLite directly!
        if (transaction.paymentMode.equals("CREDIT", ignoreCase = true)) {
            if (transaction.customerId != null) {
                updateCustomerUdhar(transaction.customerId, transaction.totalAmount)
            } else {
                updateCustomerUdharByName(transaction.customerName, transaction.totalAmount)
            }
        }

        refreshTransactions()
        refreshCustomers()
        return id
    }

    fun updateProductStock(productId: Long, newStock: Double) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("stock_quantity", newStock)
        db.update(BoloDatabaseHelper.TABLE_PRODUCTS, cv, "id = ?", arrayOf(productId.toString()))
        refreshProducts()
    }

    fun insertProduct(product: Product): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("name", product.name)
        cv.put("name_regional", product.nameRegional)
        cv.put("price", product.price)
        cv.put("unit", product.unit)
        cv.put("stock_quantity", product.stockQuantity)
        cv.put("category", product.category)
        val id = db.insert(BoloDatabaseHelper.TABLE_PRODUCTS, null, cv)
        refreshProducts()
        return id
    }

    fun insertCustomer(customer: Customer): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("name", customer.name)
        cv.put("phone", customer.phone)
        cv.put("udhar_balance", customer.udharBalance)
        cv.put("last_transaction_date", customer.lastTransactionDate)
        val id = db.insert(BoloDatabaseHelper.TABLE_CUSTOMERS, null, cv)
        refreshCustomers()
        return id
    }

    fun updateCustomerUdhar(customerId: Long, addedAmount: Double) {
        val db = dbHelper.writableDatabase
        db.execSQL("UPDATE ${BoloDatabaseHelper.TABLE_CUSTOMERS} SET udhar_balance = udhar_balance + ? WHERE id = ?", arrayOf<Any>(addedAmount, customerId))
        refreshCustomers()
    }

    fun updateCustomerUdharByName(customerName: String, addedAmount: Double) {
        val db = dbHelper.writableDatabase
        val cursor = db.query(BoloDatabaseHelper.TABLE_CUSTOMERS, arrayOf("id"), "name LIKE ?", arrayOf("%$customerName%"), null, null, null)
        if (cursor.moveToFirst()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            cursor.close()
            updateCustomerUdhar(id, addedAmount)
        } else {
            cursor.close()
            insertCustomer(Customer(name = customerName, phone = "+91 98765 00000", udharBalance = addedAmount, lastTransactionDate = "2026-03-03"))
        }
    }

    fun deleteCustomer(customerId: Long) {
        val db = dbHelper.writableDatabase
        db.delete(BoloDatabaseHelper.TABLE_CUSTOMERS, "id = ?", arrayOf(customerId.toString()))
        refreshCustomers()
    }

    fun deleteCustomerByName(customerName: String): Boolean {
        val db = dbHelper.writableDatabase
        val rows = db.delete(BoloDatabaseHelper.TABLE_CUSTOMERS, "name LIKE ?", arrayOf("%$customerName%"))
        refreshCustomers()
        return rows > 0
    }

    fun clearCustomerUdhar(customerId: Long) {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("udhar_balance", 0.0)
        db.update(BoloDatabaseHelper.TABLE_CUSTOMERS, cv, "id = ?", arrayOf(customerId.toString()))
        refreshCustomers()
    }

    fun insertCivicComplaint(complaint: CivicComplaint): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("category", complaint.category)
        cv.put("description", complaint.description)
        cv.put("location", complaint.location)
        cv.put("landmark", complaint.landmark)
        cv.put("photo_uri", complaint.photoUri)
        cv.put("severity", complaint.severity)
        cv.put("status", complaint.status)
        cv.put("timestamp", complaint.timestamp)
        cv.put("is_synced", if (complaint.isSynced) 1 else 0)
        cv.put("ai_action", complaint.aiSuggestedAction)
        val id = db.insert(BoloDatabaseHelper.TABLE_CIVIC, null, cv)
        refreshCivicComplaints()
        return id
    }

    fun insertLearningLesson(lesson: LearningLesson): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put("subject", lesson.subject)
        cv.put("topic", lesson.topic)
        cv.put("explanation", lesson.explanation)
        cv.put("indian_example", lesson.indianExample)
        cv.put("quiz_json", gson.toJson(lesson.quizQuestions))
        cv.put("difficulty", lesson.difficulty)
        cv.put("timestamp", lesson.timestamp)
        val id = db.insert(BoloDatabaseHelper.TABLE_LEARNING, null, cv)
        refreshLearningLessons()
        return id
    }
}
