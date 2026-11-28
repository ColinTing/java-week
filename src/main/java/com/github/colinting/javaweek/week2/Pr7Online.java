package com.github.colinting.javaweek.week2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;

/*
 * Pr7 上线之后。
 *
 * 先别往下看。把 Pr7.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr7Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");
        final LocalDate day = LocalDate.of(2026, 11, 16);

        check("普通的一天：三位用户各下一单", () -> {
            Pr7.Report r = Pr7.dailyReport(day, Arrays.asList(
                    new Pr7.Order("A1", 1001L, 150000),
                    new Pr7.Order("A2", 1002L, 20000),
                    new Pr7.Order("A3", 8L, 300000)));
            return "2026-11-16 销售日结".equals(r.title) && r.totalInCents == 470000
                    && r.maxOrderInCents == 300000 && r.bigCustomers.equals(Arrays.asList(1001L));
        });

        check("用户 1001 当天下了两单（600.00 + 400.00）：合计应该是 1000.00 元", () -> {
            Pr7.Report r = Pr7.dailyReport(day, Arrays.asList(
                    new Pr7.Order("A1", 1001L, 60000),
                    new Pr7.Order("A2", 1002L, 5000),
                    new Pr7.Order("A3", 1001L, 40000)));
            Long sum = r.totalByUser.get(1001L);
            boolean ok = sum != null && sum == 100000;
            if (!ok) {
                note = "用户 1001 的合计是 " + sum;
            }
            return ok;
        });

        check("用户 1005 当天消费正好 1000.00 元：应该在大客户名单里", () -> {
            Pr7.Report r = Pr7.dailyReport(day, Arrays.asList(
                    new Pr7.Order("A1", 1005L, 100000)));
            if (!r.bigCustomers.contains(1005L)) {
                note = "名单是 " + r.bigCustomers;
            }
            return r.bigCustomers.contains(1005L);
        });

        check("员工 20001 当天消费 5000.00 元：员工不计入大客户名单", () -> {
            Pr7.Report r = Pr7.dailyReport(day, Arrays.asList(
                    new Pr7.Order("A1", 20001L, 500000),
                    new Pr7.Order("A2", 1001L, 150000)));
            boolean ok = !r.bigCustomers.contains(20001L) && r.bigCustomers.contains(1001L);
            if (!ok) {
                note = "名单是 " + r.bigCustomers;
            }
            return ok;
        });

        check("2026 年 12 月 31 日的日结：标题应该是 2026-12-31 销售日结", () -> {
            Pr7.Report r = Pr7.dailyReport(LocalDate.of(2026, 12, 31), Arrays.asList(
                    new Pr7.Order("A1", 1001L, 150000)));
            if (!"2026-12-31 销售日结".equals(r.title)) {
                note = "标题是 " + r.title;
            }
            return "2026-12-31 销售日结".equals(r.title);
        });

        check("当天一笔订单都没有：报告照常生成，总额和最大单笔是 0，名单为空", () -> {
            Pr7.Report r = Pr7.dailyReport(day, new ArrayList<Pr7.Order>());
            return "2026-11-16 销售日结".equals(r.title) && r.totalInCents == 0 && r.maxOrderInCents == 0
                    && r.totalByUser.isEmpty() && r.bigCustomers.isEmpty();
        });
        finish();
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
                if (owner.startsWith("Pr7") && !owner.startsWith("Pr7Online")) {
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
            System.out.println("然后去改 Pr7.java，直到这里全部正常。");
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
            "5LiA5YWxIDUg5Liq6Zeu6aKY44CCCgrpl67popggMe+8iOW/hemhu+aUue+8iXRvdGFsQnlVc2Vy",
            "IOeUqOeahOaYr+S4pOS4quWPguaVsOeahCBDb2xsZWN0b3JzLnRvTWFw44CCCiAg5Zy65pmv77ya",
            "5ZCM5LiA5Liq55So5oi35b2T5aSp5LiL5LqG5Lik5Y2V44CCCiAg5ZCO5p6c77ya5oqbIElsbGVn",
            "YWxTdGF0ZUV4Y2VwdGlvbjogRHVwbGljYXRlIGtlee+8jOaXpee7k+S7u+WKoeaVtOS4quWksei0",
            "peOAggogIOW7uuiuru+8muWKoOesrOS4ieS4quWPguaVsCBMb25nOjpzdW3vvIzmiJbogIXmlLnn",
            "lKggZ3JvdXBpbmdCeSDphY0gc3VtbWluZ0xvbmfjgIIKCumXrumimCAy77yI5b+F6aG75pS577yJ",
            "5aSn5a6i5oi36Zeo5qeb55So55qE5pivID7vvIzpnIDmsYLmmK/igJzmu6EgMTAwMCDlhYPigJ3j",
            "gIIKICDlnLrmma/vvJrlvZPml6XmtojotLnmraPlpb0gMTAwMC4wMCDlhYPjgILlkI7mnpzvvJrm",
            "vI/mjonov5nkvY3lpKflrqLmiLfjgILlu7rorq7vvJrmlLnmiJAgPj3jgIIKCumXrumimCAz77yI",
            "5b+F6aG75pS577yJaXNTdGFmZiDnlKggPT0g5q+U6L6D5Lik5LiqIExvbmfjgIIKICDlnLrmma/v",
            "vJrlkZjlt6XnmoTnlKjmiLcgSUQg5aSn5LqOIDEyN++8jOavlOWmgiAyMDAwMeOAguWQjuaenO+8",
            "muWRmOW3peiiq+eul+i/m+S6huWkp+WuouaIt+WQjeWNleOAggogIOa1i+ivlemHjOeUqOeahOWR",
            "mOW3pSBJRCDmmK8gOO+8jOato+WlveiQveWcqOe8k+WtmOiMg+WbtOmHjO+8jOaJgOS7pea1i+S4",
            "jeWHuuadpeOAggogIOW7uuiuru+8mueUqCBlcXVhbHPvvIzmiJbogIXnm7TmjqXlhpkgU1RBRkZf",
            "SURTLmNvbnRhaW5zKHVzZXJJZCnjgIIKCumXrumimCA077yI5b+F6aG75pS577yJ5qCH6aKY55qE",
            "5pel5pyf5qC85byP5pivIFlZWVktTU0tZGTjgIIKICDlnLrmma/vvJrmr4/lubTmnIDlkI7lh6Dl",
            "pKnjgILlkI7mnpzvvJoyMDI2LTEyLTMxIOeahOaXpee7k++8jOagh+mimOWGmeaIkOS6hiAyMDI3",
            "LTEyLTMx44CC5bu66K6u77ya5pS55oiQIHl5eXnjgIIKCumXrumimCA177yI5b+F6aG75pS577yJ",
            "5pyA5aSn5Y2V56yU55So55qE5pivIG1heCgpLmdldEFzTG9uZygp44CCCiAg5Zy65pmv77ya5b2T",
            "5aSp5LiA56yU6K6i5Y2V6YO95rKh5pyJ44CCCiAg5ZCO5p6c77ya5oqbIE5vU3VjaEVsZW1lbnRF",
            "eGNlcHRpb27jgILpnIDmsYLnrKwgNiDmnaHopoHmsYLov5nnp43mg4XlhrXnhafluLjnlJ/miJDm",
            "iqXlkYrjgIIKICDlu7rorq7vvJptYXgoKS5vckVsc2UoMCnjgIIKCumXrumimCAzIOWSjOmXrumi",
            "mCA0IOaYr+esrOS4gOWRqOeahOesrCAxIOWFs+WSjOesrCA0IOWFs++8jOaNouS6huS4gOi6q+ih",
            "o+acjeOAguS9oOiupOWHuuadpeS6huWQl++8nwoK56ys5LiA5q2l5L2g5YaZ5LiL5LqG5Yeg5Liq",
            "77yf5ryP5o6J55qE6YKj5Yeg5Liq77yM55yL55yL5ZCE6Ieq5bGe5LqO5ZOq5Liq5Yqo5L2c77ya",
            "CiAg6Zeu6aKYIDHjgIE177ya5o2i6Zq+55yL55qE5pWw5a2X77yI6YeN5aSN55qE55So5oi344CB",
            "56m65YiX6KGo77yJ44CCCiAg6Zeu6aKYIDLvvJrlhYjnnIvmtYvor5XvvIjpl6jmp5vpgqPkuKrm",
            "lbDmnInmsqHmnInooqvmtYvliLDvvInjgIIKICDpl67popggM+OAgTTvvJrmtYvor5XmlbDmja7l",
            "pKrigJzkuZbigJ3vvIjlsI8gSUTjgIHlubTkuK3nmoTml6XmnJ/vvInjgIIKCuWKoOi/m+a4heWN",
            "le+8mkNvbGxlY3RvcnMudG9NYXAg5rKh5pyJ56ys5LiJ5Liq5Y+C5pWw77ybT3B0aW9uYWwg55u0",
            "5o6lIGdldOOAggrov5nkuKTnp43lhpnms5XlubPml7bmsqHkuovvvIzmlbDmja7kuIDnibnmrorl",
            "sLHmipvlvILluLjjgII="
    };
}
