package com.vallesites.studio;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Native, offline-first catalogue and enquiry companion; no embedded login or analytics. */
public final class MainActivity extends Activity {
    private LinearLayout frame,content,nav;
    private SharedPreferences prefs;
    private final List<Design> designs=new ArrayList<>();
    private final List<JSONObject> articles=new ArrayList<>();
    private String globalQuery="";
    private Set<String> favourites;
    private int tab=0,green,ink,muted,paper,card,gold;
    private String family="All industries", query="";
    private boolean onlySaved=false;
    private EditText name,business,email,goals;
    private Spinner packageChoice;
    private TextView estimate;
    private String pendingBrief;
    private static final int SAVE_BRIEF=71;

    private static final class Design {
        final String id,title,family,label,description;
        Design(JSONObject j) { id=j.optString("id"); title=j.optString("name"); family=j.optString("family"); label=j.optString("family_label"); description=j.optString("description"); }
    }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs=getSharedPreferences("studio",MODE_PRIVATE);
        favourites=new HashSet<>(prefs.getStringSet("saved",Collections.emptySet()));
        if(saved!=null) { globalQuery=saved.getString("globalQuery","");tab=saved.getInt("tab",0); family=saved.getString("family","All industries");query=saved.getString("query","");onlySaved=saved.getBoolean("onlySaved");pendingBrief=saved.getString("pendingBrief"); }
        try(InputStream in=getResources().openRawResource(R.raw.catalogue)) {
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
            JSONArray a=new JSONArray(new String(out.toByteArray(),StandardCharsets.UTF_8));for(int i=0;i<a.length();i++)designs.add(new Design(a.getJSONObject(i)));
        } catch(Exception e) { new AlertDialog.Builder(this).setTitle("Catalogue unavailable").setMessage("You can still open the live website from the Help tab.").setPositiveButton("OK",null).show(); }
        try(InputStream in=getResources().openRawResource(R.raw.articles)) {
            ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] bytes=new byte[4096];int n;
            while((n=in.read(bytes))!=-1)out.write(bytes,0,n);
            JSONArray list=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8)).getJSONArray("articles");
            for(int i=0;i<list.length();i++)if(Studio.safeArticle(list.getJSONObject(i).optString("url")))articles.add(list.getJSONObject(i));
        }catch(Exception ignored){}
        colours(); show(tab);
    }
    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b);b.putString("globalQuery",globalQuery);b.putInt("tab",tab);b.putString("family",family);b.putString("query",query);b.putBoolean("onlySaved",onlySaved);b.putString("pendingBrief",pendingBrief); }
    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private void colours() {
        boolean dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        green=Color.rgb(22,65,52);gold=Color.rgb(181,151,76);
        paper=Color.parseColor(dark?"#101E19":"#F8F7F0");card=Color.parseColor(dark?"#20372E":"#FFFFFF");
        ink=Color.parseColor(dark?"#F4F3E8":"#173E32");muted=Color.parseColor(dark?"#CAD4CB":"#4D6258");
    }
    private GradientDrawable bg(int colour,int radius) { GradientDrawable d=new GradientDrawable();d.setColor(colour);d.setCornerRadius(dp(radius));return d; }
    private TextView text(String s,int size,int colour,boolean bold) { TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(colour);v.setPadding(0,dp(6),0,dp(6));v.setLineSpacing(dp(3),1);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v; }
    private void title(String s) { TextView v=text(s,32,ink,false);v.setTypeface(Typeface.create("serif",Typeface.NORMAL));content.addView(v); }
    private void paragraph(String s) { content.addView(text(s,16,muted,false)); }
    private Button button(String s,Runnable action,LinearLayout parent) { Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setAllCaps(false);b.setMinHeight(dp(52));b.setBackground(bg(green,12));b.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,dp(8));parent.addView(b,lp);return b; }
    private LinearLayout panel() { LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(18),dp(14),dp(18),dp(14));p.setBackground(bg(card,16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(10),0,dp(12));content.addView(p,lp);return p; }
    private void show(int page) {
        tab=page; frame=new LinearLayout(this);frame.setOrientation(1);frame.setBackgroundColor(paper);
        frame.setOnApplyWindowInsetsListener((v,w)->{frame.setPadding(w.getSystemWindowInsetLeft(),w.getSystemWindowInsetTop(),w.getSystemWindowInsetRight(),w.getSystemWindowInsetBottom());return w;});
        getWindow().setStatusBarColor(paper);getWindow().setNavigationBarColor(paper);
        boolean darkBars=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        getWindow().getDecorView().setSystemUiVisibility(darkBars?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        TextView brand=text("  vallesites.   /   AppsValle studio",19,Color.WHITE,true);brand.setBackgroundColor(green);brand.setPadding(dp(14),dp(12),dp(14),dp(12));frame.addView(brand);
        LinearLayout quick=new LinearLayout(this);quick.setPadding(dp(12),0,dp(12),0);quick.setBackgroundColor(paper);
        Button searchQuick=quickLink("Search",()->show(4));searchQuick.setTag("topSearch");quick.addView(searchQuick,new LinearLayout.LayoutParams(0,-2,1));
        Button contactQuick=quickLink("Contact us",()->show(3));contactQuick.setTag("topContact");quick.addView(contactQuick,new LinearLayout.LayoutParams(0,-2,1));frame.addView(quick);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);content=new LinearLayout(this);content.setOrientation(1);content.setPadding(dp(22),dp(18),dp(22),dp(24));scroll.addView(content);frame.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setBackgroundColor(card);
        String[] tabs={"Studio","Designs","My brief","Help"};for(int i=0;i<tabs.length;i++){final int index=i;Button b=new Button(this);b.setTag("nav"+i);b.setText(tabs[i]);b.setAllCaps(false);b.setTextSize(12);b.setTextColor(i==tab?ink:muted);b.setBackgroundColor(Color.TRANSPARENT);b.setMinHeight(dp(56));b.setOnClickListener(v->show(index));nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
        frame.addView(nav);setContentView(frame);
        if(page==0)home();else if(page==1)catalogue();else if(page==2)briefForm();else if(page==4)globalSearch();else help();
    }
    private Button quickLink(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(ink);b.setBackgroundColor(Color.TRANSPARENT);b.setMinHeight(dp(48));b.setOnClickListener(v->action.run());return b;}
    private void globalSearch(){
        title("Find your next step.");paragraph("Search designs and article summaries offline. This collection was updated on 25 December 2026. Search the live website for the latest articles and pages; it opens in your browser.");
        EditText input=field("Search designs and articles",globalQuery,false);input.setTag("globalSearch");input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        Button live=button("Search live website ↗",()->{if(Studio.clean(globalQuery).isEmpty()){input.setError("Enter a search term");return;}open(Studio.searchUrl(globalQuery));},content);live.setTag("liveSearch");
        TextView count=text("",14,muted,false);count.setTag("globalCount");content.addView(count);
        LinearLayout results=new LinearLayout(this);results.setOrientation(1);content.addView(results);
        Runnable render=()->{results.removeAllViews();int n=0;
            for(Design d:designs){if(!Studio.matches(globalQuery,d.title+" "+d.label+" "+d.description))continue;n++;TextView t=text(d.title+" · Design",20,ink,true);results.addView(t);button("Open "+d.title+" ↗",()->{if(Studio.safePreview(d.id))open("https://vallesites.com/?vs_theme_preview="+d.id);},results);}
            for(JSONObject a:articles){if(!Studio.matches(globalQuery,a.optString("title")+" "+a.optString("summary")))continue;n++;results.addView(text(a.optString("title")+" · Article",20,ink,true));results.addView(text(a.optString("summary"),15,muted,false));button("Read article ↗",()->open(a.optString("url")),results).setTag("articleResult");}
            count.setText(n+" offline result"+(n==1?"":"s"));if(n==0)results.addView(text("No offline matches. Try another term, browse Designs, or search the live website.",16,muted,false));};
        input.addTextChangedListener(watch(()->{globalQuery=input.getText().toString();render.run();}));input.setOnEditorActionListener((v,action,event)->{if(action==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);return true;}return false;});render.run();
    }
    private void contacts(){
        paragraph("Choose your team. WhatsApp opens a prepared message for you to review and send. Calls open the dialler; the app never calls automatically.");
        button("WhatsApp Tanzania · +255 743 460 858",()->open(Studio.whatsapp("TZ")),content).setTag("contactTZ");
        button("WhatsApp Kenya · +254 715 176153",()->open(Studio.whatsapp("KE")),content).setTag("contactKE");
        button("Call Tanzania · +255 743 460 858",()->launch(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:+255743460858"))),content).setTag("dialTZ");
        button("Call Kenya · +254 715 176153",()->launch(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:+254715176153"))),content).setTag("dialKE");
    }
    private void home() {
        paragraph("THOUGHTFUL WEBSITES. A BETTER PLACE TO GROW.");title("Your next chapter deserves a better website.");
        paragraph("Explore your direction, save the designs you like and plan your project. Your shortlist and draft work offline.");
        button("Explore 24 designs",()->show(1),content);
        String[] names={"Launch","Grow","Scale"};String[] scopes={"Up to 3 HTML pages · a focused first website.","Up to 8 WordPress pages · content and enquiry tools.","Up to 15 WordPress pages · tailored layouts and a scoped integration."};
        for(int i=0;i<names.length;i++){final String packageName=names[i];LinearLayout p=panel();p.addView(text(packageName+(i==2?" · from ":" · ")+"US$"+Studio.price(packageName),23,ink,true));p.addView(text(scopes[i],16,muted,false));button("Plan with "+packageName,()->{prefs.edit().putString("package",packageName).apply();show(2);},p);}
        paragraph("USD guide prices. Domain, hosting, email, licences, tax and additional work are confirmed separately in your written quote. No in-app purchases, orders or payment collection.");
        button("Visit vallesites.com",()->open("https://vallesites.com/"),content);
    }
    private void catalogue() {
        title("Find your direction.");paragraph("24 selected themes across six industries. Save a shortlist offline. Full previews open securely in your browser and need internet.");
        EditText search=field("Search designs",query,false);search.setTag("search");
        Spinner filter=new Spinner(this);List<String> labels=new ArrayList<>();labels.add("All industries");for(Design d:designs)if(!labels.contains(d.label))labels.add(d.label);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels);filter.setAdapter(a);filter.setSelection(Math.max(0,labels.indexOf(family)));filter.setMinimumHeight(dp(52));content.addView(filter);
        Switch saved=new Switch(this);saved.setText("Show saved designs only");saved.setTextColor(ink);saved.setChecked(onlySaved);saved.setMinHeight(dp(52));saved.setTag("savedOnly");content.addView(saved);
        TextView count=text("",14,muted,false);count.setTag("count");content.addView(count);LinearLayout results=new LinearLayout(this);results.setOrientation(1);content.addView(results);
        Runnable render=()->{
            results.removeAllViews();int total=0;for(Design d:designs) {
                String hay=(d.title+" "+d.label+" "+d.description).toLowerCase(Locale.ROOT);
                if(!"All industries".equals(family)&&!family.equals(d.label))continue;if(!hay.contains(query.toLowerCase(Locale.ROOT)))continue;if(onlySaved&&!favourites.contains(d.id))continue;
                total++;LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(18),dp(14),dp(18),dp(14));p.setBackground(bg(card,16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(8),0,dp(8));results.addView(p,lp);
                p.addView(text(d.label.toUpperCase(Locale.UK),12,muted,true));p.addView(text(d.title,24,ink,true));p.addView(text(d.description,15,muted,false));
                Button save=button(favourites.contains(d.id)?"Saved ✓ · remove":"Save to shortlist",()->{},p);save.setTag("save-"+d.id);save.setOnClickListener(v->{if(favourites.contains(d.id))favourites.remove(d.id);else favourites.add(d.id);prefs.edit().putStringSet("saved",new HashSet<>(favourites)).apply();if(onlySaved){catalogueRefresh();}else {save.setText(favourites.contains(d.id)?"Saved ✓ · remove":"Save to shortlist");count.setText(count.getText().toString().split(" · ")[0]+" · "+favourites.size()+" saved");}});
                button("Open design preview ↗",()->{if(Studio.safePreview(d.id))open("https://vallesites.com/?vs_theme_preview="+d.id);},p);
            }
            count.setText(total+" design"+(total==1?"":"s")+" shown · "+favourites.size()+" saved");if(total==0)results.addView(text("No matches. Try another search or industry, or turn off saved-only.",16,muted,false));
        };
        search.addTextChangedListener(watch(()->{query=search.getText().toString();render.run();}));
        filter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long id){family=labels.get(pos);render.run();}});
        saved.setOnCheckedChangeListener((v,on)->{onlySaved=on;render.run();});render.run();
    }
    private void catalogueRefresh(){content.removeAllViews();catalogue();}
    private EditText field(String label,String value,boolean multiline) {
        TextView t=text(label,14,ink,true);content.addView(t);EditText e=new EditText(this);e.setText(value);e.setTextColor(ink);e.setHintTextColor(muted);e.setTextSize(16);e.setMinHeight(dp(52));e.setPadding(dp(12),dp(10),dp(12),dp(10));e.setBackground(bg(card,9));e.setContentDescription(label);e.setSingleLine(!multiline);if(multiline){e.setMinLines(3);e.setGravity(Gravity.TOP);}content.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;
    }
    private TextWatcher watch(Runnable r) {return new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){}public void afterTextChanged(Editable e){r.run();}};}
    private void briefForm() {
        title("Make a clear start.");paragraph("Your draft is saved only on this device. Sharing opens your chosen app; you review and send it yourself. No account required.");
        name=field("Your name",prefs.getString("name",""),false);name.setTag("name");business=field("Business or organisation",prefs.getString("business",""),false);business.setTag("business");email=field("Your email",prefs.getString("email",""),false);email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);email.setTag("email");
        content.addView(text("Package",14,ink,true));packageChoice=new Spinner(this);String[] packages={"Not sure yet","Launch","Grow","Scale"};packageChoice.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,packages));packageChoice.setSelection(Math.max(0,Arrays.asList(packages).indexOf(prefs.getString("package","Not sure yet"))));packageChoice.setMinimumHeight(dp(52));content.addView(packageChoice);
        goals=field("What should your website help you do?",prefs.getString("goals",""),true);goals.setTag("goals");estimate=text("",14,muted,false);content.addView(estimate);
        for(EditText e:new EditText[]{name,business,email,goals})e.addTextChangedListener(watch(this::saveDraft));
        packageChoice.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int pos,long id){saveDraft();estimate.setText(Studio.estimate(packages[pos]));}});
        paragraph("Shortlist: "+shortlist());button("Email AppsValle",()->{if(valid()){Intent i=new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:appsvalle@gmail.com"));i.putExtra(Intent.EXTRA_SUBJECT,"ValleSites website enquiry");i.putExtra(Intent.EXTRA_TEXT,currentBrief());launch(i);}},content).setTag("emailBrief");
        button("Share brief as a text file",()->{if(valid())shareBrief();},content);
        button("Save brief to Files",()->{if(valid()){pendingBrief=currentBrief();Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(Intent.EXTRA_TITLE,"ValleSites-project-brief.txt");try{startActivityForResult(i,SAVE_BRIEF);}catch(ActivityNotFoundException e){notice("No file-saving app available. Use Share instead.");}}},content);
        button("Clear my local draft",()->new AlertDialog.Builder(this).setTitle("Clear your draft?").setMessage("Removes the name, email and project details stored on this device. Saved designs stay.").setNegativeButton("Keep draft",null).setPositiveButton("Clear",(d,w)->{prefs.edit().remove("name").remove("business").remove("email").remove("goals").remove("package").apply();show(2);}).show(),content);
    }
    private void saveDraft(){if(name==null)return;prefs.edit().putString("name",name.getText().toString()).putString("business",business.getText().toString()).putString("email",email.getText().toString()).putString("goals",goals.getText().toString()).putString("package",String.valueOf(packageChoice.getSelectedItem())).apply();}
    private boolean valid(){boolean ok=true;if(Studio.clean(name.getText().toString()).isEmpty()){name.setError("Enter your name");ok=false;}if(!Studio.emailValid(email.getText().toString())){email.setError("Enter a valid email");ok=false;}if(Studio.clean(goals.getText().toString()).isEmpty()){goals.setError("Tell us what you need");ok=false;}if(!ok)notice("Please check the highlighted fields.");return ok;}
    private String shortlist(){List<String> list=new ArrayList<>();for(Design d:designs)if(favourites.contains(d.id))list.add(d.title+" — https://vallesites.com/?vs_theme_preview="+d.id);return list.isEmpty()?"No designs saved yet.":android.text.TextUtils.join("\n",list);}
    private String currentBrief(){saveDraft();return Studio.brief(name.getText().toString(),business.getText().toString(),email.getText().toString(),String.valueOf(packageChoice.getSelectedItem()),goals.getText().toString(),shortlist());}
    private void shareBrief(){
        try{File file=new File(getCacheDir(),"project-brief.txt");try(FileOutputStream out=new FileOutputStream(file)){out.write(currentBrief().getBytes(StandardCharsets.UTF_8));}
            Uri uri=Uri.parse("content://"+getPackageName()+".briefs/project-brief.txt");Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_STREAM,uri);i.putExtra(Intent.EXTRA_SUBJECT,"ValleSites project brief");i.putExtra(Intent.EXTRA_TEXT,"My ValleSites project brief. https://vallesites.com/");i.setClipData(ClipData.newRawUri("Project brief",uri));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);launch(Intent.createChooser(i,"Share your project brief"));
        }catch(IOException e){notice("Could not prepare the brief. Your draft is still saved.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==SAVE_BRIEF&&result==RESULT_OK&&data!=null&&data.getData()!=null&&pendingBrief!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException();out.write(pendingBrief.getBytes(StandardCharsets.UTF_8));notice("Brief saved.");}catch(IOException e){notice("Could not save the file. Your draft is still here.");}finally{pendingBrief=null;}}}
    private void help(){title("A real conversation.");contacts();paragraph("ValleSites is an AppsValle studio. We help businesses choose, build and care for a website.");button("Open website",()->open("https://vallesites.com/"),content);button("Website administrator sign-in ↗",()->open("https://vallesites.com/wp-admin/"),content);paragraph("Administrator access is only for authorised website editors. Sign-in uses your system browser. This app stores no WordPress credentials and grants no extra permissions.");button("Email AppsValle",()->launch(new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:appsvalle@gmail.com"))),content);title("Your privacy.");paragraph("No analytics, advertising SDKs, background tracking, contacts, SMS or location permissions. Your draft and shortlist stay in this app’s private storage; backups are disabled. Use Clear draft to remove enquiry details. Uninstalling removes all app data. Exported or shared copies remain in the destination you choose.");paragraph("Opening the website or a preview uses the browser’s network and privacy settings. Search summaries are a bundled snapshot; live search opens your browser. The app does not automatically send an enquiry, create an order or take payment.");paragraph("ValleSites 1.1.0 · Native Android companion. Catalogue snapshot: 25 December 2026. Live prices and final written quotes take precedence.");}
    private void open(String url){launch(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
    private void launch(Intent intent){try{startActivity(intent);}catch(ActivityNotFoundException e){notice("No compatible app is installed for this action. Try another contact option in Help.");}}
    private void notice(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
