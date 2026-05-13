package com.hastakalashop.data

import android.content.Context
import android.content.SharedPreferences

data class ShopProfile(
    val name: String,
    val address: String,
    val phone: String
)

class ShopProfileRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("shop_profile_prefs", Context.MODE_PRIVATE)

    fun getShopProfile(): ShopProfile {
        return ShopProfile(
            name = prefs.getString("shop_name", "HastaKala Shop") ?: "HastaKala Shop",
            address = prefs.getString("shop_address", "") ?: "",
            phone = prefs.getString("shop_phone", "") ?: ""
        )
    }

    fun saveShopProfile(profile: ShopProfile) {
        prefs.edit().apply {
            putString("shop_name", profile.name)
            putString("shop_address", profile.address)
            putString("shop_phone", profile.phone)
            apply()
        }
    }
}
