package com.paandaaa.luma.ui.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paandaaa.luma.domain.usecase.GetFavoriteProductsUseCase
import com.paandaaa.luma.domain.usecase.GetProductsUseCase
import com.paandaaa.luma.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    getProductsUseCase: GetProductsUseCase,
    getFavoriteProductsUseCase: GetFavoriteProductsUseCase, // INJECT NEW USE CASE
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    val products = getProductsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // NEW flow for ONLY favorite products (used in FavoritesScreen)
    val favoriteProducts = getFavoriteProductsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onFavoriteClick(productId: Int) {
        viewModelScope.launch {
            toggleFavoriteUseCase(productId)
        }
    }
}