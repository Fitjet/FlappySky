package com.example.flappysky;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 512 | 1024);
        setContentView(new GameView());
    }

    static class Pipe {
        float x, gapY; boolean scored;
        Pipe(float x, float y) { this.x=x; gapY=y; }
    }

    class GameView extends View {
        Paint p = new Paint(3);
        Random random = new Random();
        ArrayList<Pipe> pipes = new ArrayList<>();
        float scale, worldH, birdY, velocity, groundOffset;
        final float birdX=105;
        int score=0, best=0, state=0;
        long last=0;

        GameView() { super(MainActivity.this); }
        float ground() { return worldH-58; }
        void reset() {
            birdY=worldH*.43f; velocity=0; score=0; pipes.clear();
            pipes.add(new Pipe(410,worldH*.43f));
            pipes.add(new Pipe(620,worldH*.58f));
            state=0; last=0;
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            if(getWidth()==0 || getHeight()==0) return;
            if(scale==0) { scale=getWidth()/360f; worldH=getHeight()/scale; reset(); }
            long now=System.nanoTime();
            float dt=last==0?0:Math.min(.033f,(now-last)/1e9f); last=now;
            c.save(); c.scale(scale,scale);
            if(state==1) update(dt);
            background(c); drawPipes(c); groundDraw(c); bird(c); hud(c);
            if(state!=1) overlay(c);
            c.restore(); postInvalidateDelayed(16);
        }
        void update(float dt) {
            velocity+=1450*dt; birdY+=velocity*dt;
            float speed=155+Math.min(score*2.2f,65);
            for(Pipe q:pipes) {
                q.x-=speed*dt;
                if(!q.scored && q.x+64<birdX) { q.scored=true; score++; best=Math.max(best,score); }
            }
            Iterator<Pipe> it=pipes.iterator();
            while(it.hasNext()) if(it.next().x < -80) it.remove();
            if(pipes.isEmpty() || pipes.get(pipes.size()-1).x<210) {
                float max=Math.max(126,ground()-150);
                pipes.add(new Pipe(420,125+random.nextFloat()*(max-125)));
            }
            groundOffset=(groundOffset+speed*dt)%40;
            if(birdY<12 || birdY+28>ground()) state=2;
            for(Pipe q:pipes) {
                boolean hitX=birdX+19>q.x && birdX-18<q.x+64;
                boolean hitY=birdY-15<q.gapY-78 || birdY+15>q.gapY+78;
                if(hitX && hitY) state=2;
            }
        }
        void background(Canvas c) {
            c.drawColor(Color.rgb(105,205,245));
            p.setColor(Color.WHITE);
            cloud(c,50,105,.8f); cloud(c,250,165,1f); cloud(c,180,65,.55f);
            p.setColor(Color.rgb(135,220,247));
            c.drawCircle(30,ground()-12,72,p); c.drawCircle(310,ground()-5,96,p);
        }
        void cloud(Canvas c,float x,float y,float s) {
            c.drawCircle(x,y,17*s,p); c.drawCircle(x+18*s,y-8*s,22*s,p);
            c.drawCircle(x+39*s,y,16*s,p); c.drawRoundRect(x-4*s,y,x+48*s,y+15*s,8*s,8*s,p);
        }
        void drawPipes(Canvas c) {
            for(Pipe q:pipes) {
                float top=q.gapY-78, bot=q.gapY+78;
                p.setColor(Color.rgb(42,177,69)); c.drawRect(q.x+5,0,q.x+59,top,p); c.drawRect(q.x+5,bot,q.x+59,ground(),p);
                p.setColor(Color.rgb(28,143,53)); c.drawRect(q.x+5,0,q.x+15,top,p); c.drawRect(q.x+5,bot,q.x+15,ground(),p);
                p.setColor(Color.rgb(65,205,82)); c.drawRoundRect(q.x,top-22,q.x+64,top+3,5,5,p); c.drawRoundRect(q.x,bot-3,q.x+64,bot+22,5,5,p);
            }
        }
        void groundDraw(Canvas c) {
            p.setColor(Color.rgb(222,190,110)); c.drawRect(0,ground(),360,worldH,p);
            p.setColor(Color.rgb(85,190,72)); c.drawRect(0,ground(),360,ground()+10,p);
            p.setColor(Color.rgb(198,160,85));
            for(int x=-40;x<400;x+=40) c.drawRect(x-groundOffset,ground()+20,x+18-groundOffset,ground()+24,p);
        }
        void bird(Canvas c) {
            c.save(); c.rotate(Math.max(-25,Math.min(70,velocity*.035f)),birdX,birdY);
            p.setColor(Color.rgb(255,205,45)); c.drawOval(birdX-19,birdY-16,birdX+20,birdY+16,p);
            p.setColor(Color.rgb(242,165,24)); c.drawOval(birdX-16,birdY+1,birdX+4,birdY+12,p);
            p.setColor(Color.WHITE); c.drawCircle(birdX+10,birdY-7,7,p);
            p.setColor(Color.BLACK); c.drawCircle(birdX+12,birdY-7,3,p);
            p.setColor(Color.rgb(255,126,35));
            android.graphics.Path a=new android.graphics.Path(); a.moveTo(birdX+17,birdY+1); a.lineTo(birdX+32,birdY+6); a.lineTo(birdX+17,birdY+9); a.close(); c.drawPath(a,p);
            c.restore();
        }
        void hud(Canvas c) {
            p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER); p.setTextSize(42); p.setFakeBoldText(true);
            p.setShadowLayer(3,2,3,Color.DKGRAY); c.drawText(""+score,180,62,p); p.clearShadowLayer(); p.setFakeBoldText(false);
        }
        void overlay(Canvas c) {
            p.setColor(Color.WHITE); p.setTextAlign(Paint.Align.CENTER);
            if(state==0) {
                p.setTextSize(31); p.setFakeBoldText(true); c.drawText("FLAPPY SKY",180,worldH*.25f,p);
                p.setTextSize(18); p.setFakeBoldText(false); c.drawText("Tap to fly!",180,worldH*.25f+38,p);
            } else {
                p.setColor(0x99000000); c.drawRoundRect(35,worldH*.34f,325,worldH*.65f,18,18,p);
                p.setColor(Color.WHITE); p.setTextSize(30); p.setFakeBoldText(true); c.drawText("GAME OVER",180,worldH*.43f,p);
                p.setTextSize(19); p.setFakeBoldText(false); c.drawText("Score: "+score+"   Best: "+best,180,worldH*.49f,p);
                c.drawText("Tap to play again",180,worldH*.56f,p);
            }
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getAction()==MotionEvent.ACTION_DOWN) {
                if(state==2) reset();
                state=1; velocity=-430; performClick(); invalidate(); return true;
            }
            return true;
        }
        @Override public boolean performClick() { super.performClick(); return true; }
    }
}
