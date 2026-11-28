package com.github.colinting.javaweek.week1;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * 第 1 关　老客被当成了新客
 *
 * 场景　首单券只发给从没下过单的用户。
 * 现象　运营反馈：有老客也领到了首单券。测试同学拿自己的账号怎么测都是对的。
 * 任务　让 main 里的检查全部通过，然后回答文件末尾的问题。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day1.java
 *         java week1.Day1
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day1 {

    static int HINT = 0;

    static class Order {
        final Long id;
        final Long buyerId;

        Order(Long id, Long buyerId) {
            this.id = id;
            this.buyerId = buyerId;
        }
    }

    static final List<Order> ORDERS = new ArrayList<Order>();

    /** 这个用户下过单吗 */
    static boolean hasOrdered(Long userId) {
        for (Order order : ORDERS) {
            if (Objects.equals(order.buyerId, userId)) {
                return true;
            }
        }
        return false;
    }

    /** 首单券：没下过单的才发 */
    static boolean shouldSendCoupon(Long userId) {
        return !hasOrdered(userId);
    }

    public static void main(String[] args) {
        ORDERS.add(new Order(1L, 100L)); // 测试同学的账号
        ORDERS.add(new Order(2L, 1000L)); // 一位真实用户
        ORDERS.add(new Order(3L, 1000L));

        // ====== 检查，不要改 ======
        check("用户 100 下过单，不发券", () -> !shouldSendCoupon(100L));
        check("用户 1000 下过两单，不发券", () -> !shouldSendCoupon(1000L));
        check("用户 2000 没下过单，发券", () -> shouldSendCoupon(2000L));
        finish();
    }

    // ====== 以下是检查用的小工具。不用看，不要改 ======

    interface Condition {
        boolean holds() throws Exception;
    }

    static int failed = 0;

    static void check(String what, Condition condition) {
        boolean ok;
        try {
            ok = condition.holds();
        } catch (Exception e) {
            failed++;
            System.out.println("  抛异常  " + what);
            System.out.println("          " + e);
            for (StackTraceElement frame : e.getStackTrace()) {
                if (frame.getClassName().startsWith("week1.Day1")) {
                    System.out.println("          出在 " + frame);
                    break;
                }
            }
            return;
        }
        if (!ok) {
            failed++;
        }
        System.out.println((ok ? "  过      " : "  没过    ") + what);
    }

    static void finish() {
        System.out.println();
        if (failed == 0) {
            System.out.println("第 1 关通过。接着回答文件末尾的问题。");
        } else {
            System.out.println("还有 " + failed + " 项没过。");
        }
        for (int i = 0; i < HINT && i < HINTS.length; i++) {
            byte[] raw = java.util.Base64.getDecoder().decode(HINTS[i]);
            System.out.println();
            System.out.println("提示 " + (i + 1) + "：" + new String(raw, java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    // 提示是编了码的，免得你不小心看到。想看就改上面的 HINT。
    static final String[] HINTS = {
            "5Lik5p2h5qOA5p+l55qE5Yy65Yir5Y+q5pyJ6LSm5Y+355qE5aSn5bCP44CCaGFzT3JkZXJlZCDph4zlk6rkuIDooYzlkozotKblj7fnmoTlgLzmnInlhbPvvJ8=",
            "PT0g55So5Zyo5Lik5Liq5a+56LGh5LmL6Ze077yM5q+U55qE5piv5LuA5LmI77yfb3JkZXIuYnV5ZXJJZCDlkowgdXNlcklkIOWQhOaYr+S7gOS5iOexu+Wei++8nw==",
            "5pCc5LiA5LiL77yaTG9uZy52YWx1ZU9mIOS8mue8k+WtmCAtMTI4IOWIsCAxMjfjgII="
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 为什么测试同学的账号测不出问题？
 * 在 Java 中，Long 是引用类型（对象），不是基本数据类型（long）。使用 ==
 * 比较两个对象时，判断的是内存地址是否相同，而不是它们的数值是否相等。• 数值在 -128 到 127 之间：自动装箱时会直接复用缓存中的同一个对象。此时
 * == 的结果是 true，代码看似正常运行。
 * • 数值超出这个范围（例如 1000L）：每次都会在堆内存中 new 出一个新的 Long 对象。即使两个 Long 的值都是
 * 1000，它们的内存地址也不同，此时 a == b 会返回 false
 * 2. 预言下面两行各打印什么，写下来，再放进 main 里运行验证：
 * Long a = 127L, b = 127L; System.out.println(a == b);
 * true
 * Long c = 128L, d = 128L; System.out.println(c == d);
 * false
 * 顺手 在你自己的项目里搜一搜，有没有用 == 比较 Long、Integer 这类包装类型的地方。两分钟。
 */
