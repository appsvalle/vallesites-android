package com.vallesites.studio;

import java.util.Locale;

/** Pure formatting and validation; all amounts are quote estimates in USD. */
public final class Studio {
    private Studio() {}
    public static String clean(String s) { return s == null ? "" : s.trim(); }
    public static boolean emailValid(String s) { return clean(s).matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"); }
    public static int price(String p) {
        if ("Launch".equals(p)) return 249;
        if ("Grow".equals(p)) return 599;
        if ("Scale".equals(p)) return 999;
        return 0;
    }
    public static String estimate(String p) {
        int n=price(p);
        return n==0 ? "We will help you choose. No order has been placed." :
            String.format(Locale.UK,"Build %sUS$%d · 50%% deposit US$%.2f. Final scope, tax and third-party costs confirmed in a written quote. No payment is taken in this app.","Scale".equals(p)?"from ":"",n,n/2.0);
    }
    public static String brief(String name,String business,String email,String packageName,String goals,String shortlist) {
        return "VALLESITES PROJECT BRIEF\n\nName: "+clean(name)+"\nBusiness: "+clean(business)+"\nEmail: "+clean(email)+"\nPackage: "+clean(packageName)+"\n\nGoals\n"+clean(goals)+"\n\nSaved design shortlist\n"+clean(shortlist)+"\n\n"+estimate(packageName)+"\n\nSend to appsvalle@gmail.com\nhttps://vallesites.com/\n\nThis is an enquiry draft, not an order, invoice or payment confirmation.\n";
    }
    public static boolean safePreview(String id) { return id!=null && id.matches("valle[0-9]{1,6}"); }
}
