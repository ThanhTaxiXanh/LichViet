package com.lichviet.calendar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Creates a ViewModel from the app container without code generation. */
class AppViewModelFactory(private val creator: () -> ViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
