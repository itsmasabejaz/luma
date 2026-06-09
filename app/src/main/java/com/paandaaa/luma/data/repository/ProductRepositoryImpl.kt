package com.paandaaa.luma.data.repository

import com.paandaaa.luma.data.local.ProductDao
import com.paandaaa.luma.data.local.ProductEntity
import com.paandaaa.luma.domain.model.ProductModel
import com.paandaaa.luma.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val dao: ProductDao
) : ProductRepository {

    override fun getAllProducts(): Flow<List<ProductModel>> {
        return dao.getAllProducts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavoriteStatus(productId: Int) {
        dao.toggleFavorite(productId)
    }

    override fun getFavoriteProducts(): Flow<List<ProductModel>> {
        return dao.getFavoriteProducts().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getProductById(productId: Int): Flow<ProductModel?> {
        return dao.getProductById(productId).map { it?.toDomain() }
    }

    private fun ProductEntity.toDomain(): ProductModel {
        return ProductModel(
            id = id,
            name = name,
            category = category,
            imageResId = imageResId,
            isFavorite = isFavorite,
            description = description,
            price = price,
            rating = rating,
            reviewsCount = reviewsCount,
            usageInstructions = usageInstructions,
            aiRecommendationReason = aiRecommendationReason,
            skinBenefits = if (skinBenefits.isEmpty()) emptyList() else skinBenefits.split(", "),
            productType = productType
        )
    }
}