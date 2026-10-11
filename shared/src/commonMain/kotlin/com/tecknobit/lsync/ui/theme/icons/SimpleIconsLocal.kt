package com.tecknobit.lsync.ui.theme.icons

/*
# CC0 1.0 Universal

## Statement of Purpose

The laws of most jurisdictions throughout the world automatically confer exclusive Copyright and Related Rights (defined below) upon the creator and subsequent owner(s) (each and all, an “owner”) of an original work of authorship and/or a database (each, a “Work”).

Certain owners wish to permanently relinquish those rights to a Work for the purpose of contributing to a commons of creative, cultural and scientific works (“Commons”) that the public can reliably and without fear of later claims of infringement build upon, modify, incorporate in other works, reuse and redistribute as freely as possible in any form whatsoever and for any purposes, including without limitation commercial purposes. These owners may contribute to the Commons to promote the ideal of a free culture and the further production of creative, cultural and scientific works, or to gain reputation or greater distribution for their Work in part through the use and efforts of others.

For these and/or other purposes and motivations, and without any expectation of additional consideration or compensation, the person associating CC0 with a Work (the “Affirmer”), to the extent that he or she is an owner of Copyright and Related Rights in the Work, voluntarily elects to apply CC0 to the Work and publicly distribute the Work under its terms, with knowledge of his or her Copyright and Related Rights in the Work and the meaning and intended legal effect of CC0 on those rights.

1. Copyright and Related Rights. A Work made available under CC0 may be protected by copyright and related or neighboring rights (“Copyright and Related Rights”). Copyright and Related Rights include, but are not limited to, the following:
    1. the right to reproduce, adapt, distribute, perform, display, communicate, and translate a Work;
    2. moral rights retained by the original author(s) and/or performer(s);
    3. publicity and privacy rights pertaining to a person’s image or likeness depicted in a Work;
    4. rights protecting against unfair competition in regards to a Work, subject to the limitations in paragraph 4(i), below;
    5. rights protecting the extraction, dissemination, use and reuse of data in a Work;
    6. database rights (such as those arising under Directive 96/9/EC of the European Parliament and of the Council of 11 March 1996 on the legal protection of databases, and under any national implementation thereof, including any amended or successor version of such directive); and
    7. other similar, equivalent or corresponding rights throughout the world based on applicable law or treaty, and any national implementations thereof.

2. Waiver. To the greatest extent permitted by, but not in contravention of, applicable law, Affirmer hereby overtly, fully, permanently, irrevocably and unconditionally waives, abandons, and surrenders all of Affirmer’s Copyright and Related Rights and associated claims and causes of action, whether now known or unknown (including existing as well as future claims and causes of action), in the Work (i) in all territories worldwide, (ii) for the maximum duration provided by applicable law or treaty (including future time extensions), (iii) in any current or future medium and for any number of copies, and (iv) for any purpose whatsoever, including without limitation commercial, advertising or promotional purposes (the “Waiver”). Affirmer makes the Waiver for the benefit of each member of the public at large and to the detriment of Affirmer’s heirs and successors, fully intending that such Waiver shall not be subject to revocation, rescission, cancellation, termination, or any other legal or equitable action to disrupt the quiet enjoyment of the Work by the public as contemplated by Affirmer’s express Statement of Purpose.

3. Public License Fallback. Should any part of the Waiver for any reason be judged legally invalid or ineffective under applicable law, then the Waiver shall be preserved to the maximum extent permitted taking into account Affirmer’s express Statement of Purpose. In addition, to the extent the Waiver is so judged Affirmer hereby grants to each affected person a royalty-free, non transferable, non sublicensable, non exclusive, irrevocable and unconditional license to exercise Affirmer’s Copyright and Related Rights in the Work (i) in all territories worldwide, (ii) for the maximum duration provided by applicable law or treaty (including future time extensions), (iii) in any current or future medium and for any number of copies, and (iv) for any purpose whatsoever, including without limitation commercial, advertising or promotional purposes (the “License”). The License shall be deemed effective as of the date CC0 was applied by Affirmer to the Work. Should any part of the License for any reason be judged legally invalid or ineffective under applicable law, such partial invalidity or ineffectiveness shall not invalidate the remainder of the License, and in such case Affirmer hereby affirms that he or she will not (i) exercise any of his or her remaining Copyright and Related Rights in the Work or (ii) assert any associated claims and causes of action with respect to the Work, in either case contrary to Affirmer’s express Statement of Purpose.

4. Limitations and Disclaimers.
    1. No trademark or patent rights held by Affirmer are waived, abandoned, surrendered, licensed or otherwise affected by this document.
    2. Affirmer offers the Work as-is and makes no representations or warranties of any kind concerning the Work, express, implied, statutory or otherwise, including without limitation warranties of title, merchantability, fitness for a particular purpose, non infringement, or the absence of latent or other defects, accuracy, or the present or absence of errors, whether or not discoverable, all to the greatest extent permissible under applicable law.
    3. Affirmer disclaims responsibility for clearing rights of other persons that may apply to the Work or any use thereof, including without limitation any person’s Copyright and Related Rights in the Work. Further, Affirmer disclaims responsibility for obtaining any necessary consents, permissions or other rights required for any use of the Work.
    4. Affirmer understands and acknowledges that Creative Commons is not a party to this document and has no duty or obligation with respect to this CC0 or use of the Work.

For more information, please see <https://creativecommons.org/publicdomain/zero/1.0>.
*/
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * `SimpleIconsLocal` the cached vector icon used to represent internal synchronization
 *
 * @since 1.0.0
 */
