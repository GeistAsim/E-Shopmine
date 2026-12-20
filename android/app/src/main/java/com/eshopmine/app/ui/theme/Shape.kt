package com.eshopmine.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object ShopRadii {
    val Sm = 8.dp
    val Control = 18.dp // matches CSS --radius-md: 1.125rem (buttons & inputs)
    val Card = 16.dp    // matches CSS --radius-lg: 1rem (cards & floating navbar)
    val Modal = 20.dp   // matches CSS --radius-xl: 1.25rem (modals)
    val Sheet = 24.dp   // matches CSS --radius-2xl: 1.5rem (login & form cards)
}

val EShopmineShapes = Shapes(
    extraSmall = RoundedCornerShape(ShopRadii.Sm),
    small = RoundedCornerShape(ShopRadii.Card),
    medium = RoundedCornerShape(ShopRadii.Control),
    large = RoundedCornerShape(ShopRadii.Modal),
    extraLarge = RoundedCornerShape(ShopRadii.Sheet),
)
