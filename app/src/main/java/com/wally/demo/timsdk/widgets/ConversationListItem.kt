package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.wally.demo.timsdk.base.models.WallyConversation
import com.wally.demo.timsdk.ui.main.conversation.logic.ConversationPageViewState

/**
 * @author Wally(25054984)
 * @since 2026/7/7
 * @email wanlei@haier.com
 * @desciption 用于聊天列表中的item,带有未读和长按显示选择弹窗
 */
@Composable
fun ConversationListItem(
    modifier: Modifier = Modifier.fillMaxWidth(),
    conversation: WallyConversation,
    pageViewState: ConversationPageViewState,
) {
    var menuExpanded by remember {
        mutableStateOf(value = false)
    }
    Box(  modifier = modifier
        .padding(10.dp)
        .combinedClickable(onClick = {
            pageViewState.onClickConversation(conversation)
        }, onLongClick = {
            menuExpanded=true
        })) {
        Row{
            Box {
                AsyncImage(
                    model = conversation.avatarUrl,
                    contentDescription = "",
                    modifier = Modifier
                        .size(64.dp)
                        .clip(shape = RoundedCornerShape(size = 6.dp)),
                    placeholder = rememberVectorPainter(Icons.Default.Person),
                    error = rememberVectorPainter(Icons.Default.Person)
                )
                //未读数
                if (conversation.unreadMessageCount > 0) {
                    Text(
                        textAlign = TextAlign.Center,
                        text = conversation.unreadMessageCount.toString(),
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color(color = 0xFF42A5F5), shape = CircleShape)
                            .wrapContentSize(align = Alignment.Center)
                            .align(Alignment.TopEnd),
                        color = Color.White,
                        style = TextStyle(
                            fontSize = 12.sp, // 根据需要调整字体大小
                            // 1. 关键核心：禁用默认字体填充
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )

                    )
                }

            }
            Spacer(Modifier.size(10.dp))
            Column {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = conversation.name,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(text = conversation.lastMessage.detail.conversationTime)
                }
                Spacer(Modifier.height(10.dp))
                Text(text = conversation.formatMessage)
            }
        }
        MoreActionMenu(
            modifier= Modifier.align(Alignment.Center),
            expend = menuExpanded,
            conversation = conversation,
            pageViewState= pageViewState,
            onDismiss = {
                menuExpanded = false
            }
        )
    }

}

@Composable
fun MoreActionMenu(
    modifier: Modifier = Modifier,
    expend: Boolean,
    onDismiss: () -> Unit,
    conversation: WallyConversation,
    pageViewState: ConversationPageViewState,
) {
    Box(modifier=modifier){
        DropdownMenu(
            expanded = expend,
            containerColor = Color.LightGray,
            onDismissRequest = onDismiss
        ) {
            var firstItemText = "删除"
            var secItemText = if (conversation.isPinned) {
                "取消置顶"
            } else {
                "置顶"
            }
            DropdownMenuItem(
                text = { Text(firstItemText) },
                onClick = {
                    pageViewState.onDeleteConversation.invoke(conversation)
                    onDismiss()
                })
            DropdownMenuItem(
                text = { Text(secItemText) },
                onClick = {
                    pageViewState.onPinConversation.invoke(conversation, !conversation.isPinned)
                    onDismiss()
                })

        }
    }


}