package com.wally.demo.timsdk.ui.group.logic

import com.wally.demo.timsdk.base.models.GroupMemberProfile
import com.wally.demo.timsdk.base.models.GroupProfile

data class GroupProfilePageViewState(
    val groupInfo: GroupProfile?,
    val memberList: List<GroupMemberProfile>,
    val onItemClick:(GroupMemberProfile)-> Unit,
    val onChangeAvatar:(GroupProfile)->Unit,
    val onQuitGroup:(GroupProfile)->Unit
)