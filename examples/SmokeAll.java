import com.mairui.MairuiClient;
import com.google.gson.Gson;
import java.util.*;
public class SmokeAll {
  static class Row { String name; boolean ok; boolean empty; int n; String err; long ms; }
  static final Gson G = new Gson();
  static final String LIC = System.getenv().getOrDefault("MAIRUI_LICENCE", "EE9059F4-1985-4F0A-B64D-DEE2BD64827C");
  static List<Row> results = new ArrayList<>();
  static void run(String name, Callable0 fn) {
    long t0 = System.currentTimeMillis();
    try {
      Object data = fn.call();
      int n = size(data); boolean empty = isEmpty(data);
      Row r = new Row(); r.name=name; r.ok=true; r.empty=empty; r.n=n; r.ms=System.currentTimeMillis()-t0;
      results.add(r);
      System.out.println((empty?"EMPTY":"OK   ")+" "+name+" n="+n+" "+r.ms+"ms");
    } catch (Exception e) {
      Row r = new Row(); r.name=name; r.ok=false; r.err=String.valueOf(e.getMessage()); r.ms=System.currentTimeMillis()-t0;
      results.add(r);
      System.out.println("FAIL "+name+": "+e.getMessage());
    }
  }
  interface Callable0 { Object call() throws Exception; }
  static int size(Object data) {
    if (data == null) return 0;
    if (data instanceof List) return ((List<?>)data).size();
    if (data instanceof Map) return ((Map<?,?>)data).size();
    return 1;
  }
  static boolean isEmpty(Object data) {
    if (data == null) return true;
    if (data instanceof List) return ((List<?>)data).isEmpty();
    if (data instanceof Map) return ((Map<?,?>)data).isEmpty();
    if (data instanceof String) return ((String)data).isEmpty();
    return false;
  }
  public static void main(String[] args) {
    MairuiClient api = new MairuiClient(LIC);
    try {
      run("stock_list", () -> api.stockList());
      run("new_stock_calendar", () -> api.newStockCalendar());
      run("sectors_list", () -> api.sectorsList());
      run("primary_sectors_list", () -> api.primarySectorsList());
      run("sector_detail", () -> api.sectorDetail("GN玻璃"));
      run("stock_history", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockHistory("000001.SZ","d","n",q); });
      run("stock_latest", () -> api.stockLatest("000001.SZ","d","n",1));
      run("stock_vip_history", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockVipHistory("000001.SZ","d","n",q); });
      run("stock_stopprice", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockStopprice("000001.SZ",q); });
      run("stock_indicators", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockIndicators("000001.SZ",q); });
      run("stock_indicator", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockIndicator("macd","000001.SZ","d","n",q); });
      run("stock_macd", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockMacd("000001.SZ","d","n",q); });
      run("stock_ma", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockMa("000001.SZ","d","n",q); });
      run("stock_boll", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockBoll("000001.SZ","d","n",q); });
      run("stock_kdj", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.stockKdj("000001.SZ","d","n",q); });
      run("stock_real_time", () -> api.stockRealTime("000001"));
      run("stock_real_five", () -> api.stockRealFive("000001"));
      run("stock_ssjy", () -> api.stockSsjy("000001"));
      run("stock_ssjy_all", () -> api.stockSsjyAll());
      run("stock_real_all", () -> api.stockRealAll());
      run("stock_ssjy_more", () -> api.stockSsjyMore(java.util.Arrays.asList("000001","600519")));
      run("stock_zbjy", () -> api.stockZbjy("000001"));
      run("stock_transaction", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockTransaction("000001.SZ",q); });
      run("stock_financial", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockFinancial("balance","000001.SZ",q); });
      run("stock_balance", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockBalance("000001.SZ",q); });
      run("stock_income", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockIncome("000001.SZ",q); });
      run("stock_cashflow", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockCashflow("000001.SZ",q); });
      run("stock_pershareindex", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockPershareindex("000001.SZ",q); });
      run("stock_capital", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockCapital("000001.SZ",q); });
      run("stock_shareholder_count", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockShareholderCount("000001.SZ",q); });
      run("stock_top_holders", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockTopHolders("000001.SZ",q); });
      run("stock_flow_holders", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockFlowHolders("000001.SZ",q); });
      run("stock_instrument", () -> api.stockInstrument("000001.SZ"));
      run("company", () -> api.company("gsjj","000001"));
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
      run("stock_pool", () -> api.stockPool("ztgc","2026-01-15"));
      run("limit_up_pool", () -> api.limitUpPool("2026-01-15"));
      run("limit_down_pool", () -> api.limitDownPool("2026-01-15"));
      run("strong_pool", () -> api.strongPool("2026-01-15"));
      run("new_stock_pool", () -> api.newStockPool("2026-01-15"));
      run("broken_board_pool", () -> api.brokenBoardPool("2026-01-15"));
      run("concept_tree", () -> api.conceptTree());
      run("concepts_of_stock", () -> api.conceptsOfStock("000001"));
      run("stocks_of_concept", () -> api.stocksOfConcept("sw_mt"));
      run("stock_interactiveqa", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockInteractiveqa("000001.SZ",q); });
      run("stock_announcement", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.stockAnnouncement("000001.SZ",q); });
      run("index_list", () -> api.indexList());
      run("index_history", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.indexHistory("000001.SH","d",q); });
      run("index_latest", () -> api.indexLatest("000001.SH","d",1));
      run("index_indicator", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.indexIndicator("macd","000001.SH","d",q); });
      run("index_macd", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.indexMacd("000001.SH","d",q); });
      run("index_ma", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.indexMa("000001.SH","d",q); });
      run("index_boll", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.indexBoll("000001.SH","d",q); });
      run("index_kdj", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.st="20240101"; q.et="20241231"; q.lt=1; return api.indexKdj("000001.SH","d",q); });
      run("index_real_time", () -> api.indexRealTime("000001.SH"));
      run("bj_stock_list", () -> api.bjStockList());
      run("bj_index_list", () -> api.bjIndexList());
      run("bj_stock_real_time", () -> api.bjStockRealTime("920000.BJ"));
      run("bj_stock_real_five", () -> api.bjStockRealFive("920000.BJ"));
      run("bj_index_real_time", () -> api.bjIndexRealTime("899050"));
      run("bj_history", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjHistory("920000.BJ","d","n",q); });
      run("bj_financial", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjFinancial("balance","920000.BJ",q); });
      run("bj_balance", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjBalance("920000.BJ",q); });
      run("bj_income", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjIncome("920000.BJ",q); });
      run("bj_cashflow", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjCashflow("920000.BJ",q); });
      run("bj_pershareindex", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjPershareindex("920000.BJ",q); });
      run("bj_capital", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjCapital("920000.BJ",q); });
      run("bj_shareholder_count", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjShareholderCount("920000.BJ",q); });
      run("bj_top_holders", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjTopHolders("920000.BJ",q); });
      run("bj_flow_holders", () -> { MairuiClient.TimeRangeQuery q=new MairuiClient.TimeRangeQuery(); q.lt=1; return api.bjFlowHolders("920000.BJ",q); });
      run("fund_list", () -> api.fundList());
      run("etf_list", () -> api.etfList());
      run("fund_real_time", () -> api.fundRealTime("510300"));
      run("star_stock_list", () -> api.starStockList());
      run("star_real_time", () -> api.starRealTime("688001"));
      run("star_real_five", () -> api.starRealFive("688001"));
    } finally { api.close(); }
    long fail = results.stream().filter(r -> !r.ok).count();
    long empty = results.stream().filter(r -> r.ok && r.empty).count();
    Map<String,Object> out = new LinkedHashMap<>();
    out.put("total", results.size()); out.put("fail", fail); out.put("empty", empty);
    List<Row> fails = new ArrayList<>(); for (Row r: results) if (!r.ok) fails.add(r); out.put("fails", fails);
    System.out.println(G.toJson(out));
    if (fail > 0) System.exit(2);
  }
}