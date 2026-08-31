# mairui (Java)

完整接口字段说明见 [API.md](./API.md)（含沪深数据中心 / 基金 / 量化因子）。方法对照见 [API_METHOD_MAP.md](./API_METHOD_MAP.md)。


麦蕊行情 API Java SDK，Maven 坐标 `io.github.mairuiapi:mairui:1.2.1`。

## 依赖

```xml
<dependency>
    <groupId>io.github.mairuiapi</groupId>
    <artifactId>mairui</artifactId>
    <version>1.2.1</version>
</dependency>
```

> **1.2.1 紧急修复**：勿再使用 1.2.0。旧版硬编码 `Accept-Encoding` 会导致 OkHttp 不解压 gzip，返回乱码。

## 快速开始

```java
MairuiClient api = new MairuiClient(System.getenv("MAIRUI_LICENCE"));
MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
q.st = "20240101";
q.et = "20241231";
q.lt = 5;

Object list = api.stockList();
Object bars = api.stockHistory("000001.SZ", "d", "n", q);
Object rt = api.stockRealTime("000001");
api.close();
```

## 全接口 Demo

见 [`demo/full_api/`](./demo/full_api/)：串行调阅全部公开方法（约 200+），证书仅读环境变量 `MAIRUI_LICENCE`。官网亦可下载同名 zip。

## Python ↔ Java 方法对照

| Python | Java (camelCase) |
|--------|------------------|
| `stock_list()` | `stockList()` |
| `new_stock_calendar()` | `newStockCalendar()` |
| `sectors_list()` | `sectorsList()` |
| `primary_sectors_list()` | `primarySectorsList()` |
| `sector_detail(name)` | `sectorDetail(name)` |
| `stock_history(...)` | `stockHistory(...)` |
| `stock_latest(...)` | `stockLatest(...)` |
| `stock_vip_history(...)` | `stockVipHistory(...)` |
| `stock_stopprice(...)` | `stockStopprice(...)` |
| `stock_indicators(...)` | `stockIndicators(...)` |
| `stock_indicator(...)` | `stockIndicator(...)` |
| `stock_macd/ma/boll/kdj` | `stockMacd/Ma/Boll/Kdj` |
| `stock_real_time(code)` | `stockRealTime(code)` |
| `stock_real_five(code)` | `stockRealFive(code)` |
| `stock_ssjy(code)` | `stockSsjy(code)` |
| `stock_ssjy_all()` | `stockSsjyAll()` |
| `stock_real_all()` | `stockRealAll()` |
| `stock_ssjy_more(codes)` | `stockSsjyMore(codes)` |
| `stock_zbjy(code)` | `stockZbjy(code)` |
| `stock_transaction(...)` | `stockTransaction(...)` |
| `stock_financial(...)` | `stockFinancial(...)` |
| `stock_balance/income/...` | `stockBalance/Income/...` |
| `stock_instrument(code)` | `stockInstrument(code)` |
| `company(slug, code)` | `company(slug, code)` |
| `company_profile(...)` 等 | `companyProfile(...)` 等 |
| `stock_pool(pool, date)` | `stockPool(pool, date)` |
| `limit_up_pool(date)` 等 | `limitUpPool(date)` 等 |
| `concept_tree()` | `conceptTree()` |
| `concepts_of_stock(code)` | `conceptsOfStock(code)` |
| `stocks_of_concept(code)` | `stocksOfConcept(code)` |
| `stock_interactiveqa(...)` | `stockInteractiveqa(...)` |
| `stock_announcement(...)` | `stockAnnouncement(...)` |
| `index_list()` | `indexList()` |
| `index_history/latest/...` | `indexHistory/Latest/...` |
| `index_real_time(code)` | `indexRealTime(code)` |
| `bj_stock_list()` | `bjStockList()` |
| `bj_*` | `bj*` (camelCase) |
| `fund_list/etf_list/...` | `fundList/etfList/...` |
| `star_stock_list/...` | `starStockList/...` |
| `close()` | `close()` |
| `set_licence(lic)` | `setLicence(lic)` |
| `map(fn, items, ...)` | `map(fn, items, maxWorkers)` |

## 批量并发

```java
List<Object> batch = api.map(
    code -> api.stockLatest((String) code, "d", "n", 1),
    List.of("000001.SZ", "600519.SH"),
    3
);
```

## License

MIT