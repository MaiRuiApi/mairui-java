package com.mairui;

import com.mairui.exception.MairuiApiException;
import com.mairui.http.HttpTransport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 麦蕊行情 API 客户端（与 Python mairui.Client 1:1 对齐）。
 */
public class MairuiClient {
    public static final List<String> FINANCIAL_TABLES = List.of(
            "balance", "income", "cashflow", "pershareindex", "capital", "hm", "topholder", "flowholder");
    public static final List<String> INDICATORS = List.of("macd", "ma", "boll", "kdj");
    public static final List<String> POOL_TYPES = List.of("ztgc", "dtgc", "qsgc", "cxgc", "zbgc");
    public static final List<String> HSCP_SLUGS = List.of(
            "gsjj", "sszs", "ljds", "ljgg", "ljjj", "sdgd", "ltgd", "gdbh", "jnfh", "jnzf",
            "jjxs", "jjcg", "yjyg", "cwzb", "jdlr", "jdxj");

    private String licence;
    private final HttpTransport http;

    public MairuiClient(String licence) {
        this(licence, HttpTransport.DEFAULT_BASE_URL, 5, 60, 3, null);
    }

    public MairuiClient(String licence, String baseUrl, int connectSec, int readSec, int maxRetries, Map<String, String> headers) {
        String lic = licence != null ? licence.trim() : "";
        if (lic.isEmpty()) throw new MairuiApiException("licence 不能为空");
        this.licence = lic;
        this.http = new HttpTransport(baseUrl, connectSec, readSec, maxRetries, headers);
    }

    public void close() { http.close(); }

    public void setLicence(String licence) {
        String lic = licence != null ? licence.trim() : "";
        if (lic.isEmpty()) throw new MairuiApiException("licence 不能为空");
        this.licence = lic;
    }

    public String getLicence() { return licence; }

    public static class TimeRangeQuery {
        public String st;
        public String et;
        public Integer lt;
    }

    private Object get(List<String> parts, TimeRangeQuery q, Map<String, String> extra) {
        String path = "/" + parts.stream()
                .filter(p -> p != null && !p.isEmpty())
                .map(HttpTransport::quotePath)
                .collect(Collectors.joining("/"));
        Map<String, String> params = HttpTransport.buildQuery(
                q != null ? q.st : null,
                q != null ? q.et : null,
                q != null ? q.lt : null,
                extra);
        return http.getJson(path, params.isEmpty() ? null : params);
    }

    private List<String> lic(String... parts) {
        List<String> out = new ArrayList<>(Arrays.asList(parts));
        out.add(licence);
        return out;
    }

