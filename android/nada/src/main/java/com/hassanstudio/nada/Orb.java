package com.hassanstudio.nada;
import android.graphics.*;
import android.os.SystemClock;
final class Orb extends android.view.View {
 final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 String mode="";float level; Shader fill;
 Orb(android.content.Context c){super(c);setClickable(true);setText("تكلّم");}
 void setText(String s){mode=s;setContentDescription("ندا • "+s);level=0;fill=null;invalidate();}
 String getText(){return mode;}
 void amplitude(float f){level=.64f*level+.36f*Math.max(0f,Math.min(1f,(f+2f)/12f));}
 protected void onDraw(Canvas c){
  float x=getWidth()/2f,y=getHeight()/2f,d=Math.min(x,y),t=(SystemClock.uptimeMillis()%60000)/1000f;
  boolean listen=mode.equals("أسمعك"),think=mode.equals("أفكّر"),wait=mode.equals("يا مساعد");
  float wave=(float)Math.sin(t*(listen?5:2)),r=d*(.71f+.023f*wave+(listen?.095f*level:0));
  pen.setStyle(Paint.Style.FILL);pen.setShader(null);
  pen.setColor(0x2a202552);c.drawCircle(x,y+d*.07f,r*1.04f,pen);
  pen.setColor(listen?0x5227e1cf:0x40a994ff);c.drawCircle(x,y,r+d*(.085f+.04f*wave),pen);
  if(fill==null)fill=new RadialGradient(x-d*.25f,y-d*.36f,d*1.32f,new int[]{0xffedfcff,listen?0xff19cab5:think?0xfffe9c67:0xff65a9ff,listen?0xff007385:0xff5e49de,0xff231554},new float[]{0,.32f,.7f,1},Shader.TileMode.CLAMP);
  pen.setShader(fill);c.drawCircle(x,y,r,pen);pen.setShader(null);pen.setColor(Color.WHITE);pen.setStrokeCap(Paint.Cap.ROUND);
  if(think){pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(.085f*d);c.drawArc(x-r*.63f,y-r*.63f,x+r*.63f,y+r*.63f,t*260,230,false,pen);}
  else if(listen){pen.setStrokeWidth(.084f*d);for(int i=-2;i<=2;i++){float h=d*(.09f+(.16f+level*.19f)*(.5f+.5f*(float)Math.cos(8*t+i*1.45)));c.drawLine(x+i*d*.17f,y-h,x+i*d*.17f,y+h,pen);}}
  else{float blink=t%4.3f<.14f?.018f:.108f;pen.setStrokeWidth(.105f*d);for(int i:new int[]{-1,1})c.drawLine(x+i*d*.20f,y-blink,x+i*d*.20f,y+blink,pen);if(wait)c.drawCircle(x,y+r*.56f,d*.047f,pen);}
  postInvalidateDelayed(listen||think?40:90);
 }
}