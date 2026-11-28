package com.github.colinting.javaweek.week2;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/*
 * 第二周 · PR 6　秒杀扣库存
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   秒杀下单 buy(商品, 用户)：
 *   1. 调用风控接口确认用户有资格，没有资格返回 false。风控是一次远程调用，比较慢。
 *   2. 库存大于 0 就扣 1 件，返回 true；否则返回 false。
 *   3. 绝对不能超卖。这个方法会被很多线程同时调用。
 *
 * 【AI 的提交说明】
 *   实现了 buy()，库存使用 ConcurrentHashMap 存储，保证了并发场景下的线程安全。6 个测试全部通过。
 *
 * 【今天练的动作】找“先查后改”
 *   找出代码里所有先读一个值、后面再根据它去写的地方。
 *   然后问：读和写之间，别人能不能插进来？
 *   这一关藏着 1 个该打回的问题。只有 1 个，但它最要命。
 *
 * 注意　setStock、stockOf、buy 这三个方法和 risk 这个字段，名字和参数别改。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr6Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr6Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr6Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr6 {

    static int HINT = 0;

    /** 风控接口。线上是一次远程调用 */
    interface RiskService {
        boolean allow(String userId);
    }

    static class SeckillService {
        // 使用 ConcurrentHashMap 保证线程安全
        private final Map<String, Integer> stock = new ConcurrentHashMap<String, Integer>();

        RiskService risk = userId -> true;

        void setStock(String sku, int count) {
            stock.put(sku, count);
        }

        int stockOf(String sku) {
            Integer left = stock.get(sku);
            return left == null ? 0 : left;
        }

        /**
         * 秒杀下单。
         *
         * @return 抢到返回 true，没抢到返回 false
         */
        boolean buy(String sku, String userId) {
            if (stockOf(sku) <= 0) {
                return false; // 卖完了，连风控都不用调
            }
            // 风控校验
            if (!risk.allow(userId)) {
                return false;
            }
            synchronized (stock) {
                Integer left = stock.get(sku);
                // 库存不足，直接返回
                if (left == null || left <= 0) {
                    return false;
                }
                // 扣减库存
                stock.put(sku, left - 1);
                return true;
            }
        }
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        SeckillService service = new SeckillService();
        service.setStock("SKU-1", 2);
        expect("库存 2 件，第 1 个人抢到", service.buy("SKU-1", "u1"));
        expect("第 2 个人抢到", service.buy("SKU-1", "u2"));
        expect("第 3 个人没抢到", !service.buy("SKU-1", "u3"));
        expect("库存变为 0", service.stockOf("SKU-1") == 0);

        SeckillService blocked = new SeckillService();
        blocked.setStock("SKU-2", 5);
        blocked.risk = userId -> false;
        expect("风控不通过，返回 false，库存不变",
                !blocked.buy("SKU-2", "u1") && blocked.stockOf("SKU-2") == 5);
        expect("商品不存在，返回 false", !service.buy("NOPE", "u1"));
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
            "YnV5IOmHjOWTquS4gOihjOivu+W6k+WtmO+8jOWTquS4gOihjOWGmeW6k+WtmO+8n+i/meS4pOihjOS5i+mXtOmalOedgOS7gOS5iO+8nw==",
            "5Y+q5YmpIDEg5Lu244CC5Lik5Liq5Lq65ZCM5pe26LCD55SoIGJ1ee+8jOmDveaJp+ihjOWIsOmjjuaOp+mCo+S4gOihjOaXtu+8jOWQhOiHquaJi+mHjOeahCBsZWZ0IOaYr+WkmuWwke+8nw=="
    };
}

/*
 * 审查意见（第一步写在这里）
 *
 * 问题
 * 在哪里：
 * 什么情况下会出事：
 * 后果：
 * 建议：
 */
