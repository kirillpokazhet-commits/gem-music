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

package org.spotube.spotube.core.ui.theming.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Solid filled transport and favorite vectors on a crisp 24x24 grid for Gem Music.
 *
 * Vector names intentionally match their Lucide role names (`Play`, `Pause`, `Heart`) so
 * [iconRoleByVectorName] keeps the standard icon-pack roles (`play`, `pause`, `heart`).
 */
internal object GemFilledIcons {
    /**
     * Solid rounded Play triangle optically centered inside a 24x24 box (shifted slightly right
     * so its visual center of mass sits dead-center inside circular buttons).
     */
    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(7.5f, 6.2f)
                curveTo(7.5f, 4.95f, 8.85f, 4.18f, 9.93f, 4.82f)
                lineTo(19.15f, 10.62f)
                curveTo(20.18f, 11.25f, 20.18f, 12.75f, 19.15f, 13.38f)
                lineTo(9.93f, 19.18f)
                curveTo(8.85f, 19.82f, 7.5f, 19.05f, 7.5f, 17.8f)
                close()
            }
        }.build()
    }

    /** Solid rounded Pause bars centered symmetrically inside a 24x24 box. */
    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Left bar: x = 6..10.2, y = 4.5..19.5, rx = 1.4
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(7.4f, 4.5f)
                lineTo(8.8f, 4.5f)
                quadTo(10.2f, 4.5f, 10.2f, 5.9f)
                lineTo(10.2f, 18.1f)
                quadTo(10.2f, 19.5f, 8.8f, 19.5f)
                lineTo(7.4f, 19.5f)
                quadTo(6.0f, 19.5f, 6.0f, 18.1f)
                lineTo(6.0f, 5.9f)
                quadTo(6.0f, 4.5f, 7.4f, 4.5f)
                close()
            }
            // Right bar: x = 13.8..18.0, y = 4.5..19.5, rx = 1.4
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(15.2f, 4.5f)
                lineTo(16.6f, 4.5f)
                quadTo(18.0f, 4.5f, 18.0f, 5.9f)
                lineTo(18.0f, 18.1f)
                quadTo(18.0f, 19.5f, 16.6f, 19.5f)
                lineTo(15.2f, 19.5f)
                quadTo(13.8f, 19.5f, 13.8f, 18.1f)
                lineTo(13.8f, 5.9f)
                quadTo(13.8f, 4.5f, 15.2f, 4.5f)
                close()
            }
        }.build()
    }

    /** Solid filled Heart matching Lucide's Heart silhouette for liked/favorited state. */
    val Heart: ImageVector by lazy {
        ImageVector.Builder(
            name = "Heart",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(12f, 20.6f)
                curveTo(11.6f, 20.6f, 11.2f, 20.45f, 10.9f, 20.15f)
                lineTo(4.15f, 13.55f)
                curveTo(2.1f, 11.55f, 2.1f, 8.2f, 4.15f, 6.15f)
                curveTo(6.15f, 4.15f, 9.4f, 4.15f, 11.4f, 6.15f)
                lineTo(12f, 6.75f)
                lineTo(12.6f, 6.15f)
                curveTo(14.6f, 4.15f, 17.85f, 4.15f, 19.85f, 6.15f)
                curveTo(21.9f, 8.2f, 21.9f, 11.55f, 19.85f, 13.55f)
                lineTo(13.1f, 20.15f)
                curveTo(12.8f, 20.45f, 12.4f, 20.6f, 12f, 20.6f)
                close()
            }
        }.build()
    }
}
