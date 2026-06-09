package com.paandaaa.luma.data.local

import androidx.room.TypeConverter
import com.paandaaa.luma.domain.model.PigmentationLevel
import com.paandaaa.luma.domain.model.SkinType

class Converters {

    @TypeConverter
    fun fromSkinType(value: SkinType): String = value.name

    @TypeConverter
    fun toSkinType(value: String): SkinType = enumValueOf(value)

    @TypeConverter
    fun fromPigmentationLevel(value: PigmentationLevel): String = value.name

    @TypeConverter
    fun toPigmentationLevel(value: String): PigmentationLevel = enumValueOf(value)

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(",")

    @TypeConverter
    fun toStringList(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split(",")
}
