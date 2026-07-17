package com.wally.demo.timsdk.ui.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.wally.demo.timsdk.base.BaseActivity
import github.leavesczy.compose_chat.utils.AlbumUtils
import kotlinx.coroutines.launch

class PreviewActivity : BaseActivity() {

    companion object{
        val KEY_URLS="KEY_URLS"
        val INIT_POS="INIT_POS"
        fun navTo(context: Context,imgUrls:List<String>,initPosition:Int){
            val intent= Intent(context,PreviewActivity::class.java)
            intent.putExtra(INIT_POS,initPosition)
            // 关键修改：将 List 转为 ArrayList 传递
            intent.putStringArrayListExtra(KEY_URLS, ArrayList(imgUrls))

            if (context  !is Activity){
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }


    val imgList by lazy {
        intent.getStringArrayListExtra(KEY_URLS) ?: arrayListOf<String>()
    }
    val initPos by lazy {
        intent.getIntExtra(INIT_POS, 0)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PreviewImageScreen(imgList, initPos){ imgUrl->
                lifecycleScope.launch {
                    val result = AlbumUtils.insertImageToAlbum(
                        context = applicationContext,
                        imageUri = imgUrl
                    )
                    if (result) {
                        showToast( "保存成功")
                    } else {
                        showToast("保存失败")
                    }
                }
            }
        }
    }

}