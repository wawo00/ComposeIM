package com.wally.demo.timsdk.repository

/**
 * 全局唯一的登录用户信息提供商
 */
class UserRepository private constructor() {


    companion object {
        private var INSTANCE: UserRepository? = null

        fun getIntsance(): UserRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: UserRepository().also { INSTANCE = it }
            }
    }

}