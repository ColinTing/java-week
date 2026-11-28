package com.github.colinting.javaweek.week1;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/*
 * 第 5 关　购物车里删不掉的商品
 *
 * 场景　购物车。用户可以加商品、改数量、删商品。
 * 现象　用户反馈：改过数量的商品，点删除没有反应，一直躺在购物车里。没改过数量的能正常删。
 * 任务　让 main 里的检查全部通过，然后回答文件末尾的问题。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day5.java
 *         java week1.Day5
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day5 {

    static int HINT = 0;

    static class CartItem {
        final String sku;
        int quantity;

        CartItem(String sku, int quantity) {
            this.sku = sku;
            this.quantity = quantity;
        }

        // equals 和 hashCode 是 IDE 一键生成的：全选字段，回车
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            CartItem that = (CartItem) o;
            return Objects.equals(sku, that.sku);
        }

        @Override
        public int hashCode() {
            return Objects.hash(sku);
        }
    }

    static class Cart {
        final Set<CartItem> items = new HashSet<CartItem>();

        void add(CartItem item) {
            items.add(item);
        }

        void changeQuantity(CartItem item, int quantity) {
            item.quantity = quantity;
        }

        boolean remove(CartItem item) {
            return items.remove(item);
        }

        int size() {
            return items.size();
        }
    }

    public static void main(String[] args) {
        // ====== 检查，不要改 ======
        Cart first = new Cart();
        CartItem cup = new CartItem("SKU-CUP", 1);
        first.add(cup);
        check("加入一件，直接删除：删除成功", () -> first.remove(cup));
        check("加入一件，直接删除：购物车空了", () -> first.size() == 0);

        Cart second = new Cart();
        CartItem bag = new CartItem("SKU-BAG", 1);
        second.add(bag);
        second.changeQuantity(bag, 3);
        check("加入一件，数量改成 3：购物车里还是 1 项", () -> second.size() == 1);
        check("加入一件，数量改成 3，再删除：删除成功", () -> second.remove(bag));
        check("加入一件，数量改成 3，再删除：购物车空了", () -> second.size() == 0);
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
                if (frame.getClassName().startsWith("week1.Day5")) {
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
            System.out.println("第 5 关通过。接着回答文件末尾的问题。");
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
            "5Zyo5Yqg5YWl6LSt54mp6L2m6YKj5LiA5Yi744CB5pS55a6M5pWw6YeP5LmL5ZCO77yM5ZCE5omT5Y2w5LiA5qyhIGJhZy5oYXNoQ29kZSgp44CC",
            "SGFzaFNldCDmjInliqDlhaXpgqPkuIDliLvnmoQgaGFzaENvZGUg5Yaz5a6a5oqK5a+56LGh5pS+6L+b5ZOq5Liq5qG244CC5LmL5ZCOIGhhc2hDb2RlIOWPmOS6hu+8jOWvueixoeS4jeS8muiHquW3seaQrOWutuOAgg==",
            "aGFzaENvZGUg6YeM5LiN6KaB5pS+5Lya5Y+Y55qE5a2X5q6144CC6L+Z6YeM6IO95ZSv5LiA56Gu5a6a5LiA5Lu25ZWG5ZOB55qE5pivIHNrdeOAgg=="
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 改完数量之后，对象明明还在集合里（size 是 1，遍历也看得到），
 * 为什么 remove 找不到它？
 * 因为数量对不上
 * 2. 预言：修复之前，改完数量后 second.items.contains(bag) 返回什么？
 * false
 * 把数量改回 1 之后呢？写下来，再验证。
 * true
 * 3. 一个对象要放进 HashSet，或者当 HashMap 的 key，哪些字段可以参与 hashCode？
 * 不变的字段可以参与 hashCode
 *
 * 顺手 看看你们项目里被放进 Set、被当作 Map 的 key 的那些类。
 * 用了 Lombok 的 @Data 的话，它生成的 hashCode 默认包含全部字段。
 */
