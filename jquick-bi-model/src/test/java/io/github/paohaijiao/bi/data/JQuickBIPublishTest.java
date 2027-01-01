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
package io.github.paohaijiao.bi.data;

import io.github.paohaijiao.bi.core.canvas.JQuickPublishStatus;
import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;
import io.github.paohaijiao.bi.data.canvas.JQuickBICanvas;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 发布状态、版本冲突与回滚测试。
 */
class JQuickBIPublishTest {

    @Test
    void publishArchiveAndRollbackRestoreSnapshot() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.addElement(JQuickBITestSupport.element("a", 10, 20, 50, 50));

        canvas.publish(1000L);
        long publishedVersion = canvas.getVersion();
        assertEquals(JQuickPublishStatus.PUBLISHED, canvas.getPublishStatus());
        assertEquals(1000L, canvas.getPublishedAt());

        canvas.moveElement("a", 200, 300);
        canvas.archive();
        assertEquals(JQuickPublishStatus.ARCHIVED, canvas.getPublishStatus());
        assertEquals(200, canvas.getElement("a").getX());

        canvas.rollbackTo(publishedVersion);
        assertEquals(JQuickPublishStatus.PUBLISHED, canvas.getPublishStatus());
        assertEquals(10, canvas.getElement("a").getX());
        assertEquals(20, canvas.getElement("a").getY());
        assertTrue(canvas.getVersion() > publishedVersion);
    }

    @Test
    void rollbackToMissingVersionIsRejected() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        canvas.publish(1000L);

        assertEquals(JQuickErrorCode.CANVAS_NOT_FOUND,
                assertThrows(JQuickBIException.class,
                        () -> canvas.rollbackTo(999L)).getErrorCode());
    }

    @Test
    void invalidPublishTimeIsRejected() {
        JQuickBICanvas canvas = JQuickBITestSupport.canvas();
        assertEquals(JQuickErrorCode.PARAM_INVALID,
                assertThrows(JQuickBIException.class,
                        () -> canvas.publish(0L)).getErrorCode());
    }
}
