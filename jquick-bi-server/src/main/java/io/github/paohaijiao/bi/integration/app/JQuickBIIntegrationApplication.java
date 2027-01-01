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
package io.github.paohaijiao.bi.integration.app;

import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 集成示例启动器。默认读取外部配置文件；--smoke 参数启动后立即探测并退出。
 */
public final class JQuickBIIntegrationApplication {

    private JQuickBIIntegrationApplication() {
    }

    /**
     * 程序入口
     */
    public static void main(String[] args) throws Exception {
        boolean smoke = false;
        String path = null;
        for (String arg : args) {
            if ("--smoke".equals(arg)) {
                smoke = true;
            } else if (!arg.startsWith("--")) {
                path = arg;
            }
        }
        if (path == null) {
            path = System.getProperty("jquick.bi.config", "jquick-bi-integration/src/main/resources/io/github/paohaijiao/bi/integration/examples/application.properties");
        }
        JQuickBIIntegrationRuntime runtime = JQuickBIIntegrationRuntime.load(path).installDemo();
        runtime.start();
        String base = "http://" + runtime.serverConfig().getHost() + ":" + runtime.server().getPort() + runtime.serverConfig().getContextPath();
        System.out.println("JQuick BI started: " + base);
        if (smoke) {
            try {
                int status = probe(base + "/health");
                System.out.println("health status: " + status);
                if (status != 200) {
                    throw new IllegalStateException("健康检查失败: " + status);
                }
            } finally {
                runtime.stop();
            }
            return;
        }
        System.out.println("Press Ctrl+C to stop.");
        Thread.currentThread().join();
    }

    private static int probe(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        try {
            return connection.getResponseCode();
        } finally {
            connection.disconnect();
        }
    }
}
