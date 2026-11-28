package com.github.colinting.javaweek.week1;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/*
 * 第 2 关　凑够了 100，却没有减
 *
 * 场景　满 100 减 20。
 * 现象　客服反馈：有顾客凑单凑到正好 100 元，结算时却没有减。大多数订单是正常的。
 * 任务　让 main 里的检查全部通过，然后回答文件末尾的问题。
 *       total 和 payable 的参数、返回值类型保持不变，里面怎么算随你。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day2.java
 *         java week1.Day2
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day2 {

    static int HINT = 0;

    static class Item {
        final String name;
        final long price; // 单价，元
        final int quantity;

        Item(String name, long price, int quantity) {
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }
    }

    /** 商品总价 */
    static double total(List<Item> items) {
        long sum = 0;
        for (Item item : items) {
            sum += item.price * item.quantity;
        }
        return sum / 100.0;
    }

    /** 应付金额：满 100 减 20 */
    static double payable(List<Item> items) {
        double sum = total(items);
        if (sum >= 100) {
            sum = sum - 20;
        }
        return sum;
    }

    public static void main(String[] args) {
        List<Item> a = Arrays.asList(
                new Item("双肩包", 5000, 2));
        List<Item> b = Arrays.asList(
                new Item("签字笔", 290, 5),
                new Item("笔记本", 1690, 3),
                new Item("保温杯", 3480, 1));
        List<Item> c = Arrays.asList(
                new Item("帆布鞋", 9999, 1));
        System.out
                .println(BigDecimal.valueOf(0.1).add(BigDecimal.valueOf(0.2)).compareTo(BigDecimal.valueOf(0.3)) == 0);
        // ====== 检查，不要改 ======
        checkPay("订单 A：50.00 x 2 = 100.00", a, 80.00);
        checkPay("订单 B：2.90 x 5 + 16.90 x 3 + 34.80 = 100.00", b, 80.00);
        checkPay("订单 C：99.99，不到 100", c, 99.99);
        finish();
    }

    static void checkPay(String what, List<Item> items, double expected) {
        double actual = payable(items);
        check(what + "，应付 " + String.format("%.2f", expected)
                + "，实际 " + String.format("%.2f", actual),
                () -> Math.abs(actual - expected) < 0.001);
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
                if (frame.getClassName().startsWith("week1.Day2")) {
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
            System.out.println("第 2 关通过。接着回答文件末尾的问题。");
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
            "5ZyoIHBheWFibGUg6YeM5oqKIHN1bSDmiZPljbDlh7rmnaXnnIvnnIvjgII=",
            "ZG91YmxlIOWtmOS4jeWHhuWkp+WkmuaVsOWwj+aVsOOAguS4ieS4quaVsOWKoOi1t+adpe+8jOemuyAxMDAg5beu5LqG5LiA54K554K544CC",
            "5Lik5p2h6Lev77ya5YWo56iL55So4oCc5YiG4oCd5YGa5Y2V5L2N55qEIGxvbmfvvJvmiJbogIXnlKggQmlnRGVjaW1hbOOAgueUqCBCaWdEZWNpbWFsIOimgeWwj+W/g++8jG5ldyBCaWdEZWNpbWFsKGRvdWJsZSkg5Lya5oqK6K+v5beu5Y6f5qC35bim6L+b5p2l77yMQmlnRGVjaW1hbC52YWx1ZU9mKGRvdWJsZSkg5oiW6ICF5Lyg5a2X56ym5Liy5omN6KGM44CC"
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 订单 B 的 total 到底是多少？打印出来看。为什么会这样？
 * 99.99999999999999
 * double 从一开始就存不准。2.9 写进 double 的那一刻，存的就已经是 2.899999999999999911…
 * 2. 预言下面三行各打印什么，写下来，再运行验证：
 * System.out.println(0.1 + 0.2 == 0.3);
 * true
 * System.out.println(new java.math.BigDecimal(0.1));
 * 0.1000000000000000055511151231257827021181583404541015625
 * System.out.println(new java.math.BigDecimal("0.1"));
 * 0.1
 * 3. 如果让你重新设计 Item，price 用什么类型？
 * 用long类型
 * 顺手 看看你们项目里的金额字段有没有 double 或 float；
 * 再搜一下 new BigDecimal( 后面直接跟 double 变量的地方。
 */
