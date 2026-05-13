package com.example.skillexchange.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skillexchange.data.model.Post
import com.example.skillexchange.data.repository.PostRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SkillBoardViewModel(private val repository: PostRepository = PostRepository()) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val posts: StateFlow<List<Post>> = repository.getPosts()
        .combine(_searchQuery) { posts, query ->
            if (query.isBlank()) {
                posts
            } else {
                posts.filter { 
                    it.skillRequired.contains(query, ignoreCase = true) ||
                    it.title.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun createPost(title: String, description: String, skillRequired: String, userId: String, userName: String, offering: String = "") {
        viewModelScope.launch {
            val post = Post(
                userId = userId,
                userName = userName,
                title = title,
                description = description,
                skillRequired = skillRequired,
                offering = offering
            )
            repository.createPost(post)
        }
    }
}
