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
    public static String whatsapp(String country) {
        String number="TZ".equals(country)?"255743460858":"KE".equals(country)?"254715176153":null;
        if(number==null)throw new IllegalArgumentException("Unknown country");
        return "https://wa.me/"+number+"?text=Hi%20ValleSites%2C%20I%27d%20like%20to%20plan%20a%20website";
    }
    public static String searchUrl(String query) {
        try{return "https://vallesites.com/?s="+java.net.URLEncoder.encode(clean(query),"UTF-8");}
        catch(java.io.UnsupportedEncodingException e){throw new AssertionError(e);}
    }
    public static boolean safeArticle(String value) {
        try{java.net.URI u=new java.net.URI(value);return "https".equals(u.getScheme())&&"vallesites.com".equals(u.getHost())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443);}
        catch(Exception e){return false;}
    }
    public static boolean matches(String query,String text) {return clean(text).toLowerCase(Locale.ROOT).contains(clean(query).toLowerCase(Locale.ROOT));}
    public static boolean safePreview(String id) { return id!=null && id.matches("valle[0-9]{1,6}"); }
}
