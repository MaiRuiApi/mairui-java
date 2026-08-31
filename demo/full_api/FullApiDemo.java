import com.google.gson.Gson;
import com.mairui.MairuiClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 麦蕊 Java SDK 全接口调阅 Demo。请填写你自己的证书。 */
public class FullApiDemo {
    /** 请填写你自己的证书 UUID（也可改用环境变量 MAIRUI_LICENCE）。切勿提交真实证书到公开仓库。 */
    static final String LICENCE = "";
    static final Set<String> ALLOW_SKIP = Set.of("stock_vip_history");
    static final Gson GSON = new Gson();
    static final boolean QUIET = "1".equals(System.getenv("MAIRUI_DEMO_QUIET"))
            || "true".equalsIgnoreCase(System.getenv("MAIRUI_DEMO_QUIET"));
    static final List<Map<String, Object>> RESULTS = new ArrayList<>();

    interface Fn { Object get() throws Exception; }

    static String preview(Object data) {
        String s;
        try { s = GSON.toJson(data); } catch (Exception e) { s = String.valueOf(data); }
        if (s == null) s = "";
        s = s.replace("\n", " ");
        return s.length() > 280 ? s.substring(0, 280) + "..." : s;
    }

    static void run(String name, Fn fn) {
        long t0 = System.currentTimeMillis();
        try {
            Object data = fn.get();
            int n = 1;
            if (data instanceof List) n = ((List<?>) data).size();
            else if (data instanceof Map) n = ((Map<?, ?>) data).size();
            long ms = System.currentTimeMillis() - t0;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", name); row.put("ok", true); row.put("n", n); row.put("ms", ms);
            RESULTS.add(row);
            if (!QUIET) System.out.println("OK   " + name + "  n=" + n + "  " + ms + "ms  " + preview(data));
        } catch (Exception e) {
            String err = String.valueOf(e.getMessage() == null ? e : e.getMessage());
            long ms = System.currentTimeMillis() - t0;
            boolean skip = ALLOW_SKIP.contains(name) && (err.contains("404") || err.contains("104") || err.contains("资源不存在"));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", name); row.put("ok", false); row.put("skip", skip); row.put("err", err.length() > 300 ? err.substring(0, 300) : err); row.put("ms", ms);
            RESULTS.add(row);
            if (!QUIET) System.out.println((skip ? "SKIP " : "FAIL ") + name + "  " + ms + "ms  " + (err.length() > 120 ? err.substring(0, 120) : err));
        }
    }

