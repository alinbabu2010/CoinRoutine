package com.compose.coinroutine.core.data.network

import com.compose.coinroutine.core.domain.DataError
import com.compose.coinroutine.core.domain.Result
import io.ktor.client.call.body
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

suspend inline fun <reified T> safeApiCall(
    crossinline apiCall: suspend () -> HttpResponse
): Result<T, DataError.Remote> {
    return try {
        val response = withContext(Dispatchers.IO) { apiCall() }
        responseToResult(response)
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        when (e) {
            is SocketTimeoutException -> Result.Failure(DataError.Remote.REQUEST_TIMEOUT)
            is UnresolvedAddressException -> Result.Failure(DataError.Remote.NO_INTERNET)
            else -> Result.Failure(DataError.Remote.UNKNOWN)
        }
    }
}

suspend inline fun <reified T> responseToResult(
    response: HttpResponse
): Result<T, DataError.Remote> {
    return when (response.status.value) {
        in 200..299 -> {
            try {
                val data: T = response.body()
                Result.Success(data)
            } catch (e: Exception) {
                when (e) {
                    is SerializationException -> Result.Failure(DataError.Remote.SERIALIZATION)
                    else -> Result.Failure(DataError.Remote.UNKNOWN)
                }
            }
        }

        408 -> Result.Failure(DataError.Remote.REQUEST_TIMEOUT)
        429 -> Result.Failure(DataError.Remote.TOO_MANY_REQUESTS)
        in 500..599 -> Result.Failure(DataError.Remote.SERVER)
        else -> Result.Failure(DataError.Remote.UNKNOWN)
    }
}