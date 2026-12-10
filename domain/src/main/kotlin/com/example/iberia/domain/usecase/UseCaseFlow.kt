package com.example.iberia.domain.usecase

import kotlinx.coroutines.flow.Flow

abstract class UseCaseFlow<in Params, out Result> {
    protected abstract fun run(params: Params): Flow<Result>

    operator fun invoke(params: Params): Flow<Result> = run(params)
}
