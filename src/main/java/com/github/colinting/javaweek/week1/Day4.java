package com.github.colinting.javaweek.week1;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/*
 * 第 4 关　12 月 31 日的日报
 *
 * 场景　每天生成一份销售日报，标题是“日期 + 销售日报”。
 * 现象　财务反馈：每年最后几天，日报标题上的年份会多出一年，元旦一过又好了。平时全是对的。
 * 任务　让 main 里的检查全部通过，然后回答文件末尾的问题。
 *
 * 规则　先自己看十分钟。文档随便查，搜索随便用。概念可以问 AI，这份代码不许交给它。
 * 运行　放进任意 Java 项目的 src 目录（默认包），直接运行 main。或者命令行：
 *         javac -encoding UTF-8 week1.Day4.java
 *         java week1.Day4
 * 卡住　把下面的 HINT 改成 1 再运行，会多打印一条提示。不够再改成 2、3。
 */
public class Day4 {

    static int HINT = 3;

    /** 模拟配置中心 */
    static final Map<String, String> CONFIG = new HashMap<String, String>();

    static {
        CONFIG.put("report.title.suffix", "销售日报");
        CONFIG.put("report.date.pattern", "yyyy-MM-dd");
        CONFIG.put("report.page.size", "50");
    }

    static String reportTitle(LocalDate day) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                CONFIG.get("report.date.pattern"), Locale.CHINA);
        return formatter.format(day) + " " + CONFIG.get("report.title.suffix");
    }

    public static void main(String[] args) {
        // ====== 检查，不要改 ======
        checkTitle(LocalDate.of(2025, 6, 18), "2025-06-18 销售日报");
        checkTitle(LocalDate.of(2025, 12, 15), "2025-12-15 销售日报");
        checkTitle(LocalDate.of(2024, 12, 31), "2024-12-31 销售日报");
        checkTitle(LocalDate.of(2025, 12, 31), "2025-12-31 销售日报");
        checkTitle(LocalDate.of(2026, 1, 1), "2026-01-01 销售日报");
        finish();
    }

    static void checkTitle(LocalDate day, String expected) {
        String actual = reportTitle(day);
        check(day + " 的标题应该是 [" + expected + "]，实际是 [" + actual + "]",
                () -> expected.equals(actual));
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
                if (frame.getClassName().startsWith("week1.Day4")) {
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
            System.out.println("第 4 关通过。接着回答文件末尾的问题。");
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
            "5Lyg6L+b5Y6755qE5pel5pyf5piv5a+555qE77yM5Ye65p2l55qE5a2X56ym5Liy5bm05Lu95LiN5a+544CC6YKj5bCx5Y+q5Ymp5qC85byP5YyW6L+Z5LiA5q2l44CC",
            "5qC85byP5YyW55So55qEIHBhdHRlcm4g5LiN5Zyo5Luj56CB6YeM77yM5ZyoIENPTkZJRyDph4zjgILlr7nnhacgRGF0ZVRpbWVGb3JtYXR0ZXIg55qE5paH5qGj77yM5LiA5Liq5a2X5q+N5LiA5Liq5a2X5q+N5Zyw55yL44CC",
            "5aSn5YaZIFkg5pivIHdlZWstYmFzZWQteWVhcu+8mui/meS4gOWkqeaJgOWcqOeahOmCo+S4gOWRqOeul+WTquS4gOW5tOOAguWwj+WGmSB5IOaJjeaYr+aXpeWOhuS4iueahOW5tOOAgg=="
    };
}

/*
 * 过关之后，回答这几个问题（写在纸上，或者直接写在这里）：
 *
 * 1. 日期格式里，大写 Y 和小写 y 各是什么意思？
 * 大写 Y 是 week-based-year：这一天所在的那一周算哪一年。小写 y 才是日历上的年
 * 2. 预言：修复之前，2025 年 12 月里哪几天的标题会出错？写下来，再写个循环验证。
 * 2025-12-29 2025-12-30 2025-12-31
 * 3. 这个 bug 为什么一年里只出现几天，而且每年出现的天数还不一样？
 * 因为只有一年中的最后一个月最后几天可能一周中跨了不同的年
 * 顺手 在你自己的项目和配置文件里搜一下 YYYY。离今年的最后一周还有一个多月。
 */
