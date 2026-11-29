package com.example.data.model

data class UserProfile(
  val name: String = "",
  val phone: String = "",
  val email: String = "",
  val profilePicUrl: String? = null,
  val deliveryAddress: String = "Select delivery location",
  val dronePad: String = "Rooftop Drone Landing Pad",
  val addressType: String = "Home",
  val residentName: String = "",
  val isGoogleLinked: Boolean = false,
  val googleAccounts: List<GoogleAccountInfo> = emptyList(),
  val savedAddresses: List<String> = emptyList(),
  val gpsLatitude: Double? = null,
  val gpsLongitude: Double? = null
)

data class GoogleAccountInfo(
  val email: String,
  val displayName: String,
  val avatarUrl: String,
  val isPrimary: Boolean = false
)
