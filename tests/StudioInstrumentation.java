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
    public void onCreate(Bundle b){super.onCreate(b);start();}
    private void check(boolean ok,String label){if(!ok)throw new AssertionError(label);checks++;}
    private View find(String tag){return activity.getWindow().getDecorView().findViewWithTag(tag);}
    private void main(Runnable r){runOnMainSync(r);waitForIdleSync();}
    @Override public void onStart(){Bundle result=new Bundle();try{
        Context c=getTargetContext();c.getSharedPreferences("studio",0).edit().clear().commit();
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
        main(()->activity.finish());result.putString("stream","\n"+checks+" native UI, storage and provider checks passed. Fictional data only; no external send or live network request.\n");finish(Activity.RESULT_OK,result);
    }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(Activity.RESULT_CANCELED,result);}}
}
