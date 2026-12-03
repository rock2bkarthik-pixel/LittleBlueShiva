package com.karthik.littleblueshiva;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import java.util.Random;

public class ShivaWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new ShivaEngine(); }

    private class ShivaEngine extends Engine implements SensorEventListener {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Random random = new Random(17);
        private Bitmap scene;
        private SensorManager sensors;
        private Sensor accelerometer;
        private boolean visible = false, touchEnabled = true;
        private int w = 1, h = 1;
        private float tiltX = 0, tiltY = 0, targetX = 0, targetY = 0;
        private float shakeBase = 0;
        private long lastShake = 0, tridentStart = 0, auraStart = 0, blinkStart = 0, lastTap = 0;
        private float touchX = -1, touchY = -1, swipeX = 0, swipeY = 0;
        private boolean tridentFlying = false;
        private final float[] dustX = new float[46], dustY = new float[46], dustS = new float[46];
        private final Runnable frame = new Runnable() { @Override public void run() { drawFrame(); } };

        ShivaEngine() {
            scene = BitmapFactory.decodeResource(getResources(), R.drawable.shiva_scene);
            sensors = (SensorManager)getSystemService(SENSOR_SERVICE);
            if (sensors != null) accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            for (int i=0;i<dustX.length;i++) { dustX[i]=random.nextFloat(); dustY[i]=random.nextFloat(); dustS[i]=1.2f+random.nextFloat()*3.2f; }
            setTouchEventsEnabled(true);
        }
        @Override public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) { super.onSurfaceChanged(holder,format,width,height); w=width; h=height; drawFrame(); }
        @Override public void onVisibilityChanged(boolean v) {
            visible=v;
            if (v) { if (sensors!=null && accelerometer!=null) sensors.registerListener(this,accelerometer,SensorManager.SENSOR_DELAY_GAME); handler.post(frame); }
            else { handler.removeCallbacks(frame); if(sensors!=null) sensors.unregisterListener(this); }
        }
        @Override public void onDestroy() { visible=false; handler.removeCallbacks(frame); if(sensors!=null) sensors.unregisterListener(this); if(scene!=null) scene.recycle(); super.onDestroy(); }
        @Override public void onOffsetsChanged(float x,float y,float xs,float ys,int xp,int yp) { targetX=(x-.5f)*w*.035f; targetY=(y-.5f)*h*.018f; }
        @Override public void onTouchEvent(MotionEvent e) {
            if (e.getAction()==MotionEvent.ACTION_DOWN) { touchX=e.getX(); touchY=e.getY(); }
            else if (e.getAction()==MotionEvent.ACTION_UP) {
                float dx=e.getX()-touchX, dy=e.getY()-touchY;
                if (Math.abs(dx)+Math.abs(dy)>45) { swipeX=dx; swipeY=dy; launchTrident(true); }
                else { long now=System.currentTimeMillis(); if(now-lastTap<380) blinkStart=now; else auraStart=now; lastTap=now; }
                touchX=-1;
            }
            super.onTouchEvent(e);
        }
        @Override public void onSensorChanged(SensorEvent e) {
            if(e.sensor.getType()!=Sensor.TYPE_ACCELEROMETER) return;
            float x=e.values[0], y=e.values[1], z=e.values[2];
            targetX += (Math.max(-7,Math.min(7,x))*w*.0012f-targetX)*.10f;
            targetY += (Math.max(-7,Math.min(7,y-5))*h*.0007f-targetY)*.10f;
            float mag=(float)Math.sqrt(x*x+y*y+z*z);
            long now=System.currentTimeMillis();
            if(mag>17.5f && now-lastShake>1800) { launchTrident(false); lastShake=now; }
        }
        @Override public void onAccuracyChanged(Sensor s,int a) {}
        private void launchTrident(boolean fromSwipe) { tridentFlying=true; tridentStart=System.currentTimeMillis(); auraStart=tridentStart; if(fromSwipe){ swipeX=Math.max(-w*.35f,Math.min(w*.35f,swipeX)); swipeY=Math.max(-h*.2f,Math.min(h*.2f,swipeY)); } else { swipeX=w*.18f; swipeY=-h*.12f; } }

        private void drawFrame() {
            if(!visible) return;
            SurfaceHolder holder=getSurfaceHolder(); Canvas c=null;
            try { c=holder.lockCanvas(); if(c!=null) { w=c.getWidth(); h=c.getHeight(); render(c); } }
            catch(Exception ignored) {} finally { if(c!=null) holder.unlockCanvasAndPost(c); }
            handler.removeCallbacks(frame); if(visible) handler.postDelayed(frame,33);
        }
        private void render(Canvas c) {
            c.drawColor(Color.rgb(5,16,38));
            float scale=Math.max((float)w/scene.getWidth(),(float)h/scene.getHeight());
            float dw=scene.getWidth()*scale, dh=scene.getHeight()*scale;
            float left=(w-dw)/2f+targetX, top=(h-dh)/2f+targetY;
            p.setAlpha(255); c.drawBitmap(scene,null,new RectF(left,top,left+dw,top+dh),p);
            float t=System.currentTimeMillis()/1000f;
            // Atmospheric blue glow around Shiva, plus drifting spatial particles.
            float cx=w*.53f, cy=h*.57f;
            p.setStyle(Paint.Style.FILL); p.setColor(0x1824BFFF); c.drawCircle(cx,cy,Math.min(w,h)*(.22f+.008f*(float)Math.sin(t*1.4)),p);
            for(int i=0;i<dustX.length;i++) {
                float x=(dustX[i]*w+(float)Math.sin(t*.55f+i)*w*.012f+targetX*.4f+w)%w;
                float y=(dustY[i]*h-(t*(8+i%5)*5)%h+h)%h;
                p.setColor(i%4==0?0xBFFFF0A0:0x9074DFFF); p.setShadowLayer(8,0,0,0x9074BFFF); c.drawCircle(x,y,dustS[i],p); p.clearShadowLayer();
            }
            drawTrident(c,t);
            long now=System.currentTimeMillis();
            if(now-auraStart<1100) { float q=(now-auraStart)/1100f; p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*(1-q)+1); p.setColor(0xBFFFFFFF); c.drawCircle(cx,cy,Math.min(w,h)*(.10f+q*.30f),p); p.setStyle(Paint.Style.FILL); }
            if(now-blinkStart<220) { // brief playful eyelid blink overlay, placed over the character's eyes
                float q=1-Math.abs((now-blinkStart)/110f-1); p.setColor(0xFF173D75); c.drawOval(new RectF(w*.455f,h*.492f-q*3,w*.505f,h*.499f+q*3),p); c.drawOval(new RectF(w*.545f,h*.492f-q*3,w*.595f,h*.499f+q*3),p);
            }
            // Soft impact ripple when the trident returns to its resting point.
            if(tridentFlying && now-tridentStart>900 && now-tridentStart<1450) {
                float q=(now-tridentStart-900)/550f; p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7*(1-q)); p.setColor(0xAA58DFFF); c.drawCircle(w*.19f,h*.57f,Math.min(w,h)*(.03f+q*.13f),p); p.setStyle(Paint.Style.FILL);
            }
        }
        private void drawTrident(Canvas c,float seconds) {
            long now=System.currentTimeMillis(); float phase=tridentFlying?(now-tridentStart)/1200f:0;
            if(tridentFlying && phase>=1f) tridentFlying=false;
            float x=w*.18f, y=h*.59f, scale=Math.min(w,h)*.00048f;
            float tx=x, ty=y, rot=0, alpha=1;
            if(tridentFlying) {
                float q=Math.min(1,phase); float arc=(float)Math.sin(q*Math.PI);
                tx=x+swipeX*arc + w*.25f*arc; ty=y+swipeY*arc-h*.20f*arc;
                rot=720*q; alpha=1;
            }
            c.save(); c.translate(tx,ty); c.rotate(rot); c.scale(scale,scale);
            // Glow and metallic shaft
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeWidth(13); p.setColor(0x8855DFFF); p.setShadowLayer(18,0,0,0xFF24BFFF); c.drawLine(0,0,0,520,p); p.clearShadowLayer();
            p.setStrokeWidth(8); p.setColor(0xFF8B4A18); c.drawLine(0,0,0,520,p); p.setStrokeWidth(4); p.setColor(0xFFFFD16A); c.drawLine(-2,0,-2,520,p);
            // Three-pronged golden head
            p.setStrokeWidth(16); p.setStrokeCap(Paint.Cap.ROUND); p.setColor(0xFFFFB43B);
            Path tr=new Path(); tr.moveTo(0,90); tr.cubicTo(-10,45,-100,30,-92,-80); tr.cubicTo(-70,-30,-30,-25,0,20); tr.cubicTo(30,-25,70,-30,92,-80); tr.cubicTo(100,30,10,45,0,90); tr.moveTo(0,25); tr.cubicTo(-10,-35,-28,-95,0,-175); tr.cubicTo(28,-95,10,-35,0,25);
            c.drawPath(tr,p); p.setStrokeWidth(5); p.setColor(0xFFFFE8A2); c.drawPath(tr,p);
            // Damaru
            p.setStyle(Paint.Style.FILL); p.setColor(0xFF7A2D18); Path drum=new Path(); drum.moveTo(-48,150); drum.lineTo(48,150); drum.lineTo(20,178); drum.lineTo(48,208); drum.lineTo(-48,208); drum.lineTo(-20,178); drum.close(); c.drawPath(drum,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5); p.setColor(0xFFFFD17B); c.drawLine(-48,150,48,150,p); c.drawLine(-48,208,48,208,p);
            p.setStyle(Paint.Style.FILL); p.setColor(0xFFFF7A28); Path ribbon=new Path(); ribbon.moveTo(0,208); ribbon.cubicTo(-30,255,-70,280,-85,330); ribbon.cubicTo(-30,310,5,285,10,230); ribbon.close(); c.drawPath(ribbon,p);
            c.restore(); p.setStyle(Paint.Style.FILL);
        }
    }
}
