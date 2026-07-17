package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.wally.demo.timsdk.ui.main.logic.MainPageDrawerViewState

/**
 * @author Wally(25054984)
 * @since 2026/7/3
 * @email wanlei@haier.com
 * @desciption 用于实现主页左侧的抽屉选项
 */
@Composable
fun MainDrawMenu(
    viewState: MainPageDrawerViewState,
) {
    ModalDrawerSheet(
        modifier = Modifier
            .width(IntrinsicSize.Min) // 尝试根据内容最小宽度适配
            .padding(end = 50.dp)
    ) {

        Column(modifier = Modifier
            .padding(16.dp)
            .clickable(onClick = { viewState.onPersonInfoClick() })) {
            AsyncImage(
                model = viewState.personProfile.avatarUrl,
                contentDescription = viewState.personProfile.showName,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(8.dp))
            //昵称
            Text(
                text = viewState.personProfile.nickname,
                style = MaterialTheme.typography.titleMedium
            )
            //签名
            Text(
                color = Color.Gray,
                text = viewState.personProfile.signature,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 12.sp,
            )
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(8.dp))

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "设置") },
            label = { Text(viewState.appTheme.themeName) },
            selected = false,
            onClick = viewState.changeTheme,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        NavigationDrawerItem(
            icon = { Icon(Icons.Default.ExitToApp, contentDescription = "退出登录") },
            label = { Text("退出登录") },
            selected = false,
            onClick = viewState.onLogout,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}