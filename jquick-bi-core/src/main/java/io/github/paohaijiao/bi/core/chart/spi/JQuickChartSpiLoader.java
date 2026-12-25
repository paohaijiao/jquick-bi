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
package io.github.paohaijiao.bi.core.chart.spi;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 图表类型 SPI 加载器。扫描类路径上带有 {@link JQuickSpi} 注解的类型，
 * 建立字符串类型标识到元信息的映射，按 order 升序，order 相同时按类名排序。
 *
 * <p>纯 JDK 实现，不依赖外部消息或 Web 容器。仅缓存类型元信息，不缓存实例。</p>
 *
 * <p>线程安全：双检锁缓存 + 不可变结果。</p>
 */
public final class JQuickChartSpiLoader {

    private static final String SCAN_PACKAGE = "io.github.paohaijiao";

    private static final String SCAN_PACKAGES_PROPERTY = "jquick.bi.chart.spi.packages";

    private static final String CLASS_SUFFIX = ".class";

    private static volatile Map<String, JQuickChartTypeMeta> metaCache;

    private static volatile List<String> cachedPackages;

    private JQuickChartSpiLoader() {
    }

    /**
     * 返回全部 SPI 元信息，按 order 升序。
     *
     * @return 元信息列表，不可修改
     */
    public static List<JQuickChartTypeMeta> all() {
        return new ArrayList<JQuickChartTypeMeta>(mapping().values());
    }

    /**
     * 返回类型标识到元信息的映射（含 name/type 两种键）。
     *
     * @return 映射，不可修改
     */
    public static Map<String, JQuickChartTypeMeta> mapping() {
        List<String> packages = scanPackages();
        Map<String, JQuickChartTypeMeta> cached = metaCache;
        if (cached != null && packages.equals(cachedPackages)) {
            return cached;
        }
        synchronized (JQuickChartSpiLoader.class) {
            if (metaCache == null || !packages.equals(scanPackages())) {
                metaCache = doScan(packages);
                cachedPackages = packages;
            }
            return metaCache;
        }
    }

    /**
     * 按类型标识解析元信息，支持原始、去空格、小写三种匹配形式。
     *
     * @param type 类型标识
     * @return 元信息，未注册返回 null
     */
    public static JQuickChartTypeMeta resolve(String type) {
        if (type == null) {
            return null;
        }
        Map<String, JQuickChartTypeMeta> map = mapping();
        JQuickChartTypeMeta meta = map.get(type);
        if (meta != null) {
            return meta;
        }
        String key = type.trim();
        meta = map.get(key);
        if (meta != null) {
            return meta;
        }
        return map.get(key.toLowerCase(Locale.ROOT));
    }

    /**
     * 类型标识是否已注册。
     *
     * @param type 类型标识
     * @return 已注册返回 true
     */
    public static boolean contains(String type) {
        return resolve(type) != null;
    }

    /**
     * 清空缓存，使新增的 SPI 实现在下一次调用时生效。
     */
    public static synchronized void refresh() {
        metaCache = null;
        cachedPackages = null;
    }

    private static Map<String, JQuickChartTypeMeta> doScan(List<String> packages) {
        List<Class<?>> types = new ArrayList<Class<?>>();
        for (String className : scanClassNames(packages)) {
            Class<?> type = resolveType(className);
            if (type != null) {
                types.add(type);
            }
        }
        Collections.sort(types, new Comparator<Class<?>>() {
            @Override
            public int compare(Class<?> left, Class<?> right) {
                int result = Integer.compare(orderOf(left), orderOf(right));
                return result != 0 ? result : left.getName().compareTo(right.getName());
            }
        });
        Map<String, JQuickChartTypeMeta> mapping = new LinkedHashMap<String, JQuickChartTypeMeta>();
        for (Class<?> type : types) {
            JQuickSpi spi = type.getAnnotation(JQuickSpi.class);
            if (spi == null) {
                continue;
            }
            JQuickChartTypeMeta meta = JQuickChartTypeMeta.of(spi, type);
            register(mapping, meta.getName(), meta);
            register(mapping, meta.getType(), meta);
        }
        return Collections.unmodifiableMap(mapping);
    }

