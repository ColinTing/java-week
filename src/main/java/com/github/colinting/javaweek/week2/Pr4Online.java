package com.github.colinting.javaweek.week2;

/*
 * Pr4 上线之后。
 *
 * 先别往下看。把 Pr4.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr4Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");
        scene("alice 取消自己已支付的订单：成功，退 1 笔",
                Pr4.Status.PAID, "alice", 1, true, Pr4.Status.CANCELLED, 1);
        scene("bob 拿到了 alice 的订单号，替她点了取消：应该拒绝",
                Pr4.Status.PAID, "bob", 1, false, Pr4.Status.PAID, 0);
        scene("alice 手抖，连点了两次取消：只能退 1 笔",
                Pr4.Status.PAID, "alice", 2, true, Pr4.Status.CANCELLED, 1);
        scene("alice 取消一笔还没付款的订单：可以取消，但没有钱可退",
                Pr4.Status.CREATED, "alice", 1, true, Pr4.Status.CANCELLED, 0);
        scene("alice 取消一笔已发货的订单：应该拒绝，走售后",
                Pr4.Status.SHIPPED, "alice", 1, false, Pr4.Status.SHIPPED, 0);
        scene("alice 取消一笔已完成的订单：应该拒绝",
                Pr4.Status.COMPLETED, "alice", 1, false, Pr4.Status.COMPLETED, 0);
        scene("订单不存在：返回 false",
                null, "alice", 1, false, null, 0);
        finish();
    }

    /** 订单属于 alice，初始状态 initial；who 连点 clicks 次取消 */
    static void scene(String what, Pr4.Status initial, String who, int clicks,
            boolean expectedFirst, Pr4.Status expectedStatus, int expectedRefunds) {
        check(what, () -> {
            Pr4.OrderService s = new Pr4.OrderService();
            if (initial != null) {
                s.addOrder(new Pr4.Order("A1", "alice", 19900, initial));
            }
            boolean first = s.cancel("A1", who);
            for (int i = 1; i < clicks; i++) {
                s.cancel("A1", who);
            }
            Pr4.Status status = initial == null ? null : s.orders.get("A1").status;
            long refunded = 0;
            for (Pr4.Refund refund : s.refunds) {
                refunded += refund.amountInCents;
            }
            boolean ok = first == expectedFirst && status == expectedStatus && s.refunds.size() == expectedRefunds;
            if (!ok) {
                note = "返回了 " + first + "，订单状态是 " + status
                        + "，退款 " + s.refunds.size() + " 笔，共 " + yuan(refunded) + " 元";
            }
            return ok;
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
                if (owner.startsWith("Pr4") && !owner.startsWith("Pr4Online")) {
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
            System.out.println("然后去改 Pr4.java，直到这里全部正常。");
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
            "6Zeu6aKYIDHvvIjlv4XpobvmlLnvvIljYW5jZWwg5rKh5pyJ5qCh6aqM6K6i5Y2V5piv5LiN5piv",
            "6L+Z5Liq55So5oi355qE44CC5Y+C5pWwIHVzZXJJZCDmoLnmnKzmsqHmnInooqvnlKjliLDjgIIK",
            "ICDlnLrmma/vvJpib2Ig5ou/552AIGFsaWNlIOeahOiuouWNleWPt+iwg+eUqOWPlua2iOOAggog",
            "IOWQjuaenO+8muS7u+S9leS6uumDveiDveWPlua2iOWIq+S6uueahOiuouWNleW5tuinpuWPkemA",
            "gOasvuOAgui/meWPq+awtOW5s+i2iuadg+OAggogIOW7uuiuru+8mm9yZGVyLnVzZXJJZCDlkowg",
            "dXNlcklkIOS4jeS4gOiHtOaXtui/lOWbniBmYWxzZeOAggoK6Zeu6aKYIDLvvIjlv4XpobvmlLnv",
            "vIljYW5jZWwg5LiN55yL6K6i5Y2V5b2T5YmN55qE54q25oCB77yM5LiA5b6L5pS55oiQIENBTkNF",
            "TExFRCDlubbpgIDmrL7jgIIKICDmnKrmlK/ku5jnmoTorqLljZXvvJrmsqHmlLbov4fpkrHvvIzl",
            "jbTpgIDkuobkuIDnrJTpkrHlh7rljrvjgIIKICDlt7Llj5HotKfjgIHlt7LlrozmiJDnmoTorqLl",
            "jZXvvJrotKflt7Lnu4/lj5HkuobvvIzpkrHlj4jpgIDkuobjgIIKICDlt7Llj5bmtojnmoTorqLl",
            "jZXlho3ngrnkuIDmrKHvvJrpgIDkuobkuKTnrJTjgIIKICDlu7rorq7vvJrlj6rmnIkgQ1JFQVRF",
            "RCDlkowgUEFJRCDog73lj5bmtojvvJvlj6rmnIkgUEFJRCDpnIDopoHpgIDmrL7vvJvlhbbkvZnn",
            "irbmgIHov5Tlm54gZmFsc2XjgIIKCumXrumimCAyIOmHjOacieS4pOadoeinhOWIme+8iOacquaU",
            "r+S7mOS4jemAgOasvuOAgeWPkei0p+WQjuS4jeiDveWPlua2iO+8ie+8jOmcgOaxgumHjOS4gOS4",
            "quWtl+mDveayoeWGmeOAggpBSSDkuI3nn6XpgZPvvIzkuZ/kuI3kvJrmnaXpl67jgILnn6XpgZPo",
            "v5nkupvnmoTkurrmmK/kvaDjgIIKCuS7iuWkqeeahOWKqOS9nO+8mumXruKAnOiwgeOAgeWvueiw",
            "geOAgeWcqOS7gOS5iOeKtuaAgeS4i+KAneOAggogIOaKiuaJgOacieeKtuaAgeWIl+aIkOS4gOW8",
            "oOihqO+8jOmAkOS4quWhq+i/meS4quaTjeS9nOivpeaAjuagt+OAggoK5Yqg6L+b5riF5Y2V77ya",
            "5pa55rOV5pS25LqGIHVzZXJJZCDljbTmsqHnlKjkuIrvvIzlhYjmgIDnlpHotormnYPjgIJJREUg",
            "6YeM5Y+Y54Gw55qE5Y+C5pWw5bCx5piv57q/57Si44CC"
    };
}
