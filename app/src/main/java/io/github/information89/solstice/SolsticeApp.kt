package io.github.information89.solstice

import android.app.Application
import io.github.information89.solstice.places.OnlineSearch
import io.github.information89.solstice.weather.MeridianSource
import io.github.information89.solstice.weather.PastDays
import io.github.information89.solstice.weather.WeatherSource
import io.github.information89.solstice.weather.pastData

/** Holds the one weather source, so there is one Meridian engine. Instrumented tests swap it for samples. */
open class SolsticeApp : Application() {
    open val weather: WeatherSource by lazy { MeridianSource(this, PastDays(pastData)) }
    /** Kept here so its answers last as long as the process. */
    val placeSearch by lazy { OnlineSearch(weather) }
}
