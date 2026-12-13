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
package io.github.paohaijiao.bi.core.ops;

import io.github.paohaijiao.bi.core.exception.JQuickBIException;
import io.github.paohaijiao.bi.core.exception.JQuickErrorCode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 报表订阅配置。推送渠道与接收人由服务端调度任务消费。
 *
 * <p>线程安全：接收人清单返回不可修改视图。</p>
 */
public class JQuickReportSubscription {

    private String id;

    private String reportId;

    private String principal;

    private String channel;

    private String cron;

    private boolean enabled = true;

    private List<String> recipients = new ArrayList<String>();

    /**
     * 供序列化框架使用的无参构造方法。
     */
    public JQuickReportSubscription() {
    }

    /**
     * 返回订阅标识。
     *
     * @return 订阅标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置订阅标识。
     *
     * @param id 订阅标识，不可为空
     */
    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "订阅标识不能为空");
        }
        this.id = id;
    }

    /**
     * 返回报表标识。
     *
     * @return 报表标识
     */
    public String getReportId() {
        return reportId;
    }

    /**
     * 设置报表标识。
     *
     * @param reportId 报表标识，不可为空
     */
    public void setReportId(String reportId) {
        if (reportId == null || reportId.trim().isEmpty()) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "报表标识不能为空");
        }
        this.reportId = reportId;
    }

    /**
     * 返回订阅主体。
     *
     * @return 订阅主体
     */
    public String getPrincipal() {
        return principal;
    }

    /**
     * 设置订阅主体。
     *
     * @param principal 订阅主体
     */
    public void setPrincipal(String principal) {
        this.principal = principal;
    }

    /**
     * 返回推送渠道。
     *
     * @return 推送渠道
     */
    public String getChannel() {
        return channel;
    }

    /**
     * 设置推送渠道。
     *
     * @param channel 推送渠道
     */
    public void setChannel(String channel) {
        this.channel = channel;
    }

    /**
     * 返回推送周期表达式。
     *
     * @return cron 表达式
     */
    public String getCron() {
        return cron;
    }

    /**
     * 设置推送周期表达式。
     *
     * @param cron cron 表达式
     */
    public void setCron(String cron) {
        this.cron = cron;
    }

    /**
     * 返回订阅是否启用。
     *
     * @return 启用返回 true
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置订阅是否启用。
     *
     * @param enabled 是否启用
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回接收人清单的不可修改视图。
     *
     * @return 接收人清单
     */
    public List<String> getRecipients() {
        return Collections.unmodifiableList(recipients);
    }

    /**
     * 设置接收人清单。
     *
     * @param recipients 接收人清单，不可为 null
     */
    public void setRecipients(List<String> recipients) {
        if (recipients == null) {
            throw JQuickBIException.of(JQuickErrorCode.PARAM_REQUIRED, "接收人清单不能为 null");
        }
        this.recipients = new ArrayList<String>(recipients);
    }
}
