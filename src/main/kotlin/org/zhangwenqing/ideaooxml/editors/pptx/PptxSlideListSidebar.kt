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
import java.awt.Component
import java.awt.Dimension
import java.awt.Image
import java.awt.event.KeyEvent
import javax.swing.*
import kotlin.concurrent.thread

class PptxSlideListSidebar(
    private val model: PptxModel,
    private val onSlideSelected: (Int) -> Unit
) : JPanel(BorderLayout()) {

    private val listModel = DefaultListModel<Int>()
    private val list = JList(listModel).apply {
        cellRenderer = SlideListCellRenderer()
        selectionMode = ListSelectionModel.SINGLE_SELECTION
        addListSelectionListener { e ->
            if (!e.valueIsAdjusting) {
                val index = selectedIndex
                if (index != -1) {
                    onSlideSelected(index)
                }
            }
        }
    }

    init {
        add(JScrollPane(list), BorderLayout.CENTER)
        updateList()
    }

    fun updateList() {
        listModel.clear()
        for (i in model.slides.indices) {
            listModel.addElement(i)
        }
        if (model.slides.isNotEmpty()) {
            list.selectedIndex = model.currentSlideIndex
        }

        // Trigger thumbnail generation in background
        generateAllThumbnails()
    }

    private fun generateAllThumbnails() {
        thread(start = true) {
            for (i in model.slides.indices) {
                val slide = model.getSlide(i) ?: continue
                if (SlideThumbnailCache.getThumbnail(i, model.getFileName(), 100, 75) == null) {
                    val thumb = SlideThumbnailCache.generateThumbnail(slide, 100, 75)
                    SlideThumbnailCache.putThumbnail(i, model.getFileName(), thumb)
                    // Request repaint on EDT
                    SwingUtilities.invokeLater {
                        list.repaint()
                    }
                }
            }
        }
    }

    private inner class SlideListCellRenderer : ListCellRenderer<Int> {
        override fun getListCellRendererComponent(
            list: JList<out Int>,
            value: Int,
            index: Int,
            isSelected: Boolean,
            cellHasFocus: Boolean
        ): Component {
            val panel = JPanel()
            panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)
            panel.border = BorderFactory.createEmptyBorder(5, 5, 5, 5)
            panel.isOpaque = isSelected
            panel.background = if (isSelected) list.selectionBackground else list.background
            panel.foreground = if (isSelected) list.selectionForeground else list.foreground

            val slide = model.getSlide(value)
            if (slide != null) {
                val thumb = SlideThumbnailCache.getThumbnail(value, model.getFileName(), 100, 75)
                if (thumb != null) {
                    val iconLabel = JLabel(ImageIcon(thumb))
                    iconLabel.alignmentX = Component.CENTER_ALIGNMENT
                    panel.add(iconLabel)
                } else {
                    val loadingLabel = JLabel("Loading...")
                    loadingLabel.alignmentX = Component.CENTER_ALIGNMENT
                    panel.add(loadingLabel)
                }

                val textLabel = JLabel("Slide ${value + 1}")
                textLabel.alignmentX = Component.CENTER_ALIGNMENT
                panel.add(textLabel)
            } else {
                panel.add(JLabel("Error"))
            }

            return panel
        }
    }
}
