package com.github.colinting.javaweek.week1;

/*
 * 第 3 关　月卡一开通就过期
 *
 * 场景　会员卡：7 天体验卡、30 天月卡、365 天年卡。
 * 现象　7 天体验卡上线一个月都没问题。月卡上线当天，用户付完钱就提示“会员已过期”。
 * 任务　让 main 里的检查全部通过，然后回答文件末尾的问题。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day3.java
 *         java week1.Day3
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day3 {

    static int HINT = 0;

    /** 秒换算成毫秒 */
    static long toMillis(long seconds) {
        return seconds * 1000L;
    }

    /** 到期时刻。now 是开通时刻的毫秒时间戳，days 是会员天数 */
    static long expireAt(long now, int days) {
        long seconds = (long) days * 24 * 60 * 60;
        return now + toMillis(seconds);
    }

    /** 在 now 这个时刻，会员还有效吗 */
    static boolean isActive(long expireAt, long now) {
        return now < expireAt;
    }

    public static void main(String[] args) {
        final long now = 1794614400000L; // 开通时刻：2026-11-14 00:00:00 UTC
        final long day = 24L * 60 * 60 * 1000; // 一天的毫秒数

        // ====== 检查，不要改 ======
        check("7 天体验卡：刚开通，有效", () -> isActive(expireAt(now, 7), now));
        check("7 天体验卡：第 6 天，有效", () -> isActive(expireAt(now, 7), now + 6 * day));
        check("7 天体验卡：第 8 天，失效", () -> !isActive(expireAt(now, 7), now + 8 * day));
        check("30 天月卡：刚开通，有效", () -> isActive(expireAt(now, 30), now));
        check("30 天月卡：第 29 天，有效", () -> isActive(expireAt(now, 30), now + 29 * day));
        check("30 天月卡：第 31 天，失效", () -> !isActive(expireAt(now, 30), now + 31 * day));
        check("365 天年卡：刚开通，有效", () -> isActive(expireAt(now, 365), now));
        check("365 天年卡：第 364 天，有效", () -> isActive(expireAt(now, 365), now + 364 * day));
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
                if (frame.getClassName().startsWith("week1.Day3")) {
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
            System.out.println("第 3 关通过。接着回答文件末尾的问题。");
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
            "5oqKIGV4cGlyZUF0KG5vdywgMzApIC0gbm93IOaJk+WNsOWHuuadpe+8jOeci+Wug+aYr+WkmuWwkeavq+enkuOAgg==",
            "MzAg5aSp5piv5aSa5bCR5q+r56eS77yfaW50IOacgOWkp+iDveijheWkmuWwke+8nw==",
            "dG9NaWxsaXMg55qE5Y+C5pWw5ZKM6L+U5Zue5YC86YO95pivIGludO+8jOS5mOazleWcqCBpbnQg6YeM5bCx5bey57uP5rqi5Ye65LqG77yM5LmL5ZCO5YaN6L2s5oiQIGxvbmcg5Lmf5pWR5LiN5Zue5p2l44CC"
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 7 天没事，30 天出事。分界线在第几天？先算出来，再在 main 里加一行打印验证。
 * 第25天
 * 2. 修复之前，月卡是一开通就过期，年卡却是刚开通时有效、过些天才过期。
 * 为什么不一样？年卡是第几天过期的？
 * 因为第一天比365天溢出int范围要小。第一天却比30天溢出int范围要大
 * 顺手 在你自己的项目里搜一下 24 * 60 * 60 * 1000，看看乘号前后有没有 int 变量。
 */
