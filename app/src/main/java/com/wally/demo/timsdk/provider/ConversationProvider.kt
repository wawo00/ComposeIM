package com.wally.demo.timsdk.provider

import android.util.Log
import com.tencent.imsdk.v2.V2TIMCallback
import com.tencent.imsdk.v2.V2TIMConversation
import com.tencent.imsdk.v2.V2TIMConversationListener
import com.tencent.imsdk.v2.V2TIMConversationResult
import com.tencent.imsdk.v2.V2TIMManager
import com.tencent.imsdk.v2.V2TIMValueCallback
import com.wally.demo.timsdk.AppCoroutineScope
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.ConversationType
import com.wally.demo.timsdk.base.models.WallyConversation
import com.wally.demo.timsdk.base.proxy.Converters
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
  * @author Wally(25054984)
  * @since 2026/7/7
  * @email wanlei@haier.com
  * @desciption 对话内容提供者
 *  via:https://trtc.io/zh/document/48323?product=chat&menulabel=core%20sdk&platform=android
  */
object ConversationProvider {

    private val TAG="ConversationProvider"
    // list数据
    val conversationList= MutableSharedFlow<List<WallyConversation>>()
    // 未读数据
    val totalUnReadMsgCountFlow= MutableStateFlow<Long>(0)


    private val conversationComparator = Comparator<WallyConversation> { o1, o2 ->
        val o1Timestamp = o1.lastMessage.detail.milliseconds
        val o2Timestamp = o2.lastMessage.detail.milliseconds
        when {
            o1.isPinned && o2.isPinned -> o2Timestamp.compareTo(o1Timestamp)
            o1.isPinned -> -1
            o2.isPinned -> 1
            else -> o2Timestamp.compareTo(o1Timestamp)
        }
    }


    var refreshJob: Job?=null
    init {
        V2TIMManager.getConversationManager().addConversationListener(object : V2TIMConversationListener(){
            override fun onTotalUnreadMessageCountChanged(totalUnreadCount: Long) {
                AppCoroutineScope.launch {
                    totalUnReadMsgCountFlow.emit(totalUnreadCount)
                }
            }

            override fun onConversationChanged(conversationList: List<V2TIMConversation?>?) {
                refreshList("onConversationChanged")
            }

            override fun onConversationDeleted(conversationIDList: List<String?>?) {
                refreshList("onConversationDeleted")
            }

            override fun onNewConversation(conversationList: List<V2TIMConversation?>?) {
                refreshList("onNewConversation")
            }
        })


    }


    // curd操作+pin曹组
    // 比较器

    fun refreshList(reason: String) {
        Log.i(TAG, "refreshList cause : ${reason} ")
        refreshJob?.cancel()
        refreshJob=AppCoroutineScope.launch {
            val conversationList = getConversationListOrigin()
            dispatchConversationList(conversationList = conversationList)
        }
    }

     fun refreshTotalUnreadMessageCount() {
        V2TIMManager.getConversationManager()
            .getTotalUnreadMessageCount(object : V2TIMValueCallback<Long> {
                override fun onSuccess(totalUnreadCount: Long) {
                    AppCoroutineScope.launch {
                        totalUnReadMsgCountFlow.emit(value = totalUnreadCount)
                    }
                }

                override fun onError(code: Int, desc: String?) {
                    AppCoroutineScope.launch {
                        totalUnReadMsgCountFlow.emit(value = 0)
                    }
                }
            })
    }

     suspend fun pinConversation(conversation: WallyConversation, pin: Boolean): ActionResult {
        return suspendCancellableCoroutine { continuation ->
            V2TIMManager.getConversationManager().pinConversation(
                Converters.getConversationKey(conversation = conversation),
                pin,
                object : V2TIMCallback {
                    override fun onSuccess() {
                        continuation.resume(value = ActionResult.Success)
                    }

                    override fun onError(code: Int, desc: String?) {
                        continuation.resume(
                            value = ActionResult.Fail(
                                code = code,
                                msg = desc
                            )
                        )
                    }
                }
            )
        }
    }

     suspend fun deleteC2CConversation(userId: String): ActionResult {
        return Converters.deleteC2CConversation(userId = userId)
    }

     suspend fun deleteGroupConversation(groupId: String): ActionResult {
        return Converters.deleteGroupConversation(groupId = groupId)
    }

    private suspend fun dispatchConversationList(conversationList: List<WallyConversation>) {
        this@ConversationProvider.conversationList.emit(value = conversationList)
    }

    private suspend fun getConversationListOrigin(): List<WallyConversation> {
        var nextStep = 0L
        val conversationList = mutableListOf<WallyConversation>()
        while (true) {
            val pair = getConversationList(nextStep = nextStep)
            conversationList.addAll(elements = pair.first)
            nextStep = pair.second
            if (nextStep <= 0) {
                break
            }
        }
        return conversationList
    }

    private suspend fun getConversationList(nextStep: Long): Pair<List<WallyConversation>, Long> {
        return suspendCancellableCoroutine { continuation ->
            V2TIMManager.getConversationManager().getConversationList(
                nextStep,
                100,
                object : V2TIMValueCallback<V2TIMConversationResult> {
                    override fun onSuccess(result: V2TIMConversationResult) {
                        val convertersList = result.conversationList.filter { conversation ->
                            !conversation.userID.isNullOrBlank() || !conversation.groupID.isNullOrBlank()
                        }
                        continuation.resume(
                            value = Pair(
                                first = convertConversation(convertersList = convertersList),
                                second = if (result.isFinished) {
                                    0
                                } else {
                                    result.nextSeq
                                }
                            )
                        )
                    }

                    override fun onError(code: Int, desc: String?) {
                        continuation.resume(value = Pair(first = emptyList(), second = 0))
                    }
                }
            )
        }
    }

    private fun convertConversation(convertersList: List<V2TIMConversation>?): List<WallyConversation> {
        return convertersList?.mapNotNull { conversation ->
            convertConversation(conversation = conversation)
        }?.sortedWith(conversationComparator) ?: emptyList()
    }

    private fun convertConversation(conversation: V2TIMConversation): WallyConversation? {
        val lastConversationMessage = conversation.lastMessage ?: return null
        val name = conversation.showName?.trim() ?: ""
        val avatarUrl = conversation.faceUrl ?: ""
        val unreadMessageCount = conversation.unreadCount.toLong()
        val lastMessage = Converters.convertMessage(timMessage = lastConversationMessage)
        val isPinned = conversation.isPinned
        return when (conversation.type) {
            V2TIMConversation.V2TIM_C2C -> {
                WallyConversation(
                    id = conversation.userID ?: "",
                    name = name,
                    avatarUrl = avatarUrl,
                    unreadMessageCount = unreadMessageCount,
                    lastMessage = lastMessage,
                    isPinned = isPinned,
                    type = ConversationType.C2C
                )
            }

            V2TIMConversation.V2TIM_GROUP -> {
                WallyConversation(
                    id = conversation.groupID ?: "",
                    name = name,
                    avatarUrl = avatarUrl,
                    unreadMessageCount = unreadMessageCount,
                    lastMessage = lastMessage,
                    isPinned = isPinned,
                    type = ConversationType.Group
                )
            }

            else -> {
                null
            }
        }
    }



}