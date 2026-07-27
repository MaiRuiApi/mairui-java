import com.mairui.MairuiClient;
import com.mairui.exception.MairuiApiException;

/**
 * 快速示例：设置 MAIRUI_LICENCE 环境变量后运行。
 * 证书占位: YOUR-LICENCE-UUID
 */
public class Quickstart {
    public static void main(String[] args) {
        String licence = System.getenv("MAIRUI_LICENCE");
        if (licence == null || licence.trim().isEmpty()) {
            System.err.println("请设置环境变量 MAIRUI_LICENCE=你的证书UUID");
            System.exit(1);
        }

        MairuiClient api = new MairuiClient(licence.trim());
        try {
            System.out.println("== 股票列表 ==");
            System.out.println(api.stockList());

            MairuiClient.TimeRangeQuery q = new MairuiClient.TimeRangeQuery();
            q.st = "20240101";
            q.et = "20241231";
            q.lt = 5;
            System.out.println("\n== 平安银行 日线 2024（lt=5）==");
            System.out.println(api.stockHistory("000001.SZ", "d", "n", q));

            System.out.println("\n== 实时行情 000001 ==");
            System.out.println(api.stockRealTime("000001"));
        } catch (MairuiApiException e) {
            System.err.println("API 错误: " + e.getMessage());
            System.exit(2);
        } finally {
            api.close();
        }
    }
}
