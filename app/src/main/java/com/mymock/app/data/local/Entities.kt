package com.mymock.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mymock.app.domain.model.MockHistoryItem
import com.mymock.app.domain.model.SavedLocation

@Entity(
    tableName = "saved_locations",
    indices = [
        Index(value = ["isPinned", "pinOrder", "updatedAt"]),
        Index(value = ["name"])
    ]
)
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val address: String? = null,
    val latitude: Double,
    val longitude: Double,
    val isPinned: Boolean = true,
    val pinOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): SavedLocation = SavedLocation(
        id = id,
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
        isPinned = isPinned,
        pinOrder = pinOrder,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(item: SavedLocation): SavedLocationEntity = SavedLocationEntity(
            id = item.id,
            name = item.name,
            address = item.address,
            latitude = item.latitude,
            longitude = item.longitude,
            isPinned = item.isPinned,
            pinOrder = item.pinOrder,
            createdAt = item.createdAt,
            updatedAt = item.updatedAt
        )
    }
}

@Entity(
    tableName = "mock_history",
    foreignKeys = [
        ForeignKey(
            entity = SavedLocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["savedLocationId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["usedAt"]),
        Index(value = ["savedLocationId"])
    ]
)
data class MockHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val address: String? = null,
    val latitude: Double,
    val longitude: Double,
    val usedAt: Long = System.currentTimeMillis(),
    val savedLocationId: Long? = null
) {
    fun toDomain(): MockHistoryItem = MockHistoryItem(
        id = id,
        label = label,
        address = address,
        latitude = latitude,
        longitude = longitude,
        usedAt = usedAt,
        savedLocationId = savedLocationId
    )
}
