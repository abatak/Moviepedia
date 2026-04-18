package com.batakantonio.moviepedia.utils

import android.util.Log
import kotlinx.coroutines.flow.Flow

suspend fun <T> Flow<Response<T>>.collectAndHandle(
    onError: (Throwable?) -> Unit = {error ->
        Log.e("collectAndHandle", "collectAndHandle:${error?.message}")
    },
    onLoading: () -> Unit = {},
    onSuccess: (T) -> Unit
)
{
    collect { response ->
        when(response) {
            is Response.Error -> {
                onError(response.error)
            }
            is Response.Loading -> {
                onLoading()
            }
            is Response.Success -> {
                onSuccess(response.data)
            }
        }
    }
}