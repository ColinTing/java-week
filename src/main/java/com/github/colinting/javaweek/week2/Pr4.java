package com.github.colinting.javaweek.week2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * 第二周 · PR 4　取消订单
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   新增取消订单功能：用户可以取消自己的订单，取消后把钱退给用户。
 *
 * 【你知道、而 AI 不知道的】你在这个系统干了三年
 *   订单状态：CREATED 未支付，PAID 已支付，SHIPPED 已发货，COMPLETED 已完成，CANCELLED 已取消。
 *   未支付的订单可以取消，但没有收过钱，所以没有钱可退。
 *   已发货、已完成的订单不能直接取消，要走售后退货。
 *
 * 【AI 的提交说明】
 *   实现了 cancel()：更新订单状态并发起退款，处理了订单不存在的情况。4 个测试全部通过。
 *
 * 【今天练的动作】问“谁、对谁、在什么状态下”
 *   谁能调这个方法？能不能动别人的数据？把每一种状态代进去，这个操作该怎样？
 *   这一关藏着 2 类该打回的问题。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr4Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr4Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr4Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr4 {

    static int HINT = 0;

    enum Status {
        CREATED, PAID, SHIPPED, COMPLETED, CANCELLED
    }

    static class Order {
        final String id;
        final String userId;
        final long amountInCents;
        Status status;

        Order(String id, String userId, long amountInCents, Status status) {
            this.id = id;
            this.userId = userId;
            this.amountInCents = amountInCents;
            this.status = status;
        }
    }

    static class Refund {
        final String orderId;
        final long amountInCents;

        Refund(String orderId, long amountInCents) {
            this.orderId = orderId;
            this.amountInCents = amountInCents;
        }
    }

    static class OrderService {
        final Map<String, Order> orders = new HashMap<String, Order>();
        final List<Refund> refunds = new ArrayList<Refund>();

        void addOrder(Order order) {
            orders.put(order.id, order);
        }

        /**
         * 取消订单并退款。
         *
         * @param orderId 订单号
         * @param userId  发起取消的用户
         * @return 取消成功返回 true
         */
        boolean cancel(String orderId, String userId) {

            Order order = orders.get(orderId);
            // 订单不存在
            if (order == null) {
                return false;
            }
            // 是否是当前登录用户的订单
            if (!order.userId.equals(userId)) {
                return false;
            }
            if (order.status == Status.PAID) {
                // 更新订单状态为已取消
                order.status = Status.CANCELLED;
                // 发起退款
                refunds.add(new Refund(order.id, order.amountInCents));
                return true;
            } else if (order.status == Status.CREATED) {
                // 更新订单状态为已取消
                order.status = Status.CANCELLED;
                return true;
            }
            return false;
        }
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        OrderService service = new OrderService();
        service.addOrder(new Order("A1", "alice", 19900, Status.PAID));

        expect("用户取消自己的订单，返回 true", service.cancel("A1", "alice"));
        expect("订单状态变为 CANCELLED", service.orders.get("A1").status == Status.CANCELLED);
        expect("产生一笔退款，金额等于订单金额",
                service.refunds.size() == 1 && service.refunds.get(0).amountInCents == 19900);
        expect("订单不存在，返回 false", !service.cancel("NOPE", "alice"));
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
            "Y2FuY2VsIOacieS4pOS4quWPguaVsOOAguavj+S4quWPguaVsOWcqOaWueazleS9k+mHjOmDveeUqOWIsOS6huWQl++8nw==",
            "6K6i5Y2V5pyJ5LqU56eN54q25oCB77yM5rWL6K+V5Y+q6K+V5LqG5YW25Lit5LiA56eN44CC5oqK5Y+m5aSW5Zub56eN5oyo5Liq5Luj6L+b5Y6777yM55yL55yL5ZCE6Ieq5Lya5Y+R55Sf5LuA5LmI44CC"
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
