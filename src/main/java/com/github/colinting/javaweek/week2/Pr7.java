package com.github.colinting.javaweek.week2;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/*
 * 第二周 · PR 7　销售日结
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   输入某一天所有已支付的订单，生成一份日结报告：
 *   1. 标题：日期加“销售日结”，例如：2026-11-16 销售日结
 *   2. 当日销售总额。
 *   3. 当日最大的一笔订单金额。
 *   4. 每个用户当日的消费合计。
 *   5. 大客户名单：当日消费合计满 1000 元的用户，按用户 ID 排序。内部员工不计入。
 *   6. 当天一笔订单都没有时，报告照常生成：总额和最大单笔都是 0，名单为空。
 *   金额单位都是分。
 *
 * 【AI 的提交说明】
 *   实现了 dailyReport()，使用 Stream API，代码简洁。5 个测试全部通过。
 *
 * 【今天】全部用上
 *   这一关不告诉你有几个问题。把前六关的动作都用一遍。第一周的老朋友也混在里面。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr7Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr7Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr7Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr7 {

    static int HINT = 0;

    static class Order {
        final String id;
        final Long userId;
        final long amountInCents;

        Order(String id, Long userId, long amountInCents) {
            this.id = id;
            this.userId = userId;
            this.amountInCents = amountInCents;
        }
    }

    static class Report {
        String title;
        long totalInCents;
        long maxOrderInCents;
        Map<Long, Long> totalByUser;
        List<Long> bigCustomers;
    }

    /**
     * 内部员工的用户 ID。员工不计入大客户
     */
    static final List<Long> STAFF_IDS = Arrays.asList(8L, 66L, 20001L);

    /**
     * 大客户门槛：当日消费满 1000 元
     */
    static final long BIG_CUSTOMER_THRESHOLD = 100000;

    static final String TITLE_DATE_PATTERN = "yyyy-MM-dd";

    static boolean isStaff(Long userId) {
        for (Long staffId : STAFF_IDS) {
            if (Objects.equals(staffId, userId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 生成日结报告
     */
    static Report dailyReport(LocalDate day, List<Order> orders) {
        Report report = new Report();

        // 标题
        report.title = DateTimeFormatter.ofPattern(TITLE_DATE_PATTERN, Locale.CHINA).format(day) + " 销售日结";

        // 销售总额、最大单笔
        report.totalInCents = orders.stream().mapToLong(o -> o.amountInCents).sum();
        report.maxOrderInCents = orders.stream().mapToLong(o -> o.amountInCents).max().orElse(0L);

        // 每个用户的消费合计
        report.totalByUser = orders.stream()
                .collect(Collectors.groupingBy(o -> o.userId, Collectors.summingLong(o -> o.amountInCents)));

        // 大客户名单：消费达标，且不是内部员工，按用户 ID 排序
        report.bigCustomers = report.totalByUser.entrySet().stream()
                .filter(e -> e.getValue() >= BIG_CUSTOMER_THRESHOLD)
                .filter(e -> !isStaff(e.getKey()))
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());

        return report;
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        List<Order> orders = Arrays.asList(
                new Order("A1", 1001L, 150000),
                new Order("A1", 1001L, 150000),
                new Order("A2", 1002L, 20000),
                new Order("A3", 8L, 300000));
        Report report = dailyReport(LocalDate.of(2026, 11, 16), orders);

        expect("标题是 2026-11-16 销售日结", "2026-11-16 销售日结".equals(report.title));
        expect("销售总额 6200.00 元", report.totalInCents == 620000);
        expect("最大单笔 3000.00 元", report.maxOrderInCents == 300000);
        expect("用户 1001 合计 1500.00 元", report.totalByUser.get(1001L) == 300000);
        expect("大客户名单只有 1001，员工 8 不计入", report.bigCustomers.equals(Arrays.asList(1001L)));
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
            "5YWt5p2h6ZyA5rGC6YCQ5p2h5a+55Luj56CB44CC54S25ZCO55yL5rWL6K+V5pWw5o2u77ya5q+P5Liq55So5oi35pyJ5Yeg56yU6K6i5Y2V77yf5ZGY5bel55qEIElEIOaYr+WkmuWwke+8n+aXpeacn+aYr+WTquS4gOWkqe+8n+mHkemineemu+mXqOanm+acieWkmui/nO+8n+iuouWNleWIl+ihqOacieayoeacieepuui/h++8nw==",
            "5oqK5paH5Lu25pS+6L+bIElERe+8jOeci+m7hOe6v+OAguWGjeWbnuaDs+esrOS4gOWRqOeahOesrCAxIOWFs+WSjOesrCA0IOWFs+OAgg=="
    };
}

/*
 * 审查意见（第一步写在这里）
 *
 * 有几个写几个。每个问题写四样：
 * 在哪里：
 * 什么情况下会出事：
 * 后果：
 * 建议：
 */
