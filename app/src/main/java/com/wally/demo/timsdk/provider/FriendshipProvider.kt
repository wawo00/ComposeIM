package com.wally.demo.timsdk.provider

import android.util.Log
import com.tencent.imsdk.v2.V2TIMCallback
import com.tencent.imsdk.v2.V2TIMFriendAddApplication
import com.tencent.imsdk.v2.V2TIMFriendInfo
import com.tencent.imsdk.v2.V2TIMFriendInfoResult
import com.tencent.imsdk.v2.V2TIMFriendOperationResult
import com.tencent.imsdk.v2.V2TIMFriendshipListener
import com.tencent.imsdk.v2.V2TIMManager
import com.tencent.imsdk.v2.V2TIMValueCallback
import com.wally.demo.timsdk.AppCoroutineScope
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.PersonProfile
import com.wally.demo.timsdk.base.proxy.Converters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * @author Wally(25054984)
 * @since 2026/7/6
 * @email wanlei@haier.com
 * @desciption 用于联系人内容提供者
 */
object FriendshipProvider {

    private var TAG=this.javaClass.simpleName
    val friendListFlow= MutableSharedFlow<List<PersonProfile>>()
    var refreshJob: Job?=null

    init{
        //添加监控
        V2TIMManager.getFriendshipManager().addFriendListener(object : V2TIMFriendshipListener(){

            override fun onFriendListAdded(users: List<V2TIMFriendInfo?>?) {
                refreshFriendList("onFriendListAdded")
            }

            override fun onFriendListDeleted(userList: MutableList<String>) {
                refreshFriendList("onFriendListAdded")
                AppCoroutineScope.launch {
                    userList.forEach {
                        Converters.deleteC2CConversation(userId = it)
                    }
                }
            }
            override fun onFriendInfoChanged(infoList: List<V2TIMFriendInfo?>?) {
                refreshFriendList("onFriendInfoChanged")

            }
        })

    }


     fun refreshFriendList(reason: String) {
         Log.i(TAG, "refreshFriendList: ${reason}")
         refreshJob?.cancel()
         refreshJob= AppCoroutineScope.launch {  // todo:emit需要在协程上下文，所以使用appcorotine创建
             var result=getFriendListOrigin().sortedByDescending { it.addTime }
             Log.i(TAG, "refreshFriendList: emit size is :${result.size}")
             friendListFlow.emit(result)
         }
    }

    suspend fun getFriendProfile(friendId: String): PersonProfile? {
        return getFriendInfo(friendId)?.let {
            Converters.convertFriendProfile(friendInfo = it)
        }


    }


    private fun convertFriend(friendInfoList: List<V2TIMFriendInfo>): List<PersonProfile> {
        return friendInfoList.map { friendInfo ->
            Converters.convertFriendProfile(friendInfo = friendInfo)
        }
    }

    //获得原始的tim联系人列表，并转换为List<PersonProfile>
    suspend fun getFriendListOrigin(): List<PersonProfile> {
        Log.i(TAG, "getFriendListOrigin: ")
        return withContext(Dispatchers.Main.immediate) { //todo:里withcontext，是为了在ui线程中执行和回调返回到ui线程 ,当然可以不用withcontext，因为其已经在suspend中了，带有协程上下文，但是tim需要在主线程执行，所以这样搞
            suspendCancellableCoroutine { continuation ->
                V2TIMManager.getFriendshipManager().getFriendList(object : V2TIMValueCallback<List<V2TIMFriendInfo>> {
                    override fun onSuccess(data: List<V2TIMFriendInfo>?) {
                        var result=convertFriend(friendInfoList = data?.filter { info ->
                            !info.userID.isNullOrBlank()
                        } ?: emptyList())
                        continuation.resume(result)
                        Log.i(TAG, "getFriendListOrigin: success  - size is ${result.size}")
                    }

                    override fun onError(code: Int, desc: String?) {
                        continuation.resume(emptyList())
                    }
                })

            }
        }
    }

