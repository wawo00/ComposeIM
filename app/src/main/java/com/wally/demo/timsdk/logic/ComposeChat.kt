package com.wally.demo.timsdk.logic

import com.wally.demo.timsdk.provider.AccountProvider
import com.wally.demo.timsdk.provider.ConversationProvider
import com.wally.demo.timsdk.provider.FriendshipProvider
import com.wally.demo.timsdk.provider.GroupProvider
import com.wally.demo.timsdk.provider.MessageProvider

/**
  * @author Wally(25054984)
  * @since 2026/7/3
  * @email wanlei@haier.com
  * @desciption 常用单例的集合
  */
object ComposeChat {

    // 中object中使用provider的形式跟 单例userRepository异曲同工
    val accountProvider = AccountProvider()

    val friendShipProvder= FriendshipProvider

    val groupProvider = GroupProvider

    val conversationProvider= ConversationProvider

    val messageProvider= MessageProvider

}