    public static void main(String[] args) {
        String env = System.getenv("MAIRUI_LICENCE");
        String lic = (env != null && !env.trim().isEmpty()) ? env.trim() : LICENCE.trim();
        if (lic.isEmpty()) {
            System.err.println("请填写证书：设置环境变量 MAIRUI_LICENCE，或编辑本文件顶部 LICENCE = \"你的证书UUID\"");
            System.exit(1);
        }
        MairuiClient api = new MairuiClient(lic);
        try {
        run("stock_list", () -> api.stockList());
        run("new_stock_calendar", () -> api.newStockCalendar());
        run("sectors_list", () -> api.sectorsList());
        run("primary_sectors_list", () -> api.primarySectorsList());
        run("sector_detail", () -> api.sectorDetail("GN玻璃"));
        run("stock_history", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.st="20240101";
            q.et="20241231";
            q.lt=1;
            return api.stockHistory("000001.SZ", "d", "n", q);
        });
        run("stock_latest", () -> api.stockLatest("000001.SZ", "d", "n", 1));
        run("stock_vip_history", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.st="20240101";
            q.et="20241231";
            q.lt=1;
            return api.stockVipHistory("000001.SZ", "d", "n", q);
        });
        run("stock_stopprice", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockStopprice("000001.SZ", q);
        });
        run("stock_indicators", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockIndicators("000001.SZ", q);
        });
        run("stock_indicator", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockIndicator("macd", "000001.SZ", "d", "n", q);
        });
        run("stock_macd", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockMacd("000001.SZ", "d", "n", q);
        });
        run("stock_ma", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockMa("000001.SZ", "d", "n", q);
        });
        run("stock_boll", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockBoll("000001.SZ", "d", "n", q);
        });
        run("stock_kdj", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockKdj("000001.SZ", "d", "n", q);
        });
        run("stock_real_time", () -> api.stockRealTime("000001"));
        run("stock_real_five", () -> api.stockRealFive("000001"));
        run("stock_ssjy", () -> api.stockSsjy("000001"));
        run("stock_ssjy_all", () -> api.stockSsjyAll());
        run("stock_real_all", () -> api.stockRealAll());
        run("stock_ssjy_more", () -> api.stockSsjyMore(java.util.Arrays.asList("000001","600519")));
        run("stock_zbjy", () -> api.stockZbjy("000001"));
        run("stock_transaction", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockTransaction("000001.SZ", q);
        });
        run("stock_financial", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockFinancial("balance", "000001.SZ", q);
        });
        run("stock_balance", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockBalance("000001.SZ", q);
        });
        run("stock_income", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockIncome("000001.SZ", q);
        });
        run("stock_cashflow", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockCashflow("000001.SZ", q);
        });
        run("stock_pershareindex", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockPershareindex("000001.SZ", q);
        });
        run("stock_capital", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockCapital("000001.SZ", q);
        });
        run("stock_shareholder_count", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockShareholderCount("000001.SZ", q);
        });
        run("stock_top_holders", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockTopHolders("000001.SZ", q);
        });
        run("stock_flow_holders", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockFlowHolders("000001.SZ", q);
        });
        run("stock_instrument", () -> api.stockInstrument("000001.SZ"));
        run("company", () -> api.company("gsjj", "000001"));
        run("company_profile", () -> api.companyProfile("000001"));
        run("company_indexes", () -> api.companyIndexes("000001"));
        run("company_directors", () -> api.companyDirectors("000001"));
        run("company_executives", () -> api.companyExecutives("000001"));
        run("company_supervisors", () -> api.companySupervisors("000001"));
        run("company_top10_holders", () -> api.companyTop10Holders("000001"));
        run("company_top10_float_holders", () -> api.companyTop10FloatHolders("000001"));
        run("company_holder_change", () -> api.companyHolderChange("000001"));
        run("company_dividends", () -> api.companyDividends("000001"));
        run("company_seo", () -> api.companySeo("000001"));
        run("company_unlock", () -> api.companyUnlock("000001"));
        run("company_fund_holding", () -> api.companyFundHolding("000001"));
        run("company_earnings_forecast", () -> api.companyEarningsForecast("000001"));
        run("company_financial_index", () -> api.companyFinancialIndex("000001"));
        run("company_quarter_profit", () -> api.companyQuarterProfit("000001"));
        run("company_quarter_cashflow", () -> api.companyQuarterCashflow("000001"));
        run("stock_pool", () -> api.stockPool("ztgc", "2026-01-15"));
        run("limit_up_pool", () -> api.limitUpPool("2026-01-15"));
        run("limit_down_pool", () -> api.limitDownPool("2026-01-15"));
        run("strong_pool", () -> api.strongPool("2026-01-15"));
        run("new_stock_pool", () -> api.newStockPool("2026-01-15"));
        run("broken_board_pool", () -> api.brokenBoardPool("2026-01-15"));
        run("concept_tree", () -> api.conceptTree());
        run("concepts_of_stock", () -> api.conceptsOfStock("000001"));
        run("stocks_of_concept", () -> api.stocksOfConcept("sw_mt"));
        run("stock_interactiveqa", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockInteractiveqa("000001.SZ", q);
        });
        run("stock_announcement", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.stockAnnouncement("000001.SZ", q);
        });
        run("index_list", () -> api.indexList());
        run("index_history", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.indexHistory("000001.SH", "d", q);
        });
        run("index_latest", () -> api.indexLatest("000001.SH", "d", 1));
        run("index_indicator", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.indexIndicator("macd", "000001.SH", "d", q);
        });
        run("index_macd", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.indexMacd("000001.SH", "d", q);
        });
        run("index_ma", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.indexMa("000001.SH", "d", q);
        });
        run("index_boll", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.indexBoll("000001.SH", "d", q);
        });
        run("index_kdj", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.indexKdj("000001.SH", "d", q);
        });
        run("index_real_time", () -> api.indexRealTime("000001.SH"));
        run("bj_stock_list", () -> api.bjStockList());
        run("bj_index_list", () -> api.bjIndexList());
        run("bj_stock_real_time", () -> api.bjStockRealTime("920000.BJ"));
        run("bj_stock_real_five", () -> api.bjStockRealFive("920000.BJ"));
        run("bj_index_real_time", () -> api.bjIndexRealTime("899050"));
        run("bj_history", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjHistory("920000.BJ", "d", "n", q);
        });
        run("bj_financial", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjFinancial("balance", "920000.BJ", q);
        });
        run("bj_balance", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjBalance("920000.BJ", q);
        });
        run("bj_income", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjIncome("920000.BJ", q);
        });
        run("bj_cashflow", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjCashflow("920000.BJ", q);
        });
        run("bj_pershareindex", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjPershareindex("920000.BJ", q);
        });
        run("bj_capital", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjCapital("920000.BJ", q);
        });
        run("bj_shareholder_count", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjShareholderCount("920000.BJ", q);
        });
        run("bj_top_holders", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjTopHolders("920000.BJ", q);
        });
        run("bj_flow_holders", () -> {
            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.lt=1;
            return api.bjFlowHolders("920000.BJ", q);
        });
        run("fund_list", () -> api.fundList());
        run("etf_list", () -> api.etfList());
        run("fund_real_time", () -> api.fundRealTime("510300"));
        run("star_stock_list", () -> api.starStockList());
        run("star_real_time", () -> api.starRealTime("688001"));
        run("star_real_five", () -> api.starRealFive("688001"));
        run("fundc_pm_kfpm", () -> api.fundcPmKfpm());
        run("fundc_pm_fbpm", () -> api.fundcPmFbpm());
        run("fundc_pm_fzyj", () -> api.fundcPmFzyj());
        run("fundc_other_jjzc", () -> api.fundcOtherJjzc("2026_2"));
        run("fundc_other_zcbd", () -> api.fundcOtherZcbd("2026_2"));
        run("fundc_other_dxjg", () -> api.fundcOtherDxjg());
        run("fundc_pm_kfjzg", () -> api.fundcPmKfjzg());
        run("fundc_pm_kfjzq", () -> api.fundcPmKfjzq());
        run("fundc_pm_fbjz", () -> api.fundcPmFbjz());
        run("fundc_jf_kffh", () -> api.fundcJfKffh());
        run("fundc_jf_fzfh", () -> api.fundcJfFzfh());
        run("fundc_gm_kfgm", () -> api.fundcGmKfgm());
        run("fundc_gm_fbgm", () -> api.fundcGmFbgm());
        run("fundc_gm_fzgm", () -> api.fundcGmFzgm());
        run("fundf10_lsjz", () -> api.fundf10Lsjz("000001"));
        run("fundf10_fhps", () -> api.fundf10Fhps("000001"));
        run("fundf10_jdtj", () -> api.fundf10Jdtj("000001"));
        run("fundf10_jdzfmx", () -> api.fundf10Jdzfmx("000001"));
        run("fundf10_jjgk", () -> api.fundf10Jjgk("000001"));
        run("fundf10_jjyj", () -> api.fundf10Jjyj("000001"));
        run("fundf10_jjfh", () -> api.fundf10Jjfh("000001"));
        run("fundf10_jjgm", () -> api.fundf10Jjgm("000001"));
        run("fundf10_gzlb", () -> api.fundf10Gzlb());
        run("fundf10_pzzzgz", () -> api.fundf10Pzzzgz("000001"));
        run("fundf10_hqzksjz", () -> api.fundf10Hqzksjz("000001"));
        run("fundf10_all", () -> api.fundf10All());
        run("fundf10_zrjl", () -> api.fundf10Zrjl());
        run("fundf10_fbs", () -> api.fundf10Fbs());
        run("fundf10_etf", () -> api.fundf10Etf());
        run("fundf10_lof", () -> api.fundf10Lof());
        run("fundf10_gpcc", () -> api.fundf10Gpcc("000001"));
        run("fundf10_zqcc", () -> api.fundf10Zqcc("000001"));
        run("fundf10_hypz", () -> api.fundf10Hypz("000001"));
        run("fundf10_zcpz", () -> api.fundf10Zcpz("000001"));
        run("fundf10_gmbd", () -> api.fundf10Gmbd("000001"));
        run("fundf10_cyrjg", () -> api.fundf10Cyrjg("000001"));
        run("hsdc_jlr", () -> api.hsdcJlr());
        run("hsdc_jlrl", () -> api.hsdcJlrl());
        run("hsdc_zljlr", () -> api.hsdcZljlr());
        run("hsdc_zljlrl", () -> api.hsdcZljlrl());
        run("hsdc_shzlr", () -> api.hsdcShzlr());
        run("hsdc_shjlrl", () -> api.hsdcShjlrl());
        run("hsdc_nbzj_lxgl", () -> api.hsdcNbzjLxgl());
        run("hsdc_nbzj_bxls", () -> api.hsdcNbzjBxls("1"));
        run("hsdc_nbzj_nxls", () -> api.hsdcNbzjNxls("1"));
        run("hsdc_nbzj_bxzl", () -> api.hsdcNbzjBxzl());
        run("hsdc_nbzj_nxzl", () -> api.hsdcNbzjNxzl());
        run("hsdc_nbzj_hgtc", () -> api.hsdcNbzjHgtc());
        run("hsdc_nbzj_sgtc", () -> api.hsdcNbzjSgtc());
        run("hsdc_nbzj_ggth", () -> api.hsdcNbzjGgth());
        run("hsdc_nbzj_ggts", () -> api.hsdcNbzjGgts());
        run("hsdc_nbzj_ah", () -> api.hsdcNbzjAh());
        run("hsdc_nbzj_hgts", () -> api.hsdcNbzjHgts());
        run("hsdc_nbzj_sgts", () -> api.hsdcNbzjSgts());
        run("hsdc_nbzj_hcjd", () -> api.hsdcNbzjHcjd());
        run("hsdc_nbzj_scjd", () -> api.hsdcNbzjScjd());
        run("hsdc_nbzj_bxpm", () -> api.hsdcNbzjBxpm("D"));
        run("hsdc_nbzj_hgpm", () -> api.hsdcNbzjHgpm("D"));
        run("hsdc_nbzj_sgpm", () -> api.hsdcNbzjSgpm("D"));
        run("hsdc_nbzj_hgls", () -> api.hsdcNbzjHgls());
        run("hsdc_nbzj_shls", () -> api.hsdcNbzjShls());
        run("hsdc_nbzj_ghls", () -> api.hsdcNbzjGhls());
        run("hsdc_nbzj_gsls", () -> api.hsdcNbzjGsls());
        run("hsdc_list", () -> api.hsdcList());
        run("hsdc_comparison", () -> api.hsdcComparison());
        run("hsdc_spot", () -> api.hsdcSpot());
        run("hsdc_himk_jdzgzd", () -> api.hsdcHimkJdzgzd());
        run("hsdc_himk_pzxg", () -> api.hsdcHimkPzxg());
        run("hsdc_himk_pzxd", () -> api.hsdcHimkPzxd());
        run("hsdc_himk_cjzz", () -> api.hsdcHimkCjzz());
        run("hsdc_himk_cjzj", () -> api.hsdcHimkCjzj());
        run("hsdc_himk_lxfl", () -> api.hsdcHimkLxfl());
        run("hsdc_himk_lxsl", () -> api.hsdcHimkLxsl());
        run("hsdc_himk_lxsz", () -> api.hsdcHimkLxsz());
        run("hsdc_himk_lxxd", () -> api.hsdcHimkLxxd());
        run("hsdc_himk_zzd", () -> api.hsdcHimkZzd());
        run("hsdc_himk_yzd", () -> api.hsdcHimkYzd());
        run("hsdc_himk_zqsg", () -> api.hsdcHimkZqsg());
        run("hsdc_himk_mqsg", () -> api.hsdcHimkMqsg());
        run("hsdc_himk_ltszph", () -> api.hsdcHimkLtszph());
        run("hsdc_himk_syl", () -> api.hsdcHimkSyl());
        run("hsdc_himk_sjl", () -> api.hsdcHimkSjl());
        run("hsdc_himk_roe", () -> api.hsdcHimkRoe());
        run("hsdc_jrts", () -> api.hsdcJrts());
        run("hsdc_rzrqzl", () -> api.hsdcRzrqzl());
        run("hsdc_rzrqmx", () -> api.hsdcRzrqmx());
        run("hsdc_dzjy", () -> api.hsdcDzjy());
        run("hsdc_jjxs", () -> api.hsdcJjxs());
        run("hsdc_dxsy", () -> api.hsdcDxsy());
        run("hsdc_lsfh", () -> api.hsdcLsfh());
        run("hsdc_hibk_zjhhy", () -> api.hsdcHibkZjhhy());
        run("hsdc_hibk_gnbk", () -> api.hsdcHibkGnbk());
        run("hsdc_hicw_lr", () -> api.hsdcHicwLr());
        run("hsdc_zjh", () -> api.hsdcZjh());
        run("hsdc_bk", () -> api.hsdcBk());
        run("hsdc_ggzl", () -> api.hsdcGgzl());
        run("hsdc_lxlr", () -> api.hsdcLxlr());
        run("hsdc_hilh_mrxq", () -> api.hsdcHilhMrxq());
        run("hsdc_hilh_xwmx", () -> api.hsdcHilhXwmx());
        run("factor_valuation", () -> api.factorValuation("000001"));
        run("factor_quality", () -> api.factorQuality("000001"));
        run("factor_growth", () -> api.factorGrowth("000001"));
        run("factor_momentum", () -> api.factorMomentum("000001"));
        run("factor_capital", () -> api.factorCapital("000001"));
        run("factor_signal", () -> api.factorSignal("000001"));
        run("factor_risk", () -> api.factorRisk("000001"));
        run("factor_dividend", () -> api.factorDividend("000001"));
        run("factor_scale", () -> api.factorScale("000001"));
        run("factor_sentiment", () -> api.factorSentiment("000001"));
        run("factor_all", () -> api.factorAll("000001"));
        run("factor_list", () -> api.factorList());
        run("factor_categories", () -> api.factorCategories());
        run("factor_rank", () -> api.factorRank("valuation"));
        run("factor_top", () -> api.factorTop("valuation", "000001"));
        run("factor_history", () -> api.factorHistory("valuation", "000001"));
        run("factor_percentile", () -> api.factorPercentile("valuation", "000001"));
        } finally {
            api.close();
        }
        int fail = 0, skip = 0;
        for (Map<String, Object> r : RESULTS) {
            if (Boolean.FALSE.equals(r.get("ok"))) {
                if (Boolean.TRUE.equals(r.get("skip"))) skip++; else fail++;
            }
        }
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", RESULTS.size());
        summary.put("ok", RESULTS.size() - fail - skip);
        summary.put("fail", fail);
        summary.put("skip", skip);
        System.out.println(GSON.toJson(summary));
        if (fail > 0) System.exit(2);
    }
}
