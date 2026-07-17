package com.wally.demo.timsdk.ui.main.conversation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.wally.demo.timsdk.ui.main.conversation.logic.ConversationPageViewState
import com.wally.demo.timsdk.widgets.ConversationListItem
import com.wally.demo.timsdk.widgets.EmptyPage
import com.wally.demo.timsdk.widgets.serverConnectState

@Composable
fun ConversationScreen(pageViewState: ConversationPageViewState) {
    LaunchedEffect(pageViewState.scrollTrigger) {
        if (pageViewState.scrollTrigger > 0) {
            pageViewState.listState.animateScrollToItem(0)
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        //显示lazycolumn
        LazyColumn(modifier = Modifier.fillMaxWidth(), state=pageViewState.listState) {
            //先显示im状态
            serverConnectState(modifier=Modifier, pageState = pageViewState)
            var list=pageViewState.conversationList
            if (list.isEmpty()){
              item(key="empty"){
                  EmptyPage(Modifier)
              }
            }else{
                items(pageViewState.conversationList, key = {conversation->conversation.id}){ wallyConversation ->
                    ConversationListItem(conversation=wallyConversation,pageViewState= pageViewState)
                }
            }


        }
    }


}