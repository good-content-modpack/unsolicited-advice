package com.goodcontent.advice;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Print the actual copy with example personalisation. An editorial proof, not a GUI screenshot. */
final class Proof {
    public static void main(String[] args) { write(args, System.out); }

    static void write(String[] args, OutputStream target) {
        var output = new PrintStream(target, false, StandardCharsets.UTF_8);
        if (args.length == 1 && args[0].equals("--referrals")) {
            for (var ad : Circular.values()) if (ad.signal != null)
                output.printf(Locale.ROOT, "%s\t%s\t%d\t%s\t%s%n", ad.id(), ad.signal, ad.threshold, ad.dealer, ad.product);
            output.flush();
            return;
        }
        output.println("""
            <!doctype html><html lang=en><meta charset=utf-8><title>Unsolicited Advice — Printer's proof</title>
            <style>body{background:#252028;color:#fffbec;font:17px/1.4 Georgia,serif;margin:4vw}main{display:grid;gap:24px;grid-template-columns:repeat(auto-fit,minmax(min(100%,310px),1fr))}
            article{break-inside:avoid;color:#25172a;padding:22px;text-align:center;outline:4px double;outline-offset:-9px}
            header{border-bottom:1px solid;font-variant:small-caps;letter-spacing:.07em}h2{font:bold 24px/1.05 sans-serif;color:#791327}
            footer{font-style:italic}footer:before{content:'';display:block;width:35%;border-top:1px solid;margin:18px auto}</style>
            <h1>Unsolicited Advice</h1><p>Printer's proof · 100 cases, two follow-ups · sample figures · in-game typography differs</p><main>
            """);
        for (var ad : Circular.values()) for (int n=0;n<=(ad==Circular.FALL ? 2 : 0);n++) {
            var c=ad.copy(14,n);
            output.printf(Locale.ROOT, "<article style='background:#%06x'><header>%s</header><h2>%s</h2><p>%s</p><footer>%s</footer><small>%s</small></article>%n",
                ad.press.paper, ad.press.imprint, c.title(), c.text(), c.close(), ad.stockist());
        }
        output.println("</main></html>");
        output.flush();
    }
}
