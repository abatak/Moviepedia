package com.batakantonio.moviepedia.utils


// User intents/actions
sealed class Response<T>  {
    class Loading<T> : Response<T>()
    data class Success<T>(val data: T) : Response<T>()
    data class Error<T>(val error: Throwable?, val data: T? = null) : Response<T>()
}