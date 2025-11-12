package com.example.myapplication.domain.repository

import com.example.myapplication.domain.util.Resource
import com.example.myapplication.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUsers(): Flow<Resource<List<User>>>
}