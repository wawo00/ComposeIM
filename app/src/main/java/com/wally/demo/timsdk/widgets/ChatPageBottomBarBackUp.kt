package com.wally.demo.timsdk.widgets

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.ui.chat.logic.ChatPageBottomBarViewState
import com.wally.demo.timsdk.ui.chat.logic.InputSelectorType

// 备份罢了
@Composable
fun ChatPageBottomBarBackUp(chatPageBottomBarViewState: ChatPageBottomBarViewState) {
    var textFieldState = rememberTextFieldState()

    val localFocusManager = LocalFocusManager.current

    var currentSelectInputType by remember { mutableStateOf(InputSelectorType.None) }
    val localSoftwareKeyboardController = LocalSoftwareKeyboardController.current

    BackHandler(enabled = currentSelectInputType != InputSelectorType.None) {
        currentSelectInputType = InputSelectorType.None
    }


    // 计算键盘的高度
    val ime= WindowInsets.ime
    val localDensity = LocalDensity.current

    var keyBoardHeightDp by remember{
        mutableStateOf(0.dp)
    }
//
    LaunchedEffect(localDensity) {
        snapshotFlow {
            ime.getBottom(localDensity)
        }.collect { inset->
            val realTimeImeHeightDp= (inset/localDensity.density).dp
            keyBoardHeightDp=maxOf(realTimeImeHeightDp,keyBoardHeightDp)
            if (realTimeImeHeightDp > 0.dp) { // 键盘此时出现
                currentSelectInputType = InputSelectorType.None
                chatPageBottomBarViewState.onInputSelectChanged(InputSelectorType.None)
                localSoftwareKeyboardController?.show()
            }


        }


    }




    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.LightGray) // 确保底部栏有背景色，不会透出后面的列表
//            .navigationBarsPadding() // 适配系统导航栏高度
//            .imePadding()            // 核心：适配键盘高度，键盘弹起时自动撑开
            .padding(vertical = 8.dp, horizontal = 14.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {

            TextField(
                Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            // 当输入框获得焦点（键盘即将弹出）时，重置选择器类型为 None
                            currentSelectInputType = InputSelectorType.None
                        }
                    }, textFieldState, {
                Toast.makeText(MyApp.instance, "点击了发送", Toast.LENGTH_SHORT).show()
                textFieldState.clearText()
            })

            ChatPageBottomBarInputSelector(selectInputType=currentSelectInputType, onInputSelectorChanged = { selectInputType ->
                // 取消键盘，取消焦点
                localFocusManager.clearFocus()
                localSoftwareKeyboardController?.hide()
                chatPageBottomBarViewState.onInputSelectChanged(selectInputType)
                currentSelectInputType = selectInputType
            }, onSendClick = {
                Toast.makeText(MyApp.instance, "点击了发送", Toast.LENGTH_SHORT).show()
            })


            val maxHeight = if (keyBoardHeightDp <= 0.dp) {
                270.dp
            } else {
                keyBoardHeightDp
            }

            when(currentSelectInputType){
                InputSelectorType.None->{KeyboardSpace2(Modifier)}
                InputSelectorType.Emoji->{
                    AnimatedVisibility(
                        visible = currentSelectInputType == InputSelectorType.Emoji,
                        enter = expandVertically(animationSpec = tween(durationMillis = 250)) +
                                fadeIn(animationSpec = tween(durationMillis = 250)),
                        exit = shrinkVertically(animationSpec = tween(durationMillis = 250)) +
                                fadeOut(animationSpec = tween(durationMillis = 250))
                    ) {
                        EmojiTable(modifier = Modifier.height(270.dp))
                    }
                }
                InputSelectorType.Picture->{

                }

            }

        }


    }

}

@Composable
fun KeyboardSpace2(modifier: Modifier) {
    Spacer(
        modifier = modifier
            .windowInsetsPadding(
                insets = WindowInsets.navigationBars
                    .union(insets = WindowInsets.ime)
            )
    )
}

@Composable
private fun TextField(
    modifier: Modifier,
    textFieldState: TextFieldState,
    onClickSend: () -> Unit,
) {
    BasicTextField(
        modifier = modifier.fillMaxWidth(),
        state = textFieldState,
        lineLimits = TextFieldLineLimits.MultiLine(
            minHeightInLines = 1,
            maxHeightInLines = 6
        ),
        inputTransformation = InputTransformation
            .maxLength(maxLength = 1000),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Send
        ),
        onKeyboardAction = {
            onClickSend()
        },
        textStyle = TextStyle(
            fontSize = 18.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None
            ),
            letterSpacing = 1.sp,
            color = Color.Black
        ),
        decorator = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape = RoundedCornerShape(size = 10.dp))
                    .background(color = Color.White)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                contentAlignment = Alignment.TopStart
            ) {
                innerTextField()
            }
        }
    )
}

