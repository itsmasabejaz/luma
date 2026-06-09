package com.paandaaa.luma.domain.usecase

import com.paandaaa.luma.domain.model.ProductModel
import com.paandaaa.luma.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

class GetProductsUseCase(private val repository: ProductRepository) {
    operator fun invoke(): Flow<List<ProductModel>> = repository.getAllProducts()
}