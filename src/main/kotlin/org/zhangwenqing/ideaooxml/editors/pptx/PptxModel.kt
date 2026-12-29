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

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import org.apache.poi.xslf.usermodel.XMLSlideShow
import org.apache.poi.xslf.usermodel.XSLFSlide
import java.io.IOException

class PptxModel(
    private val project: Project,
    private val file: VirtualFile
) {

    private var slideShow: XMLSlideShow? = null
    private var _slides: List<XSLFSlide> = emptyList()
    val slides: List<XSLFSlide> get() = _slides

    var currentSlideIndex: Int = 0
        set(value) {
            field = value.coerceIn(0, if (_slides.isEmpty()) 0 else _slides.size - 1)
        }

    var errorMessage: String? = null
        private set

    fun load() {
        try {
            file.inputStream.use { inputStream ->
                slideShow = XMLSlideShow(inputStream)
                _slides = slideShow?.slides ?: emptyList()
                errorMessage = null
            }
        } catch (e: IOException) {
            errorMessage = "Failed to read file: ${e.message}"
            e.printStackTrace()
        } catch (e: Exception) {
            errorMessage = "Error loading PowerPoint file: ${e.message}"
            e.printStackTrace()
        }
    }

    fun getSlide(index: Int): XSLFSlide? = _slides.getOrNull(index)

    fun getSlidePageSize(): java.awt.Dimension? = slideShow?.pageSize

    fun getFileName(): String = file.name

    fun dispose() {
        try {
            slideShow?.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        slideShow = null
        _slides = emptyList()
    }
}
