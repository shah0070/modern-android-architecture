package com.example.myapplication.data.repository

import com.example.myapplication.domain.util.Resource
import com.example.myapplication.domain.model.User
import com.example.myapplication.domain.repository.UserRepository
import com.example.myapplication.data.local.dao.UserDao
import com.example.myapplication.data.local.entity.UserEntity
import com.example.myapplication.data.remote.api.ApiService
import com.example.myapplication.data.remote.dto.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao
) : UserRepository {

    override fun getUsers(): Flow<Resource<List<User>>> = flow {
        emit(Resource.Loading())

        // Emit cached data first (offline-first)
        val cachedUsers = userDao.getAllUsers().first()
        if (cachedUsers.isNotEmpty()) {
            emit(Resource.Success(cachedUsers.map { it.toDomainModel() }))
        }

        // Fetch from network
        try {
            val remoteUsers = apiService.getUsers()
            val entities = remoteUsers.map { it.toEntity() }
            userDao.clearAll()
            userDao.insertUsers(entities)

            // Emit fresh data
            val users = entities.map { it.toDomainModel() }
            emit(Resource.Success(users))
        } catch (e: Exception) {
            emit(
                Resource.Error(
                message = e.localizedMessage ?: "An error occurred",
                data = cachedUsers.map { it.toDomainModel() }
            ))
        }
    }.flowOn(Dispatchers.IO)
}

// Extension functions
fun UserDto.toEntity() = UserEntity(id, name, email)
fun UserEntity.toDomainModel() = User(id, name, email)
