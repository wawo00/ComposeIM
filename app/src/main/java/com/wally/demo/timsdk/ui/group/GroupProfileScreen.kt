package com.wally.demo.timsdk.ui.group

import android.widget.Toast
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.R
import com.wally.demo.timsdk.base.models.GroupMemberProfile
import com.wally.demo.timsdk.base.models.GroupProfile
import com.wally.demo.timsdk.ui.group.logic.GroupProfilePageViewState

@Composable
fun GroupProfileScreen(viewState: GroupProfilePageViewState) {
    Box (
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .systemBarsPadding()
    ) {
        var scrollState= rememberLazyListState()

        var denstiny= LocalDensity.current
        var stickHeaderHeightPx=with(denstiny){200.dp.toPx()}

        val topBarAlpha by remember {
            derivedStateOf {
                if (scrollState.firstVisibleItemIndex >0){
                    1f
                } else{
                    (  scrollState.firstVisibleItemScrollOffset/stickHeaderHeightPx).coerceIn(0f,1f)
                }
            }
        }

        LazyColumn(
            state=scrollState,
            modifier = Modifier
                .fillMaxWidth()
        ) {

            item(key = "header", contentType = { "header" }) {
                viewState.groupInfo?.apply {
                    GroupHeader(this)
                }
            }

            items(viewState.memberList, key = { it.detail.id }, contentType = { "GroupMemberItem" }) { member ->
                GroupMemberItem(member,{
                    viewState.onItemClick(member)
                })
            }
        }

        GroupProfileTopbar(viewState.groupInfo?.name ?: "", topBarAlpha,{
            viewState.onQuitGroup(viewState.groupInfo!!)
        })
    }
}

@Composable
private fun GroupHeader(groupProfile: GroupProfile) {
    val introduction = stringResource(
        id = R.string.group_introduction,
        groupProfile.id,
        groupProfile.createTimeFormat,
        ""
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        AsyncImage(
            alignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize(),
            model = groupProfile.avatarUrl,
            contentDescription = "",
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.align(alignment = Alignment.Center),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            AsyncImage(
                modifier = Modifier
                    .size(60.dp)
                    .border(width = 2.dp, color = Color.White, shape = RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp)),
                model = groupProfile.avatarUrl,
                contentDescription = ""
            )
            Text(text = introduction, color = Color.White)
        }


    }

}


@Composable
private fun GroupProfileTopbar(title: String, alpha:Float,onQuit: () -> Unit) {
    var menuExpanded by remember {
        mutableStateOf(false)
    }
    val onBackPressDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = alpha } // 核心：背景随滚动渐变
                .background(Color.White) // 渐变后的背景色
        )

        Row {
            IconButton(modifier = Modifier.size(44.dp), onClick = {
                onBackPressDispatcher?.onBackPressed()
            }) {
                Icon(imageVector = Icons.Default.ArrowBackIosNew, contentDescription = null)
            }
            Text(
                text = title, modifier = Modifier
                    .weight(1f)
                    .graphicsLayer { this.alpha = alpha }
                    .align(Alignment.CenterVertically), textAlign = TextAlign.Center, fontSize = 22.sp
            )

            Box {
                IconButton(modifier = Modifier.size(44.dp), onClick = {
                    menuExpanded = true
                }) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = null)
                }
                DropdownMenu(
                    // x 为负数向左移，y 为正数向下移
                    offset = DpOffset(x = (-16).dp, y = 8.dp),
                    expanded = menuExpanded,
                    modifier = Modifier.align(alignment = Alignment.TopEnd),
                    onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text(text = "修改头像") }, onClick = {
                        menuExpanded = false
                        Toast.makeText(MyApp.instance, "没实现", Toast.LENGTH_SHORT).show()
                    })
                    DropdownMenuItem(text = { Text(text = "退出群聊") }, onClick = {
                        menuExpanded = false
                        onQuit()
                    })
                }
            }

        }


    }


}

@Composable
fun GroupMemberItem(memberProfile: GroupMemberProfile,onClick:()->Unit) {
    Row(modifier = Modifier.padding(10.dp).clickable(onClick = onClick)) {
        // 图片
        AsyncImage(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(10.dp)),
            model = memberProfile.detail.avatarUrl,
            contentDescription = "",
            placeholder = rememberVectorPainter(Icons.Default.Person),
            error = rememberVectorPainter(Icons.Default.Person)
        )
        Spacer(Modifier.width(10.dp))
        Column() {
            Text(text = memberProfile.detail.showName)
            Spacer(Modifier.height(10.dp))
            Text(text = memberProfile.joinTimeFormat)
        }
    }

}