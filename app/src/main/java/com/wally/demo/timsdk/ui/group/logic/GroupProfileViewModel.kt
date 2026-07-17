package com.wally.demo.timsdk.ui.group.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.base.BaseViewModel
import com.wally.demo.timsdk.base.models.ActionResult
import com.wally.demo.timsdk.base.models.GroupMemberProfile
import com.wally.demo.timsdk.base.models.GroupProfile
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.provider.GroupProvider.getGroupInfo
import com.wally.demo.timsdk.ui.friend.FriendProfileActivity
import com.wally.demo.timsdk.ui.main.MainActivity
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class GroupProfileViewModel(var groupId: String) : BaseViewModel() {

    val groupProvider = ComposeChat.groupProvider

    init {
        viewModelScope.launch {
            showLoading()
            var getProfile = async { groupProvider.getGroupInfo(groupId) }
            var getMembers = async { groupProvider.getGroupMemberList(groupId) }
            var profileResult = getProfile.await()
            var membersResult = getMembers.await()
            hideLoading()
            pageViewState = pageViewState.copy(
                groupInfo = profileResult,
                memberList = membersResult
            )

        }
    }

    var pageViewState by mutableStateOf(
        value = GroupProfilePageViewState(
            groupInfo = null,
            memberList = emptyList(),
            onItemClick = ::onItemClick,
            onChangeAvatar = ::onChangeAvatar,
            onQuitGroup = ::onQuitGroup
        )
    )

    fun getGroupProfile() {
        viewModelScope.launch {
            val result = getGroupInfo(groupId)
            pageViewState = pageViewState.copy(
                groupInfo = result
            )
        }
    }


    fun getGroupMembers() {
        viewModelScope.launch {
            groupProvider.getGroupMemberList(groupId).let { members ->
                pageViewState = pageViewState.copy(memberList = members)
            }
        }
    }

    fun onItemClick(profile: GroupMemberProfile) {
        FriendProfileActivity.navTo(MyApp.instance,profile.detail.id)
    }

    fun onChangeAvatar(profile: GroupProfile) {

    }

    fun onQuitGroup(profile: GroupProfile) {
        viewModelScope.launch {
            showLoading()
            when (val result = groupProvider.quitGroup(groupId = profile.id)) {
                ActionResult.Success -> {
                    showToast("操作成功")
                    MyApp.instance.startActivity<MainActivity>()
                }

                is ActionResult.Fail -> {
                    showToast(msg = result.desc)
                }
            }
            hideLoading()
        }

    }

}