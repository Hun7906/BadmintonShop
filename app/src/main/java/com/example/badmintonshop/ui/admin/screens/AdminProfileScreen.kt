package com.example.badmintonshop.ui.admin.screens

import androidx.compose.runtime.Composable
import com.example.badmintonshop.data.model.UserRole
import com.example.badmintonshop.ui.profile.AccountProfileScreen

@Composable
internal fun AdminProfileScreen(onClose: () -> Unit, onOrders: () -> Unit) {
    AccountProfileScreen(expectedRole = UserRole.ADMIN, onClose = onClose, onOrders = onOrders)
}
