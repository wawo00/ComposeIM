package com.wally.demo.timsdk.ui.main.logic

import com.wally.demo.timsdk.base.models.PersonProfile
import com.wally.demo.timsdk.ui.theme.AppThemeMode

data class MainPageDrawerViewState(
    var appTheme:AppThemeMode,
    var personProfile: PersonProfile,
    var onPersonInfoClick:()-> Unit,
    var onLogout:()->Unit,
    var changeTheme:()-> Unit
)