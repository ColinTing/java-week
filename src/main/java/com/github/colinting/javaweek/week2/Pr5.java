package com.github.colinting.javaweek.week2;

import java.util.Arrays;

/*
 * 第二周 · PR 5　优惠分摊
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   一张满减券用在一笔有多件商品的订单上。为了支持部分退款，
 *   要把这张券的优惠金额，按各件商品的金额比例分摊到每件商品上。
 *   1. 分摊出去的金额加起来，必须正好等于优惠金额。
 *   2. 每件商品分到的优惠不能是负数，也不能超过这件商品自己的金额。
 *   金额单位都是分。优惠金额不会超过商品总额。
 *
 * 【AI 的提交说明】
 *   实现了 allocate()，按比例分摊并四舍五入到分，保证了计算精度。4 个测试全部通过。
 *
 * 【今天练的动作】先写不变量，再换一组难看的数字
 *   不变量就是“无论输入是什么都必须成立的话”。先把它写下来。
 *   然后别用 AI 测试里那些整齐的数字，自己挑几组难看的，手算一遍。
 *   这一关藏着 1 个该打回的问题。它的修法里还有坑。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr5Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr5Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr5Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr5 {

    static int HINT = 0;

    /**
     * 按商品金额比例分摊优惠。
     *
     * @param itemAmounts 每件商品的金额，单位：分
     * @param discount    优惠总额，单位：分，不会超过商品总额
     * @return 每件商品分到的优惠，顺序与 itemAmounts 一致
     */
    static long[] allocate(long[] itemAmounts, long discount) {
        long total = 0;
        for (long amount : itemAmounts) {
            total += amount;
        }
        long[] result = new long[itemAmounts.length];
        if (total == 0 || discount == 0) {
            return result;
        }

        long sumRes = 0;
        for (int i = 0; i < itemAmounts.length; i++) {
            result[i] = itemAmounts[i] * discount / total;
            sumRes += result[i];
        }
        long left = discount - sumRes;
        for (int i = 0; i < result.length && left > 0; i++) {
            if (result[i] < itemAmounts[i]) {
                result[i]++;
                left--;
            }
        }
        return result;
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        // expect("两件各 50 元，优惠 20 元，各分 10 元",
        // Arrays.equals(allocate(new long[] {5000, 5000}, 2000), new long[] {1000,
        // 1000}));
        // expect("100 / 200 / 100 元，优惠 40 元，分 10 / 20 / 10 元",
        // Arrays.equals(allocate(new long[] {10000, 20000, 10000}, 4000), new long[]
        // {1000, 2000, 1000}));
        // expect("30 / 70 元，优惠 10 元，分 3 / 7 元",
        // Arrays.equals(allocate(new long[] {3000, 7000}, 1000), new long[] {300,
        // 700}));
        // expect("只有一件商品，优惠全部给它",
        // Arrays.equals(allocate(new long[] {8800}, 500), new long[] {500}));
        expect("100 / 100 / 100 元，优惠 10 元，分 334 / 333 / 333 分",
                Arrays.equals(allocate(new long[] { 10000, 10000, 10000 }, 1000), new long[] { 334, 333, 333 }));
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
            "5YWI5YaZ5LiL6L+Z5Liq5Ye95pWw5b+F6aG75rC46L+c5oiQ56uL55qE6YKj5Y+l6K+d44CC54S25ZCO5o2i5oiQ5LiJ5Lu25ZCEIDEwMCDlhYPjgIHkvJjmg6AgMTAg5YWD77yM55So5Luj56CB6YeM55qE566X5rOV5omL566X5LiA6YGN44CC",
            "5LiJ5LiqIDMuMzMg5Yqg6LW35p2l5piv5aSa5bCR77yf5LiJ5Lu25ZCEIDEg5YiG6ZKx44CB5LyY5oOgIDIg5YiG6ZKx5ZGi77yf"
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
