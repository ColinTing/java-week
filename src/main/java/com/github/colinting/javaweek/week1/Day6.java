package com.github.colinting.javaweek.week1;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*
 * 第 6 关　AA 之后少了一分钱
 *
 * 场景　一笔账单平均分给几个人，每人该付多少。金额单位是元，精确到分。
 * 现象　4 个人分 100 元没问题。3 个人分 100 元，程序直接报错。
 * 任务　重写 split，让 main 里的检查全部通过，然后回答文件末尾的问题。
 *       检查的是三条规矩：
 *         一、每一份都精确到分，不能有半分钱，也不能是负数；
 *         二、所有人加起来，必须正好等于总额，一分不多一分不少；
 *         三、任何两个人之间，最多只差一分钱。
 *       这一关没有藏着的 bug，考的是怎么分。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day6.java
 *         java week1.Day6
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day6 {

    static int HINT = 3;

    /** 把 total 平均分给 n 个人，返回每个人的份额 */
    static BigDecimal[] split(BigDecimal total, int n) {
        BigDecimal multiply = total.multiply(BigDecimal.valueOf(100));
        BigDecimal each = multiply.divide(new BigDecimal(n), 0, RoundingMode.DOWN);
        BigDecimal remainder = multiply.remainder(BigDecimal.valueOf(n));
        BigDecimal[] shares = new BigDecimal[n];
        for (int i = 0; i < n; i++) {
            shares[i] = each;
            if (BigDecimal.valueOf(i).compareTo(remainder) < 0) {
                shares[i] = shares[i].add(BigDecimal.ONE);
            }
            shares[i] = shares[i].divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
        }

        return shares;
    }

    public static void main(String[] args) {
        // ====== 检查，不要改 ======
        checkSplit("100.00", 4);
        checkSplit("100.00", 3);
        checkSplit("100.00", 7);
        checkSplit("0.05", 3);
        checkSplit("0.01", 2);
        checkSplit("88.88", 1);
        finish();
    }

    static void checkSplit(String total, int n) {
        final String[] problem = new String[1];
        check(total + " 元，" + n + " 个人分", () -> {
            problem[0] = problemWith(new BigDecimal(total), split(new BigDecimal(total), n), n);
            return problem[0] == null;
        });
        if (problem[0] != null) {
            System.out.println("          " + problem[0]);
        }
    }

    /** 分得没问题返回 null，否则返回哪里不对 */
    static String problemWith(BigDecimal total, BigDecimal[] shares, int n) {
        if (shares == null || shares.length != n) {
            return "应该返回 " + n + " 份";
        }
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal min = shares[0];
        BigDecimal max = shares[0];
        for (BigDecimal share : shares) {
            if (share == null) {
                return "有一份是 null";
            }
            if (share.signum() < 0) {
                return "有一份是负数：" + share.toPlainString();
            }
            if (share.stripTrailingZeros().scale() > 2) {
                return "有一份不是整分：" + share.toPlainString();
            }
            sum = sum.add(share);
            min = min.min(share);
            max = max.max(share);
        }
        if (sum.compareTo(total) != 0) {
            return "加起来是 " + sum.toPlainString() + "，不等于 " + total.toPlainString();
        }
        if (max.subtract(min).compareTo(new BigDecimal("0.01")) > 0) {
            return "最多的 " + max.toPlainString() + " 和最少的 " + min.toPlainString() + " 差了不止一分钱";
        }
        return null;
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
                if (frame.getClassName().startsWith("week1.Day6")) {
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
            System.out.println("第 6 关通过。接着回答文件末尾的问题。");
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
            "5YWI6K6p5a6D5Yir5oqb5byC5bi477yaZGl2aWRlIOmcgOimgeS9oOWRiuivieWug+S/neeVmeWHoOS9jeOAgeaAjuS5iOiIjeWFpeOAgueEtuWQjueci+aWsOeahOmXrumimOaYr+S7gOS5iOOAgg==",
            "5o2i5oiQ4oCc5YiG4oCd5p2l5oOz44CCMTAwMDAg5YiG57uZIDcg5Liq5Lq677ya5q+P5Lq65YWI5ou/IDEwMDAwIC8gNyA9IDE0Mjgg5YiG77yM6L+Y5YmpIDEwMDAwICUgNyA9IDQg5YiG44CC",
            "5Ymp5LiL55qEIDQg5YiG77yM5LiA5Lq65LiA5YiG5Y+R57uZ5YW25LitIDQg5Liq5Lq644CC6L+Z5qC35Lu75L2V5Lik5Liq5Lq65pyA5aSa5beu5LiA5YiG6ZKx77yM5Yqg6LW35p2l5LiA5a6a562J5LqO5oC76aKd44CC"
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 4 个人没事，3 个人就抛异常。BigDecimal 的 divide 为什么要这样设计？
 * 因为除不尽
 * 2. 每个人都四舍五入到分，为什么加起来会不等于总额？
 * 四舍五入的话，每个人分到的就多了，就会多给
 * 3. 你的分法里，除不尽多出来的那几分钱给了谁？
 * 少几分就分几个人
 * 换一种给法行不行？在真实业务里，这件事该由谁说了算？
 * 可以，少几分就随机分配几个人
 *
 * 顺手 在你们系统里找一处“把一笔钱分成几份”的代码：优惠分摊到商品、运费分摊、分期还款。
 * 看看它怎么处理除不尽。
 */
