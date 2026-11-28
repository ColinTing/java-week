package com.github.colinting.javaweek.week2;

/*
 * Pr1 上线之后。
 *
 * 先别往下看。把 Pr1.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr1Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");
        fee("订单 98.99 元，普通地区", 9899, false, 800);
        fee("订单正好 99.00 元，普通地区", 9900, false, 0);
        fee("订单 200.00 元，普通地区", 20000, false, 0);
        fee("订单 50.00 元，偏远地区", 5000, true, 1800);
        fee("订单正好 99.00 元，偏远地区", 9900, true, 1000);
        fee("订单 200.00 元，偏远地区", 20000, true, 1000);
        finish();
    }

    static void fee(String what, long amount, boolean remote, long expected) {
        check(what + "：运费应该是 " + yuan(expected) + " 元", () -> {
            long actual = Pr1.shippingFee(amount, remote);
            if (actual != expected) {
                note = "实际收了 " + yuan(actual) + " 元";
            }
            return actual == expected;
        });
    }

    // ====== 以下是检查用的小工具。不用看，不要改 ======

    interface Condition {
        boolean holds() throws Exception;
    }

    static int failed = 0;
    static String note = null; // 某种情况出事时的补充说明

    static void check(String what, Condition condition) {
        note = null;
        boolean ok;
        try {
            ok = condition.holds();
        } catch (Exception e) {
            failed++;
            System.out.println("  出事了  " + what);
            System.out.println("          抛了异常：" + e);
            for (StackTraceElement frame : e.getStackTrace()) {
                String owner = frame.getClassName();
                if (owner.startsWith("Pr1") && !owner.startsWith("Pr1Online")) {
                    System.out.println("          出在 " + frame);
                    break;
                }
            }
            return;
        }
        if (!ok) {
            failed++;
        }
        System.out.println((ok ? "  正常    " : "  出事了  ") + what);
        if (!ok && note != null) {
            System.out.println("          " + note);
        }
    }

    static String yuan(long cents) {
        long abs = Math.abs(cents);
        return (cents < 0 ? "-" : "") + (abs / 100) + "." + String.format("%02d", abs % 100);
    }

    static void finish() {
        System.out.println();
        if (failed > 0) {
            System.out.println("有 " + failed + " 种情况出了事。对照你写的审查意见：哪些你提前看到了，哪些漏了？");
            System.out.println("然后去改 Pr1.java，直到这里全部正常。");
            return;
        }
        System.out.println("全部正常。下面是一份参考审查意见，和你写的对比一下。");
        System.out.println();
        StringBuilder encoded = new StringBuilder();
        for (String part : REVIEW) {
            encoded.append(part);
        }
        byte[] raw = java.util.Base64.getDecoder().decode(encoded.toString());
        System.out.println(new String(raw, java.nio.charset.StandardCharsets.UTF_8));
    }

    // 参考审查意见，编了码。全部正常之后会自动打印。
    static final String[] REVIEW = {
            "6Zeu6aKYIDHvvIjlv4XpobvmlLnvvIlzaGlwcGluZ0ZlZSDph4zliKTmlq3ljIXpgq7nlKjnmoTm",
            "mK8gPu+8jOmcgOaxguaYr+KAnOa7oSA5OSDlhYPljIXpgq7igJ3jgIIKICDlnLrmma/vvJrorqLl",
            "jZXph5Hpop3mraPlpb0gOTkuMDAg5YWD44CCCiAg5ZCO5p6c77ya6KKr5pS25LqGIDgg5YWD6L+Q",
            "6LS577yM55So5oi35Lya5p2l5oqV6K+J44CCCiAg5bu66K6u77ya5pS55oiQID4944CC6KGl5Lik",
            "5p2h5rWL6K+V77ya5q2j5aW9IDk5LjAwIOWFg+OAgTk4Ljk5IOWFg+OAggoK6Zeu6aKYIDLvvIjl",
            "v4XpobvmlLnvvInljIXpgq7liIbmlK/nm7TmjqUgcmV0dXJuIDDvvIzlgY/ov5zpmYTliqDotLno",
            "oqvot7Pov4fkuobjgIIKICDlnLrmma/vvJrlgY/ov5zlnLDljLrnmoTljIXpgq7orqLljZXjgIIK",
            "ICDlkI7mnpzvvJrmr4/ljZXlsJHmlLYgMTAg5YWD44CC6ZyA5rGC56ysIDIg5p2h5piO56Gu6K+0",
            "5LqG5YyF6YKu6K6i5Y2V5Lmf6KaB5pS244CCCiAg5bu66K6u77ya5YWI566X5Z+656GA6L+Q6LS5",
            "77yM5YaN57uf5LiA5Yqg6ZmE5Yqg6LS544CCCiAg5Y+m5aSW77yM5rWL6K+V4oCc5YGP6L+c5Zyw",
            "5Yy66K6i5Y2VIDIwMCDlhYPvvIzljIXpgq7igJ3nmoTmnJ/mnJvlgLzmmK8gMO+8jOWSjOmcgOax",
            "guefm+ebvuOAggogIOi/meadoea1i+ivleaYr+eFp+edgOS7o+eggeWGmeeahO+8jOS4jeaYr+eF",
            "p+edgOmcgOaxguWGmeeahO+8jOimgeS4gOi1t+aUueOAggoK5LuK5aSp55qE5Yqo5L2c77ya5YWI",
            "55yL5rWL6K+V44CCCiAg5pyf5pyb5YC86YCQ5p2h5a+56ZyA5rGC77yb6ZyA5rGC6YeM5Ye6546w",
            "55qE5q+P5Liq5pWw5a2X77yM6YO96KaB5pyJ5LiA5p2h5q2j5aW9562J5LqO5a6D55qE5rWL6K+V",
            "44CCCgrliqDov5vmuIXljZXvvJrmtYvor5Xlhajnu7/vvIzlj6ror7TmmI7ku6PnoIHlkozmtYvo",
            "r5XkuIDoh7TvvIzkuI3or7TmmI7ku6PnoIHlkozpnIDmsYLkuIDoh7TjgIIKCui/mOacieS4gOS7",
            "tuS6i++8muWbnuWOu+i/kOihjCBQcjHjgIJBSSDpgqPmnaHlhpnplJnnmoTmtYvor5XnjrDlnKjl",
            "upTor6XlpLHotKXkuobvvIzmiorlroPnmoTmnJ/mnJvlgLzmlLnlr7njgII="
    };
}
