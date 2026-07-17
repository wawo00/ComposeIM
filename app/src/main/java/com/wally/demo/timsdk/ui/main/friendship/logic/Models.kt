package com.wally.demo.timsdk.ui.main.friendship.logic

import androidx.compose.foundation.lazy.LazyListState
import com.wally.demo.timsdk.base.models.GroupProfile
import com.wally.demo.timsdk.base.models.PersonProfile
import kotlinx.collections.immutable.PersistentList

data class FriendshipPageViewState(
    val listState: LazyListState, //用于控制list滑动检测
    val joinedGroupList: PersistentList<GroupProfile>,
    val friendList: PersistentList<PersonProfile>,
    val onItemClick: (id: String, type: FriendShipType) -> Unit,
    val onClickShowFriendShipDialog: () -> Unit,
    // -- 用于底部的弹窗
    val isShowBottomSheet: Boolean = false, // 是否显示弹窗
    val onDismissBottomSheet: () -> Unit = {} ,// 关闭弹窗的回调
    val onAddFriend: (id:String) -> Unit = {}, // 关闭弹窗的回调
    val onJoinGroup:(index: Int)-> Unit={}
)

enum class FriendShipType {
    FRIEND,
    GROUP,
}


