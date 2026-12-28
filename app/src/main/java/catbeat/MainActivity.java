package catbeat;
import android.app.*; import android.os.Bundle; import android.view.*; import android.widget.EditText; import android.graphics.*;
import me.lcdui.Display; import me.media.Player;
public class MainActivity extends Activity{
 Juego juego; java.util.List<Player> pausados=new java.util.ArrayList<Player>();
 protected void onCreate(Bundle b){ super.onCreate(b); Display.ctx=getApplicationContext();
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_FULLSCREEN);
  juego=new Juego(); juego.iniciar(); Vista v=new Vista(); Display.actual.vista=v; setContentView(v); }
 class Vista extends View{
  final Bitmap buf=Bitmap.createBitmap(360,640,Bitmap.Config.ARGB_8888); final me.lcdui.Graphics g=new me.lcdui.Graphics(new android.graphics.Canvas(buf));
  final Rect r=new Rect(); final Paint sin=new Paint(); float e=1,x0,y0; long abajo;
  Vista(){super(MainActivity.this);}
  protected void onDraw(android.graphics.Canvas c){
   Display.actual.render(g); e=Math.min(getWidth()/360f,getHeight()/640f);
   int w=(int)(360*e),h=(int)(640*e); x0=(getWidth()-w)/2f; y0=(getHeight()-h)/2f; r.set((int)x0,(int)y0,(int)x0+w,(int)y0+h);
   c.drawColor(Color.BLACK); c.drawBitmap(buf,null,r,sin); }
  public boolean onTouchEvent(MotionEvent m){
   int a=m.getActionMasked(), i=m.getActionIndex(), x=(int)((m.getX(i)-x0)/e), y=(int)((m.getY(i)-y0)/e);
   if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){ abajo=System.currentTimeMillis(); Display.actual.toque(0,x,y); }
   else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_POINTER_UP){ if(y<60&&x<250&&System.currentTimeMillis()-abajo>1500) comandos(); else Display.actual.toque(1,x,y); }
   else if(a==MotionEvent.ACTION_MOVE) Display.actual.toque(2,x,y);
   return true; }
 }
 // en la portada: mantener pulsado arriba para escribir hola
 void comandos(){ final EditText t=new EditText(this);
  new AlertDialog.Builder(this).setView(t).setPositiveButton("OK",(d,w)->{ Pista p=(Pista)Display.actual; if(p.estado==1) p.estado=0; for(char ch:t.getText().toString().toCharArray()) p.tecla(ch); }).show(); }
 public boolean onKeyDown(int k,KeyEvent ev){ int u=ev.getUnicodeChar(); if(u>0){ Display.actual.tecla(u); return true; } return super.onKeyDown(k,ev); }
 protected void onPause(){ super.onPause(); pausados.clear(); for(Player p:Player.todos) if(p.sonando){ try{p.stop();}catch(Exception x){} pausados.add(p); } }
 protected void onResume(){ super.onResume(); for(Player p:pausados) try{p.start();}catch(Exception x){} }
}
