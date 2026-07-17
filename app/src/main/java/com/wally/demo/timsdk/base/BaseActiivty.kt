package com.wally.demo.timsdk.base

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.wally.demo.timsdk.provider.AppThemeProvider
import com.wally.demo.timsdk.ui.theme.AppThemeMode
import com.wally.demo.timsdk.ui.theme.WallyChatTheme

open class BaseActivity : ComponentActivity() {

    protected inline fun <reified T : ViewModel> viewModelsInstance(crossinline create: () -> T): Lazy<T> {
        return viewModels(factoryProducer = {
            object : ViewModelProvider.NewInstanceFactory() {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return create() as T
                }
            }
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // enableEdgeToEdge() 的退化版本
        WindowCompat.setDecorFitsSystemWindows(window, false)
//        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
    }


    protected  fun setContent( content:@Composable ()-> Unit) {
        setContent(parent = null, content = @androidx.compose.runtime.Composable {
            WallyChatTheme(appThemeMode = AppThemeProvider.appThemeMode) { //表示树的关系，是CompositionLocalProvider中的lambda
                SetSystemBarUi(appThemeMode = AppThemeProvider.appThemeMode)
                content()
            }

        })
    }
    // 空之导航栏的样式
    @Composable
    private fun SetSystemBarUi(appThemeMode: AppThemeMode) {
        val localActivity = LocalActivity.current
        LaunchedEffect(key1 = appThemeMode == AppThemeMode.Dark, key2 = localActivity) {
            val activity = localActivity ?: return@LaunchedEffect
            val systemBarsDarkIcon = when (appThemeMode) {
                AppThemeMode.Light, AppThemeMode.Gray -> true
                AppThemeMode.Dark -> false
            }
            val window = activity.window
            WindowInsetsControllerCompat(window, window.decorView).apply {
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                isAppearanceLightStatusBars = systemBarsDarkIcon
                isAppearanceLightNavigationBars = systemBarsDarkIcon
            }
        }
    }

    protected fun showToast(msg:String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}