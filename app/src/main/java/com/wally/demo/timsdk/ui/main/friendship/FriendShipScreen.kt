package com.wally.demo.timsdk.ui.main.friendship

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fax
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wally.demo.timsdk.base.models.GroupProfile
import com.wally.demo.timsdk.base.models.PersonProfile
import com.wally.demo.timsdk.ui.main.friendship.logic.FriendShipType
import com.wally.demo.timsdk.ui.main.friendship.logic.FriendshipPageViewState
import com.wally.demo.timsdk.ui.theme.WallyChatTheme
import com.wally.demo.timsdk.widgets.CommonBottomSheet
import com.wally.demo.timsdk.widgets.FriendShipListItem
import kotlinx.collections.immutable.persistentListOf

/**
 * @author Wally(25054984)
 * @since 2026/7/6
 * @email wanlei@haier.com
 * @desciption 用于主页中显示联系人
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendShipScreen(viewState: FriendshipPageViewState) {
    // 一个list
    // 下面一个按钮
    Box(modifier = Modifier.fillMaxSize()) {
        FriendShipList(viewState)
        FloatButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            viewState = viewState
        )
    }
    // --- 请在 Box 的最后添加以下代码 ---
    if (viewState.isShowBottomSheet) {
        CommonBottomSheet(
            onDismissRequest = viewState.onDismissBottomSheet
        ) {
            // 这里是弹窗的内容，你可以根据图片自己调整
            FriendShipSheetContent(viewState)
        }
    }
}

@Composable
fun FloatButton(modifier: Modifier = Modifier, viewState: FriendshipPageViewState) {
    FloatingActionButton(
        modifier = modifier,
        onClick = viewState.onClickShowFriendShipDialog
    ) {
        Icon(
            imageVector = Icons.Default.Fax,
            contentDescription = "Add Friend or Group"
        )
    }
}

@Composable
fun FriendShipList(viewState: FriendshipPageViewState) {
    val friendList = viewState.friendList
    val joinedGroupList = viewState.joinedGroupList
    val onItemClick = viewState.onItemClick
    if (friendList.isEmpty() && joinedGroupList.isEmpty()) {
        Text("Empty", fontSize = 42.sp)
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            //先显示group，再显示friend
            items(joinedGroupList) { group ->
                FriendShipListItem(
                    imageUrl = group.avatarUrl,
                    title = group.name,
                    subTitle = group.introduction,
                    onClick = { onItemClick(group.id, FriendShipType.GROUP) }
                )
            }
            items(friendList) { friend ->
                FriendShipListItem(
                    imageUrl = friend.avatarUrl,
                    title = friend.showName,
                    subTitle = friend.signature,
                    onClick = { onItemClick(friend.id, FriendShipType.FRIEND) }
                )
            }
        }
    }
}

@Composable
fun FriendShipSheetContent(viewState: FriendshipPageViewState) {
    var textFieldState= rememberTextFieldState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 这里可以使用 OutlinedTextField (输入框)
        // 和多个 Button (蓝色按钮)
        OutlinedTextField(
            label = {Text("输入用户id")},
            state = textFieldState,
            modifier = Modifier.padding(vertical = 10.dp)
        )

        Button(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            onClick = {
                val inputText = textFieldState.text.toString()
                if (inputText.isNotBlank()) {
                    viewState.onAddFriend(inputText)
                }
            }
        ) {
            Text("添加好友")
        }

        // 加入交流群的按钮...
        repeat(5) { index ->
            Button(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                onClick = {
                    viewState.onJoinGroup(index)
                }
            ) {
                Text("加入交流群 0x0${index + 1}")
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun FriendShipListItemPreview() {
    WallyChatTheme {
        FriendShipListItem(
            imageUrl = "http://e.hiphotos.baidu.com/image/pic/item/a1ec08fa513d2697e542494057fbb2fb4316d81e.jpg",
            title = "Wally",
            subTitle = "Hello! Nice to meet you.",
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FriendShipListPreview() {
    val sampleFriends = persistentListOf(
        PersonProfile(
            id = "user1",
            avatarUrl = "https://p6-passport.byteacctimg.com/img/user-avatar/f6fdcbee7f3a96294bddef3b45b261e0~600x600.awebp",
            nickname = "Alice",
            remark = "Alice Remark",
            signature = "Hello from Alice",
            addTime = 0,
            isFriend = true
        ),
        PersonProfile(
            id = "user2",
            avatarUrl = "https://example.com/avatar2.png",
            nickname = "Bob",
            remark = "",
            signature = "Bob's status",
            addTime = 0,
            isFriend = true
        )
    )
    val sampleGroups = persistentListOf(
        GroupProfile(
            id = "group1",
            avatarUrl = "https://example.com/group1.png",
            name = "Android Developers",
            introduction = "A group for Android devs",
            createTime = 0
        )
    )
    WallyChatTheme {
        FriendShipList(
            viewState = FriendshipPageViewState(
                listState = LazyListState(),
                friendList = sampleFriends,
                joinedGroupList = sampleGroups,
                onItemClick = { id, type -> },
                onClickShowFriendShipDialog = {}
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FriendShipScreenPreview() {
    val sampleFriends = persistentListOf(
        PersonProfile(
            id = "user1",
            avatarUrl = "https://example.com/avatar1.png",
            nickname = "Alice",
            remark = "Alice Remark",
            signature = "Hello from Alice",
            addTime = 0,
            isFriend = true
        ),
        PersonProfile(
            id = "user2",
            avatarUrl = "https://example.com/avatar2.png",
            nickname = "Bob",
            remark = "",
            signature = "Bob's status",
            addTime = 0,
            isFriend = true
        )
    )
    val sampleGroups = persistentListOf(
        GroupProfile(
            id = "group1",
            avatarUrl = "https://example.com/group1.png",
            name = "Android Developers",
            introduction = "A group for Android devs",
            createTime = 0
        )
    )
    WallyChatTheme {
        FriendShipScreen(
            viewState = FriendshipPageViewState(
                listState = LazyListState(),
                friendList = sampleFriends,
                joinedGroupList = sampleGroups,
                onItemClick = { _, _ -> },
                onClickShowFriendShipDialog = {}
            )
        )
    }
}

