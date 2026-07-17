package com.wally.demo.timsdk.provider

import android.app.Application
import android.util.Log
import com.tencent.imsdk.v2.V2TIMCallback
import com.tencent.imsdk.v2.V2TIMManager
import com.tencent.imsdk.v2.V2TIMSDKConfig
import com.tencent.imsdk.v2.V2TIMSDKListener
import com.tencent.imsdk.v2.V2TIMUserFullInfo
import com.tencent.imsdk.v2.V2TIMValueCallback
import com.wally.demo.timsdk.AppCoroutineScope
import com.wally.demo.timsdk.Constants
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.PersonProfile
import com.wally.demo.timsdk.base.proxy.Converters.getSelfProfile
import com.wally.demo.timsdk.models.ServerConnectState
import com.wally.demo.timsdk.provider.`interface`.IAccountProvider
import com.wally.demo.timsdk.tools.GenerateUserSig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class AccountProvider : IAccountProvider {


    private val TAG = this.javaClass.simpleName
    private val generateUserSig = GenerateUserSig(Constants.TIM_APP_ID, Constants.TIM_SECRET_KEY)
    val personProfileFlow = MutableStateFlow(value = PersonProfile.Empty)

     val serverConnectStateFlow = MutableSharedFlow<ServerConnectState>()

     fun init(application: Application) {
        val config = V2TIMSDKConfig()
        config.logLevel = V2TIMSDKConfig.V2TIM_LOG_NONE
        V2TIMManager.getInstance().addIMSDKListener(object : V2TIMSDKListener() {
            override fun onConnecting() {
                dispatchServerConnectState(connectState = ServerConnectState.Connecting)
            }

            override fun onConnectSuccess() {
                dispatchServerConnectState(connectState = ServerConnectState.Connected)
            }

            override fun onConnectFailed(code: Int, error: String) {
                dispatchServerConnectState(connectState = ServerConnectState.ConnectFailed)
            }

            override fun onUserSigExpired() {
                dispatchServerConnectState(connectState = ServerConnectState.UserSigExpired)
            }

            override fun onKickedOffline() {
                dispatchServerConnectState(connectState = ServerConnectState.KickedOffline)
            }

            override fun onSelfInfoUpdated(info: V2TIMUserFullInfo) {
                updatePersonProfile(userFullInfo = info)
            }
        })
        V2TIMManager.getInstance().initSDK(application, Constants.TIM_APP_ID, config)
    }

    private fun dispatchServerConnectState(connectState: ServerConnectState) {
        AppCoroutineScope.launch {
            serverConnectStateFlow.emit(value = connectState)
        }
    }




    override suspend fun login(userId: String): ActionResult {

        val coroutineResult = suspendCancellableCoroutine { continuation ->
            var userId = userId.lowercase()
            var usrSig = generateUserSig.genUserSig(userId)
            V2TIMManager.getInstance().login(userId, usrSig, object : V2TIMCallback {
                override fun onSuccess() {
                    continuation.resume(ActionResult.Success)
                }

                override fun onError(errorCode: Int, msg: String?) {
                    continuation.resume(ActionResult.Fail(errorCode, msg))
                }

            })
            continuation.invokeOnCancellation {
                Log.i(TAG, "login: 用户退出了页面，登录请求已强制取消")
            }
        }
        return withContext(context = Dispatchers.Main.immediate) {
            coroutineResult
        }
    }

    override suspend fun logout(): ActionResult {
        return withContext(context = Dispatchers.Main) {
            suspendCancellableCoroutine { coroutine ->
                V2TIMManager.getInstance().logout(object : V2TIMCallback {
                    override fun onSuccess() {
                        coroutine.resume(ActionResult.Success)
                    }

                    override fun onError(p0: Int, p1: String?) {
                        coroutine.resume(ActionResult.Fail(p0, p1))
                    }
                })
            }
        }
    }





    suspend fun getPersonProfile(): PersonProfile? {
        return withContext(context = Dispatchers.Main) {
            suspendCancellableCoroutine { coroutine ->
                V2TIMManager.getInstance().getUsersInfo(
                    listOf(V2TIMManager.getInstance().loginUser),
                    object : V2TIMValueCallback<List<V2TIMUserFullInfo>> {
                        override fun onSuccess(p0: List<V2TIMUserFullInfo>) {
                            var v2TIMProfile = p0.get(0)
                            // 第一个就是用于自己
                            var pp = PersonProfile(
                                id = v2TIMProfile.userID ?: "",
                                nickname = v2TIMProfile.nickName?.trim() ?: "",
                                remark = v2TIMProfile.nickName?.trim() ?: "",
                                avatarUrl = v2TIMProfile.faceUrl ?: "",
                                addTime = 0,
                                signature = v2TIMProfile.selfSignature?.trim() ?: "",
                                isFriend = false
                            )
                            coroutine.resume(pp)
                        }

                        override fun onError(p0: Int, p1: String?) {
                            coroutine.resume(null)
                        }

                    })
            }
        }
    }

    fun updatePersonProfile(userFullInfo: V2TIMUserFullInfo) {
        AppCoroutineScope.launch {
            val profile = PersonProfile(
                id = userFullInfo.userID ?: "",
                nickname = userFullInfo.nickName?.trim() ?: "",
                remark = userFullInfo.nickName?.trim() ?: "",
                avatarUrl = userFullInfo.faceUrl ?: "",
                addTime = 0,
                signature = userFullInfo.selfSignature?.trim() ?: "",
                isFriend = false
            )
            personProfileFlow.emit(value = profile)
        }
    }

     suspend fun refreshPersonProfile() {
        personProfileFlow.emit(value = getSelfProfile() ?: PersonProfile.Empty)
    }
    suspend fun updateProfile(): PersonProfile? {
        return withContext(context = Dispatchers.Main) {
            suspendCancellableCoroutine { coroutine ->
                V2TIMManager.getInstance().getUsersInfo(
                    listOf(V2TIMManager.getInstance().loginUser),
                    object : V2TIMValueCallback<List<V2TIMUserFullInfo>> {
                        override fun onSuccess(p0: List<V2TIMUserFullInfo>) {
                            var v2TIMProfile = p0.get(0)
                            // 第一个就是用于自己
                            var pp = PersonProfile(
                                id = v2TIMProfile.userID ?: "",
                                nickname = v2TIMProfile.nickName?.trim() ?: "",
                                remark = v2TIMProfile.nickName?.trim() ?: "",
                                avatarUrl = v2TIMProfile.faceUrl ?: "",
                                addTime = 0,
                                signature = v2TIMProfile.selfSignature?.trim() ?: "",
                                isFriend = false
                            )
                            coroutine.resume(pp)
                        }

                        override fun onError(p0: Int, p1: String?) {
                            coroutine.resume(null)
                        }

                    })
            }
        }
    }


}