package com.timestampgallery.app.model

data class StampData(
    var date: String = "",
    var time: String = "",
    var locationName: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var altitude: Double = 0.0,
    var speed: Float = 0f,
    var fullName: String = "",
    
    var textSize: Float = 14f,
    var textOpacity: Int = 255,
    var textPosition: Position = Position.BOTTOM_LEFT,
    
    var mapSize: Float = 60f,
    var mapOpacity: Int = 255,
    var mapPosition: Position = Position.TOP_RIGHT,
    
    var compassSize: Float = 50f,
    var compassOpacity: Int = 255,
    var compassPosition: Position = Position.TOP_CENTER,
    
    var logoSize: Float = 40f,
    var logoOpacity: Int = 255,
    var logoPosition: Position = Position.BOTTOM_RIGHT,
    
    var manualMode: Boolean = false
) {
    enum class Position {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT
    }
}
