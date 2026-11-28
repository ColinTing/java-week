package com.github.colinting.javaweek.week1;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * 第 7 关　库存为什么变成了 4
 *
 * 场景　运营上新时喜欢“复制商品”：把白色 T 恤复制一份，改个名字，就是黑色 T 恤。
 * 现象　白色 T 恤一件都没卖，库存却从 10 变成了 4。
 * 任务　让 main 里的检查全部通过，然后回答文件末尾的问题。
 *
 * 这一关建议用调试器。IDEA 里有一种断点叫字段监视断点（Field Watchpoint）：
 * 在 Stock 类里 int quantity 那一行的行号旁边点一下，之后不管哪段代码改了这个字段，
 * 程序都会停下来。每次停下来看两样东西：调用栈，还有 this 后面那个 @ 开头的编号。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day7.java
 *         java week1.Day7
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day7 {

    static int HINT = 0;

    static class Stock {
        int quantity;

        Stock(int quantity) {
            this.quantity = quantity;
        }
    }

    static class Product {
        String name;
        long priceInCents;
        Stock stock;

        Product(String name, long priceInCents, Stock stock) {
            this.name = name;
            this.priceInCents = priceInCents;
            this.stock = stock;
        }

        /** 复制商品：新商品的价格、库存数量都和原商品一样，运营再去改名字 */
        Product copy() {
            return new Product(name, priceInCents, new Stock(10));
        }
    }

    static final Map<String, Product> SHELF = new LinkedHashMap<String, Product>();

    static void putOnShelf(Product product) {
        SHELF.put(product.name, product);
    }

    static void sell(String name, int count) {
        Product product = SHELF.get(name);
        if (product.stock.quantity < count) {
            throw new IllegalStateException("库存不足：" + name);
        }
        product.stock.quantity -= count;
    }

    static void cancel(String name, int count) {
        Product product = SHELF.get(name);
        product.stock.quantity += count;
    }

    static int stockOf(String name) {
        return SHELF.get(name).stock.quantity;
    }

    public static void main(String[] args) {
        Product white = new Product("白色 T 恤", 9900, new Stock(10));
        putOnShelf(white);

        Product black = white.copy();
        black.name = "黑色 T 恤";
        putOnShelf(black);

        Product grey = black.copy();
        grey.name = "灰色 T 恤";
        putOnShelf(grey);

        sell("黑色 T 恤", 3);
        sell("灰色 T 恤", 5);
        cancel("灰色 T 恤", 2);

        // ====== 检查，不要改 ======
        checkStock("白色 T 恤：一件没卖", "白色 T 恤", 10);
        checkStock("黑色 T 恤：卖了 3 件", "黑色 T 恤", 7);
        checkStock("灰色 T 恤：卖了 5 件，退了 2 件", "灰色 T 恤", 7);
        finish();
    }

    static void checkStock(String what, String name, int expected) {
        int actual = stockOf(name);
        check(what + "，库存应该是 " + expected + "，实际是 " + actual, () -> actual == expected);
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
                if (frame.getClassName().startsWith("week1.Day7")) {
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
            System.out.println("第 7 关通过。接着回答文件末尾的问题。");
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
            "57uZIFN0b2NrIOeahCBxdWFudGl0eSDmiZPkuIDkuKrlrZfmrrXnm5Hop4bmlq3ngrnvvIznlKjosIPor5XmqKHlvI/ov5DooYzjgILmr4/mrKHlgZzkuIvmnaXvvIzorrDkuIsgdGhpcyDlkI7pnaLnmoQgQCDnvJblj7fvvIzlho3nnIvosIPnlKjmoIjph4zmmK/lnKjljZblk6rkuKrllYblk4HjgII=",
            "5LiJ5qyh5YGc5LiL5p2l77yM5pS555qE6YO95piv5ZCM5LiA5LiqIFN0b2NrIOWvueixoeOAguS4ieS4quWVhuWTgeWQhOiHqueahCBzdG9jayDlrZfmrrXmjIflkJHlk6rph4zvvJ8=",
            "Y29weSgpIOaWsOW7uuS6huS4gOS4qiBQcm9kdWN077yM5Y205oqK5pen55qEIHN0b2NrIOW8leeUqOWOn+agt+S8oOS6hui/m+WOu++8jOS6juaYr+WHoOS4quWVhuWTgeWFseeUqOS4gOS4qiBTdG9ja+OAgue7meaWsOWVhuWTgeS4gOS4quWug+iHquW3seeahCBTdG9ja+OAgg=="
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 修复之前，三个商品的库存为什么一模一样？
 * 因为copy()函数没有新建Stock对象
 * 2. 为什么恰好是 4？预言：修复之前，如果灰色 T 恤只卖 1 件（不是 5 件），
 * 三个库存各是多少？写下来，再验证。
 * 6件
 * 3. copy() 里，name、priceInCents、stock 三个字段，哪些可以直接照搬，哪些不行？
 * 区别在哪里？
 * 。 name和priceInCents可以，stock不行。因为前面两个是值对象，后面是引用对象
 * 顺手 在你们项目里找一处 BeanUtils.copyProperties 或者 clone()。
 * 被复制的对象里如果有 List、Map 或者别的可变对象，它们是各有一份，还是两边共用同一个？
 */
