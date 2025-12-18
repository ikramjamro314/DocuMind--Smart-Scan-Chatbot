package com.example.documind.data.Mappers

interface Mapper<F,T> {
    // user to map data transfer object into domain data model

    fun map(from: F): T

}

// this extension function will transform your list of F to list of T
fun <F,T> Mapper<F,T>.mapAll(list: List<F>) = list.map { map(it) }