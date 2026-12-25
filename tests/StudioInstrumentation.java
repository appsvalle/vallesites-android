package com.vallesites.studio.tests;
import android.app.*;
import android.content.*;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.*;

public final class StudioInstrumentation extends Instrumentation {
    private int checks=0;
    private Activity activity;
    private boolean upgradeOnly;
    public void onCreate(Bundle b){super.onCreate(b);upgradeOnly=b!=null&&"true".equals(b.getString("upgradeOnly"));start();}
    private void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
    private View find(String tag){return activity.getWindow().getDecorView().findViewWithTag(tag);}
    private void main(Runnable r){runOnMainSync(r);waitForIdleSync();}
    @Override public void onStart(){Bundle result=new Bundle();try{
        Context c=getTargetContext();
        if(upgradeOnly){check(c.getSharedPreferences("studio",0).getString("email","").equals("asha@example.com"),"existing draft preserved by upgrade");check(c.getSharedPreferences("studio",0).getStringSet("saved",Collections.emptySet()).contains("valle361"),"existing shortlist preserved by upgrade");result.putString("stream","2 upgrade preservation checks passed.\n");finish(Activity.RESULT_OK,result);return;}
        c.getSharedPreferences("studio",0).edit().clear().commit();
        Intent launch=new Intent();launch.setClassName(c.getPackageName(),"com.vallesites.studio.MainActivity");launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);activity=startActivitySync(launch);waitForIdleSync();
        main(()->{check(find("nav1")!=null,"native navigation");find("nav1").performClick();});
        main(()->{check(((TextView)find("count")).getText().toString().startsWith("24 designs"),"full catalogue");find("save-valle361").performClick();});
        check(c.getSharedPreferences("studio",0).getStringSet("saved",Collections.emptySet()).contains("valle361"),"saved design persisted");
        main(()->((Switch)find("savedOnly")).setChecked(true));
        main(()->check(((TextView)find("count")).getText().toString().startsWith("1 design"),"saved-only filter"));
        main(()->((EditText)find("search")).setText("no such fictional design"));
        main(()->check(((TextView)find("count")).getText().toString().startsWith("0 designs"),"empty filter state"));
        main(()->find("nav2").performClick());
        main(()->{find("emailBrief").performClick();check(((EditText)find("name")).getError()!=null,"missing name blocked");check(((EditText)find("email")).getError()!=null,"invalid email blocked");});
        main(()->{((EditText)find("name")).setText("Asha Demo");((EditText)find("business")).setText("Fictional business");((EditText)find("email")).setText("asha@example.com");((EditText)find("goals")).setText("An offline saved draft");find("nav0").performClick();find("nav2").performClick();});
        main(()->{check(((EditText)find("name")).getText().toString().equals("Asha Demo"),"draft survives navigation");check(((EditText)find("goals")).getText().toString().equals("An offline saved draft"),"goals survive navigation");});
        main(()->activity.finish());activity=startActivitySync(launch);waitForIdleSync();main(()->find("nav2").performClick());
        main(()->check(((EditText)find("email")).getText().toString().equals("asha@example.com"),"draft survives restart"));
        check(c.getSharedPreferences("studio",0).getStringSet("saved",Collections.emptySet()).size()==1,"shortlist survives restart");
        try{c.getContentResolver().openFileDescriptor(android.net.Uri.parse("content://"+c.getPackageName()+".briefs/../../shared_prefs/studio.xml"),"r");throw new AssertionError("traversal allowed");}catch(java.io.FileNotFoundException expected){checks++;}
        final List<Intent> captured=new ArrayList<>();
        ActivityMonitor monitor=new ActivityMonitor(){@Override public ActivityResult onStartActivity(Intent i){captured.add(i);return new ActivityResult(Activity.RESULT_CANCELED,null);}};addMonitor(monitor);
        main(()->{check(find("topSearch")!=null,"search available globally");find("topSearch").performClick();((EditText)find("globalSearch")).setText("law");check(((TextView)find("globalCount")).getText().toString().equals("4 offline results"),"four law designs");});
        main(()->{((EditText)find("globalSearch")).setText("social media");check(find("articleResult")!=null,"native article search");});
        main(()->{((EditText)find("globalSearch")).setText("zzzznomatch");check(((TextView)find("globalCount")).getText().toString().equals("0 offline results"),"global empty state");});
        main(()->{((EditText)find("globalSearch")).setText("law & café");find("liveSearch").performClick();});
        check(captured.size()==1&&captured.get(0).getDataString().equals("https://vallesites.com/?s=law+%26+caf%C3%A9"),"safe live search intent");
        main(()->{find("topContact").performClick();find("contactTZ").performClick();find("contactKE").performClick();find("dialTZ").performClick();find("dialKE").performClick();});
        check(captured.size()==5,"external actions intercepted without sending");
        check(captured.get(1).getDataString().startsWith("https://wa.me/255743460858?"),"Tanzania WhatsApp destination");
        check(captured.get(2).getDataString().startsWith("https://wa.me/254715176153?"),"Kenya WhatsApp destination");
        check(captured.get(3).getAction().equals(Intent.ACTION_DIAL)&&captured.get(3).getDataString().equals("tel:+255743460858"),"Tanzania dialler only");
        check(captured.get(4).getAction().equals(Intent.ACTION_DIAL)&&captured.get(4).getDataString().equals("tel:+254715176153"),"Kenya dialler only");
        removeMonitor(monitor);
        main(()->activity.finish());result.putString("stream","\n"+checks+" native UI, storage and provider checks passed. Fictional data only; no external send or live network request.\n");finish(Activity.RESULT_OK,result);
    }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(Activity.RESULT_CANCELED,result);}}
}
