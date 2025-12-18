package com.example.restapiapp.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.restapiapp.R
import com.example.restapiapp.data.model.RandomUserModel
import com.example.restapiapp.data.network.RetrofitInstance
import com.example.restapiapp.ui.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RandomUserViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application

    private val _userDataFlow = MutableStateFlow<RandomUserModel?>(null)
    val userDataFlow: Flow<RandomUserModel?> = _userDataFlow

    private val _uiStateFlow = MutableStateFlow(UiState())
    val uiStateFlow: Flow<UiState> = _uiStateFlow

    private val _messageFlow = MutableSharedFlow<String>()
    val messageFlow: SharedFlow<String> = _messageFlow

    init {
        getRandomUser()
    }

    fun getRandomUser() {
        viewModelScope.launch {

            setLoadingState(isLoading = true) // устанавливаем начальное состояние

            try {
                val response = RetrofitInstance.searchUserApi.getUserModel()

                if (response.isSuccessful) {
                    val userModel = response.body()
                    _userDataFlow.emit(userModel)
                    _messageFlow.emit(appContext.getString(R.string.message_success))
                } else {
                    _messageFlow.emit(
                        appContext.getString(
                            R.string.message_error_code,
                            response.code().toString()
                        )
                    )
                }
            } catch (e: Exception) {
                _messageFlow.emit(appContext.getString(R.string.message_failure, e.message))
            } finally {
                setLoadingState(isLoading = false) // устанавливаем состояние после запроса
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        _uiStateFlow.update {
            it.copy(
                isButtonUpdateEnabled = !isLoading,
                isProgressIndicatorVisible = isLoading
            )
        }
    }
}