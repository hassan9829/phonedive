package com.hassanstudio.nada;
import android.app.*;
import android.content.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
class Panels extends AlertDialog.Builder {
 Panels(Context c){super(c,android.R.style.Theme_Material_Light_Dialog_Alert);}
 static GradientDrawable rounded(int color,int r){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(r);return g;}
 public AlertDialog create(){
  AlertDialog a=super.create();int d=Math.round(getContext().getResources().getDisplayMetrics().density);
  Window w=a.getWindow();w.setBackgroundDrawable(rounded(0xfff9faff,26*d));w.getDecorView().setClipToOutline(true);w.getDecorView().setLayoutDirection(1);
  a.setOnShowListener(z->{
   for(int id:new int[]{-1,-2,-3}){Button b=a.getButton(id);if(b==null)continue;
    boolean primary=id==-1;b.setStateListAnimator(null);b.setElevation(0);b.setTextSize(14);b.setAllCaps(false);
    b.setBackground(rounded(primary?0xff404fc3:0x00000000,18*d));b.setTextColor(primary?-1:0xff38489c);
    b.setPadding(12*d,4*d,12*d,4*d);b.setMinWidth(0);b.setMinimumWidth(0);
   }
  });return a;
 }
}