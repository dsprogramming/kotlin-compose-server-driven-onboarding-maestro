package io.routeready.designsystem.artwork

import androidx.annotation.DrawableRes
import io.routeready.designsystem.R

/** Every interface icon the design supplies, drawn on a 24-unit grid and tinted by the component that shows it. */
enum class Icon(
    @param:DrawableRes internal val drawable: Int,
) {
    BACK(R.drawable.ic_back),
    BAG(R.drawable.ic_bag),
    BICYCLE(R.drawable.ic_bicycle),
    CAR(R.drawable.ic_car),
    CHECK(R.drawable.ic_check),
    CITY(R.drawable.ic_city),
    CLOCK(R.drawable.ic_clock),
    DOCUMENT(R.drawable.ic_document),
    HELMET(R.drawable.ic_helmet),
    HOUSE(R.drawable.ic_house),
    MAP(R.drawable.ic_map),
    MIX(R.drawable.ic_mix),
    PHONE(R.drawable.ic_phone),
    PRIVACY(R.drawable.ic_privacy),
    SCOOTER(R.drawable.ic_scooter),
    SLIDERS(R.drawable.ic_sliders),
    VEST(R.drawable.ic_vest),
}
