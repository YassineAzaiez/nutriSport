package com.example.profile.data.dataSource

import com.example.data.models.CustomerModel
import com.example.data.helpers.ApiResult

interface ProfileDataSource {
    suspend fun getProfile(id: String): ApiResult<CustomerModel>
    suspend fun updateProfile(customer: CustomerModel): ApiResult<Unit>
}
