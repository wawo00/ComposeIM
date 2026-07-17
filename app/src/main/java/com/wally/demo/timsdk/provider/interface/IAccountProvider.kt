package com.wally.demo.timsdk.provider.`interface`

import com.wally.demo.timsdk.base.models.ActionResult

interface IAccountProvider {

    suspend fun login(userId:String): ActionResult

    suspend fun logout(): ActionResult


}