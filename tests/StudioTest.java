import com.vallesites.studio.Studio;
public final class StudioTest {
    private static int checks;
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);checks++;}
    public static void main(String[] args){
        check(Studio.emailValid("person@example.com"),"ordinary email");
        check(!Studio.emailValid(" person @example.com"),"whitespace rejected");
        check(!Studio.emailValid("x@example"),"incomplete email rejected");
        check(!Studio.emailValid(null),"null email rejected");
        check(Studio.estimate("Grow").contains("299.50"),"half-dollar deposit kept");
        check(Studio.estimate("Scale").contains("from"),"scale minimum clearly labelled");
        check(Studio.price("Not sure yet")==0,"no invented quote for undecided");
        check(!Studio.safePreview("valle12&admin=1"),"query injection rejected");
        check(!Studio.safePreview("https://example.com"),"external preview rejected");
        check(Studio.safePreview("valle361"),"catalogue id accepted");
        String b=Studio.brief("  Asha  ","Demo Farm","asha@example.com","Grow","Reach more customers","Counsel Classic");
        check(b.contains("Name: Asha\n"),"trimmed personalisation");
        check(b.contains("Demo Farm")&&b.contains("Reach more customers")&&b.contains("Counsel Classic"),"draft values not lost");
        check(b.contains("not an order")&&b.contains("appsvalle@gmail.com"),"enquiry purpose and destination present");
        check(!Studio.estimate("Unknown").contains("deposit"),"unknown package not billed");
        check(Studio.whatsapp("TZ").startsWith("https://wa.me/255743460858?"),"Tanzania contact");
        check(Studio.whatsapp("KE").startsWith("https://wa.me/254715176153?"),"Kenya contact");
        check(Studio.searchUrl("law & café").equals("https://vallesites.com/?s=law+%26+caf%C3%A9"),"encoded search query");
        check(Studio.safeArticle("https://vallesites.com/guide/"),"public article host");
        check(!Studio.safeArticle("https://vallesites.com.evil.example/"),"lookalike host blocked");
        check(!Studio.safeArticle("http://vallesites.com/"),"insecure article blocked");
        check(!Studio.safeArticle("https://user@vallesites.com/"),"embedded credentials blocked");
        check(Studio.matches(" LAW ","Law firm designs"),"case-insensitive trimmed matching");
        System.out.println(checks+" brief and pricing checks passed");
    }
}
