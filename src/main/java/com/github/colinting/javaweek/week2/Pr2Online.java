package com.github.colinting.javaweek.week2;

/*
 * Pr2 上线之后。
 *
 * 先别往下看。把 Pr2.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr2Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");

        check("正常回调：订单变成已支付，199.00 元得 199 积分", () -> {
            Pr2.PaymentService s = fresh();
            boolean ok = s.onPaid("A1", 19900);
            return ok && "PAID".equals(s.orders.get("A1").status) && s.pointsOf("u1") == 199;
        });

        check("网络抖动，同一条回调收到了两次：积分只能加一次", () -> {
            Pr2.PaymentService s = fresh();
            s.onPaid("A1", 19900);
            s.onPaid("A1", 19900);
            if (s.pointsOf("u1") != 199) {
                note = "用户拿到了 " + s.pointsOf("u1") + " 积分，应该是 199";
            }
            return s.pointsOf("u1") == 199;
        });

        check("回调金额 1.00 元，订单金额 199.00 元：不处理，返回 false", () -> {
            Pr2.PaymentService s = fresh();
            boolean ok = s.onPaid("A1", 100);
            String status = s.orders.get("A1").status;
            boolean untouched = !ok && "CREATED".equals(status) && s.pointsOf("u1") == 0;
            if (!untouched) {
                note = "返回了 " + ok + "，订单状态是 " + status + "，用户拿到 " + s.pointsOf("u1") + " 积分";
            }
            return untouched;
        });

        check("先来一条金额不对的回调，再来一条金额正确的：第二条正常处理", () -> {
            Pr2.PaymentService s = fresh();
            s.onPaid("A1", 100);
            boolean ok = s.onPaid("A1", 19900);
            boolean good = ok && "PAID".equals(s.orders.get("A1").status) && s.pointsOf("u1") == 199;
            if (!good) {
                note = "第二条返回了 " + ok + "，用户一共拿到 " + s.pointsOf("u1") + " 积分，应该是 199";
            }
            return good;
        });

        check("订单不存在：返回 false", () -> !fresh().onPaid("NOPE", 100));
        finish();
    }

    static Pr2.PaymentService fresh() {
        Pr2.PaymentService s = new Pr2.PaymentService();
        s.addOrder(new Pr2.Order("A1", "u1", 19900));
        return s;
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
                if (owner.startsWith("Pr2") && !owner.startsWith("Pr2Online")) {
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
            System.out.println("然后去改 Pr2.java，直到这里全部正常。");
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
            "6Zeu6aKYIDHvvIjlv4XpobvmlLnvvInmsqHmnInmoKHpqozlm57osIPph5Hpop3jgILpnIDmsYLn",
            "rKwgMyDmnaHmsqHmnInlrp7njrDjgIIKICDlnLrmma/vvJrlm57osIPph4znmoTph5Hpop3mmK8g",
            "MS4wMCDlhYPvvIzorqLljZXph5Hpop3mmK8gMTk5LjAwIOWFg+OAggogIOWQjuaenO+8muiuouWN",
            "leeFp+agt+iiq+agh+aIkOW3suaUr+S7mO+8jOetieS6juiKsSAxIOWFg+S5sOi1sOS6hiAxOTkg",
            "5YWD55qE5Lic6KW/44CCCiAg5bu66K6u77ya5Zue6LCD6YeR6aKd5ZKM6K6i5Y2V6YeR6aKd5LiN",
            "5LiA6Ie05pe255u05o6l6L+U5ZueIGZhbHNl77yM5LuA5LmI6YO95LiN5pS544CCCgrpl67popgg",
            "Mu+8iOW/hemhu+aUue+8ieayoeacieWkhOeQhumHjeWkjeWbnuiwg+OAgumcgOaxguesrCA0IOad",
            "oeayoeacieWunueOsOOAggogIOWcuuaZr++8muaUr+S7mOW5s+WPsOaKiuWQjOS4gOadoeWbnuiw",
            "g+WPkeS6huS4pOasoeOAggogIOWQjuaenO+8muenr+WIhuWKoOS6huS4pOasoeOAggogIOW7uuiu",
            "ru+8muiuouWNleW3sue7j+aYryBQQUlEIOaXtu+8jOS4jeWGjeWKoOenr+WIhuOAggoKQUkg55qE",
            "5o+Q5Lqk6K+05piO5Y+q5o+Q5LqG54q25oCB5pu05paw44CB56ev5YiG44CB6K6i5Y2V5LiN5a2Y",
            "5Zyo77yM5a+556ysIDPjgIE0IOadoeWPquWtl+acquaPkOOAggror7TmmI7ph4zmsqHmj5DliLDn",
            "moTpnIDmsYLvvIzlpJrljYrlsLHmmK/msqHlgZrjgIIKCuS7iuWkqeeahOWKqOS9nO+8mumcgOax",
            "gumAkOWPpeWvueS7o+eggeOAggogIOavj+WPpeivnemDveimgeaJvuWIsOWunueOsOWug+eahOmC",
            "o+S4gOihjO+8jOaJvuS4jeWIsOWwseaYr+a8j+S6huOAggoK5Yqg6L+b5riF5Y2V77ya5Yeh5piv",
            "4oCc5pS25Yiw6YCa55+l5bCx5pS554q25oCB44CB5Yqg6ZKx44CB5Yqg56ev5YiG4oCd55qE5Luj",
            "56CB77yM6YO96Zeu5LiA5Y+l77ya5ZCM5LiA5p2h6YCa55+l5p2l5Lik5qyh5Lya5oCO5qC377yf"
    };
}
