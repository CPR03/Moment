package com.example.itwm104_m005_rosales_moment

sealed interface MomentEvent {
    object SaveMoment: MomentEvent
    data class SetTitle(val title: String): MomentEvent
    data class SetDescription(val description: String): MomentEvent
    data class SetUri(val uri: String): MomentEvent
    data class DeleteMoment(val allMomentsEntity: AllMomentsEntity): MomentEvent
}
