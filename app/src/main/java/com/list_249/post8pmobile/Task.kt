package com.list_249.post8pmobile

data class Task(
    var id: String? = null,
    var title: String = "",
    var description: String = "",
    var deadline: String = "",
    var isCompleted: Boolean = false
)