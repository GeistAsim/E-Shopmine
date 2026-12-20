package com.eshopmine.app.model

enum class Role {
    NORMAL,
    ADMIN;

    val isAdmin: Boolean
        get() = this == ADMIN

    companion object {
        fun fromIsAdmin(isAdmin: Boolean): Role = if (isAdmin) ADMIN else NORMAL
    }
}
