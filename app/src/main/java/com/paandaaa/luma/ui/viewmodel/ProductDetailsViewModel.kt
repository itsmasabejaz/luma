package com.paandaaa.luma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paandaaa.luma.domain.model.ProductModel
import com.paandaaa.luma.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailsViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _product = MutableStateFlow<ProductModel?>(null)
    val product: StateFlow<ProductModel?> = _product.asStateFlow()

    fun loadProduct(productId: Int) {
        repository.getProductById(productId)
            .onEach { _product.value = it }
            .launchIn(viewModelScope)
    }

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch {
            repository.toggleFavoriteStatus(productId)
        }
    }
}