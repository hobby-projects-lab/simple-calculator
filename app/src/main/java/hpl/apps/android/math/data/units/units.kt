package hpl.apps.android.math.data.units

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Square
import androidx.compose.material.icons.filled.Thermostat
import com.composables.icons.bootstrap.Bootstrap
import com.composables.icons.bootstrap.outline.Soundwave
import com.composables.icons.fontawesome.FontAwesome
import com.composables.icons.fontawesome.solid.Cubes
import com.composables.icons.fontawesome.solid.Hammer
import com.composables.icons.materialicons.MaterialIcons
import com.composables.icons.materialicons.rounded.Grain
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Nest_sunblock
import com.composables.icons.tabler.Tabler
import com.composables.icons.tabler.outline.Angle
import com.composables.icons.tabler.outline.Crane
import com.composables.icons.tabler.outline.Ruler2
import hpl.apps.android.math.R
import hpl.apps.android.math.utils.Dimension

val dimensions = listOf(
    Dimension(R.string.length, Tabler.Outline.Ruler2, Length.entries.associateBy { it.id }, Pair(Length.BASE, Length.BASE2)),
    Dimension(R.string.time, Icons.Default.AccessTime, Time.entries.associateBy { it.id }, Pair(Time.BASE, Time.BASE2)),
    Dimension(R.string.speed, Icons.Default.Speed, Speed.entries.associateBy { it.id }, Pair(Speed.BASE, Speed.BASE2)),
    Dimension(R.string.acceleration, Icons.Default.RocketLaunch, Acceleration.entries.associateBy { it.id }, Pair(Acceleration.BASE, Acceleration.BASE2)),
    Dimension(R.string.mass, Icons.Filled.Scale, Mass.entries.associateBy { it.id }, Pair(Mass.BASE, Mass.BASE2)),
    Dimension(R.string.area, Icons.Filled.Square, Area.entries.associateBy { it.id }, Pair(Area.BASE, Area.BASE2)),
    Dimension(R.string.volume, FontAwesome.Solid.Cubes, Volume.entries.associateBy { it.id }, Pair(Volume.BASE, Volume.BASE2)),
    Dimension(R.string.density, MaterialIcons.Rounded.Grain, Density.entries.associateBy { it.id }, Pair(Density.BASE, Density.BASE2)),
    Dimension(R.string.temperature, Icons.Filled.Thermostat, Temperature.entries.associateBy { it.id }, Pair(Temperature.BASE, Temperature.BASE2)),
    Dimension(R.string.force, FontAwesome.Solid.Hammer, Force.entries.associateBy { it.id }, Pair(Force.BASE, Force.BASE2)),
    Dimension(R.string.energy, Icons.Default.ElectricBolt, Energy.entries.associateBy { it.id }, Pair(Energy.BASE, Energy.BASE2)),
    Dimension(R.string.work, Tabler.Outline.Crane, Work.entries.associateBy { it.id }, Pair(Work.BASE, Work.BASE2)),
    Dimension(R.string.power, Icons.Default.Lightbulb, Power.entries.associateBy { it.id }, Pair(Power.BASE, Power.BASE2)),
    Dimension(R.string.illuminance, MaterialSymbols.Outlined.Nest_sunblock, Illuminance.entries.associateBy { it.id }, Pair(Illuminance.BASE, Illuminance.BASE2)),
    Dimension(R.string.pressure, Icons.Default.Compress, Pressure.entries.associateBy { it.id }, Pair(Pressure.BASE, Pressure.BASE2)),
    Dimension(R.string.angle, Tabler.Outline.Angle, Angle.entries.associateBy { it.id }, Pair(Angle.BASE, Angle.BASE2)),
    Dimension(R.string.frequency, Bootstrap.Outline.Soundwave, Frequency.entries.associateBy { it.id }, Pair(Frequency.BASE, Frequency.BASE2)),
    Dimension(R.string.storage, Icons.Default.SdStorage, Storage.entries.associateBy { it.id }, Pair(Storage.BASE, Storage.BASE2))
).associateBy { it.id }
