package com.cryptohunter.mobile;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private TextView status, equity, cash, pnl, positions, radar, trades, log;
    private LinearLayout root;
    private final DecimalFormat df = new DecimalFormat("0.00");
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { refresh(); }
    };
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(5,12,12)); getWindow().setNavigationBarColor(Color.rgb(5,12,12));
        buildUi();
        registerReceiver(receiver, new IntentFilter(TradingService.ACTION_UPDATE), Context.RECEIVER_NOT_EXPORTED);
        refresh();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
    }
    private GradientDrawable bg(int color, int stroke) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(24); if(stroke!=0)d.setStroke(1,stroke); return d; }
    private TextView text(String s,int size,int color,boolean bold){ TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t; }
    private LinearLayout card(){ LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(18,16,18,16);l.setBackground(bg(Color.rgb(13,27,29),Color.rgb(32,83,75)));return l; }
    private void buildUi(){
        ScrollView sc=new ScrollView(this); root=new LinearLayout(this);root.setOrientation(1);root.setPadding(18,20,18,28);root.setBackgroundColor(Color.rgb(4,10,12));sc.addView(root);setContentView(sc);
        TextView title=text("◈ CRYPTO HUNTER AI",25,Color.rgb(77,255,177),true);root.addView(title);
        TextView sub=text("MOBILE  /  NEURAL PAPER TRADING",10,Color.LTGRAY,true);sub.setPadding(2,4,0,18);root.addView(sub);
        status=text("● BINANCE PUBLIC FEED · OFFLINE",12,Color.YELLOW,true);root.addView(status);
        LinearLayout buttons=new LinearLayout(this);buttons.setPadding(0,14,0,14);root.addView(buttons);
        addButton(buttons,"START",()->start());addButton(buttons,"PAUSE",()->action(TradingService.ACTION_PAUSE));addButton(buttons,"STOP",()->action(TradingService.ACTION_STOP));
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(LinearLayout.HORIZONTAL);root.addView(stats);
        equity=stat(stats,"VIRTUAL EQUITY","100.00 USDT");cash=stat(stats,"FREE CASH","100.00 USDT");
        LinearLayout stats2=new LinearLayout(this);stats2.setOrientation(LinearLayout.HORIZONTAL);stats2.setPadding(0,10,0,10);root.addView(stats2);
        pnl=stat(stats2,"TOTAL P/L","0.00 USDT");positions=stat(stats2,"OPEN TRADES","0 / 2");
        TextView core=text("\n\n◉\n\nNEURAL CORE\n\n",23,Color.rgb(77,255,177),true);core.setGravity(Gravity.CENTER);core.setBackground(bg(Color.rgb(7,34,32),Color.rgb(42,178,133)));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,230);cp.setMargins(0,8,0,12);root.addView(core,cp);
        LinearLayout r=card();root.addView(r);r.addView(text("DYNAMIC ASSET RADAR",14,Color.WHITE,true));radar=text("Waiting for first scan…",12,Color.LTGRAY,false);radar.setPadding(0,12,0,0);r.addView(radar);
        LinearLayout p=card();LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.setMargins(0,12,0,0);root.addView(p,pp);p.addView(text("OPEN VIRTUAL POSITIONS",14,Color.WHITE,true));trades=text("No open positions",12,Color.LTGRAY,false);trades.setPadding(0,10,0,0);p.addView(trades);
        LinearLayout lg=card();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,12,0,0);root.addView(lg,lp);lg.addView(text("SYSTEM LOG",14,Color.WHITE,true));log=text("Ready. Paper mode only.",11,Color.LTGRAY,false);log.setPadding(0,8,0,0);lg.addView(log);
        TextView disclaimer=text("PAPER TRADING ONLY · NO REAL ORDERS · DATA FROM BINANCE PUBLIC API",9,Color.GRAY,true);disclaimer.setPadding(0,18,0,0);root.addView(disclaimer);
    }
    private TextView stat(LinearLayout parent,String label,String value){LinearLayout c=card();LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(0,0,6,0);parent.addView(c,p);c.addView(text(label,9,Color.LTGRAY,true));TextView v=text(value,17,Color.WHITE,true);v.setPadding(0,8,0,0);c.addView(v);return v;}
    private void addButton(LinearLayout row,String s,Runnable run){Button b=new Button(this);b.setText(s);b.setTextSize(10);b.setTextColor(Color.WHITE);b.setBackground(bg(Color.rgb(18,70,58),Color.rgb(44,170,120)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,52,1);p.setMargins(2,0,5,0);row.addView(b,p);b.setOnClickListener(v->run.run());}
    private void start(){Intent i=new Intent(this,TradingService.class);i.setAction(TradingService.ACTION_START);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);}
    private void action(String a){Intent i=new Intent(this,TradingService.class);i.setAction(a);startService(i);}
    private void refresh(){
        android.content.SharedPreferences s=getSharedPreferences("paper",0);
        equity.setText(df.format(s.getFloat("equity",100f))+" USDT");cash.setText(df.format(s.getFloat("cash",100f))+" USDT");pnl.setText(df.format(s.getFloat("pnl",0f))+" USDT");positions.setText(s.getInt("count",0)+" / 2");
        status.setText(s.getBoolean("running",false)?"● BINANCE PUBLIC FEED · ONLINE":"● BINANCE PUBLIC FEED · IDLE");
        radar.setText(s.getString("radar","Waiting for first scan…"));trades.setText(s.getString("trades","No open positions"));log.setText(s.getString("log","Ready. Paper mode only."));
    }
    @Override protected void onDestroy(){super.onDestroy();try{unregisterReceiver(receiver);}catch(Exception ignored){}}
}
