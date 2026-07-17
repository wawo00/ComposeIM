package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Topic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wally.demo.timsdk.ui.chat.logic.InputSelectorType

@Composable
fun ChatPageBottomBarInputSelector(
    selectInputType: InputSelectorType,
    onInputSelectorChanged: (inputSelector: InputSelectorType) -> Unit,
    onSendClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        CommonBottomBarSelectBtn(
            isSelect = selectInputType== InputSelectorType.Emoji,
            inputSelectorType = InputSelectorType.Emoji,
            onInputSelectBtnCLick = onInputSelectorChanged
        )
        CommonBottomBarSelectBtn(
            isSelect = selectInputType== InputSelectorType.Picture,
            inputSelectorType = InputSelectorType.Picture,
            onInputSelectBtnCLick = onInputSelectorChanged
        )
        // 2. 核心：弹簧间隙
        // 它会占据中间所有的剩余空间，从而把发送按钮推向最右边
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = {
                onSendClick()
            },
            modifier = Modifier.height(40.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF007AFF),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "发送",
                fontSize = 15.sp
            )
        }

    }
}

@Composable
fun CommonBottomBarSelectBtn( isSelect:Boolean,inputSelectorType: InputSelectorType, onInputSelectBtnCLick: (InputSelectorType) -> Unit) {
    IconButton(onClick = { onInputSelectBtnCLick(inputSelectorType) }) {
        when (inputSelectorType) {
            InputSelectorType.None -> {}
            InputSelectorType.Emoji -> {
                Icon(imageVector = Icons.Default.EmojiEmotions,
                    contentDescription = "",
                    Modifier.size(24.dp),
                    tint =if (isSelect)  Color(color = 0xFF42A5F5) else   Color(color = 0xFF42A5F5).copy(alpha = 0.46f) )
            }

            InputSelectorType.Picture -> {
                Icon(imageVector = Icons.Default.Topic,
                    contentDescription = "",
                    Modifier.size(24.dp),
                    tint =if (isSelect)  Color(color = 0xFF42A5F5) else   Color(color = 0xFF42A5F5).copy(alpha = 0.46f)
                )
            }
        }
    }
}


