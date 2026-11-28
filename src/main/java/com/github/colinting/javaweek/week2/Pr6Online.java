package com.github.colinting.javaweek.week2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * Pr6 上线之后。
 *
 * 先别往下看。把 Pr6.java 审完、意见写好，再来运行这个文件。
 * 这里列的是这份代码上线后会遇到的真实情况。
 */
public class Pr6Online {

    public static void main(String[] args) {
        System.out.println("上线之后：");

        check("3 个人先后来抢 2 件：前两个抢到，第三个没抢到", () -> {
            Pr6.SeckillService s = new Pr6.SeckillService();
            s.setStock("SKU-1", 2);
            boolean a = s.buy("SKU-1", "u1");
            boolean b = s.buy("SKU-1", "u2");
            boolean c = s.buy("SKU-1", "u3");
            return a && b && !c && s.stockOf("SKU-1") == 0;
        });

        check("只剩最后 1 件，两个人同时下单：只能有 1 个人抢到", () -> {
            int winners = lastOne();
            if (winners != 1) {
                note = "有 " + winners + " 个人抢到了，可库存只有 1 件";
            }
            return winners == 1;
        });

        check("1000 件库存，8 个线程一起抢：正好卖出 1000 件，库存归零", () -> {
            int[] result = stampede();
            boolean ok = result[0] == 1000 && result[1] == 0;
            if (!ok) {
                note = "卖出了 " + result[0] + " 件，库存显示还剩 " + result[1] + " 件";
            }
            return ok;
        });
        finish();
    }

    /** 两个线程都走到风控那一步之后，再一起往下走。返回抢到的人数 */
    static int lastOne() throws Exception {
        final Pr6.SeckillService s = new Pr6.SeckillService();
        s.setStock("SKU-1", 1);
        final CyclicBarrier together = new CyclicBarrier(2);
        s.risk = userId -> {
            try {
                together.await(1000, TimeUnit.MILLISECONDS);
            } catch (Exception ignored) {
                // 等不到另一个人，就自己往下走
            }
            return true;
        };
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Boolean> a = pool.submit((Callable<Boolean>) () -> s.buy("SKU-1", "alice"));
            Future<Boolean> b = pool.submit((Callable<Boolean>) () -> s.buy("SKU-1", "bob"));
            return (a.get(10, TimeUnit.SECONDS) ? 1 : 0) + (b.get(10, TimeUnit.SECONDS) ? 1 : 0);
        } finally {
            pool.shutdownNow();
        }
    }

    /** 8 个线程各抢 500 次。返回 {卖出件数, 剩余库存} */
    static int[] stampede() throws Exception {
        final Pr6.SeckillService s = new Pr6.SeckillService();
        s.setStock("SKU-1", 1000);
        final AtomicInteger sold = new AtomicInteger();
        final CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<?>> all = new ArrayList<Future<?>>();
        try {
            for (int t = 0; t < 8; t++) {
                final String user = "user-" + t;
                all.add(pool.submit(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        return;
                    }
                    for (int i = 0; i < 500; i++) {
                        if (s.buy("SKU-1", user)) {
                            sold.incrementAndGet();
                        }
                    }
                }));
            }
            start.countDown();
            for (Future<?> one : all) {
                one.get(30, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
        return new int[] { sold.get(), s.stockOf("SKU-1") };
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
                if (owner.startsWith("Pr6") && !owner.startsWith("Pr6Online")) {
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
            System.out.println("然后去改 Pr6.java，直到这里全部正常。");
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
            "6Zeu6aKY77yI5b+F6aG75pS577yJYnV5IOWFiOivu+W6k+WtmO+8jOWGjeWBmumjjuaOp++8jOac",
            "gOWQjuWGmeW6k+WtmOOAgui/meS4ieatpeS4jeaYr+S4gOS4quaVtOS9k+OAggogIOWcuuaZr++8",
            "muWPquWJqSAxIOS7tu+8jOS4pOS4quS6uuWQjOaXtuS4i+WNleOAguS4pOS4que6v+eoi+mDveiv",
            "u+WIsOW6k+WtmOaYryAx77yM6YO96YCa6L+H5LqG5Yik5pat77yM6YO96L+U5ZueIHRydWXjgIIK",
            "ICDlkI7mnpzvvJrotoXljZbjgILlupPlrZggMSDku7bvvIzljZblh7ogMiDku7bjgIIKICDlu7ro",
            "rq7vvJrmiorigJzliKTmlq3lupPlrZjlpJ/kuI3lpJ/igJ3lkozigJzmiaPlh4/igJ3lgZrmiJDk",
            "uIDkuKrkuI3lj6/liIblibLnmoTmk43kvZzjgIIKICAgICAgICDpo47mjqfov5nnp43mhaLosIPn",
            "lKjmlL7liLDov5nkuKrmk43kvZzlpJbpnaLvvIzlhYjlgZrlrozvvIzlho3ljrvmiaPlupPlrZjj",
            "gIIKICDms6jph4rlhpnnmoTmmK/igJzkvb/nlKggQ29uY3VycmVudEhhc2hNYXAg5L+d6K+B57q/",
            "56iL5a6J5YWo4oCd44CCCiAgQ29uY3VycmVudEhhc2hNYXAg5Y+q5L+d6K+B5Y2V54us5LiA5qyh",
            "IGdldOOAgeWNleeLrOS4gOasoSBwdXQg5piv5a6J5YWo55qE77yMCiAg5LiN5L+d6K+BIGdldCDl",
            "kozlkI7pnaLpgqPmrKEgcHV0IOS5i+mXtOayoeacieS6uuaPkui/m+adpeOAggogIOa1i+ivleWF",
            "qOaYr+S4gOS4quS6uuS4gOS4quS6uuaMiemhuuW6j+adpeeahO+8jOaJgOS7pea1i+S4jeWHuuad",
            "peOAggoK5YaN5b6A5LiL5oOz5LiA5bGC77ya5L2g5Zyo6L+Z6YeM5Yqg55qE6ZSB77yM5Y+q566h",
            "5b6X5L2P5LiA5Y+w5py65Zmo44CCCue6v+S4iuWmguaenOaYr+WkmuWPsOacuuWZqO+8jOimgemd",
            "oOaVsOaNruW6k+eahOadoeS7tuabtOaWsO+8iHdoZXJlIOW6k+WtmCA+IDDvvInjgIHkuZDop4Lp",
            "lIHvvIzmiJbogIUgUmVkaXMg55qE5Y6f5a2Q5pON5L2c44CCCuS9oOS7rOe6v+S4iuaJo+W6k+Wt",
            "mOeUqOeahOaYr+WTquS4gOenje+8nwoK5LuK5aSp55qE5Yqo5L2c77ya5om+4oCc5YWI5p+l5ZCO",
            "5pS54oCd44CCCiAg5p+l5ZKM5pS55LmL6Ze077yM5Yir55qE57q/56iL44CB5Yir55qE6K+35rGC",
            "44CB5Yir55qE5py65Zmo77yM6IO95LiN6IO95o+S6L+b5p2l77yfCgrliqDov5vmuIXljZXvvJrm",
            "s6jph4rph4znmoTigJznur/nqIvlronlhajigJ3igJzluYLnrYnigJ3igJzkv53or4Hnsr7luqbi",
            "gJ3mmK/lo7DmmI7vvIzkuI3mmK/or4Hmja7jgII="
    };
}
