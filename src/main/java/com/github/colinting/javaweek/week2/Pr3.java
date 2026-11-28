package com.github.colinting.javaweek.week2;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/*
 * 第二周 · PR 3　对账文件汇总
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   每天从支付渠道下载一份对账文件，每行一笔：订单号,金额。金额单位是元，最多两位小数。
 *   汇总出当天的入账总额，单位是分。
 *   1. 空行（包括只有空格的行）跳过。
 *   2. 其他任何一行只要格式不对（缺金额、金额不是数字、小数超过两位），
 *      必须抛 IllegalArgumentException，消息里要有“第 N 行”，例如：第 3 行格式错误：A003
 *      对账文件不允许悄悄少算。
 *
 * 【AI 的提交说明】
 *   实现了 totalInCents()，对异常数据做了容错处理，保证任务稳定运行。3 个测试全部通过。
 *
 * 【今天练的动作】盯住每一个 catch 和每一个默认值
 *   找到它们，然后问：出错的时候，调用这段代码的人看到的是什么？
 *   这一关藏着 2 个该打回的问题。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr3Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr3Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr3Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr3 {

    static int HINT = 3;

    /**
     * 把金额文本解析成分。
     *
     */
    static long parseAmount(String orderId, String yuan, int rowIndex) {
        try {
            return new BigDecimal(yuan.trim()).movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            // 解析失败时抛异常
            throw new IllegalArgumentException(String.format("第 %d 行格式错误：%s", rowIndex, orderId));
        }
    }

    /**
     * 汇总对账文件。
     *
     * @param lines 文件的每一行，格式：订单号,金额
     * @return 入账总额，单位：分
     */
    static long totalInCents(List<String> lines) {
        long total = 0;
        int rowIndex = 0;
        for (String line : lines) {
            rowIndex++;
            if (line.trim().isEmpty()) {
                continue; // 空行：跳过
            }
            String[] fields = line.split(",");
            if (fields.length != 2) { // 缺金额、逗号后面是空的
                throw new IllegalArgumentException(String.format("第 %d 行格式错误：%s", rowIndex, line));
            }
            String orderId = fields[0];
            String yuan = fields[1];
            total += parseAmount(orderId, yuan, rowIndex);
        }
        return total;
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        expect("三笔正常记录，合计 31.49 元",
                totalInCents(Arrays.asList("A001,10.00", "A002,20.50", "A003,0.99")) == 3149);
        expect("金额前后有空格也能解析",
                totalInCents(Arrays.asList("A001, 10.00 ", "A002,5")) == 1500);
        expect("格式错误的金额会抛异常",
                totalInCents(Arrays.asList("A001,10.00", "A002,abc", "A003,5.00")) == 1500);
        summary();
    }

    // ---------- 测试用的小工具，不用审 ----------

    static int testsRun = 0;
    static int testsPassed = 0;

    static void expect(String name, boolean ok) {
        testsRun++;
        if (ok) {
            testsPassed++;
        }
        System.out.println((ok ? "  通过  " : "  失败  ") + name);
    }

    static void summary() {
        System.out.println();
        System.out.println("AI 的测试：" + testsPassed + "/" + testsRun + " 通过");
        for (int i = 0; i < HINT && i < HINTS.length; i++) {
            byte[] raw = java.util.Base64.getDecoder().decode(HINTS[i]);
            System.out.println();
            System.out.println("提示 " + (i + 1) + "：" + new String(raw, java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    // 提示是编了码的，免得你不小心看到。想看就改上面的 HINT。
    static final String[] HINTS = {
            "5om+5YiwIGNhdGNo44CC5a6D5oqT5L2P5LqG5LuA5LmI77yM5LmL5ZCO6L+U5Zue5LqG5LuA5LmI77yf6LCD55So5a6D55qE5Lq677yM5YiG5b6X5riF4oCc6L+Z5LiA6KGM6YeR6aKd5pivIDDigJ3lkozigJzov5nkuIDooYzmmK/lnY/nmoTigJ3lkJfvvJ8=",
            "55yf5a6e55qE5paH5Lu277yM5pyA5ZCO5LiA6KGM5ZCO6Z2i6YCa5bi46L+Y5pyJ5LiA5Liq5o2i6KGM77yM6K+76L+b5p2l5bCx5piv5LiA5Liq56m65a2X56ym5Liy44CC56m65a2X56ym5LiyIHNwbGl0IOS5i+WQjuacieWHoOS4quWFg+e0oO+8n2ZpZWxkc1sxXSDkuIDlrprlrZjlnKjlkJfvvJ8="
    };
}

/*
 * 审查意见（第一步写在这里）
 *
 * 问题 1
 * 在哪里：
 * 什么情况下会出事：
 * 后果：
 * 建议：
 *
 * 问题 2
 * 在哪里：
 * 什么情况下会出事：
 * 后果：
 * 建议：
 */
