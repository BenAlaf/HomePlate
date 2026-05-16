package com.homeplate.app.ui.pantry

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.homeplate.app.data.model.PantryItem

class PantryViewModel : ViewModel() {

    companion object {
        private const val TAG = "PantryViewModel"
    }

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var listener: ListenerRegistration? = null

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _pantryItems = MutableLiveData<List<PantryItem>>()
    val pantryItems: LiveData<List<PantryItem>> = _pantryItems

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val uid: String?
        get() = auth.currentUser?.uid

    fun loadPantryItems() {
        val userId = uid ?: return
        _isLoading.value = true

        listener = firestore.collection("users").document(userId)
            .collection("pantry")
            .orderBy("name")
            .addSnapshotListener { snapshot, error ->
                _isLoading.value = false
                if (error != null) {
                    Log.e(TAG, "Pantry snapshot listener failed", error)
                    _errorMessage.value = "Couldn't load pantry: ${error.message}"
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(PantryItem::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                _pantryItems.value = items
            }
    }

    fun addItem(name: String, category: String, quantity: String) {
        val userId = uid ?: return
        val item = PantryItem(
            name = name,
            category = category,
            quantity = quantity
        )
        firestore.collection("users").document(userId)
            .collection("pantry")
            .add(item)
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to add pantry item '$name'", e)
                _errorMessage.value = "Couldn't add ingredient: ${e.message}"
            }
    }

    fun removeItem(itemId: String) {
        val userId = uid ?: return
        firestore.collection("users").document(userId)
            .collection("pantry")
            .document(itemId)
            .delete()
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to remove pantry item $itemId", e)
                _errorMessage.value = "Couldn't remove ingredient: ${e.message}"
            }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun getPantryItemNames(): List<String> {
        return _pantryItems.value?.map { it.name } ?: emptyList()
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
}
