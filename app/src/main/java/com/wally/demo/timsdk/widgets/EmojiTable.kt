package com.wally.demo.timsdk.widgets

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wally.demo.timsdk.MyApp

@Composable
fun EmojiTable(
    modifier: Modifier
) {
    LazyVerticalGrid(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = 10.dp, alignment = Alignment.Top),
        columns = GridCells.Fixed(7),
        contentPadding = PaddingValues(6.dp)
    ) {

        items(items = emojis, key = { emoji -> emoji }) { emoji ->
            EmojiItem(emoji, { emoji ->
                Toast.makeText(MyApp.instance, "点击了 :${emoji}", Toast.LENGTH_SHORT).show()
            })
        }
    }
}

@Composable
fun EmojiItem(item: String, onClick: (String) -> Unit) {
    Text(
        text = item,
        fontSize = 22.sp,
        lineHeight = 22.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clickable(
                onClick = { onClick(item) },
            )
    )

}

private val emojis = listOf(
    "🙂", // 微笑
    "😊", // 愉快
    "😁", // 呲牙
    "😄", // 喜悦
    "🤭", // 偷笑
    "🤩", // 憨笑
    "😍", // 色
    "😎", // 得意
    "😜", // 调皮
    "😂", // 破涕为笑
    "🤤", // 流口水
    "😳", // 发呆
    "😔", // 闭嘴
    "🙁", // 难过
    "😭", // 流泪
    "😅", // 尴尬
    "😓", // 流汗
    "😰", // 惊恐
    "🤢", // 吐
    "😱", // 抓狂
    "😤", // 气愤
    "🙄", // 白眼
    "😏", // 冷笑
    "😫", // 疲惫
    "😡", // 发怒
    "😠", // 生气
    "😈", // 微笑的恶魔
    "👿", // 愤怒的恶魔
    "👹", // 鬼
    "👺", // 天狗
    "🤡", // 小丑
    "💀", // 骷髅头
    "👽", // 外星人
    "👻", // 幽灵
    "👾", // 怪物
    "🤖", // 机器人
    "🎉", // 庆祝
    "💣", // 炸弹
    "💩", // 便便
    "❤️", // 爱心
    "💔", // 心碎
    "🎂", // 蛋糕
)
@Preview
@Composable
fun previewEmoji(){
//    EmojiTable()
}