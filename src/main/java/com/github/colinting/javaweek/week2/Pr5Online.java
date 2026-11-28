package com.github.colinting.javaweek.week2;

/*
 * Pr5 上线之后。
 *
 * 先别往下看。把 Pr5.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr5Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");
        split("两件各 50.00 元，优惠 20.00 元", 2000, 5000, 5000);
        split("三件各 100.00 元，优惠 10.00 元", 1000, 10000, 10000, 10000);
        split("33.33 / 33.33 / 33.34 元，优惠 10.00 元", 1000, 3333, 3333, 3334);
        split("99.00 元和 1.00 元，优惠 0.50 元", 50, 9900, 100);
        split("三件各 0.01 元，优惠 0.02 元", 2, 1, 1, 1);
        split("四件各 0.01 元，优惠 0.02 元", 2, 1, 1, 1, 1);
        split("只有一件 88.00 元，优惠 5.00 元", 500, 8800);
        split("两件赠品都是 0 元，优惠 0 元", 0, 0, 0);
        finish();
    }

    static void split(String what, long discount, long... items) {
        check(what, () -> {
            long[] result = Pr5.allocate(items.clone(), discount);
            note = problemWith(items, discount, result);
            return note == null;
        });
    }

    /** 分得没问题返回 null，否则说出哪里不对 */
    static String problemWith(long[] items, long discount, long[] result) {
        if (result == null || result.length != items.length) {
            return "应该返回 " + items.length + " 个数";
        }
        long sum = 0;
        for (int i = 0; i < items.length; i++) {
            if (result[i] < 0) {
                return "第 " + (i + 1) + " 件分到了负数：" + yuan(result[i]) + " 元。分法：" + describe(result);
            }
            if (result[i] > items[i]) {
                return "第 " + (i + 1) + " 件只有 " + yuan(items[i]) + " 元，却分到 " + yuan(result[i])
                        + " 元优惠。分法：" + describe(result);
            }
            sum += result[i];
        }
        if (sum != discount) {
            return "分出去的加起来是 " + yuan(sum) + " 元，优惠总额是 " + yuan(discount) + " 元。分法：" + describe(result);
        }
        return null;
    }

    static String describe(long[] values) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                text.append(" / ");
            }
            text.append(yuan(values[i]));
        }
        return text.toString();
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
                if (owner.startsWith("Pr5") && !owner.startsWith("Pr5Online")) {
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
            System.out.println("然后去改 Pr5.java，直到这里全部正常。");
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
            "6Zeu6aKY77yI5b+F6aG75pS577yJ5q+P5Lu25ZWG5ZOB5ZCE6Ieq5Zub6IiN5LqU5YWl77yM5Yqg",
            "6LW35p2l5LiN5L+d6K+B562J5LqO5LyY5oOg5oC76aKd44CCCiAg5Zy65pmv77ya5LiJ5Lu25ZCE",
            "IDEwMCDlhYPvvIzkvJjmg6AgMTAg5YWD44CC5q+P5Lu25YiG5YiwIDMuMzMg5YWD77yM5Yqg6LW3",
            "5p2lIDkuOTkg5YWD44CCCiAg5ZCO5p6c77ya5bCR5o6J55qE6YKj5LiA5YiG6ZKx5rKh5pyJ552A",
            "6JC977yM6YOo5YiG6YCA5qy+5pe277yM6YCA5qy+5oC76aKd5ZKM55So5oi35a6e5LuY5a+55LiN",
            "5LiK44CCCiAgICAgICAg5Y+N6L+H5p2l5Lmf5pyJ77ya5LiJ5Lu25ZCEIDEg5YiG6ZKx44CB5LyY",
            "5oOgIDIg5YiG6ZKx77yM5q+P5Lu25YiG5YiwIDEg5YiG77yM5aSa5YiG5Ye65Y67IDEg5YiG44CC",
            "CiAg5bu66K6u77ya5YWo56iL55So5pW05pWw5YiG44CC5YWI5ZCE6Ieq5ZCR5LiL5Y+W5pW077yM",
            "5YaN5oqK5Ymp5LiL55qE5Yeg5YiG6ZKx5LiA5YiG5LiA5YiG5Y+R5Ye65Y6744CCCiAg5rOo6YeK",
            "5YaZ55qE5piv4oCc5Zub6IiN5LqU5YWl5Yiw5YiG77yM5L+d6K+B57K+5bqm4oCd77yM6ICM5Zub",
            "6IiN5LqU5YWl5q2j5piv6Zeu6aKY55qE5p2l5rqQ44CCCiAg5rWL6K+V55So55qE5YWo5piv6IO9",
            "5pW06Zmk55qE5pWw5a2X77yM5omA5Lul5rWL5LiN5Ye65p2l44CCCgrkv67nmoTml7blgJnov5jm",
            "nInkuKTkuKrlnZHvvJoKICDigJzmnIDlkI7kuIDku7bmi7/liankuIvnmoTigJ3vvIzmnInml7bk",
            "vJrorqnmnIDlkI7kuIDku7bliIbliLDotJ/mlbDvvIzmiJbogIXotoXov4flroPoh6rlt7HnmoTp",
            "h5Hpop3jgIIKICDmlLnmiJDmlbTmlbDpmaTms5XkuYvlkI7vvIzllYblk4HmgLvpop3kuLogMCDm",
            "l7bkvJrpmaTku6Xpm7bjgIIKCuS7iuWkqeeahOWKqOS9nO+8muWFiOWGmeS4jeWPmOmHj++8jOWG",
            "jeaNouS4gOe7hOmavueci+eahOaVsOWtl+OAggogIOS4jeWPmOmHj++8muWKoOi1t+adpeetieS6",
            "juaAu+mine+8m+avj+S4gOmhueS4jei2iueVjOOAggogIOmavueci+eahOaVsOWtl++8mjDjgIEx",
            "44CB6Zmk5LiN5bC955qE5pWw44CB5Yeg5Liq5LiA5qih5LiA5qC355qE5pWw44CCCgrliqDov5vm",
            "uIXljZXvvJrnnIvliLDigJzmr4/kuIDpobnlkIToh6roiI3lhaXigJ3vvIzlsLHljrvnrpfliqDo",
            "tbfmnaXov5jlr7nkuI3lr7njgII="
    };
}
