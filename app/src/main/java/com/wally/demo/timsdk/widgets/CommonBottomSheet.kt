package com.wally.demo.timsdk.widgets

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommonBottomSheet (
    onDismissRequest:()-> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content : @Composable ColumnScope.()->Unit
){

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState =sheetState,
//        windowInsets = WindowInsets.navigationBars,不知道为什么设置不了，版本原因吧
        content = content
    )
}