    public <T> List<T> map(Function<Object, T> fn, List<?> items, int maxWorkers) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        int workers = Math.max(1, Math.min(maxWorkers <= 0 ? 8 : maxWorkers, items.size()));
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        try {
            List<Future<T>> futures = new ArrayList<>();
            for (Object item : items) {
                futures.add(pool.submit((Callable<T>) () -> fn.apply(item)));
            }
            List<T> results = new ArrayList<>();
            for (Future<T> f : futures) {
                try {
                    results.add(f.get());
                } catch (Exception e) {
                    throw new MairuiApiException(e.getMessage() != null ? e.getMessage() : e.toString());
                }
            }
            return results;
        } finally {
            pool.shutdown();
        }
    }

    // --- 股票列表 ---
    public Object stockList() { return get(lic("hslt", "list"), null, null); }
    public Object newStockCalendar() { return get(lic("hslt", "new"), null, null); }
    public Object sectorsList() { return get(lic("hslt", "sectorslist"), null, null); }
    public Object primarySectorsList() { return get(lic("hslt", "primarylist"), null, null); }
    public Object sectorDetail(String sectorName) { return get(lic("hslt", "sectors", sectorName), null, null); }

    // --- 行情 ---
    public Object stockHistory(String code, String period, String dividend, TimeRangeQuery q) {
        return get(lic("hsstock", "history", code, periodOr(period), divOr(dividend)), q, null);
    }
    public Object stockLatest(String code, String period, String dividend, Integer lt) {
        TimeRangeQuery q = new TimeRangeQuery(); q.lt = lt;
        return get(lic("hsstock", "latest", code, periodOr(period), divOr(dividend)), q, null);
    }
    public Object stockVipHistory(String code, String period, String dividend, TimeRangeQuery q) {
        return get(lic("hsstock", "vip", code, periodOr(period), divOr(dividend)), q, null);
    }
    public Object stockStopprice(String code, TimeRangeQuery q) {
        return get(lic("hsstock", "stopprice", "history", code), q, null);
    }
    public Object stockIndicators(String code, TimeRangeQuery q) {
        return get(lic("hsstock", "indicators", code), q, null);
    }
    public Object stockIndicator(String indicator, String code, String period, String dividend, TimeRangeQuery q) {
        String ind = indicator.trim().toLowerCase();
        if (!INDICATORS.contains(ind)) throw new MairuiApiException("indicator 须为 " + INDICATORS + "，收到: " + indicator);
        return get(lic("hsstock", "history", ind, code, periodOr(period), divOr(dividend)), q, null);
    }
    public Object stockMacd(String code, String period, String dividend, TimeRangeQuery q) { return stockIndicator("macd", code, period, dividend, q); }
    public Object stockMa(String code, String period, String dividend, TimeRangeQuery q) { return stockIndicator("ma", code, period, dividend, q); }
    public Object stockBoll(String code, String period, String dividend, TimeRangeQuery q) { return stockIndicator("boll", code, period, dividend, q); }
    public Object stockKdj(String code, String period, String dividend, TimeRangeQuery q) { return stockIndicator("kdj", code, period, dividend, q); }

    // --- 实时 ---
    public Object stockRealTime(String code) { return get(lic("hsstock", "real", "time", code), null, null); }
    public Object stockRealFive(String code) { return get(lic("hsstock", "real", "five", code), null, null); }
    public Object stockSsjy(String code) { return get(lic("hsrl", "ssjy", code), null, null); }
    public Object stockSsjyAll() { return get(lic("hsrl", "ssjy", "all"), null, null); }
    public Object stockRealAll() { return get(lic("hsrl", "real", "all"), null, null); }
    public Object stockSsjyMore(Object stockCodes) {
        String codes;
        if (stockCodes instanceof String) {
            codes = (String) stockCodes;
        } else if (stockCodes instanceof List) {
            codes = ((List<?>) stockCodes).stream().map(String::valueOf).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.joining(","));
        } else {
            throw new MairuiApiException("stock_codes 须为 String 或 List");
        }
        return get(lic("hsrl", "ssjy_more"), null, Map.of("stock_codes", codes));
    }
    public Object stockZbjy(String code) { return get(lic("hsrl", "zbjy", code), null, null); }
    public Object stockTransaction(String code, TimeRangeQuery q) { return get(lic("hsstock", "history", "transaction", code), q, null); }

    // --- 财务 ---
    public Object stockFinancial(String table, String code, TimeRangeQuery q) {
        String t = table.trim().toLowerCase();
        if (!FINANCIAL_TABLES.contains(t)) throw new MairuiApiException("table 须为 " + FINANCIAL_TABLES + "，收到: " + table);
        return get(lic("hsstock", "financial", t, code), q, null);
    }
    public Object stockBalance(String code, TimeRangeQuery q) { return stockFinancial("balance", code, q); }
    public Object stockIncome(String code, TimeRangeQuery q) { return stockFinancial("income", code, q); }
    public Object stockCashflow(String code, TimeRangeQuery q) { return stockFinancial("cashflow", code, q); }
    public Object stockPershareindex(String code, TimeRangeQuery q) { return stockFinancial("pershareindex", code, q); }
    public Object stockCapital(String code, TimeRangeQuery q) { return stockFinancial("capital", code, q); }
    public Object stockShareholderCount(String code, TimeRangeQuery q) { return stockFinancial("hm", code, q); }
    public Object stockTopHolders(String code, TimeRangeQuery q) { return stockFinancial("topholder", code, q); }
    public Object stockFlowHolders(String code, TimeRangeQuery q) { return stockFinancial("flowholder", code, q); }
    public Object stockInstrument(String code) { return get(lic("hsstock", "instrument", code), null, null); }

    // --- 公司详情 ---
    public Object company(String slug, String code) {
        String s = slug.trim().toLowerCase();
        if (!HSCP_SLUGS.contains(s)) throw new MairuiApiException("slug 须为 " + HSCP_SLUGS + "，收到: " + slug);
        return get(lic("hscp", s, code), null, null);
    }
    public Object companyProfile(String code) { return company("gsjj", code); }
    public Object companyIndexes(String code) { return company("sszs", code); }
    public Object companyDirectors(String code) { return company("ljds", code); }
    public Object companyExecutives(String code) { return company("ljgg", code); }
    public Object companySupervisors(String code) { return company("ljjj", code); }
    public Object companyTop10Holders(String code) { return company("sdgd", code); }
    public Object companyTop10FloatHolders(String code) { return company("ltgd", code); }
    public Object companyHolderChange(String code) { return company("gdbh", code); }
    public Object companyDividends(String code) { return company("jnfh", code); }
    public Object companySeo(String code) { return company("jnzf", code); }
    public Object companyUnlock(String code) { return company("jjxs", code); }
    public Object companyFundHolding(String code) { return company("jjcg", code); }
    public Object companyEarningsForecast(String code) { return company("yjyg", code); }
    public Object companyFinancialIndex(String code) { return company("cwzb", code); }
    public Object companyQuarterProfit(String code) { return company("jdlr", code); }
    public Object companyQuarterCashflow(String code) { return company("jdxj", code); }

    // --- 股池 / 概念 ---
    public Object stockPool(String pool, String date) {
        String p = pool.trim().toLowerCase();
        if (!POOL_TYPES.contains(p)) throw new MairuiApiException("pool 须为 " + POOL_TYPES + "，收到: " + pool);
        return get(lic("hslt", p, date), null, null);
    }
    public Object limitUpPool(String date) { return stockPool("ztgc", date); }
    public Object limitDownPool(String date) { return stockPool("dtgc", date); }
    public Object strongPool(String date) { return stockPool("qsgc", date); }
    public Object newStockPool(String date) { return stockPool("cxgc", date); }
    public Object brokenBoardPool(String date) { return stockPool("zbgc", date); }
    public Object conceptTree() { return get(lic("hszg", "list"), null, null); }
    public Object conceptsOfStock(String code) { return get(lic("hszg", "zg", code), null, null); }
    public Object stocksOfConcept(String conceptCode) { return get(lic("hszg", "gg", conceptCode), null, null); }
    public Object stockInteractiveqa(String code, TimeRangeQuery q) { return get(lic("hsstock", "interactiveqa", code), q, null); }
    public Object stockAnnouncement(String code, TimeRangeQuery q) { return get(lic("hsstock", "announcement", code), q, null); }

    // --- 指数 ---
    public Object indexList() { return get(lic("hsindex", "list"), null, null); }
    public Object indexHistory(String code, String period, TimeRangeQuery q) {
        return get(lic("hsindex", "history", code, periodOr(period)), q, null);
    }
    public Object indexLatest(String code, String period, Integer lt) {
        TimeRangeQuery q = new TimeRangeQuery(); q.lt = lt;
        return get(lic("hsindex", "latest", code, periodOr(period)), q, null);
    }
    public Object indexIndicator(String indicator, String code, String period, TimeRangeQuery q) {
        String ind = indicator.trim().toLowerCase();
        if (!INDICATORS.contains(ind)) throw new MairuiApiException("indicator 须为 " + INDICATORS + "，收到: " + indicator);
        return get(lic("hsindex", "history", ind, code, periodOr(period)), q, null);
    }
    public Object indexMacd(String code, String period, TimeRangeQuery q) { return indexIndicator("macd", code, period, q); }
    public Object indexMa(String code, String period, TimeRangeQuery q) { return indexIndicator("ma", code, period, q); }
    public Object indexBoll(String code, String period, TimeRangeQuery q) { return indexIndicator("boll", code, period, q); }
    public Object indexKdj(String code, String period, TimeRangeQuery q) { return indexIndicator("kdj", code, period, q); }
    public Object indexRealTime(String code) { return get(lic("hsindex", "real", "time", code), null, null); }

    // --- 京市 ---
    public Object bjStockList() { return get(lic("bj", "list", "all"), null, null); }
    public Object bjIndexList() { return get(lic("bj", "list", "index"), null, null); }
    public Object bjStockRealTime(String code) { return get(lic("bj", "stock", "real", "time", code), null, null); }
    public Object bjStockRealFive(String code) { return get(lic("bj", "stock", "real", "five", code), null, null); }
    public Object bjIndexRealTime(String code) { return get(lic("bj", "index", "real", "time", code), null, null); }
    public Object bjHistory(String code, String period, String dividend, TimeRangeQuery q) {
        return get(lic("bj", "history", code, periodOr(period), divOr(dividend)), q, null);
    }
    public Object bjFinancial(String table, String code, TimeRangeQuery q) {
        String t = table.trim().toLowerCase();
        if (!FINANCIAL_TABLES.contains(t)) throw new MairuiApiException("table 须为 " + FINANCIAL_TABLES + "，收到: " + table);
        return get(lic("bj", "financial", t, code), q, null);
    }
    public Object bjBalance(String code, TimeRangeQuery q) { return bjFinancial("balance", code, q); }
    public Object bjIncome(String code, TimeRangeQuery q) { return bjFinancial("income", code, q); }
    public Object bjCashflow(String code, TimeRangeQuery q) { return bjFinancial("cashflow", code, q); }
    public Object bjPershareindex(String code, TimeRangeQuery q) { return bjFinancial("pershareindex", code, q); }
    public Object bjCapital(String code, TimeRangeQuery q) { return bjFinancial("capital", code, q); }
    public Object bjShareholderCount(String code, TimeRangeQuery q) { return bjFinancial("hm", code, q); }
    public Object bjTopHolders(String code, TimeRangeQuery q) { return bjFinancial("topholder", code, q); }
    public Object bjFlowHolders(String code, TimeRangeQuery q) { return bjFinancial("flowholder", code, q); }

    // --- 基金 / 科创 ---
    public Object fundList() { return get(lic("fd", "list", "all"), null, null); }
    public Object etfList() { return get(lic("fd", "list", "etf"), null, null); }
    public Object fundRealTime(String code) { return get(lic("fd", "real", "time", code), null, null); }
    public Object starStockList() { return get(lic("kc", "list", "all"), null, null); }
    public Object starRealTime(String code) { return get(lic("kc", "real", "time", code), null, null); }
    public Object starRealFive(String code) { return get(lic("kc", "real", "five", code), null, null); }

    private static String periodOr(String period) { return period == null || period.isEmpty() ? "d" : period; }
    private static String divOr(String dividend) { return dividend == null || dividend.isEmpty() ? "n" : dividend; }
}
