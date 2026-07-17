package com.wally.demo.timsdk.ui.person.logic

import androidx.compose.runtime.Stable
import com.wally.demo.timsdk.base.models.PersonProfile

@Stable
data class PersonProfilePageViewState(
    val personProfile: PersonProfile,
    val onClickPreviewImage: (imageUrl: String) -> Unit
)