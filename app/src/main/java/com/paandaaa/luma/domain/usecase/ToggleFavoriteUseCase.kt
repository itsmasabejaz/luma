package com.paandaaa.luma.domain.usecase

import com.paandaaa.luma.domain.repository.ProductRepository

class ToggleFavoriteUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(productId: Int) {
        repository.toggleFavoriteStatus(productId)
    }
}