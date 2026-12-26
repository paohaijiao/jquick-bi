<!--
Copyright (C) 2026 paohaijiao

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU Affero General Public License as published
by the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU Affero General Public License for more details.

You should have received a copy of the GNU Affero General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.

SPDX-License-Identifier: AGPL-3.0-or-later
-->

# jquick-bi-core

JQuick BI 的公共类型与能力层。data、semantic、query、server、visual、store、ast、interact、designer
九个模块只依赖本模块的类型与 SPI，彼此不持有实现类引用。本模块不发起查询、不渲染页面、不实现存储与鉴权，
也不内置任何商业化规则。

## 职责

- 数据承载：`JQuickFieldMeta`、`JQuickBIColumn`、`JQuickBIRow`、`JQuickBIDataTable`、`JQuickBIDataSet`
  ，支持按列名与下标取值、类型安全转换和不可变视图。`JQuickBIRow` 继承 javelin-core 的行实现，复用其类型转换并补充列顺序、下标取值与不可变视图；
  `JQuickBIDataSet.toStatementDataSet()` 把首表转换为 javelin 数据集以复用分组、排序与聚合能力。
- 公共模型：画布、布局、语义、查询、交互、编辑命令、运维、鉴权、图表与 HTML AST 的接口和枚举。
- 表达式抽象：`JQuickExpression`（源文本持有者）、`JQuickExpressions`（源文本校验与构造入口）、`JQuickEvaluator`，解析语法复用 jquick-java 组件的 ANTLR 语法器，求值委托该组件执行，BI 函数以 SPI 注册。
- 上下文：`JQuickBIContext`、`JQuickRequestContext`，贯穿租户、主体、语言、时区、追踪标识与超时预算。
- SPI：渲染、导出、存储、鉴权、翻译、元素定义、查询执行与缓存、交互处理、调度、审计、授权钩子，均由加载器按优先级装配。
- 授权判定入口：`JQuickLicenseSupport` 在未注册实现时按保守策略处理，注册多个实现时要求全部放行。
- 异常与通用工具：带分类错误码的 `JQuickBIException`，以及 JSON、分页、时间、校验和空值策略工具。
- 领域事件：`JQuickDomainEvent` 与 `JQuickDomainEventListener`，供画布变更审计与上层埋点订阅。

## 用法

数据交付与 JSON 往返：

```java
JQuickBIColumn column = new JQuickBIColumn("amount", "金额", JQuickDataType.DECIMAL, false, 0);
JQuickBIRow row = new JQuickBIRow(
        Collections.singletonList("amount"),
        Collections.<Object>singletonList(new BigDecimal("12.50")));
JQuickBIDataSet dataSet = new JQuickBIDataSet(
        "sales", new JQuickBIDataTable("orders", Collections.singletonList(column), Collections.singletonList(row)));

String json = JQuickJsonUtils.toJson(dataSet.immutableView());
JQuickBIDataSet restored = JQuickJsonUtils.fromJson(json, JQuickBIDataSet.class);
BigDecimal amount = restored.firstTable().getRow(0).getBigDecimal("amount");
```

构建贯穿请求链路的上下文：

```java
JQuickBIContext context = JQuickBIContext.builder()
        .tenantId("tenant-a")
        .userId("user-1")
        .locale("zh_CN")
        .timeoutMillis(15000L)
        .build();
JQuickBIContext withRegion = context.withVariable("region", "east");
```

发现并调用 SPI：

```java
JQuickQueryExecutor executor = JQuickSpiRegistry.highest(JQuickQueryExecutor.class,
        candidate -> candidate.supports(dataSourceConfig)).orElseThrow(IllegalStateException::new);
JQuickBIDataSet result = executor.execute(request, context);
```

授权判定由外部实现注册，本模块只提供入口：

```java
boolean allowed = JQuickLicenseSupport.isAllowed(
        JQuickFeatureKey.of("element.chart.gauge", JQuickFeatureTier.PAID), context);
```

## 扩展点

- 新增跨模块公共模型：在本模块定义接口，由使用方模块实现，避免在兄弟模块内另起别名。
- 新增能力实现：实现对应 SPI，以 `@Priority` 或 `getPriority()` 声明优先级，并在 `META-INF/services/<SPI 全限定名>`
  中注册；热重载时调用 `JQuickSpiRegistry.reload(接口.class)`。
- 替换授权规则：实现 `JQuickLicense` 并注册；未注册时免费能力放行、非免费能力拒绝，注册后要求全部实现放行。
- 添加授权钩子：实现 `JQuickLicenseHook` 并注册，`beforeCreate`、`beforeSetAttribute`、`beforeRender` 与 `onBlocked` 按优先级执行。
- 自定义文案来源或包回溯策略：实现 javelin-core 的 `BundleLoaderSPI`、`PackageLookupSPI` 并注册，本模块不重复定义国际化
  SPI。

## 构建

```bash
mvn -pl jquick-bi-core test
mvn -pl jquick-bi-core dependency:tree
```
