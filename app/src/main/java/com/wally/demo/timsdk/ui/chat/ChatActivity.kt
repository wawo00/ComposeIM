package com.wally.demo.timsdk.ui.chat

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.core.content.IntentCompat
import com.wally.demo.timsdk.base.BaseActivity
import com.wally.demo.timsdk.base.models.Chat
import com.wally.demo.timsdk.ui.chat.logic.ChatViewModel

class ChatActivity : BaseActivity() {

    companion object{
        private val TAG="ChatActivity"
        private const val KEY_CHAT = "keyChat"
        fun navTo(context: Context,chat: Chat){
            val intent = Intent(context, ChatActivity::class.java).apply {
                putExtra(KEY_CHAT, chat)
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (context !is Activity){
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatScreen(chatPageViewState =vm.chatPageViewState,vm.bottomBarViewState,vm.loadMessageViewState )

        }
    }

    private val mChat:Chat? by lazy {
        IntentCompat.getParcelableExtra(intent,KEY_CHAT,Chat::class.java)
    }

    private val vm by viewModelsInstance {
        ChatViewModel(chat = requireNotNull(mChat))
    }

}