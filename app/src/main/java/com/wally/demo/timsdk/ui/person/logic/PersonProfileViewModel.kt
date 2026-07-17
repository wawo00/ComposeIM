package com.wally.demo.timsdk.ui.person.logic

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.wally.demo.timsdk.MyApp
import com.wally.demo.timsdk.base.BaseViewModel
import com.wally.demo.timsdk.base.models.PersonProfile
import com.wally.demo.timsdk.logic.ComposeChat
import com.wally.demo.timsdk.ui.chat.PreviewActivity
import kotlinx.coroutines.launch

open class PersonProfileViewModel : BaseViewModel() {
    var profilePageViewState by mutableStateOf(
        value = PersonProfilePageViewState(
            personProfile = PersonProfile.Empty,
            onClickPreviewImage = ::previewImage
        )
    )
        private set

    init {
        viewModelScope.launch {
            ComposeChat.accountProvider.personProfileFlow.collect { personProfile ->
                profilePageViewState = profilePageViewState.copy(personProfile = personProfile)
            }
        }
    }

    private fun previewImage(imageUrl: String) {
        if (imageUrl.isNotBlank()) {
            PreviewActivity.navTo(context = MyApp.instance,  listOf<String>(imageUrl),0)
        }
    }
}