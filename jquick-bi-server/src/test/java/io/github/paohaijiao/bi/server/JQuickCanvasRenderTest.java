/*
 * Copyright (C) 2026 paohaijiao
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package io.github.paohaijiao.bi.server;

import io.github.paohaijiao.bi.core.canvas.JQuickElementType;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvasElement;
import io.github.paohaijiao.bi.server.http.JQuickHttpResponse;
import io.github.paohaijiao.bi.server.ops.JQuickBIMetrics;
import io.github.paohaijiao.bi.server.render.JQuickBIPageAssembler;
import io.github.paohaijiao.bi.server.render.JQuickBISensitiveMasker;
import io.github.paohaijiao.bi.server.service.JQuickCanvasService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JQuickCanvasRenderTest {

    private static final String SOURCE_URL = "https://example.test/jquick-bi";

    private static JQuickBICanvas publishedCanvas() {
        JQuickBICanvas canvas = new JQuickBICanvas("canvas-1", "销售看板", 800, 600);
        canvas.addElement(new JQuickBICanvasElement(
                "text-1", JQuickElementType.TEXT, 10, 20, 100, 30, 0));
        canvas.publish(System.currentTimeMillis());
        return canvas;
    }

    private static JQuickBIPageAssembler newAssembler(JQuickCanvasService service) {
        return new JQuickBIPageAssembler(service, new JQuickBISensitiveMasker(true),
                SOURCE_URL, new JQuickBIMetrics());
    }

    @BeforeEach
    void clearStorage() {
        JQuickBITestStorage.STORE.clear();
        JQuickBITestTranslator.CALLS = 0;
        JQuickBITestTranslator.ENABLED = true;
    }

    @AfterEach
    void disableTestTranslator() {
        JQuickBITestTranslator.ENABLED = false;
    }

    @Test
    void assemblesPublishedCanvasFromSpNodes() {
        JQuickBICanvas canvas = publishedCanvas();
        JQuickCanvasService service = new JQuickCanvasService();
        service.save(canvas, canvas.getVersion());

        JQuickBIPageAssembler assembler = newAssembler(service);
        JQuickHttpResponse response = assembler.assemble(
                "canvas-1", canvas.getVersion(), JQuickBITestSupport.context());

        assertEquals(200, response.getStatus());
        String html = response.bodyAsString();
        assertTrue(html.contains("销售看板"));
        assertTrue(html.contains("data-element=\"text-1\""));
        assertTrue(html.contains(SOURCE_URL));
        assertEquals(1, JQuickBITestTranslator.CALLS);

        JQuickBITestHtmlDocument document = JQuickBITestHtmlDocumentFactory.LAST;
        assertEquals("销售看板", document.getTitle());
        assertEquals(SOURCE_URL, document.getSourceEntry());
        assertEquals(1, document.bodyNodeCount());
    }

    @Test
    void rejectsVersionMismatch() {
        JQuickBICanvas canvas = publishedCanvas();
        JQuickCanvasService service = new JQuickCanvasService();
        service.save(canvas, canvas.getVersion());
        JQuickBIPageAssembler assembler = newAssembler(service);

        assertThrows(JQuickBIException.class,
                () -> assembler.assemble("canvas-1", canvas.getVersion() + 1L,
                        JQuickBITestSupport.context()));
    }

    @Test
    void rejectsUnpublishedCanvas() {
        JQuickBICanvas draft = new JQuickBICanvas("draft-1", "草稿", 800, 600);
        JQuickCanvasService service = new JQuickCanvasService();
        service.save(draft, draft.getVersion());
        JQuickBIPageAssembler assembler = newAssembler(service);

        assertThrows(JQuickBIException.class,
                () -> assembler.assemble("draft-1", draft.getVersion(),
                        JQuickBITestSupport.context()));
    }
}
