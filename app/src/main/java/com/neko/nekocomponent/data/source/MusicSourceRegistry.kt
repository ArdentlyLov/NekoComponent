package com.neko.nekocomponent.data.source

import com.neko.nekocomponent.data.model.MusicSourceId

class MusicSourceRegistry (
    private val sources: Map<MusicSourceId, MusicSource>
){
    operator fun get(id: MusicSourceId): MusicSource =
        sources[id] ?: error("MusicSource 未注册：$id")

    val all: Collection<MusicSource> get() = sources.values

    fun find(id: MusicSourceId): MusicSource? = sources[id]
}