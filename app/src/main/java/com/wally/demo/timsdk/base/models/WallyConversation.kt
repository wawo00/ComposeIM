package com.wally.demo.timsdk.base.models

import androidx.compose.runtime.Stable
import com.wally.demo.timsdk.R
import com.wally.demo.timsdk.tools.StringResources

/**
 * @Author: leavesCZY
 * @Date: 2026/6/4 21:12
 * @Desc:
 */
@Stable
data class WallyConversation(
    val id: String,
    val name: String,
    val avatarUrl: String,
    val unreadMessageCount: Long,
    val lastMessage: Message,
    val isPinned: Boolean,
    val type: ConversationType
) {

    val formatMessage = run {
        val messageDetail = lastMessage.detail
        val senderName = when (type) {
            ConversationType.C2C -> {
                ""
            }

            ConversationType.Group -> {
                when (lastMessage) {
                    is TextMessage,
                    is ImageMessage -> {
                        if (messageDetail.isOwnMessage) {
                            ""
                        } else {
                            messageDetail.sender.showName + ": "
                        }
                    }

                    is SystemMessage,
                    is TimeMessage -> {
                        ""
                    }
                }
            }
        }
        val messageState = when (messageDetail.state) {
            MessageState.Success -> {
                ""
            }

            MessageState.Sending -> {
                StringResources.getString(resId = R.string.message_sending) + " "
            }

            is MessageState.Failed -> {
                StringResources.getString(resId = R.string.message_send_failed) + " "
            }
        }
        senderName + messageState + lastMessage.formatMessage
    }

}

@Stable
enum class ConversationType {
    C2C,
    Group;
}
