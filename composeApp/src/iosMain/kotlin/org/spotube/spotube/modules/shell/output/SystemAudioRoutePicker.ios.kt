/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.modules.shell.output

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.core.ui.theming.isLightAppearance
import platform.AVKit.AVRoutePickerView
import platform.UIKit.*

private fun Color.toUIColor(): UIColor = UIColor.colorWithRed(
    red = red.toDouble(),
    green = green.toDouble(),
    blue = blue.toDouble(),
    alpha = alpha.toDouble()
)

/** Apple's route picker (AirPlay, Bluetooth, the speaker): the only way an iOS app can change the output. */
@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun SystemAudioRoutePicker(contentDescription: String, modifier: Modifier) {
    val iconColor = AppTheme.colors.onSurfaceVariant
    val activeColor = AppTheme.colors.primary
    val light = isLightAppearance()

    UIKitView(
        factory = {
            AVRoutePickerView().apply {
                prioritizesVideoDevices = false
                opaque = false
                backgroundColor = UIColor.clearColor
                tintColor = iconColor.toUIColor()
                activeTintColor = activeColor.toUIColor()
                overrideUserInterfaceStyle = if (light) {
                    UIUserInterfaceStyle.UIUserInterfaceStyleLight
                } else {
                    UIUserInterfaceStyle.UIUserInterfaceStyleDark
                }
            }
        },
        update = { view ->
            view.opaque = false
            view.backgroundColor = UIColor.clearColor
            view.tintColor = iconColor.toUIColor()
            view.activeTintColor = activeColor.toUIColor()
            view.overrideUserInterfaceStyle = if (light) {
                UIUserInterfaceStyle.UIUserInterfaceStyleLight
            } else {
                UIUserInterfaceStyle.UIUserInterfaceStyleDark
            }
        },
        modifier = modifier
            .size(44.dp)
            .semantics { this.contentDescription = contentDescription })
}
