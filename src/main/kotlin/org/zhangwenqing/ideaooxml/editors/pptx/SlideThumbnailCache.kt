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

import org.apache.poi.xslf.usermodel.XSLFSlide
import java.awt.Color
import java.awt.Image
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.util.concurrent.ConcurrentHashMap

object SlideThumbnailCache {
    private val cache = ConcurrentHashMap<String, Image>()

    fun getThumbnail(slideIndex: Int, name: String, width: Int, height: Int): Image? {
        return cache["$slideIndex-$name"]
    }

    fun putThumbnail(slideIndex: Int, name: String, image: Image) {
        cache[name + slideIndex] = image
    }

    fun clear() {
        cache.clear()
    }

    /**
     * Generates a thumbnail for a slide.
     */
    fun generateThumbnail(slide: XSLFSlide, width: Int, height: Int): BufferedImage {
        val thumbnail = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g2d = thumbnail.createGraphics()

        g2d.color = Color.WHITE
        g2d.fillRect(0, 0, width, height)

        // For the thumbnail, we'll use a simplified renderer.
        // We'll use the same SlideRenderer but with a small scale.
        val slideSize = slide.slideShow.pageSize
        val slideWidth = slideSize.width.toDouble()
        val slideHeight = slideSize.height.toDouble()

        val scaleX = width / slideWidth
        val scaleY = height / slideHeight
        val scale = Math.min(scaleX, scaleY)

        val offsetX = (width - slideWidth * scale) / 2.0
        val offsetY = (height - slideHeight * scale) / 2.0

        val at = AffineTransform()
        at.rotate(Math.PI, width.toDouble() / 2, height.toDouble() / 2)
        at.translate(offsetX, offsetY)
        at.scale(scale, scale)

        g2d.transform(at)
        SlideRenderer.render(g2d, slide)
        g2d.dispose()

        return thumbnail
    }
}
