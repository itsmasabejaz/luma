package com.paandaaa.luma.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.paandaaa.luma.domain.model.SkinAnalysisResult
import com.paandaaa.luma.domain.repository.SkinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val repository: SkinRepository
) : ViewModel() {

    private val _result = MutableStateFlow<SkinAnalysisResult?>(null)
    val result: StateFlow<SkinAnalysisResult?> = _result.asStateFlow()

    fun loadResult(id: Long) {
        repository.getResultById(id)
            .onEach { _result.value = it }
            .launchIn(viewModelScope)
    }
}
