package com.wally.demo.timsdk.ui.friend

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.wally.demo.timsdk.ui.friend.logic.DeleteFriendDialogViewState
import com.wally.demo.timsdk.ui.friend.logic.FriendProfilePageViewState
import com.wally.demo.timsdk.ui.friend.logic.SetFriendRemarkDialogViewState
import com.wally.demo.timsdk.widgets.CommonBottomSheet

@Composable
fun FriendProfileScreen(pageViewState: FriendProfilePageViewState) {
    val personProfile = pageViewState.personProfile ?: return
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 头部背景和头像
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            // 背景图 (使用用户的头像作为模糊背景，或者一个固定背景)
            AsyncImage(
                model = personProfile.avatarUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // 蒙层，让背景暗一点，文字更清晰
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )

            // 信息展示
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 圆形头像
                AsyncImage(
                    model = personProfile.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 昵称
                Text(
                    text = personProfile.nickname.ifEmpty { personProfile.id },
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                // 签名
                if (personProfile.signature.isNotEmpty()) {
                    Text(
                        text = personProfile.signature,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // ID
                Text(
                    text = "ID: ${personProfile.id}",
                    color = Color.White.copy(alpha = 1.2f),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                // remark备注
                Text(
                    text = "Remark: ${personProfile.remark}",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 按钮操作区
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // 去聊天吧
            if (!pageViewState.isMe){
                FriendProfileButton(
                    text = "去聊天吧",
                    onClick = pageViewState.onClickChat,
                    containerColor = Color(0xFF42A5F5)
                )
            }


            Spacer(modifier = Modifier.height(12.dp))

            // 设置备注
            if (pageViewState.isFriend) {
                FriendProfileButton(
                    text = "设置备注",
                    onClick = pageViewState.onClickSetFriendRemark,
                    containerColor = Color(0xFF42A5F5)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 删除好友 / 添加好友
            if (pageViewState.isFriend) {
                FriendProfileButton(
                    text = "删除好友",
                    onClick = pageViewState.onClickDeleteFriend,
                    containerColor = Color(0xFF42A5F5)
                )
            } else if (!pageViewState.isMe) {
                FriendProfileButton(
                    text = "加为好友",
                    onClick = pageViewState.onClickAddFriend,
                    containerColor = Color(0xFF42A5F5)
                )
            }
        }
    }
}

@Composable
fun FriendProfileButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        )
    ) {
        Text(text = text, fontSize = 16.sp)
    }
}


@Composable
fun DeleteFriendDialog(viewState: DeleteFriendDialogViewState) {
    if (viewState.isVisible) {
        AlertDialog(
            onDismissRequest = viewState.onDismissDialog,
            confirmButton = {
                TextButton(onClick = viewState.onDeleteFriend) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = viewState.onDismissDialog) {
                    Text("取消")
                }
            },
            title = { Text("删除好友") },
            text = { Text("确定删除好友吗") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetFriendRemarkDialog(viewState: SetFriendRemarkDialogViewState) {
    if (viewState.isVisible) {
        CommonBottomSheet(
            onDismissRequest = viewState.onDismissDialog,
        ) {
            var remark by remember(key1 = viewState.isVisible) {
                mutableStateOf(value = viewState.remark)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(text = "设置备注", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = remark,
                    onValueChange = {value->
                        remark=value
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("请输入备注") }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {viewState.onSetFriendRemark(remark)}, modifier = Modifier.align(Alignment.End)) {
                    Text("确定")
                }
            }
        }
    }

}