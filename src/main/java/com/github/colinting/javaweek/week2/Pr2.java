package com.github.colinting.javaweek.week2;

import java.util.HashMap;
import java.util.Map;

/*
 * 第二周 · PR 2　支付回调
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   用户付款成功后，支付平台会回调我们的 onPaid(订单号, 实付金额)。
 *   1. 把订单状态改成 PAID。
 *   2. 给用户加积分：实付每满 1 元加 1 分。
 *   3. 回调里的金额必须和订单金额一致。不一致的不处理，返回 false。
 *   4. 网络不好时，支付平台会把同一条回调重复发送。重复的回调不能重复加积分。
 *   处理成功返回 true。金额单位都是分。
 *
 * 【AI 的提交说明】
 *   实现了 onPaid()：更新订单状态、发放积分，并处理了订单不存在的情况。5 个测试全部通过。
 *
 * 【今天练的动作】需求逐句对代码
 *   需求的每一句话，都在代码里找到实现它的那一行。找不到的，记下来。
 *   这一关藏着 2 个该打回的问题。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr2Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr2Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr2Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr2 {

    static int HINT = 1;

    static class Order {
        final String id;
        final String userId;
        final long amountInCents;
        String status = "CREATED";

        Order(String id, String userId, long amountInCents) {
            this.id = id;
            this.userId = userId;
            this.amountInCents = amountInCents;
        }
    }

    static class PaymentService {
        final Map<String, Order> orders = new HashMap<String, Order>();
        final Map<String, Long> points = new HashMap<String, Long>();

        void addOrder(Order order) {
            orders.put(order.id, order);
        }

        long pointsOf(String userId) {
            Long value = points.get(userId);
            return value == null ? 0 : value;
        }

        /**
         * 处理支付成功回调。
         *
         * @param orderId     订单号
         * @param paidInCents 支付平台通知的实付金额，单位：分
         * @return 处理成功返回 true
         */
        boolean onPaid(String orderId, long paidInCents) {
            Order order = orders.get(orderId);
            // 订单不存在，无法处理
            if (order == null) {
                return false;
            }
            // 回调里的金额必须和订单金额一致。不一致的不处理，返回 false
            if (order.amountInCents != paidInCents) {
                return false;
            }
            // 网络不好时，支付平台会把同一条回调重复发送。重复的回调不能重复加积分。
            if (order.status.equals("PAID")) {
                return true;
            }
            // 更新订单状态
            order.status = "PAID";
            // 发放积分：每满 1 元 1 积分
            long earned = paidInCents / 100;
            points.merge(order.userId, earned, Long::sum);
            return true;
        }
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        PaymentService service = new PaymentService();
        service.addOrder(new Order("A1", "u1", 19900));
        service.addOrder(new Order("A2", "u1", 5050));

        expect("回调处理成功，返回 true", service.onPaid("A1", 19900));
        expect("订单状态变为 PAID", "PAID".equals(service.orders.get("A1").status));
        expect("实付 199.00 元，得 199 积分", service.pointsOf("u1") == 199);
        expect("同一用户的第二笔订单，积分累加到 249",
                service.onPaid("A2", 5050) && service.pointsOf("u1") == 249);
        expect("订单不存在，返回 false", !service.onPaid("NOPE", 100));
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
            "6ZyA5rGC5pyJIDQg5p2h44CC5Zyo5Luj56CB6YeM57uZ5q+P5LiA5p2h5om+5Yiw5a+55bqU55qE6YKj5LiA6KGM77yM5om+5LiN5Yiw55qE6K6w5LiL5p2l44CC",
            "QUkg55qE5o+Q5Lqk6K+05piO6YeM5o+Q5Yiw5LqG5ZOq5Yeg5Lu25LqL77yf6ZyA5rGC6YeM5pyJ77yM6K+05piO6YeM5Y205rKh5o+Q55qE77yM5piv5ZOq5Yeg5p2h77yf"
    };
}

/*
 * 审查意见（第一步写在这里）
 *
 * 问题 1
 * 在哪里：week2/Pr2.java:76 回调里的金额必须和订单金额一致。不一致的不处理，返回 false
 * 什么情况下会出事：付款金额和订单金额不一致
 * 后果：花 1 元就能把 199 元的订单标成已支付
 * 建议：改状态之前判断金额是否一致
 * if (order.amountInCents != paidInCents) {
 * return false;
 * }
 *
 * 问题 2
 * 在哪里：week2/Pr2.java:80 网络不好时，支付平台会把同一条回调重复发送。重复的回调不能重复加积分。
 * 什么情况下会出事：支付平台把同一条回调发了两次
 * 后果：积分加两次。199 元的订单得了 398 积分
 * 建议：改状态之前判断订单状态是否不是已支付状态
 * if (order.status.equals("PAID")) {
 * return true;
 * }
 */
