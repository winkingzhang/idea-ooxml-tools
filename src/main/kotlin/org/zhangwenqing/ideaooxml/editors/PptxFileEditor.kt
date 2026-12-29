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

package org.zhangwenqing.ideaooxml.editors

import com.intellij.openapi.fileEditor.FileEditor
import com.intellij.openapi.fileEditor.FileEditorState
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VirtualFile
import org.zhangwenqing.ideaooxml.editors.pptx.PptxModel
import org.zhangwenqing.ideaooxml.editors.pptx.PptxSlideListSidebar
import org.zhangwenqing.ideaooxml.editors.pptx.PptxSlideView
import java.beans.PropertyChangeListener
import javax.swing.JComponent
import javax.swing.JSplitPane

class PptxFileEditor(
    private val project: Project,
    private val file: VirtualFile
) : FileEditor {

    private val model = PptxModel(project, file)
    private val slideView = PptxSlideView(model)
    private val sidebar = PptxSlideListSidebar(model) { index ->
        model.currentSlideIndex = index
        slideView.repaint()
    }

    private val panel = JSplitPane(JSplitPane.HORIZONTAL_SPLIT, sidebar, slideView).apply {
        dividerLocation = 150
    }

    init {
        model.load()
        sidebar.updateList()
    }

    override fun isModified(): Boolean = false

    override fun isValid(): Boolean = true

    override fun dispose() {
        model.dispose()
    }

    override fun getComponent(): JComponent = panel

    override fun getName(): String = "PPTX Editor"

    override fun getFile(): VirtualFile = file

    override fun setState(state: FileEditorState) {}

    override fun addPropertyChangeListener(listener: PropertyChangeListener) {}

    override fun removePropertyChangeListener(listener: PropertyChangeListener) {}

    override fun <T : Any> getUserData(key: Key<T>): T? = null

    override fun <T : Any> putUserData(key: Key<T>, value: T?) {}

    override fun getPreferredFocusedComponent(): JComponent? = slideView
}
