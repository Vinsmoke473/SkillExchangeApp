package com.example.skillexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillexchange.ai.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AIViewModel(private val geminiService: GeminiService) : ViewModel() {

    private val _aiBio = MutableStateFlow("")
    val aiBio: StateFlow<String> = _aiBio

    private val _aiSuggestions = MutableStateFlow("")
    val aiSuggestions: StateFlow<String> = _aiSuggestions

    private val _chatResponse = MutableStateFlow("")
    val chatResponse: StateFlow<String> = _chatResponse

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun generateBio(skill: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiBio.value = geminiService.generateBio(skill)
            _isLoading.value = false
        }
    }

    fun getSuggestions(skill: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiSuggestions.value = geminiService.getSmartSuggestions(skill)
            _isLoading.value = false
        }
    }

    fun askAssistant(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _chatResponse.value = geminiService.chatAssistant(query)
            _isLoading.value = false
        }
    }
}