val SimpleIconsLocal: ImageVector
    get() {
        if (_SimpleIconsLocal != null) return _SimpleIconsLocal!!

        _SimpleIconsLocal = ImageVector.Builder(
            name = "local",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(4.49f, 11.97f)
                lineToRelative(6.682f, -6.681f)
                arcToRelative(0.638f, 0.638f, 0f, false, false, 0.204f, -0.476f)
                verticalLineTo(0.838f)
                arcToRelative(0.7f, 0.7f, 0f, false, false, -0.42f, -0.624f)
                arcToRelative(0.68f, 0.68f, 0f, false, false, -0.736f, 0.148f)
                lineTo(1.4f, 9.193f)
                curveToRelative(-0.94f, 0.94f, -1.388f, 1.85f, -1.4f, 2.805f)
                reflectiveCurveToRelative(0.434f, 1.85f, 1.36f, 2.774f)
                lineToRelative(8.858f, 8.86f)
                arcToRelative(0.638f, 0.638f, 0f, false, false, 0.476f, 0.203f)
                arcToRelative(0.39f, 0.39f, 0f, false, false, 0.26f, -0.082f)
                arcToRelative(0.68f, 0.68f, 0f, false, false, 0.42f, -0.626f)
                verticalLineToRelative(-4f)
                arcToRelative(0.692f, 0.692f, 0f, false, false, -0.204f, -0.476f)
                lineTo(4.489f, 11.97f)
                horizontalLineToRelative(0.002f)
                close()
                moveToRelative(-2.64f, 1.32f)
                curveToRelative(-0.34f, -0.45f, -0.502f, -0.872f, -0.502f, -1.28f)
                curveToRelative(0.012f, -0.57f, 0.34f, -1.182f, 1.007f, -1.85f)
                lineToRelative(7.66f, -7.662f)
                verticalLineToRelative(2.057f)
                lineToRelative(-7.06f, 7.06f)
                arcTo(4.355f, 4.355f, 0f, false, false, 1.85f, 13.29f)
                close()
                moveToRelative(8.166f, 8.205f)
                lineToRelative(-6.451f, -6.45f)
                arcToRelative(0.748f, 0.748f, 0f, false, false, -0.094f, -0.12f)
                curveToRelative(-0.204f, -0.207f, -0.816f, -0.819f, 0.094f, -1.961f)
                lineToRelative(6.45f, 6.449f)
                verticalLineToRelative(2.082f)
                close()
                moveTo(13.782f, 0.376f)
                arcToRelative(0.668f, 0.668f, 0f, false, false, -0.734f, -0.15f)
                arcToRelative(0.68f, 0.68f, 0f, false, false, -0.422f, 0.626f)
                verticalLineToRelative(4.015f)
                curveToRelative(0.004f, 0.18f, 0.076f, 0.35f, 0.204f, 0.476f)
                lineToRelative(6.681f, 6.68f)
                lineToRelative(-6.681f, 6.682f)
                arcToRelative(0.638f, 0.638f, 0f, false, false, -0.204f, 0.476f)
                verticalLineToRelative(3.96f)
                arcToRelative(0.682f, 0.682f, 0f, false, false, 1.156f, 0.49f)
                lineToRelative(8.817f, -8.817f)
                curveToRelative(0.94f, -0.94f, 1.389f, -1.85f, 1.4f, -2.804f)
                curveToRelative(0.017f, -0.952f, -0.433f, -1.85f, -1.36f, -2.775f)
                lineTo(13.782f, 0.376f)
                close()
                moveToRelative(0.204f, 4.205f)
                verticalLineTo(2.5f)
                lineToRelative(6.451f, 6.448f)
                curveToRelative(0.026f, 0.044f, 0.06f, 0.084f, 0.094f, 0.122f)
                curveToRelative(0.204f, 0.204f, 0.816f, 0.817f, -0.094f, 1.96f)
                lineToRelative(-6.449f, -6.45f)
                lineToRelative(-0.002f, 0.002f)
                close()
                moveToRelative(7.647f, 9.267f)
                lineToRelative(-7.66f, 7.661f)
                verticalLineToRelative(-2.04f)
                lineToRelative(7.06f, -7.077f)
                arcToRelative(4.451f, 4.451f, 0f, false, false, 1.104f, -1.674f)
                curveToRelative(0.34f, 0.45f, 0.504f, 0.872f, 0.504f, 1.28f)
                curveToRelative(-0.014f, 0.57f, -0.34f, 1.17f, -1.008f, 1.85f)
                close()
                moveToRelative(-4.626f, -1.294f)
                horizontalLineTo(6.9f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.516f, -0.516f)
                verticalLineToRelative(-0.054f)
                curveToRelative(0f, -0.286f, 0.23f, -0.518f, 0.516f, -0.518f)
                horizontalLineToRelative(10.11f)
                arcToRelative(0.52f, 0.52f, 0f, false, true, 0.518f, 0.518f)
                verticalLineToRelative(0.054f)
                arcToRelative(0.526f, 0.526f, 0f, false, true, -0.518f, 0.516f)
                horizontalLineToRelative(-0.004f)
                close()
                moveToRelative(-1.44f, -2.544f)
                verticalLineToRelative(0.056f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.52f, 0.516f)
                horizontalLineTo(8.842f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.518f, -0.516f)
                verticalLineToRelative(-0.056f)
                curveToRelative(0f, -0.285f, 0.232f, -0.517f, 0.518f, -0.517f)
                horizontalLineToRelative(6.205f)
                curveToRelative(0.286f, 0f, 0.516f, 0.232f, 0.516f, 0.517f)
                horizontalLineToRelative(0.002f)
                close()
                moveToRelative(-1.92f, -1.987f)
                verticalLineToRelative(0.054f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.517f, 0.518f)
                horizontalLineToRelative(-2.464f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.516f, -0.518f)
                verticalLineToRelative(-0.054f)
                curveToRelative(0f, -0.286f, 0.232f, -0.516f, 0.516f, -0.516f)
                horizontalLineToRelative(2.464f)
                arcToRelative(0.508f, 0.508f, 0f, false, true, 0.516f, 0.516f)
                close()
                moveToRelative(-0.517f, 7.443f)
                curveToRelative(0.284f, 0f, 0.516f, 0.232f, 0.516f, 0.518f)
                verticalLineToRelative(0.054f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.516f, 0.516f)
                horizontalLineToRelative(-2.464f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.516f, -0.516f)
                verticalLineToRelative(-0.054f)
                curveToRelative(0f, -0.286f, 0.232f, -0.518f, 0.516f, -0.518f)
                horizontalLineToRelative(2.464f)
                close()
                moveToRelative(1.918f, -0.912f)
                horizontalLineTo(8.843f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.518f, -0.516f)
                verticalLineToRelative(-0.054f)
                arcToRelative(0.52f, 0.52f, 0f, false, true, 0.518f, -0.518f)
                horizontalLineToRelative(6.205f)
                curveToRelative(0.286f, 0f, 0.516f, 0.232f, 0.516f, 0.518f)
                verticalLineToRelative(0.054f)
                arcToRelative(0.516f, 0.516f, 0f, false, true, -0.516f, 0.516f)
                close()
            }
        }.build()

        return _SimpleIconsLocal!!
    }

/**
 * `_SimpleIconsLocal` the lazily initialized backing vector for [SimpleIconsLocal]
 *
 * @since 1.0.0
 */
private var _SimpleIconsLocal: ImageVector? = null