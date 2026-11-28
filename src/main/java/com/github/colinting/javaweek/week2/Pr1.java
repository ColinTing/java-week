package com.github.colinting.javaweek.week2;

/*
 * 第二周 · PR 1　运费计算
 *
 * 【需求】产品的原话，也是 AI 拿到的全部输入
 *   1. 订单金额满 99 元包邮；不满 99 元，收运费 8 元。
 *   2. 收货地址在偏远地区的，加收 10 元偏远附加费。包邮的订单也要收这 10 元。
 *   金额单位都是分。
 *
 * 【AI 的提交说明】
 *   实现了 shippingFee()，覆盖普通、包邮、偏远地区三种情况，4 个测试全部通过。
 *
 * 【今天练的动作】先看测试
 *   先别读实现。把每条测试的期望值和需求对一遍，再想想需求里的哪些数字，测试根本没碰。
 *   这一关藏着 2 个该打回的问题。
 *
 * 【怎么做】
 *   第一步　审。只读这个文件，把发现的问题写进文件末尾的“审查意见”。可以运行它，看 AI 的测试结果。
 *   第二步　揭晓。运行 Pr1Online，看这份代码上线之后会遇到什么，对照你写的意见。
 *   第三步　改。修改这个文件，直到 Pr1Online 全部正常。它会打印一份参考审查意见。
 *
 * 规矩　第一步不许打开 Pr1Online.java。这份代码不许交给 AI 审，概念可以问。
 *       方法名和参数别改，里面随你改。
 * 卡住　把下面的 HINT 改成 1 再运行本文件，会多打印一条提示。不够再改成 2。
 */
public class Pr1 {

    static int HINT = 2;

    static final long FREE_SHIPPING_THRESHOLD = 9900; // 满 99 元包邮
    static final long BASE_FEE = 800; // 基础运费 8 元
    static final long REMOTE_SURCHARGE = 1000; // 偏远地区附加费 10 元

    /**
     * 计算运费。
     *
     * @param amountInCents 订单金额，单位：分
     * @param remote        收货地址是否在偏远地区
     * @return 运费，单位：分
     */
    static long shippingFee(long amountInCents, boolean remote) {
        // 基础运费：满额包邮，否则 8 元
        long fee = amountInCents >= FREE_SHIPPING_THRESHOLD ? 0 : BASE_FEE;
        // 偏远地区加收附加费
        if (remote) {
            fee += REMOTE_SURCHARGE;
        }
        return fee;
    }

    // ---------- 以下是 AI 写的测试 ----------

    public static void main(String[] args) {
        expect("普通订单 50 元，运费 8 元", shippingFee(5000, false) == 800);
        expect("普通订单 99 元，包邮", shippingFee(9900, false) == 0);
        expect("订单 200 元，包邮", shippingFee(20000, false) == 0);
        expect("偏远地区订单 50 元，运费 18 元", shippingFee(5000, true) == 1800);
        expect("偏远地区订单 200 元，运费 10 元", shippingFee(20000, true) == 1000);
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
            "5Zub5p2h5rWL6K+V6YeM77yM5pyJ5LiA5p2h55qE5pyf5pyb5YC85ZKM6ZyA5rGC5a+55LiN5LiK44CC5oqK6ZyA5rGC56ysIDIg5p2h5YaN6K+75LiA6YGN44CC",
            "6ZyA5rGC6YeM55qE5pWw5a2X5pivIDk544CC5rWL6K+V55So55qE6YeR6aKd5pivIDUwIOWSjCAyMDDjgILorqLljZXmraPlpb0gOTkuMDAg5YWD5Lya5oCO5qC377yf"
    };
}

/*
 * 审查意见（第一步写在这里）
 *
 * 问题 1
 * 在哪里： 偏远地区无论包不包邮都需要多加10元附加费
 * 什么情况下会出事：偏远地区包邮订单
 * 后果：少收了10元附加费
 * 建议：加上10元附加费
 *
 * 问题 2
 * 在哪里：99元不包邮
 * 什么情况下会出事：99元订单
 * 后果：遭到99元订单的投诉
 * 建议：免邮费时把大于改成大于等于
 */