    // 通过id获得联系人信息
    private suspend fun getFriendInfo(friendId: String): V2TIMFriendInfoResult? {
        return withContext(context = Dispatchers.Main.immediate) {
            suspendCancellableCoroutine { coroutine ->
                val friends = listOf(friendId)
                V2TIMManager.getFriendshipManager()
                    .getFriendsInfo(friends, object : V2TIMValueCallback<List<V2TIMFriendInfoResult>> {
                        override fun onSuccess(data: List<V2TIMFriendInfoResult>?) {
                            coroutine.resume(data?.getOrNull(index = 0))
                        }

                        override fun onError(p0: Int, p1: String?) {
                            coroutine.resume(null)
                        }

                    })

            }
        }
    }

    // 添加联系人
    suspend fun addFriend(id: String): ActionResult {
        //首先判断id是不是空，是不是自己
        var formatId = id.trim().lowercase()
        if (id.isBlank()) {
            return ActionResult.Fail("用户id不能为空")
        }
        if (id == V2TIMManager.getInstance().loginUser) {
            return ActionResult.Fail("不能添加自己为联系人")
        }

        return withContext(context = Dispatchers.Main.immediate) {
            var requestOpt = V2TIMFriendAddApplication(id)
            requestOpt.setAddType(V2TIMFriendInfo.V2TIM_FRIEND_TYPE_BOTH)
            suspendCancellableCoroutine { coroutine ->
                V2TIMManager.getFriendshipManager()
                    .addFriend(requestOpt, object : V2TIMValueCallback<V2TIMFriendOperationResult> {
                        override fun onSuccess(result: V2TIMFriendOperationResult) {
                            val resultCode = result.resultCode
                            if (resultCode == 0) {
                                coroutine.resume(ActionResult.Success)
                            } else {
                                coroutine.resume(value = ActionResult.Fail(code = resultCode, msg = result.resultInfo))
                            }

                        }

                        override fun onError(resultCode: Int, resultInfo: String?) {
                            coroutine.resume(value = ActionResult.Fail(code = resultCode, msg = resultInfo))
                        }
                    }
                    )

            }
        }


    }

    // 删除联系人
    suspend fun deleteFriend(id: String): ActionResult {
        if (id.isBlank()) {
            return ActionResult.Fail("用户id不能为空")
        }
        return withContext(context = Dispatchers.Main.immediate) {
            suspendCancellableCoroutine { coroutine ->
                val friendIds = listOf(id)
                V2TIMManager.getFriendshipManager()
                    .deleteFromFriendList(
                        friendIds,
                        V2TIMFriendInfo.V2TIM_FRIEND_TYPE_BOTH,
                        object : V2TIMValueCallback<List<V2TIMFriendOperationResult>> {
                            override fun onSuccess(resultList: List<V2TIMFriendOperationResult>) {
                                val result = resultList?.firstOrNull()
                                val resultCode = result?.resultCode ?: -1
                                if (resultCode == 0) {
                                    coroutine.resume(ActionResult.Success)
                                } else {
                                    coroutine.resume(ActionResult.Fail(code = resultCode, msg = result?.resultInfo))
                                }
                            }

                            override fun onError(code: Int, desc: String?) {
                                coroutine.resume(ActionResult.Fail(code = code, msg = desc))
                            }
                        })
            }
        }
    }

    suspend fun setFriendRemark(friendId: String, remark: String): ActionResult {
        val friendProfile = getFriendInfo(friendId)?.friendInfo
            ?: return ActionResult.Fail(msg = "设置失败")
        return withContext(context = Dispatchers.Main.immediate) {
            friendProfile.friendRemark = remark
            suspendCancellableCoroutine { continuation ->
                V2TIMManager.getFriendshipManager()
                    .setFriendInfo(friendProfile, object : V2TIMCallback {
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
                    })
            }
        }
    }
}