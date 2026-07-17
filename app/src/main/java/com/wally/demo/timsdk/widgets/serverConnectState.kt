package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wally.demo.timsdk.R
import com.wally.demo.timsdk.models.ServerConnectState
import com.wally.demo.timsdk.ui.main.conversation.logic.ConversationPageViewState

fun LazyListScope.serverConnectState(modifier: Modifier = Modifier, pageState: ConversationPageViewState) {
    var serverConnectState = pageState.serverConnectState
    when (serverConnectState) {
        ServerConnectState.Idle, ServerConnectState.Connected -> {
            return
        }

        else -> {
            item(key = "serverConnectState", contentType = "serverConnectState") {
                Box(modifier = modifier
                    .animateItem()
                    .fillMaxWidth()
                    .background(color = Color.LightGray)) {
                    Text(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        text = stringResource(
                            id = R.string.server_connect_state,
                            serverConnectState
                        ),
                        fontSize = 12.sp,
                        lineHeight = 12.sp,
                    )
                }
            }
        }
    }

}