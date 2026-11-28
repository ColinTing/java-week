package com.github.colinting.javaweek.week2;

import java.util.Arrays;

/*
 * Pr3 上线之后。
 *
 * 先别往下看。把 Pr3.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr3Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");
        accepted("正常的三行", 3149, "A001,10.00", "A002,20.50", "A003,0.99");
        accepted("文件末尾多了一个空行", 3050, "A001,10.00", "A002,20.50", "");
        accepted("中间夹着一行只有空格的", 1500, "A001,10.00", "   ", "A002,5.00");
        rejected("第 2 行金额写成了 12.5O（最后是字母 O）", 2, "A001,10.00", "A002,12.5O", "A003,5.00");
        rejected("第 2 行金额有三位小数：10.005", 2, "A001,10.00", "A002,10.005");
        rejected("第 3 行只有订单号，没有金额", 3, "A001,10.00", "A002,5.00", "A003");
        rejected("第 4 行逗号后面是空的", 4, "A001,10.00", "A002,5.00", "A003,1.00", "A004,");
        finish();
    }

    static void accepted(String what, long expected, String... lines) {
        check(what + "：应该算出 " + yuan(expected) + " 元", () -> {
            long actual = Pr3.totalInCents(Arrays.asList(lines));
            if (actual != expected) {
                note = "实际算出 " + yuan(actual) + " 元";
            }
            return actual == expected;
        });
    }

    static void rejected(String what, int lineNo, String... lines) {
        check(what + "：应该报错，并指出是第 " + lineNo + " 行", () -> {
            try {
                long actual = Pr3.totalInCents(Arrays.asList(lines));
                note = "没有任何报错，算出了 " + yuan(actual) + " 元。这一行的钱悄悄不见了";
                return false;
            } catch (IllegalArgumentException e) {
                String message = String.valueOf(e.getMessage());
                if (message.contains("第 " + lineNo + " 行") || message.contains("第" + lineNo + "行")) {
                    return true;
                }
                note = "抛了 " + e.getClass().getSimpleName() + "，但消息里没有“第 " + lineNo + " 行”：" + message;
                return false;
            } catch (RuntimeException e) {
                note = "抛的是 " + e.getClass().getSimpleName() + "，不是 IllegalArgumentException，看不出是哪一行";
                return false;
            }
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
                if (owner.startsWith("Pr3") && !owner.startsWith("Pr3Online")) {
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
            System.out.println("然后去改 Pr3.java，直到这里全部正常。");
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
            "6Zeu6aKYIDHvvIjlv4XpobvmlLnvvIlwYXJzZUFtb3VudCDnlKggY2F0Y2ggKEV4Y2VwdGlvbikg",
            "5oqK5omA5pyJ6Kej5p6Q6ZSZ6K+v5ZCe5o6J77yM6L+U5ZueIDDjgIIKICDlnLrmma/vvJrmn5Dk",
            "uIDooYzph5Hpop3lhpnmiJDkuoYgMTIuNU/vvIzmiJbogIXlpJrkuobkuIDkvY3lsI/mlbDjgIIK",
            "ICDlkI7mnpzvvJrov5nkuIDooYzmjIkgMCDlhYPlhaXotKbvvIzmgLvpop3mgoTmgoTlsJHkuobv",
            "vIzmsqHmnInku7vkvZXmiqXplJnjgILlt67plJnopoHnrYnliLDlr7nkuI3kuIrotKbmiY3kvJro",
            "oqvlj5HnjrDjgIIKICDlu7rorq7vvJrkuI3opoEgY2F0Y2jjgILop6PmnpDlpLHotKXml7bmipsg",
            "SWxsZWdhbEFyZ3VtZW50RXhjZXB0aW9u77yM5bim5LiK6KGM5Y+35ZKM5Y6f5paH44CCCiAg5rOo",
            "6YeK6YeM6K+04oCc5L+d6K+B56iL5bqP55qE5YGl5aOu5oCn4oCd44CC5a+56ZKx5p2l6K+077yM",
            "5oql6ZSZ5omN5piv5YGl5aOu77yM5oKE5oKE566X6ZSZ5LiN5piv44CCCgrpl67popggMu+8iOW/",
            "hemhu+aUue+8ieayoeacieWkhOeQhuepuuihjOWSjOe8uuWtl+auteeahOihjO+8jOebtOaOpeWP",
            "liBmaWVsZHNbMV3jgIIKICDlnLrmma/vvJrmlofku7bmnKvlsL7lpJrkuIDkuKrnqbrooYzjgILn",
            "nJ/lrp7nmoTmlofku7blh6DkuY7pg73ov5nmoLfjgIIKICDlkI7mnpzvvJpBcnJheUluZGV4T3V0",
            "T2ZCb3VuZHNFeGNlcHRpb27vvIzmlbTkuKrku7vliqHmjILmjonvvIzmiqXplJnph4znnIvkuI3l",
            "h7rmmK/lk6rkuIDooYzjgIIKICDlu7rorq7vvJrnqbrooYzot7Pov4fvvJvlrZfmrrXmlbDkuI3l",
            "r7nml7bmipsgSWxsZWdhbEFyZ3VtZW50RXhjZXB0aW9u77yM5bim5LiK6KGM5Y+344CCCgrlj6bl",
            "pJbvvIzmtYvor5XigJzmoLzlvI/plJnor6/nmoTph5Hpop3mjIkgMCDlpITnkIbigJ3miorplJno",
            "r6/nmoTooYzkuLrlhpnmiJDkuobmnJ/mnJvlgLzvvIzlkozpnIDmsYLnrKwgMiDmnaHnn5vnm77j",
            "gIIKCuS7iuWkqeeahOWKqOS9nO+8muebr+S9j+avj+S4gOS4qiBjYXRjaCDlkozmr4/kuIDkuKrp",
            "u5jorqTlgLzjgIIKICDpl67vvJrlh7rplJnnmoTml7blgJnvvIzosIPnlKjmlrnnnIvliLDnmoTm",
            "mK/ku4DkuYjvvJ8KCuWKoOi/m+a4heWNle+8mmNhdGNoIOWQjumdoui3n+edgCByZXR1cm4gMOOA",
            "gXJldHVybiBudWxs44CBcmV0dXJuIOepuumbhuWQiOOAgXJldHVybiB0cnVlIOeahO+8jOS4gOW+",
            "i+WBnOS4i+adpeeci+OAggoK6L+Y5pyJ5LiA5Lu25LqL77ya5Zue5Y676L+Q6KGMIFByM+OAgkFJ",
            "IOmCo+adoeKAnOaMiSAwIOWkhOeQhuKAneeahOa1i+ivleeOsOWcqOS8muaKm+W8guW4uO+8jOWb",
            "oOS4uuWug+acrOadpeWwseWGmemUmeS6huOAguaKiuWug+aUueWvueOAgg=="
    };
}
