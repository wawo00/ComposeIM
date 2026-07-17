package com.wally.demo.timsdk.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.ui.main.conversation.ConversationScreen
import com.wally.demo.timsdk.ui.main.conversation.logic.ConversationPageViewState
import com.wally.demo.timsdk.ui.main.friendship.FriendShipScreen
import com.wally.demo.timsdk.ui.main.friendship.logic.FriendshipPageViewState
import com.wally.demo.timsdk.ui.main.logic.MainPageDrawerViewState
import com.wally.demo.timsdk.ui.person.PersonProfileScreen
import com.wally.demo.timsdk.ui.person.logic.PersonProfilePageViewState
import com.wally.demo.timsdk.widgets.MainDrawMenu
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    mainPageDrawerViewState: MainPageDrawerViewState,
    conversationPageViewState: ConversationPageViewState,
    friendshipPageViewState: FriendshipPageViewState,
    personProfilePageViewState: PersonProfilePageViewState,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    //选中的tab状态
    var selectedTab by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val bottomTabs = listOf(
        BottomTab("聊天", Icons.Default.Home),
        BottomTab("联系人", Icons.Default.Person),
        BottomTab("个人信息", Icons.Default.Contacts),
    )
    val unReadTotalNum by ComposeChat.conversationProvider.totalUnReadMsgCountFlow.collectAsState(initial = 0)
//    var unReadTotalNum by remember() { ComposeChat.conversationProvider.totalUnReadMsgCountFlow.collectAsState(0)}
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MainDrawMenu(mainPageDrawerViewState)
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    bottomTabs.fastForEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = index == selectedTab,
                            onClick = { selectedTab = index },
                            icon = {
                                BadgedBox(badge = {
                                    if (unReadTotalNum > 0 && index == 0) {
                                        Text(
                                            text = if (unReadTotalNum > 99) "99+" else unReadTotalNum.toString(),
                                            modifier = Modifier
                                                .size(20.dp)
                                                .background(color = Color.Red, shape = CircleShape)
                                                .wrapContentSize(align = Alignment.Center),
                                            color = Color.White,
                                            style = TextStyle(
                                                fontSize = 12.sp,
                                                platformStyle = PlatformTextStyle(
                                                    includeFontPadding = false
                                                )
                                            )
                                        )
                                    }

                                }) {
                                    Icon(imageVector = tab.icon, contentDescription = "")
                                }
                            },
                            label = { Text(tab.name) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> {
                        ConversationScreen(conversationPageViewState)
                    }
                    1 -> {
                        FriendShipScreen(friendshipPageViewState)
                    }
                    2 -> {
                        //个人信息
                        PersonProfileScreen(personProfilePageViewState)
                    }
                }
            }


        }
    }
}

data class BottomTab(
    val name: String,
    var icon: ImageVector,
)