    private static void register(Map<String, JQuickChartTypeMeta> mapping,
                                 String key, JQuickChartTypeMeta meta) {
        if (key == null || key.trim().isEmpty()) {
            return;
        }
        String normalized = key.trim();
        JQuickChartTypeMeta existing = mapping.get(normalized);
        if (existing == null || meta.getOrder() < existing.getOrder()) {
            mapping.put(normalized, meta);
        }
    }

    private static int orderOf(Class<?> type) {
        JQuickSpi spi = type.getAnnotation(JQuickSpi.class);
        return spi == null ? Integer.MAX_VALUE : spi.order();
    }

    private static Class<?> resolveType(String className) {
        try {
            Class<?> clazz = Class.forName(className, false, classLoader());
            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers())) {
                return null;
            }
            return clazz.isAnnotationPresent(JQuickSpi.class) ? clazz : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ClassLoader classLoader() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        return loader != null ? loader : JQuickChartSpiLoader.class.getClassLoader();
    }

    private static List<String> scanPackages() {
        Set<String> packages = new LinkedHashSet<String>();
        packages.add(SCAN_PACKAGE);
        String configured = System.getProperty(SCAN_PACKAGES_PROPERTY);
        if (configured != null) {
            for (String item : configured.split(",")) {
                String name = item == null ? "" : item.trim().replace('/', '.');
                while (name.endsWith(".")) {
                    name = name.substring(0, name.length() - 1);
                }
                if (!name.isEmpty()) {
                    packages.add(name);
                }
            }
        }
        return new ArrayList<String>(packages);
    }

    private static Set<String> scanClassNames(List<String> packages) {
        Set<String> classNames = new LinkedHashSet<String>();
        for (String packageName : packages) {
            String packagePath = packageName.replace('.', '/');
            Enumeration<URL> resources;
            try {
                resources = classLoader().getResources(packagePath);
            } catch (IOException e) {
                continue;
            }
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                try {
                    if ("file".equals(url.getProtocol())) {
                        scanDirectory(new File(decode(url.getPath())), packageName, classNames);
                    } else if ("jar".equals(url.getProtocol())) {
                        scanJar(url, packagePath, classNames);
                    }
                } catch (Throwable ignored) {
                    // 跳过不可读的类路径项，保留其余扫描结果
                }
            }
        }
        return classNames;
    }

    private static void scanDirectory(File directory, String packageName, Set<String> classNames) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName(), classNames);
            } else if (file.getName().endsWith(CLASS_SUFFIX) && file.getName().indexOf('$') < 0) {
                classNames.add(packageName + "."
                        + file.getName().substring(0, file.getName().length() - CLASS_SUFFIX.length()));
            }
        }
    }

    private static void scanJar(URL url, String packagePath, Set<String> classNames) throws IOException {
        JarURLConnection connection = (JarURLConnection) url.openConnection();
        connection.setUseCaches(false);
        JarFile jarFile = connection.getJarFile();
        try {
            Enumeration<JarEntry> entries = jarFile.entries();
            String prefix = packagePath + "/";
            while (entries.hasMoreElements()) {
                String entryName = entries.nextElement().getName();
                if (entryName.startsWith(prefix) && entryName.endsWith(CLASS_SUFFIX) && entryName.indexOf('$') < 0) {
                    classNames.add(entryName.substring(0, entryName.length() - CLASS_SUFFIX.length())
                            .replace('/', '.'));
                }
            }
        } finally {
            jarFile.close();
        }
    }

    private static String decode(String path) {
        try {
            return URLDecoder.decode(path, "UTF-8");
        } catch (Exception e) {
            return path;
        }
    }
}
