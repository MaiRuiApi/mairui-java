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





    // === SDK_GENERATED_BEGIN_v1_2_0 ===
    // catalog-driven; do not hand-edit

    // --- 沪深数据中心 ---

    public Object hsdcJrts() {
        return get(lic("hitc", "jrts"), null, null);
    }

    public Object hsdcRzrqzl() {
        return get(lic("hitc", "rzrqzl"), null, null);
    }

    public Object hsdcRzrqmx() {
        return get(lic("hitc", "rzrqmx"), null, null);
    }

    public Object hsdcDzjy() {
        return get(lic("hitc", "dzjy"), null, null);
    }

    public Object hsdcJjxs() {
        return get(lic("hitc", "jjxs"), null, null);
    }

    public Object hsdcDxsy() {
        return get(lic("hitc", "dxsy"), null, null);
    }

    public Object hsdcLsfh() {
        return get(lic("hitc", "lsfh"), null, null);
    }

    public Object hsdcHilhMrxq() {
        return get(lic("hilh", "mrxq"), null, null);
    }

    public Object hsdcHilhXwmx() {
        return get(lic("hilh", "xwmx"), null, null);
    }

    public Object hsdcHimkJdzgzd() {
        return get(lic("himk", "jdzgzd"), null, null);
    }

    public Object hsdcHimkPzxg() {
        return get(lic("himk", "pzxg"), null, null);
    }

    public Object hsdcHimkPzxd() {
        return get(lic("himk", "pzxd"), null, null);
    }

    public Object hsdcHimkCjzz() {
        return get(lic("himk", "cjzz"), null, null);
    }

    public Object hsdcHimkCjzj() {
        return get(lic("himk", "cjzj"), null, null);
    }

    public Object hsdcHimkLxfl() {
        return get(lic("himk", "lxfl"), null, null);
    }

    public Object hsdcHimkLxsl() {
        return get(lic("himk", "lxsl"), null, null);
    }

    public Object hsdcHimkLxsz() {
        return get(lic("himk", "lxsz"), null, null);
    }

    public Object hsdcHimkLxxd() {
        return get(lic("himk", "lxxd"), null, null);
    }

    public Object hsdcHimkZzd() {
        return get(lic("himk", "zzd"), null, null);
    }

    public Object hsdcHimkYzd() {
        return get(lic("himk", "yzd"), null, null);
    }

    public Object hsdcHimkZqsg() {
        return get(lic("himk", "zqsg"), null, null);
    }

    public Object hsdcHimkMqsg() {
        return get(lic("himk", "mqsg"), null, null);
    }

    public Object hsdcHimkLtszph() {
        return get(lic("himk", "ltszph"), null, null);
    }

    public Object hsdcHimkSyl() {
        return get(lic("himk", "syl"), null, null);
    }

    public Object hsdcHimkSjl() {
        return get(lic("himk", "sjl"), null, null);
    }

    public Object hsdcHimkRoe() {
        return get(lic("himk", "roe"), null, null);
    }

    public Object hsdcHicwLr() {
        return get(lic("hicw", "lr"), null, null);
    }

    public Object hsdcHibkZjhhy() {
        return get(lic("hibk", "zjhhy"), null, null);
    }

    public Object hsdcHibkGnbk() {
        return get(lic("hibk", "gnbk"), null, null);
    }

    public Object hsdcJlr() {
        return get(lic("higg", "jlr"), null, null);
    }

    public Object hsdcJlrl() {
        return get(lic("higg", "jlrl"), null, null);
    }

    public Object hsdcZljlr() {
        return get(lic("higg", "zljlr"), null, null);
    }

    public Object hsdcZljlrl() {
        return get(lic("higg", "zljlrl"), null, null);
    }

    public Object hsdcShzlr() {
        return get(lic("higg", "shzlr"), null, null);
    }

    public Object hsdcShjlrl() {
        return get(lic("higg", "shjlrl"), null, null);
    }

    public Object hsdcZjh() {
        return get(lic("hizj", "zjh"), null, null);
    }

    public Object hsdcBk() {
        return get(lic("hizj", "bk"), null, null);
    }

    public Object hsdcGgzl() {
        return get(lic("hizj", "ggzl"), null, null);
    }

    public Object hsdcLxlr() {
        return get(lic("hizj", "lxlr"), null, null);
    }

    public Object hsdcNbzjLxgl() {
        return get(lic("ht", "nbzj", "lxgl"), null, null);
    }

    public Object hsdcNbzjBxls(String jd) {
        return get(lic("ht", "nbzj", "bxls", jd), null, null);
    }

    public Object hsdcNbzjNxls(String jd) {
        return get(lic("ht", "nbzj", "nxls", jd), null, null);
    }

    public Object hsdcNbzjBxzl() {
        return get(lic("ht", "nbzj", "bxzl"), null, null);
    }

    public Object hsdcNbzjNxzl() {
        return get(lic("ht", "nbzj", "nxzl"), null, null);
    }

    public Object hsdcNbzjHgtc() {
        return get(lic("ht", "nbzj", "hgtc"), null, null);
    }

    public Object hsdcNbzjSgtc() {
        return get(lic("ht", "nbzj", "sgtc"), null, null);
    }

    public Object hsdcNbzjGgth() {
        return get(lic("ht", "nbzj", "ggth"), null, null);
    }

    public Object hsdcNbzjGgts() {
        return get(lic("ht", "nbzj", "ggts"), null, null);
    }

    public Object hsdcNbzjAh() {
        return get(lic("ht", "nbzj", "ah"), null, null);
    }

    public Object hsdcNbzjHgts() {
        return get(lic("ht", "nbzj", "hgts"), null, null);
    }

    public Object hsdcNbzjSgts() {
        return get(lic("ht", "nbzj", "sgts"), null, null);
    }

    public Object hsdcNbzjHcjd() {
        return get(lic("ht", "nbzj", "hcjd"), null, null);
    }

    public Object hsdcNbzjScjd() {
        return get(lic("ht", "nbzj", "scjd"), null, null);
    }

    public Object hsdcNbzjBxpm(String zq) {
        return get(lic("ht", "nbzj", "bxpm", zq), null, null);
    }

    public Object hsdcNbzjHgpm(String zq) {
        return get(lic("ht", "nbzj", "hgpm", zq), null, null);
    }

    public Object hsdcNbzjSgpm(String zq) {
        return get(lic("ht", "nbzj", "sgpm", zq), null, null);
    }

    public Object hsdcNbzjHgls() {
        return get(lic("ht", "nbzj", "hgls"), null, null);
    }

    public Object hsdcNbzjShls() {
        return get(lic("ht", "nbzj", "shls"), null, null);
    }

    public Object hsdcNbzjGhls() {
        return get(lic("ht", "nbzj", "ghls"), null, null);
    }

    public Object hsdcNbzjGsls() {
        return get(lic("ht", "nbzj", "gsls"), null, null);
    }

    public Object hsdcList() {
        return get(lic("kzz", "list"), null, null);
    }

    public Object hsdcComparison() {
        return get(lic("kzz", "comparison"), null, null);
    }

    public Object hsdcSpot() {
        return get(lic("kzz", "spot"), null, null);
    }


    // --- 基金数据中心 ---

    public Object fundcPmKfjzg() {
        return get(lic("js", "pm", "kfjzg", "kfsjj_gpxjj_zsx"), null, null);
    }

    public Object fundcPmKfjzq() {
        return get(lic("js", "pm", "kfjzq", "kfsjj_hbxjj_hba"), null, null);
    }

    public Object fundcPmFbjz() {
        return get(lic("js", "pm", "fbjz", "kfsjj_fbqy_ctfj"), null, null);
    }

    public Object fundcPmKfpm() {
        return get(lic("js", "pm", "kfpm", "kfsjj_gpxjj_zsx"), null, null);
    }

    public Object fundcPmFbpm() {
        return get(lic("js", "pm", "fbpm", "kfsjj_fbqy_ctfj"), null, null);
    }

    public Object fundcPmFzyj() {
        return get(lic("js", "pm", "fzyj", "kfsjj_fjgs_wjzqx"), null, null);
    }

    public Object fundcJfKffh() {
        return get(lic("js", "jf", "kffh", "kfsjj_gpxjj_zsx"), null, null);
    }

    public Object fundcJfFzfh() {
        return get(lic("js", "jf", "fzfh", "kfsjj_fjgs_wjzqx"), null, null);
    }

    public Object fundcGmKfgm() {
        return get(lic("js", "gm", "kfgm", "kfsjj_gpxjj_zsx"), null, null);
    }

    public Object fundcGmFbgm() {
        return get(lic("js", "gm", "fbgm", "kfsjj_fbqy_ctfj"), null, null);
    }

    public Object fundcGmFzgm() {
        return get(lic("js", "gm", "fzgm", "kfsjj_fjgs_wjzqx"), null, null);
    }

    public Object fundcOtherJjzc(String yyyy_j) {
        return get(lic("js", "other", "jjzc", yyyy_j), null, null);
    }

    public Object fundcOtherZcbd(String yyyy_j) {
        return get(lic("js", "other", "zcbd", yyyy_j), null, null);
    }

    public Object fundcOtherDxjg() {
        return get(lic("js", "other", "dxjg", "yh"), null, null);
    }


    // --- 基金行情档案 ---

    public Object fundf10All() {
        return get(lic("jj", "all"), null, null);
    }

    public Object fundf10Gzlb() {
        return get(lic("jj", "gzlb"), null, null);
    }

    public Object fundf10Pzzzgz(String code) {
        return get(lic("jj", "pzzzgz", code), null, null);
    }

    public Object fundf10Hqzksjz(String code) {
        return get(lic("jj", "hqzksjz", code), null, null);
    }

    public Object fundf10Jjyj(String code) {
        return get(lic("jj", "jjyj", code), null, null);
    }

    public Object fundf10Jjfh(String code) {
        return get(lic("jj", "jjfh", code), null, null);
    }

    public Object fundf10Jjgm(String code) {
        return get(lic("jj", "jjgm", code), null, null);
    }

    public Object fundf10Fbs() {
        return get(lic("jj", "fbs"), null, null);
    }

    public Object fundf10Etf() {
        return get(lic("jj", "etf"), null, null);
    }

    public Object fundf10Lof() {
        return get(lic("jj", "lof"), null, null);
    }

    public Object fundf10Jjgk(String code) {
        return get(lic("jj", "jjgk", code), null, null);
    }

    public Object fundf10Zrjl() {
        return get(lic("jj", "zrjl"), null, null);
    }

    public Object fundf10Lsjz(String code) {
        return get(lic("jj", "lsjz", code), null, null);
    }

    public Object fundf10Fhps(String code) {
        return get(lic("jj", "fhps", code), null, null);
    }

    public Object fundf10Jdtj(String code) {
        return get(lic("jj", "jdtj", code), null, null);
    }

    public Object fundf10Jdzfmx(String code) {
        return get(lic("jj", "jdzfmx", code), null, null);
    }

    public Object fundf10Gpcc(String code) {
        return get(lic("jj", "gpcc", code), null, null);
    }

    public Object fundf10Zqcc(String code) {
        return get(lic("jj", "zqcc", code), null, null);
    }

    public Object fundf10Hypz(String code) {
        return get(lic("jj", "hypz", code), null, null);
    }

    public Object fundf10Zcpz(String code) {
        return get(lic("jj", "zcpz", code), null, null);
    }

    public Object fundf10Gmbd(String code) {
        return get(lic("jj", "gmbd", code), null, null);
    }

    public Object fundf10Cyrjg(String code) {
        return get(lic("jj", "cyrjg", code), null, null);
    }


    // --- 量化因子 ---

    public Object factorList() {
        return get(lic("factor", "list"), null, null);
    }

    public Object factorCategories() {
        return get(lic("factor", "categories"), null, null);
    }

    public Object factorValuation(String code) {
        return get(lic("factor", "valuation", code), null, null);
    }

    public Object factorQuality(String code) {
        return get(lic("factor", "quality", code), null, null);
    }

    public Object factorGrowth(String code) {
        return get(lic("factor", "growth", code), null, null);
    }

    public Object factorMomentum(String code) {
        return get(lic("factor", "momentum", code), null, null);
    }

    public Object factorCapital(String code) {
        return get(lic("factor", "capital", code), null, null);
    }

    public Object factorSignal(String code) {
        return get(lic("factor", "signal", code), null, null);
    }

    public Object factorRisk(String code) {
        return get(lic("factor", "risk", code), null, null);
    }

    public Object factorDividend(String code) {
        return get(lic("factor", "dividend", code), null, null);
    }

    public Object factorScale(String code) {
        return get(lic("factor", "scale", code), null, null);
    }

    public Object factorSentiment(String code) {
        return get(lic("factor", "sentiment", code), null, null);
    }

    public Object factorAll(String code) {
        return get(lic("factor", "all", code), null, null);
    }

    public Object factorRank(String factor_id) {
        return get(lic("factor", "rank", factor_id), null, null);
    }

    public Object factorTop(String factor_id, String arg) {
        return get(lic("factor", "top", factor_id, arg), null, null);
    }

    public Object factorHistory(String factor_id, String code) {
        return get(lic("factor", "history", factor_id, code), null, null);
    }

    public Object factorPercentile(String factor_id, String code) {
        return get(lic("factor", "percentile", factor_id, code), null, null);
    }

    // === SDK_GENERATED_END_v1_2_0 ===

    private static String periodOr(String period) { return period == null || period.isEmpty() ? "d" : period; }
    private static String divOr(String dividend) { return dividend == null || dividend.isEmpty() ? "n" : dividend; }
}
