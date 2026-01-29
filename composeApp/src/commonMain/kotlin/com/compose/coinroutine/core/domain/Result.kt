package com.compose.coinroutine.core.domain

sealed interface Result<out D, out E : Error> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Failure<out E : Error>(val error: E) : Result<Nothing, E>

    companion object {
        inline fun <D, E : Error> Result<D, E>.onSuccess(action: (D) -> Unit) {
            if (this is Success) {
                action(data)
            }
        }

        inline fun <D, E : Error> Result<D, E>.onFailure(action: (E) -> Unit) {
            if (this is Failure) {
                action(error)
            }
        }

        inline fun <T, E : Error, R> Result<T, E>.map(map: (T) -> R): Result<R, E> {
            return when (this) {
                is Failure -> Failure(error)
                is Success -> Success(map(data))
            }
        }
    }
}

