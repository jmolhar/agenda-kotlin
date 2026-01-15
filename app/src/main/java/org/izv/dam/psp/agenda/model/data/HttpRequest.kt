package org.izv.dam.psp.agenda.model.data

data class HttpRequest (
    val url: String,
    val response: String = "",
    val timestamp: Long = System.currentTimeMillis()
)