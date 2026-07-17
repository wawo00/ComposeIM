package com.wally.demo.timsdk.ui.chat

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import coil3.compose.AsyncImage


@Composable
fun PreviewImageScreen(imgList: ArrayList<String>, initPos: Int, downloadCLick: (String) -> Unit) {
    val pageState = rememberPagerState(initialPage = initPos) {
        imgList.size
    }
    var context=LocalContext.current
    val requestPermissionLaunch = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            downloadCLick(imgList[pageState.currentPage])
        } else {
            Toast.makeText(context, "没有权限", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold { innerPadding ->
        //内容是个box。下面是horizontalpager，上面有个下载的按钮
        Box(modifier = Modifier.padding(innerPadding)) {
            HorizontalPager(
                state = pageState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                AsyncImage(
                    model = imgList[page],
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            IconButton(
                onClick = {
                    if (requestWriteSDcardPermission(context)){
                        requestPermissionLaunch.launch(input = Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }else{
                        downloadCLick(imgList[pageState.currentPage])
                    }
                },
                modifier = Modifier
                    .align(TopEnd)
                    .padding(innerPadding)
            ) {
                Icon(imageVector = Icons.Default.Download, contentDescription = "Download")
            }
        }
    }

}

// true表示没有权限，需要请求权限，false表示已经有权限了
fun requestWriteSDcardPermission(ctx: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        return false
    }
    return ContextCompat.checkSelfPermission(
        ctx,
        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
    ) != PackageManager.PERMISSION_GRANTED
}

