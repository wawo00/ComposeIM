package com.wally.demo.timsdk.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.base.models.ImageMessage
import com.wally.demo.timsdk.base.models.SystemMessage
import com.wally.demo.timsdk.base.models.TextMessage
import com.wally.demo.timsdk.base.models.TimeMessage
import com.wally.demo.timsdk.ui.chat.logic.ChatPageBottomBarViewState
import com.wally.demo.timsdk.ui.chat.logic.ChatPageViewState
import com.wally.demo.timsdk.ui.chat.logic.LoadMessageViewState
import com.wally.demo.timsdk.widgets.ChatMessageItem
import com.wally.demo.timsdk.widgets.ChatPageBottomBar
import com.wally.demo.timsdk.widgets.ChatPageTopBar
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatPageViewState: ChatPageViewState,
    chatPageBottomBarViewState: ChatPageBottomBarViewState,
    loadMessageViewState: LoadMessageViewState,
) {

    Scaffold(
        topBar = {
            ChatPageTopBar(chatPageViewState)
        },
        bottomBar = {
            ChatPageBottomBar(chatPageBottomBarViewState)
        }

    ) { padding ->
        LaunchedEffect(chatPageViewState.listState) {
            chatPageViewState.scrollToLatestMessageFlow.collect {
                delay( 10L) //如果你在收到“滚动指令”的一瞬间立刻调用 animateScrollToItem(0)，此时 Compose 可能还在计算布局，最新的那条消息可能还没来得及渲染到列表里
                chatPageViewState.listState.animateScrollToItem(0)
            }
        }

        val pullRefreshState = rememberPullToRefreshState()

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .pullToRefresh(
                    state = pullRefreshState,
                    enabled = loadMessageViewState.isRefreshFinished,
                    isRefreshing = loadMessageViewState.isRefreshing,
                    onRefresh = loadMessageViewState.onExecuteRefresh
                )
        ) {

//            // 消息列表
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                reverseLayout = true,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                state = chatPageViewState.listState
            ) {
                // 模拟单条对方消息项
                items(
                    items = chatPageViewState.messageList,
                    key = { message -> message.detail.msgId },
                    contentType = { message ->
                        when (message) {
                            is TimeMessage -> {
                                "TimeMessage"
                            }

                            is SystemMessage -> {
                                "SystemMessage"
                            }

                            is TextMessage -> {
                                if (message.detail.isOwnMessage) {
                                    "ownTextMessage"
                                } else {
                                    "friendTextMessage"
                                }
                            }

                            is ImageMessage -> {
                                if (message.detail.isOwnMessage) {
                                    "ownImageMessage"
                                } else {
                                    "friendImageMessage"
                                }
                            }
                        }
                    }) { message ->
                    ChatMessageItem(modifier=Modifier,message, chatPageViewState.chat is Chat.Group){ message->
                        //跳转图片预览
                        chatPageViewState.onClickMessage(message)
                    }
                }
            }
            // 底部输入区（你可以在这里添加一个 TextField 和发送按钮）


            PullToRefreshDefaults.Indicator(
                modifier = Modifier
                    .align(alignment = Alignment.TopCenter),
                isRefreshing = loadMessageViewState.isRefreshing,
                state = pullRefreshState,
                color = Color.Blue,
            )

        }
    }


}