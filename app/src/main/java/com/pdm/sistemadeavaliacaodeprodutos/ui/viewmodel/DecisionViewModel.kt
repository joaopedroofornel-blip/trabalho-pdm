package com.pdm.sistemadeavaliacaodeprodutos.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pdm.sistemadeavaliacaodeprodutos.data.model.CategoryData
import com.pdm.sistemadeavaliacaodeprodutos.data.repository.DecisionRepository
import kotlinx.coroutines.launch

class DecisionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DecisionRepository(application)

    var categories by mutableStateOf<List<CategoryData>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            val result = repository.getCategories()
            categories = result.getOrDefault(emptyList())
        }
    }
}