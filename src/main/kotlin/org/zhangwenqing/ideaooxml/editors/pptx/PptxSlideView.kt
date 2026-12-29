/*
 * Copyright (c) 2025, Zhang Wenqing.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.zhangwenqing.ideaooxml.editors.pptx

import java.awt.BorderLayout
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.geom.AffineTransform
import javax.swing.JPanel

class PptxSlideView(private val model: PptxModel) : JPanel(BorderLayout()) {

    init {
        background = Color.DARK_GRAY
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2d = g as Graphics2D

        val slide = model.getSlide(model.currentSlideIndex)
        if (slide != null) {
            val slideSize = model.getSlidePageSize()!!
            val slideWidth = slideSize.width.toDouble()
            val slideHeight = slideSize.height.toDouble()

            if (slideWidth > 0 && slideHeight > 0) {
                // Calculate scale to fit the slide in the view
                val scaleX = width / slideWidth
                val scaleY = height / slideHeight
                val scale = Math.min(scaleX, scaleY)

                // Calculate offsets to center the slide
                val offsetX = (width - slideWidth * scale) / 2.0
                val offsetY = (height - slideHeight * scale) / 2.0

                // Create transform
                val at = AffineTransform()
                at.rotate(Math.PI, width.toDouble() / 2, height.toDouble() / 2)
                at.translate(offsetX, offsetY)
                at.scale(scale, scale)

                // Draw background
                g2d.color = Color.WHITE
                g2d.fillRect(0, 0, slideWidth.toInt(), slideHeight.toInt())

                // Apply transform and render slide content
                val transformedG2d = g2d.create() as Graphics2D
                transformedG2d.transform(at)

                SlideRenderer.render(transformedG2d, slide)

                transformedG2d.dispose()
            } else {
                g2d.color = Color.WHITE
                g2d.drawString("Invalid slide size.", 20, 20)
            }
        } else {
            g2d.color = Color.WHITE
            g2d.drawString("No slide selected or failed to load.", 20, 20)
        }
    }
}
