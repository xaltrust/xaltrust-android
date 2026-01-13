package com.goldsikka.xaltrust.data.remote.model.home.response

data class StatesNameResponse(
    val success: Boolean,
    val data: StateData
)

data class StateData(
    val states: List<StateItem>,
    val message: String
)

data class StateItem(
    val state: String,
    val localitiesCount: Int
)
