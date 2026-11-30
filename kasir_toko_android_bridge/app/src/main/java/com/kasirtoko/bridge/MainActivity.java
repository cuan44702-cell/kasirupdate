package com.kasirtoko.bridge;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.print.PrintManager;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.*;
import java.util.*;
import java.util.UUID;
import org.json.*;

public class MainActivity extends Activity {
 static final UUID SPP=UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"); static final int REQ=41;
 BluetoothAdapter adapter; BluetoothSocket socket; OutputStream out; WebView web, printWeb; FrameLayout root; String savedAddress=""; boolean reconnecting=false, printViewActive=false;
 public void onCreate(Bundle b){super.onCreate(b);adapter=BluetoothAdapter.getDefaultAdapter();savedAddress=getSharedPreferences("printer",0).getString("address","");root=new FrameLayout(this);web=new WebView(this);root.addView(web);setContentView(root);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);web.addJavascriptInterface(new Bridge(),"KasirPrinter");web.setWebViewClient(new WebViewClient());web.loadUrl("file:///android_asset/index.html");}
 boolean perm(){return Build.VERSION.SDK_INT<31||checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED;} void request(){if(Build.VERSION.SDK_INT>=31&&!perm())requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT,Manifest.permission.BLUETOOTH_SCAN},REQ);}
 class Bridge{
  @JavascriptInterface public String list(){request();JSONArray a=new JSONArray();if(adapter==null||!perm())return a.toString();try{for(BluetoothDevice d:adapter.getBondedDevices()){JSONObject o=new JSONObject();o.put("name",d.getName()==null?"Printer":d.getName());o.put("address",d.getAddress());a.put(o);}}catch(Exception e){}return a.toString();}
  @JavascriptInterface public String saved(){return savedAddress;} @JavascriptInterface public boolean connected(){return socket!=null&&socket.isConnected()&&out!=null;}
  @JavascriptInterface public String connect(String addr){request();if(adapter==null)return "bluetooth_unavailable";if(!perm())return "permission_required";try{disconnect0();BluetoothDevice d=adapter.getRemoteDevice(addr);BluetoothSocket c=d.createRfcommSocketToServiceRecord(SPP);adapter.cancelDiscovery();c.connect();socket=c;out=c.getOutputStream();savedAddress=addr;getSharedPreferences("printer",0).edit().putString("address",addr).apply();return "connected";}catch(Exception e){disconnect0();return "error:"+e.getClass().getSimpleName()+":"+e.getMessage();}}
  @JavascriptInterface public String printText(String text){try{if(!connected())return "not_connected";out.write(new byte[]{0x1B,0x40});out.write(text.getBytes("UTF-8"));out.write(new byte[]{0x0A,0x0A,0x0A,0x1D,0x56,0x00});out.flush();return "ok";}catch(Exception e){disconnect0();return "error:"+e.getClass().getSimpleName();}}
  @JavascriptInterface public String testPrint(){return printText("KASIR TOKO\nTEST PRINT\nBluetooth SPP\n------------------------------\nPrinter test berhasil jika teks ini tercetak.\n");}
  @JavascriptInterface public void printHtml(String html){runOnUiThread(()->printHtmlNative(html));}
  @JavascriptInterface public void disconnect(){disconnect0();}
 }
 void printHtmlNative(String html){try{PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);if(pm==null){Toast.makeText(this,"Layanan cetak Android tidak tersedia",Toast.LENGTH_LONG).show();return;}if(printWeb!=null){root.removeView(printWeb);printWeb.destroy();}printWeb=new WebView(this);root.addView(printWeb,new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,FrameLayout.LayoutParams.MATCH_PARENT));printWeb.setWebViewClient(new WebViewClient(){@Override public void onPageFinished(WebView v,String url){try{PrintManager p=(PrintManager)getSystemService(PRINT_SERVICE);printViewActive=true;p.print("Struk KASIR TOKO",v.createPrintDocumentAdapter("Struk KASIR TOKO"),null);}catch(Exception e){Toast.makeText(MainActivity.this,"Gagal membuka cetak: "+e.getMessage(),Toast.LENGTH_LONG).show();}}});String safe=html.replace("#","%23");printWeb.loadDataWithBaseURL("file:///android_asset/",safe,"text/html","UTF-8",null);}catch(Exception e){Toast.makeText(this,"Cetak Android gagal: "+e.getMessage(),Toast.LENGTH_LONG).show();}}
 synchronized void disconnect0(){try{if(out!=null)out.close();}catch(Exception e){}try{if(socket!=null)socket.close();}catch(Exception e){}out=null;socket=null;}
 void reconnect(){if(reconnecting||savedAddress.isEmpty()||!perm()||adapter==null)return;reconnecting=true;new Thread(()->{try{BluetoothSocket c=adapter.getRemoteDevice(savedAddress).createRfcommSocketToServiceRecord(SPP);c.connect();socket=c;out=c.getOutputStream();}catch(Exception e){disconnect0();}finally{reconnecting=false;}}).start();}
 @Override protected void onResume(){super.onResume();if(printViewActive&&printWeb!=null){root.removeView(printWeb);printWeb.destroy();printWeb=null;printViewActive=false;}request();reconnect();} @Override public void onRequestPermissionsResult(int r,String[] p,int[] v){super.onRequestPermissionsResult(r,p,v);if(r==REQ&&v.length>0&&v[0]==PackageManager.PERMISSION_GRANTED)reconnect();}
 @Override public void onDestroy(){disconnect0();if(printWeb!=null)printWeb.destroy();if(web!=null)web.destroy();super.onDestroy();}
}
