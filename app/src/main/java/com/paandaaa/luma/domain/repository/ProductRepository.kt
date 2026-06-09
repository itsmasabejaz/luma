package com.paandaaa.luma.domain.repository

import com.paandaaa.luma.domain.model.ProductModel
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProducts(): Flow<List<ProductModel>>
    suspend fun toggleFavoriteStatus(productId: Int)

    fun getFavoriteProducts(): Flow<List<ProductModel>>
    fun getProductById(productId: Int): Flow<ProductModel?>
}

