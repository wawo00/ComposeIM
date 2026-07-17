package com.wally.demo.timsdk.tools

import com.wally.demo.timsdk.MyApp

/**
 * @Author: leavesCZY
 * @Date: 2026/6/4 21:12
 * @Desc:
 */
object StringResources {

    fun getString(resId: Int): String {
        return MyApp.instance.getString(resId)
    }

    fun getString(resId: Int, vararg formatArgs: Any): String {
        return MyApp.instance.getString(resId, *formatArgs)
    }

}