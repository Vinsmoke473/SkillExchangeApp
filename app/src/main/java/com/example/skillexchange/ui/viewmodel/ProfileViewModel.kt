package com.example.skillexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillexchange.data.model.User
import com.example.skillexchange.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: UserRepository = UserRepository()) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    fun loadUser(userId: String) {
        viewModelScope.launch {
            _user.value = repository.getUser(userId)
        }
    }

    fun saveUser(user: User) {
        viewModelScope.launch {
            repository.saveUser(user)
            _user.value = user
        }
    }

    fun clearState() {
        _user.value = null
    }

    fun createUserIfNotExist(userId: String, name: String, skills: List<String>) {
        viewModelScope.launch {
            val existingUser = repository.getUser(userId)
            if (existingUser == null) {
                val newUser = User(id = userId, name = name, skills = skills, skillPoints = 5) // Give 5 starting points
                repository.saveUser(newUser)
                _user.value = newUser
            } else {
                _user.value = existingUser
            }
        }
    }
}
