package com.wally.demo.timsdk.widgets

import android.app.Activity
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.ui.chat.logic.ChatPageViewState
import com.wally.demo.timsdk.ui.friend.FriendProfileActivity
import com.wally.demo.timsdk.ui.group.GroupProfileActivity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatPageTopBar(chatPageViewState: ChatPageViewState) {
    var chat =chatPageViewState.chat
    var title=chatPageViewState.topBarTitle
    var context=LocalContext.current
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(
                content = {
                    Icon(
                        modifier = Modifier.size(12.dp),
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = ""
                    )
                },
                onClick = {
                    ( context as Activity).finish()
                }
            )

        },
        actions = {
            IconButton(
                content = {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = ""
                    )
                }, onClick = {
                    when (chat) {
                        is Chat.C2C -> {
                            FriendProfileActivity.navTo(context, chatPageViewState.chat.id)
                        }

                        is Chat.Group -> {
                            GroupProfileActivity.navTo(context,chatPageViewState.chat.id)

                        }
                    }
                }
            )
        }
    )
}
