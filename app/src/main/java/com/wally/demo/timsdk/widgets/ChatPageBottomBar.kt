package com.wally.demo.timsdk.widgets

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.MutableState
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
import kotlin.reflect.KProperty

@Composable
fun ChatPageBottomBar(chatPageBottomBarViewState: ChatPageBottomBarViewState) {
    val textFieldState = rememberTextFieldState()

    val localFocusManager = LocalFocusManager.current
    val localSoftwareKeyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current

    // 在 composition 里持有 inset 对象，供下面的 snapshotFlow 使用
    val ime = WindowInsets.ime
    val navBars = WindowInsets.navigationBars

    // 当前选中的输入选择器类型。用代理模式：只需要给 currentSelectInputType 赋值，
    // 委托内部会自动同步调用 chatPageBottomBarViewState.onInputSelectChanged(value)。
    // 注意：被代理的可变状态用 remember 记住，而 InputSelectorDelegate 包装本身每次重组重新创建，
    // 这样能始终引用到最新的 chatPageBottomBarViewState，同时又不会丢失状态。
    val selectorState = remember { mutableStateOf(InputSelectorType.None) }
    var currentSelectInputType by InputSelectorDelegate(selectorState) { value ->
        chatPageBottomBarViewState.onInputSelectChanged(value)
    }
    // 输入框是否持有焦点：用它区分"用户要打字"还是"用户要看表情"，避免用不稳定的 rising 猜测
    var textFieldFocused by remember { mutableStateOf(false) }
    // 学习到的键盘真实高度（只增不减），初始给一个兜底值
    var panelHeightDp by remember { mutableStateOf(280.dp) }

    // 实时读取 ime / 导航栏高度（随键盘动画逐帧重组），用于计算底部填充区高度
    val imeHeightDp = with(density) { ime.getBottom(density).toDp() }
    val navBarHeightDp = with(density) { navBars.getBottom(density).toDp() }

    LaunchedEffect(density) {
        snapshotFlow { ime.getBottom(density) }.collect { bottomPx ->
            val dp = with(density) { bottomPx.toDp() }
            // 1) 学习键盘真实高度，让表情面板能和键盘等高
            if (dp > panelHeightDp) {
                panelHeightDp = dp
            }
            // 2) 仅当"焦点在输入框（说明是点输入框唤起键盘）且键盘已完全盖住表情区"时，
            //    才把状态清理为 None。此刻键盘高度 == 表情面板高度，切换无跳变。
            //    点 emoji 的场景因为已经 clearFocus()，focused=false，不会触发这里，从而不与 hide() 打架。
            if (textFieldFocused &&
                currentSelectInputType == InputSelectorType.Emoji &&
                dp > 0.dp && dp >= panelHeightDp
            ) {
                currentSelectInputType = InputSelectorType.None
            }
        }
    }

    BackHandler(enabled = currentSelectInputType != InputSelectorType.None) {
        currentSelectInputType = InputSelectorType.None
    }

    // 底部填充区高度：表情/图片面板模式下取"面板高度与键盘高度的较大值"，
    // 保证键盘↔面板互换过程中高度不塌陷（键盘只是盖上来/滑下去，区域高度恒定）。
    // None 状态下才只用 ime/导航栏高度作为纯占位（没有面板内容，不需要 panelHeightDp）。
    val bottomFillerHeight = if (currentSelectInputType == InputSelectorType.None) {
        maxOf(imeHeightDp, navBarHeightDp)
    } else {
        maxOf(panelHeightDp, imeHeightDp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.LightGray) // 确保底部栏有背景色，不会透出后面的列表
            .padding(vertical = 8.dp, horizontal = 14.dp)
    ) {
        Column(Modifier.fillMaxWidth()) {


            fun onSendCLick(){
                val text = textFieldState.text.toString()
                if(text.isNotBlank()){
                    Toast.makeText(MyApp.instance, "点击了发送", Toast.LENGTH_SHORT).show()
                    chatPageBottomBarViewState.onSendTextMessage(text)
                    textFieldState.clearText()
                }
            }

            TextField(
                Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        // 只记录焦点状态，不在这里改 currentSelectInputType，避免"emoji 瞬间消失→输入框下沉"
                        textFieldFocused = focusState.isFocused
                    },
                textFieldState,
                onClickSend = ::onSendCLick)

            ChatPageBottomBarInputSelector(
                selectInputType = currentSelectInputType,
                onInputSelectorChanged = { selectInputType ->
                    // 切到 emoji/图片面板前先取消焦点、收起键盘
                    localFocusManager.clearFocus()
                    localSoftwareKeyboardController?.hide()
                    // 赋值会由委托自动同步到 chatPageBottomBarViewState.onInputSelectChanged
                    currentSelectInputType = selectInputType
                },
                onSendClick = ::onSendCLick)

            // 底部填充区：None 时就是"跟随键盘/导航栏的空占位"，Emoji 时在里面放表情面板
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomFillerHeight)
            ) {
                if (currentSelectInputType == InputSelectorType.Emoji) {
                    EmojiTable(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = navBarHeightDp) // 表情内容避开系统导航栏
                    )
                } else if (currentSelectInputType == InputSelectorType.Picture) {
                    ImageChosePanel ( modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = navBarHeightDp)){ type ,uri->
                        when(type){
                            0->{
                                chatPageBottomBarViewState.onSendImageMessage(uri!!)
                                // 赋值会由委托自动同步到 onInputSelectChanged
                                currentSelectInputType=InputSelectorType.None
                            }
                            1->{
                                chatPageBottomBarViewState.onSendImageMessage(uri!!)
                                currentSelectInputType=InputSelectorType.None
                            }
                            else->{
                                Toast.makeText(MyApp.instance, "用户取消了选择", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }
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

/**
 * currentSelectInputType 的属性委托：
 * - 读取时返回内部 MutableState 的值（参与 Compose 重组）
 * - 写入时先更新 MutableState，再通过 onChanged 同步到 ViewState
 *
 * 用具名类而不是匿名 object，是因为匿名 object 作为 remember 的返回值时类型会被擦除为 Any，
 * 导致 by 委托找不到 getValue/setValue 方法。
 */
private class InputSelectorDelegate(
    private val state: MutableState<InputSelectorType>,
    private val onChanged: (InputSelectorType) -> Unit,
) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): InputSelectorType {
        return state.value
    }

    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: InputSelectorType) {
        state.value = value
        onChanged(value)
    }
}
