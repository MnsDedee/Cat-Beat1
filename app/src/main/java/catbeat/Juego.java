package catbeat;
import me.midlet.MIDlet;
import me.lcdui.*;
import me.media.*;
import java.io.*;
import java.util.Random;

public class Juego extends MIDlet {
  Pista p; static Juego yo;
  protected void startApp(){ yo=this; if(p==null){p=new Pista(); Display.getDisplay(this).setCurrent(p); new Thread(p).start();} }
  protected void pauseApp(){}
  protected void destroyApp(boolean u){ if(p!=null){p.vivo=false; p.callar();} }
}

class Pista extends Canvas implements Runnable {
  static final int HZ=138, META=238;
  volatile boolean vivo=true;
  Graphics G; int k=1,ox=0,vh=320,w,h;
  int estado=0,nivel=0,cancion=0,L=2,bpm,VIAJE,total,pasos,combo,vuelta,puntos;
  boolean infinito,sonando;
  int[] carril=new int[4096],tono=new int[4096]; boolean[] hecho=new boolean[4096];
  long inicio,msgT; long[] flash=new long[6]; String msg=""; Player pl;
  int[] color={0xffc21a,0x2f9bff,0xff4f9a,0x4fd860,0xb060ff,0xff8a30}, sombra={0x9a5c00,0x0c4a99,0x97205a,0x1d7a30,0x582f7f,0x7f4518};
  int[] largo=new int[4096]; int sosten=-1,fallos,imperf,velMin; long finT;
  byte[] logros=new byte[24]; int gana,pagina=0,tab=0; long okT; String escrito="";
  String[] nombres={"LADRILLO VA","MIDNIGHT REVERIE","SAWTOOTH SURGE","A BUTTERFLY","FURY","TWO","SOMEONE SPRING","JEALOUSY","RIGHT BACK"};
  boolean invul,sinMiss,perfecto,ganar; int monto=0; Player[] triunfo=new Player[2];
  void fijar(int v){ monto=Math.min(9999999,Math.max(0,v)); logros[10]=(byte)monto; logros[11]=(byte)(monto>>8); logros[12]=(byte)(monto>>16); guardar(true); }
  void celebrar(){
    int q=fallos==0&&imperf==0?1:0;
    try{ if(triunfo[q]==null) triunfo[q]=wav(q==1?"/epic.wav":"/win.wav"); sonar(triunfo[q]); }catch(Throwable e){ anotar(e); }
  }
  void callarTriunfo(){ for(int q=0;q<2;q++) if(triunfo[q]!=null) try{ triunfo[q].stop(); }catch(Exception e){} }
  boolean[] abre=new boolean[4096]; int L0=2,px0,modo=0; boolean dur=false;
  int racha=0, vida=100; long grisT2; Player fin; Image roto;
  int vistos=0; long grisT; Image velo;
  void avisarFallo(long now){
    if(sinMiss) fallos=0;
    if(fallos<vistos) vistos=fallos;
    if(fallos>vistos){ while(vistos<fallos){ vida-=Math.min(30,10+5*racha); racha++; vistos++; } grisT=now; try{ Display.getDisplay(Juego.yo).vibrate(220); }catch(Throwable e){} }
    if(estado!=4&&estado!=6) return;
    int d=(int)Math.min(9999L,now-grisT);
    if(estado==4&&grisT>0&&d<420){
      try{ if(velo==null){ velo=Image.createImage("/gris.png"); roto=Image.createImage("/roto.png"); }
        if(d<90) G.drawImage(velo,ox,0,20); else G.drawImage(roto,ox,0,20); }catch(Throwable e){}
      for(int q=0;q<22;q++){ int x=(q*47)%176, y=(q*29)%90+d*(3+q%4)/8; px(x,y,2+q%4,5+q%3*3,q%3==0?0xffffff:0xff3060); }
      texto("FALLO",90,140,4,0xff3060);
    }
    color[4]=0xb060ff; color[5]=0xff8a30; sombra[4]=0x582f7f; sombra[5]=0x7f4518; if(invul) vida=100; int v=Math.max(0,vida); px(8,56,164,9,0x140c22); px(10,58,160*v/100,5,v>50?0x50e070:v>25?0xffc030:(now/150%2==0?0xff3050:0xffffff));
    if(vida<=0&&estado==4){
      callar(); estado=10;
      try{ if(fin==null) fin=wav("/over.wav"); sonar(fin); }catch(Throwable e){ anotar(e); }
    }
  }
  String[] mel={
   "t.t.u.w.w.u.t.r.p.p.r.t.t..rr...t.t.u.w.w.u.t.r.p.p.r.t.r..pp...",
   "r.kmopr.k.k.t.prtvw.k.k.p.rpomo.popmk.j.kmokm...",
   "o.o.o.o.m.k.k.j.h.h.k.o.t.t.t.t.r.p.p.o.m.m.o.p.o.p.o.s.p.o...",
   "tstsorpm..dhmo..hlop..h.tstsorpm..dhmo..hpom....",
   "","v...t...r...q...o...m...o...q...v.t.r.q.o.m.o.q.rqrjmhjfomopr...","","",
   "moprtpt.sos.ror.moprtpty wtptw...","",""};
  int[][] bajos={{48,55,48,55},{55,48,50,55},{-52,-52,-57,59},{-57,52,-57,52},{},{50,57,-59,-54,55,50,55,57},{},{},{-57,-57,52,-57},{}};
  byte[] fuerza; Jardin jardin; boolean enJardin;
  boolean petalos(){ return !propia; }
  void cargarPetalos(){
    try{
      InputStream r=getClass().getResourceAsStream("/s"+cancion+".bin"); byte[] todo=new byte[16384]; int tam=0,q;
      while((q=r.read(todo,tam,16384-tam))>0) tam+=q; r.close();
      N=tam/4; fuerza=new byte[N]; total=0; L=L0; int carriles=L0, car=0;
      for(int i=0;i<N;i++){ int tipo=todo[i*4]; fuerza[i]=todo[i*4+1]; largo[i]=todo[i*4+3]&255; abre[i]=tipo==2;
        hecho[i]=tipo==0; if(tipo!=0){ total++; if(dur){ car=(car+1+todo[i*4+2])%carriles; carril[i]=car; } else carril[i]=todo[i*4+2]%carriles; } if(tipo==2) carriles=(dur?10:6)-carriles; }
      if(dur){ int ant=-1, lanes=6;
        for(int i=0;i<N;i++){ if(hecho[i]) continue;
          if(abre[i]){ lanes=10-lanes; ant=-1; continue; }
          if(ant>=0&&i-ant>=(cancion==8?5:7)&&largo[ant]==0){ int m=(ant+i)/2; hecho[m]=false; largo[m]=0; carril[m]=(carril[ant]+2)%lanes; total++; }
          ant=i; } }
      bpm=600; VIAJE=Math.max(1100,1800-vuelta*100);
    }catch(Exception e){ anotar(e); }
  }
  void cambiar(){ soltar(); L=(dur?10:6)-L; }
  void abrir(int i){
    hecho[i]=true; pasos++; combo++; racha=0; puntos+=200; msg="CAMBIO"; msgT=System.currentTimeMillis(); cambiar();
    for(int l=0;l<L;l++) perf[l]=msgT;
  }
  int porAbrir(){
    long t=System.currentTimeMillis()-inicio;
    for(int i=0;i<N;i++) if(abre[i]&&!hecho[i]&&Math.abs(VIAJE+(long)i*paso()-t)<400) return i;
    return -1;
  }
  protected void pointerDragged(int x,int y){
    if(estado==4&&!propia&&Math.abs((x-ox)/k-px0)>22){ int i=porAbrir(); if(i>=0) abrir(i); }
  }
  boolean clasica(){ return !petalos()&&cancion<10&&mel[cancion].length()>0; }
  String[] skins={"ORIGINAL","MINIMAL","NEON 80","AGUA"};
  int monedas(){ return (logros[10]&255)+(logros[11]&255)*256+(logros[12]&255)*65536; }
  void pagar(int v){ v+=monedas(); logros[10]=(byte)v; logros[11]=(byte)(v>>8); logros[12]=(byte)(v>>16); guardar(true); } int nuevos=0; boolean cuatro=false;
  String[] estrella={"...a...","..aaa..","aaaaaaa",".aaaaa.","..aaa..",".aa.aa.",".a...a."};
  Pista(){ setFullScreenMode(true); guardar(false); }
  void guardar(boolean escribir){
    try{
      me.rms.RecordStore r=me.rms.RecordStore.openRecordStore("logros",true);
      if(r.getNumRecords()==0) r.addRecord(logros,0,24);
      else if(escribir) r.setRecord(1,logros,0,24);
      else { byte[] v=r.getRecord(1); System.arraycopy(v,0,logros,0,Math.min(24,v.length)); }
      r.closeRecordStore();
    }catch(Exception e){}
  }
  void premiar(){
    if(propia){ gana=25; nuevos=0; pagar(25); return; }
    int b=1;
    if(fallos==0) b|=2;
    if(fallos==0&&imperf==0) b|=4;
    if(L0==4&&velMin==50) b|=8;
    nuevos=b&~logros[cancion]; logros[cancion]|=b;
    int n=(b&1)+(b>>1&1)+(b>>2&1); gana=n>1?n*50:25; pagar(gana);
  }
  void astro(int x,int y,int z,boolean si,long now,int fase){
    int salto=si?(int)((now/140+fase)%4)/2:0;
    sprite(estrella,x,y-salto,z+2,0x140c22,0);
    sprite(estrella,x,y-salto-1,z,si?(((now/200+fase)%5==0)?0xffffff:0xffd21f):0x55506a,0);
    if(si&&(now/160+fase*3)%7<2){ px(x+z/3,y-z*7/10-salto,3,1,0xffffff); px(x+z/3+1,y-z*7/10-1-salto,1,3,0xffffff); }
  }
  int[] letras={025755,065656,034443,065556,074647,074644,034553,055755,072227,011152,055655,044447,057755,065555,025552,065644,025563,065655,034216,072222,055557,055552,055775,055255,055222,071247};
  int[] cifras={075557,026227,071747,071717,055711,074717,074757,071111,075757,075717};
  void px(int x,int y,int a,int b,int c){ G.setColor(c); G.fillRect(ox+x*k,y*k,a*k,b*k); }
  void texto(String s,int cx,int y,int z,int c){
    int x=cx-s.length()*4*z/2;
    for(int i=0;i<s.length();i++,x+=4*z){
      char ch=s.charAt(i);
      int m=ch>='A'&&ch<='Z'?letras[ch-'A']:ch>='0'&&ch<='9'?cifras[ch-'0']:ch=='.'?2:ch=='-'?0700:ch=='+'?02720:0;
      for(int b=0;b<15;b++) if((m>>(14-b)&1)!=0){ px(x+(b%3)*z+1,y+(b/3)*z+1,z,z,0x140c22); px(x+(b%3)*z,y+(b/3)*z,z,z,c); }
    }
  }
  void sprite(String[] s,int cx,int base,int z10,int c1,int c2){
    int an=s[0].length(), al=s.length;
    for(int f=0;f<al;f++) for(int i=0;i<an;i++){
      char p=s[f].charAt(i); if(p=='.')continue;
      int x0=cx+(i*2-an)*z10/20, x1=cx+((i+1)*2-an)*z10/20, y0=base-(al-f)*z10/10, y1=base-(al-f-1)*z10/10;
      if(x1>x0&&y1>y0) px(x0,y0,x1-x0,y1-y0,p=='a'?c1:p=='b'?c2:p=='w'?0xffffff:0x241820);
    }
  }
  String[][] adornos={
    {"..aaaaa..",".aabbbaa.","aabbbbbaa","aabbbbbaa",".aabbbaa.","..aaaaa..","....k....",".ww.k....","..wwk.ww.","....kww..","....k...."},
    {"...kkk...","..kaaak..","..kkkkk..","...www...","...aaa...","...aaa...","..wwwww..","..wwwww..","..aaaaa..",".wwwwwww.",".aaaaaaa."},
    {"aaaaaaaaaaa","awwawwawwaa","awwawwawwaa","aaaaaaaaaaa","awwawwawwaa","awwawwawwaa","aaaaaaaaaaa","abaaaaaaaba",".kk.....kk."},
    {".aa...aa.","awaa.aaaa","awaaaaaaa","aaaaaaaaa",".aaaaaaa.","..aaaaa..","...aaa...","....a....","....k....","....k...."}};
  String[] abejita={
    "....k......k....",".....k....k.....","....kkkkkkkk....","...kaakaakaak...",".wwkaaaaaaaakww.","wwwkaakaakaakwww","wwwkaakaakaakwww",".wwkaaaakaaakww.","...kkkkkkkkkk...","...kaaaaaaaak...","...kkkkkkkkkk....","....kaaaaaak....",".....kk..kk....."};
  // cielo1, cielo2, suelo1, suelo2, camino1, camino2, adorno1, adorno2
  int[][] temas={
    {0x3f9bf0,0xc6ecff,0x3f8f34,0x58aa3c,0xb8864b,0xa5743c,0xffd21f,0x6b3d14},
    {0x0c1434,0x3a5a86,0x0e2a4a,0x16406a,0x48505e,0x3c4452,0xe0443c,0x8ad0ff},
    {0x1a1440,0x7a3c78,0x20203a,0x2a2a48,0x55505c,0x48434f,0xe8483a,0xffd84a},
    {0xe0588c,0xffe0e8,0xb02c60,0xc84478,0x8a3c5c,0x762e4e,0xff3c6c,0xffc0d4}};


  int paso(){ return 30000/bpm; }
  void callar(){ if(pl!=null){ pl.close(); pl=null; } }
  void preparar(){
    Random r=new Random(cancion*7919+2027);
    int[] motivo=new int[16]; for(int i=0;i<16;i++) motivo[i]=r.nextInt(7);
    total=0; int tipo=0,ini=0,libre=0;
    for(int s=0;s<512;s++){
      tono[s]=(motivo[(s+(parte(s)==2?5:0))%16]+(parte(s)==2?2:parte(s)==3?(s/8)%3:0))%9; hecho[s]=true; largo[s]=0;
      if(s%8==0){ tipo=r.nextInt(cancion<2?3:5); ini=r.nextInt(L); }
      int q=s%8, c=-1;
      if(tipo==0){ if(q%2==0) c=ini; }
      else if(tipo==1){ if(q%2==0) c=(ini+q/2)%L; }
      else if(tipo==2){ if(q==0){ c=ini; largo[s]=4+r.nextInt(3); libre=s+largo[s]+2; } }
      else if(tipo==3){ if(q%2==0||(q<4&&cancion>3)) c=(ini+q)%L; }
      else if(q%2==0||(cancion>5&&q>4)){ int z=(ini+q/2)%(2*L-2); c=z<L?z:2*L-2-z; }
      if(c>=0&&s<504&&(s>=libre||largo[s]>0)){ carril[s]=c; hecho[s]=false; total++; }
      else largo[s]=0;
    }
  }
  String[] coro={
   "r.r.t.p.r.tut.p.r.tut.r.p.r.k...w.w.u.t.r.u.t.r.p.r.t.r.p...p...",
   "y.tvwyv.r.r.w.tvwyw.t.t.u.rtutr.t.u.t.r.p.r.t.r.p.o.m.ok......",
   "x.x.x.x.v.t.t.s.q.q.t.x.y.y.y.y.{.y.x.x.v.s.t.v.x.v.t.s.t.......",
   "o.prutt.srsrrp.orprrpoo..htt..tsstsorpm...dhmo..hpom....m.......",
   "","tvwyvtvwyoqrtvwrvtvwyvwyvtrtvtr.wvtrqomoqrtvwytvrtvqtrqomo.....","","",
   "tvwywtw.vsv.uru.tvwywtwy{ywty{..","",""};
  int parte(int s){ int[] p={0,1,2,1,2,3,2,4}; return p[s/64]; }
  char nota(int s){
    int p=parte(s); String t=p==2?coro[cancion]:mel[cancion];
    if(p==3) return s%2==1?'.':t.charAt((s%64/2)%t.length());
    return s<32||s>=504?'.':t.charAt((s%64)%t.length());
  }
  void partitura(){
    total=0; int libre=0;
    for(int s=0;s<512;s++){
      char c=nota(s); hecho[s]=true; largo[s]=0;
      if(s<32){ if(s>=8&&s%4==0){ carril[s]=(s/4)%L; hecho[s]=false; total++; } continue; }
      if(c<'a'||s>=504||s<libre||(cancion<2&&s%2==1)) continue;
      carril[s]=(c-'a'+s/16)%L; hecho[s]=false; total++;
      if(s<500&&nota(s+1)=='.'&&nota(s+2)=='.'&&nota(s+3)=='.'){ largo[s]=3; libre=s+5; }
    }
  }
  void empezar(){
    callar(); if(petalos()) cargarPetalos(); else if(!propia){ N=512; preparar(); if(clasica()) partitura(); } else for(int i=0;i<N;i++) hecho[i]=!nota_[i]; if(fx[0]==null)efectos(); if(propia) abrirPista(); else musica(); callarTriunfo(); vida=100; racha=0; vistos=0; grisT=0; pasos=0; combo=0; msg=""; sosten=-1; fallos=0; imperf=0; velMin=vel; nuevos=0; sonando=false;
    inicio=System.currentTimeMillis(); estado=4;
    if(ganar){ pasos=total; fallos=0; imperf=0; puntos=total*100; if(!propia){ premiar(); logros[cancion]|=15; nuevos=15; guardar(true); } callar(); finT=System.currentTimeMillis(); estado=5; celebrar(); }
  }
  void jugar(){
    if(infinito) dur=false;
    L0=L;
    propia=false; N=512;
    int[] duro={150,180,174,145,160}; bpm=(cancion<10?118+cancion*6:duro[cancion-10])+vuelta*8; if(bpm>220)bpm=220;
    VIAJE=2200-Math.min(9,cancion)*100-vuelta*100; if(VIAJE<900)VIAJE=900;
    empezar();
  }
  Player[] fx=new Player[2]; String error=null; long[] perf=new long[6];
  static final int HZW=11025;
  void voz(int[] m,int ini,int largo,double f0,double f1,int vol,int tipo){
    double fase=0; int semilla=12345;
    for(int i=0;i<largo&&ini+i<m.length;i++){
      fase+=(f0+(f1-f0)*i/largo)/HZW; double p=fase-(int)fase; int v;
      if(tipo==0) v=p<0.5?1000:-1000;
      else if(tipo==1) v=p<0.25?1000:-333;
      else if(tipo==2) v=(int)((p<0.5?4*p-1:3-4*p)*1000);
      else if(tipo==4) v=(int)((p*2-1)*1000);
      else { semilla=semilla*1103515245+12345; v=((semilla>>16)&2047)-1024; }
      m[ini+i]+=v*vol/1000*(largo-i/2)/largo;
    }
  }
  double hz(int n){ return 440*Math.pow(2,(n-69)/12.0); }
  void le(DataOutputStream d,int v,int bytes)throws IOException{ for(int i=0;i<bytes;i++) d.write((v>>(8*i))&255); }
  Player wav(int[] m)throws Exception{
    int n=m.length;
    ByteArrayOutputStream f=new ByteArrayOutputStream(n+44); DataOutputStream d=new DataOutputStream(f);
    d.writeInt(0x52494646); le(d,36+n,4); d.writeInt(0x57415645);
    d.writeInt(0x666d7420); le(d,16,4); le(d,1,2); le(d,1,2); le(d,HZW,4); le(d,HZW,4); le(d,1,2); le(d,8,2);
    d.writeInt(0x64617461); le(d,n,4);
    byte[] b=new byte[n];
    for(int i=0;i<n;i++) b[i]=(byte)(128+Math.max(-127,Math.min(127,m[i])));
    d.write(b);
    byte[] todo=f.toByteArray();
    String[] tipos={"audio/x-wav","audio/wav",null};
    Exception fallo=null;
    for(int t=0;t<3;t++){
      try{ Player p=Manager.createPlayer(new ByteArrayInputStream(todo),tipos[t]); p.prefetch(); return p; }
      catch(Exception e){ fallo=e; }
    }
    throw fallo;
  }
  void anotar(Throwable e){
    String x=e.toString(); x=x.substring(x.lastIndexOf('.',x.indexOf(':')<0?x.length():x.indexOf(':'))+1);
    error=x.toUpperCase();
  }
  void canto(int[] m,int ini,int largo,double f0,int sil){
    int[][] F={{800,1200},{500,1700},{350,2200},{500,900},{350,700}};
    int v=sil%10, c=sil/10;
    double p=0,u=0,u2=0,z=0,z2=0,r=0.95,a=0,b=0; Random az=new Random(sil);
    for(int i=0;i<largo&&ini+i<m.length;i++){
      if(i%64==0){ double g=Math.min(1,i/900.0); int f1=(int)(300+(F[v][0]-300)*g), f2=(int)((c==1?900:c==2?1600:F[v][1])*(1-g)+F[v][1]*g);
        a=2*r*Math.cos(6.2832*f1/HZW); b=2*r*Math.cos(6.2832*f2/HZW); }
      p+=f0*(1+0.01*Math.sin(i*0.0034))/HZW;
      double x=(p-(int)p)*2-1, y=x+a*u-r*r*u2, q=x+b*z-r*r*z2;
      u2=u; u=y; z2=z; z=q;
      double env=Math.min(1,i/300.0)*Math.min(1,(largo-i)/900.0);
      m[ini+i]+=(int)((y+q*0.6)*(c==1&&i<700?2:4)*env);
      if((c==3&&i<900)||(c==4&&i<250)) m[ini+i]+=az.nextInt(40)-20;
    }
  }
  void cuerda(int[] m,int ini,int largo,double f,int vol){
    int p=Math.max(2,(int)(HZW/f)); int[] b=new int[p]; Random r=new Random(p);
    for(int i=0;i<p;i++) b[i]=r.nextInt(2000)-1000;
    for(int i=0;i<p;i++) b[i]=(b[i]+b[(i+1)%p])/2;
    for(int i=0;i<largo&&ini+i<m.length;i++){ int j=i%p; m[ini+i]+=b[j]*vol/1000; b[j]=(b[j]+b[(j+1)%p])*499/1000; }
  }
  void piano(int[] m,int ini,int largo,double f,int vol){
    double g=vol, w=6.2831853*f/HZW;
    for(int i=0;i<largo&&ini+i<m.length;i++){
      double a=w*i; m[ini+i]+=(int)(g*(Math.sin(a)+0.4*Math.sin(2*a)+0.15*Math.sin(3*a))*Math.min(1,i/60.0)*Math.min(1,(largo-i)/200.0));
      g*=0.99975;
    }
  }
  boolean propia=false; int N=512,hoja=0; byte[] datos; String tipoArchivo,ruta="",aviso="";
  boolean[] nota_=new boolean[4096]; java.util.Vector lista=new java.util.Vector();
  void listar(String r){
    ruta=r; hoja=0; aviso=""; lista.removeAllElements();
    try{
      java.util.Enumeration en;
      if(r.length()==0) en=me.io.file.FileSystemRegistry.listRoots();
      else { me.io.file.FileConnection f=(me.io.file.FileConnection)me.io.Connector.open("file:///"+r); en=f.list(); f.close(); }
      while(en.hasMoreElements()){ String x=(String)en.nextElement(), m=x.toLowerCase();
        if(x.endsWith("/")||m.endsWith(".mp3")||m.endsWith(".wav")) lista.addElement(x); }
      if(lista.size()==0) aviso="SIN MP3 NI WAV AQUI";
    }catch(Throwable e){ aviso="SIN PERMISO O ERROR"; }
  }
  void abrirPista(){
    try{ pl=Manager.createPlayer(new ByteArrayInputStream(datos),tipoArchivo); pl.prefetch(); }catch(Throwable e){ anotar(e); }
  }
  int bits(int pos,int n){ int v=0; for(int i=pos;i<pos+n;i++) v=v*2+((datos[i>>3]>>(7-(i&7)))&1); return v; }
  void cargar(String nombre){
    try{
      me.io.file.FileConnection f=(me.io.file.FileConnection)me.io.Connector.open("file:///"+ruta+nombre);
      if(f.fileSize()>15000000){ aviso="ARCHIVO MUY GRANDE"; f.close(); return; }
      datos=new byte[(int)f.fileSize()];
      DataInputStream in=new DataInputStream(f.openInputStream()); in.readFully(datos); in.close(); f.close();
      int[] e=new int[4096]; int fin=0;
      if(nombre.toLowerCase().endsWith(".wav")){
        tipoArchivo="audio/x-wav"; dur=false;
        int i=12; while(i+8<datos.length&&!(datos[i]=='d'&&datos[i+1]=='a')){ int t=bits((i+4)*8,8)|bits((i+5)*8,8)<<8|bits((i+6)*8,8)<<16; i+=8+t+(t&1); }
        int por=((datos[28]&255)|(datos[29]&255)<<8|(datos[30]&255)<<16)/10, ancho=datos[34]==8?1:2;
        for(int q=0,p=i+8;q<4096&&p+por<=datos.length;q++,p+=por){
          long suma=0; for(int j=p+ancho-1;j<p+por;j+=ancho*8) suma+=Math.abs(ancho==1?(datos[j]&255)-128:(int)datos[j]);
          e[q]=(int)(suma*64/Math.max(1,por/(ancho*8))); fin=q+1;
        }
      } else {
        tipoArchivo="audio/mpeg";
        int i=0; double ms=0;
        if(datos[0]=='I'&&datos[1]=='D'&&datos[2]=='3') i=10+((datos[6]&127)<<21|(datos[7]&127)<<14|(datos[8]&127)<<7|(datos[9]&127));
        int[] br1={0,32,40,48,56,64,80,96,112,128,160,192,224,256,320}, br2={0,8,16,24,32,40,48,56,64,80,96,112,128,144,160}, srs={44100,48000,32000};
        while(i+40<datos.length&&ms<409000){
          int b1=datos[i+1]&255, b2=datos[i+2]&255, ver=(b1>>3)&3, bi=b2>>4, si=(b2>>2)&3;
          if((datos[i]&255)!=255||(b1&0xE0)!=0xE0||ver==1||((b1>>1)&3)!=1||bi==0||bi==15||si==3){ i++; continue; }
          boolean uno=ver==3, mono=((datos[i+3]&255)>>6)==3;
          int sr=srs[si]/(uno?1:ver==2?2:4), ch=mono?1:2;
          int p=(i+4+((b1&1)==0?2:0))*8+(uno?9+(mono?5:3)+4*ch:8+ch);
          for(int g=0;g<(uno?2:1);g++){
            int q=(int)(ms/100); if(q<4096){ e[q]=Math.max(e[q],bits(p+g*59*ch+21,8)*4); fin=q+1; }
            ms+=576000.0/sr;
          }
          i+=(uno?144:72)*(uno?br1:br2)[bi]*1000/sr+((b2>>1)&1);
        }
      }
      if(fin<50){ aviso="NO SE PUDO LEER"; return; }
      N=fin; L=cuatro?4:2;
      int[] d=new int[N]; for(int q=1;q<N;q++) d[q]=Math.max(0,e[q]-e[q-1]);
      int ult=-9, carr=0; total=0;
      for(int q=0;q<N;q++){
        long suma=0; int c=0; for(int j=Math.max(0,q-8);j<Math.min(N,q+9);j++){ suma+=d[j]; c++; }
        boolean golpe=q>0&&q<N-1&&d[q]*c>suma*13/10&&d[q]>=d[q-1]&&d[q]>=d[q+1]&&q-ult>=3;
        if(!golpe&&q-ult>=12&&e[q]>0) golpe=true;
        nota_[q]=golpe; hecho[q]=!golpe; largo[q]=0;
        if(golpe){ carr=(carr+1+d[q]%(L-1))%L; carril[q]=carr; ult=q; total++; }
      }
      propia=true; titulo=nombre.toUpperCase(); infinito=false; cancion=Math.abs(nombre.hashCode()%15); vuelta=0; puntos=0; bpm=300; VIAJE=1800; empezar();
    }catch(Throwable x){ aviso="NO SE PUDO ABRIR"; anotar(x); }
  }
  void musica(){
    try{ pl=wav("/s"+cancion+".wav"); }catch(Throwable e){ anotar(e); }
  }
  Player wav(String ruta_)throws Exception{
    InputStream in=getClass().getResourceAsStream(ruta_); ByteArrayOutputStream o=new ByteArrayOutputStream(4000000);
    byte[] b=new byte[8192]; int n; while((n=in.read(b))>0) o.write(b,0,n); in.close();
    Player p=Manager.createPlayer(new ByteArrayInputStream(o.toByteArray()),"audio/x-wav"); p.prefetch(); return p;
  }
  void efectos(){
    try{ fx[0]=wav("/pan.wav"); fx[1]=wav("/pan.wav"); }catch(Throwable e){ anotar(e); }
  }
  void sonar(Player p){
    try{ p.stop(); p.setMediaTime(0); }catch(Exception e){}
    try{ p.start(); }catch(Throwable e){ anotar(e); }
  }
  Player menuPl; boolean menuHecho=false; int vel=10; long pausaT;
  boolean es(){ String l=System.getProperty("microedition.locale"); return l!=null&&l.toLowerCase().startsWith("es"); }
  int ver(){ return dur?VIAJE/2:VIAJE*10/vel; }
  void crearMenu(){
    menuHecho=true;
    try{ menuPl=wav("/menu.wav"); menuPl.setLoopCount(-1); }catch(Throwable e){ anotar(e); }
  }
  public void run(){
    boolean suena=false;
    while(vivo){
      boolean quiere=estado!=4&&estado!=6&&estado!=10;
      if(quiere&&!menuHecho) crearMenu();
      if(menuPl!=null&&quiere!=suena){
        suena=quiere;
        try{ if(quiere) menuPl.start(); else menuPl.stop(); }catch(Exception e){ anotar(e); }
      }
      if(estado==4){
        long t=System.currentTimeMillis()-inicio;
        if(!sonando&&t>=VIAJE){ sonando=true; if(pl!=null)sonar(pl); }
        if(t>VIAJE+(long)N*paso()+600){
          if(infinito){ pagar(25); vuelta++; jugar(); } else { callar(); premiar(); finT=System.currentTimeMillis(); estado=5; celebrar(); }
        }
      }
      repaint(); serviceRepaints();
      try{Thread.sleep(30);}catch(InterruptedException e){}
    }
    if(menuPl!=null) menuPl.close();
  }
  void pisar(int lado){
    if(estado!=4||lado>=L)return;
    long now=System.currentTimeMillis(), t=now-inicio;
    flash[lado]=now; msgT=now;
    int mejor=-1; long min=260;
    for(int i=0;i<N;i++){
      long d=Math.abs(VIAJE+(long)i*paso()-t);
      if(!hecho[i]&&(propia||!abre[i])&&carril[i]%L==lado&&d<min){ min=d; mejor=i; }
    }
    if(mejor<0)return;
    hecho[mejor]=true; pasos++; combo++; racha=0;
    boolean p=perfecto||min<110; puntos+=p?100:min<180?70:40; msg=p?"PERFECTO":min<180?"BIEN":"OK";
    if(p){ perf[lado]=now; vida=Math.min(100,vida+2); } else { imperf++; if(min<180) vida=Math.min(100,vida+1); }
    if(largo[mejor]>0) sosten=mejor;
    if(fx[0]!=null) sonar(fx[p?1:0]);
  }
  void soltar(){
    int i=sosten; if(i<0||estado!=4)return; sosten=-1;
    long now=System.currentTimeMillis(), falta=VIAJE+(long)(i+largo[i])*paso()-(now-inicio);
    msgT=now;
    if(falta<220){ puntos+=100; msg="BIEN HECHO"; } else { fallos++; combo=0; msg="SOLTASTE"; }
  }
  protected void pointerReleased(int x,int y){ soltar(); }
  protected void keyReleased(int key){ soltar(); }
  void tecleo(char c){
    c=Character.toUpperCase(c);
    if(c<='9'&&escrito.length()>0&&escrito.charAt(escrito.length()-1)==c) return;
    escrito+=c;
    if(escrito.endsWith("HOLA")||escrito.endsWith("4652")){ escrito=""; monto=monedas(); estado=11; }
    if(escrito.length()>8) escrito=escrito.substring(4);
  }
  protected void pointerPressed(int x,int y){
    int a=(x-ox)/k, b=y/k; px0=a;
    if(estado==11){ if(b>=80&&b<105) fijar(a<60?monto-1000:a<120?0:monto+1000);
      else if(b>=115&&b<140) invul=!invul; else if(b>=145&&b<170) sinMiss=!sinMiss; else if(b>=175&&b<200) perfecto=!perfecto; else if(b>=205&&b<230) ganar=!ganar; else if(b>=250) estado=0; return; }
    if(estado==5) callarTriunfo();
    if(estado==10){ if(b>=180&&b<215){ if(fin!=null){ try{fin.stop();}catch(Exception e){} } empezar(); }
      else if(b>=230&&b<265){ if(fin!=null){ try{fin.stop();}catch(Exception e){} } estado=propia?9:infinito?3:2; } return; }
    if(estado==9){
      if(b>260){ if(a<60) estado=1; else if(a<120){ int c=ruta.lastIndexOf('/',ruta.length()-2); listar(c<0?"":ruta.substring(0,c+1)); } else hoja=(hoja+1)*6<lista.size()?hoja+1:0; }
      else if(b<30) cuatro=!cuatro;
      else if(b>=50&&b<254){ int i=hoja*6+(b-50)/34; if(i<lista.size()){ String z=(String)lista.elementAt(i); if(z.endsWith("/")) listar(ruta+z); else cargar(z); } }
      return;
    }
    if(estado==1&&b>=20&&b<54){ estado=9; listar(""); return; }
    if(estado==7){
      if(b>260) estado=1;
      else if(b>=40&&b<68) tab=a<90?0:1;
      else if(tab==1){ int i=(b-80)/20; if(b>=80&&i<9&&(logros[17]>>i&1)==0&&monedas()>=300){ logros[17]|=1<<i; pagar(-300); } }
      else if(b>=80&&b<250){
        int i=(b-80)/34;
        if(tab==0&&i<4){
          if(i==3&&logros[15]==3) logros[16]=(byte)((logros[16]+1)%4);
          if(i==0||(logros[14]>>i&1)!=0) logros[15]=(byte)i;
          else if(monedas()>=300){ pagar(-300); logros[14]|=1<<i; logros[15]=(byte)i; }
          guardar(true);
        } else if(tab==1&&i<5&&(logros[13]>>i&1)==0&&monedas()>=500){ logros[13]|=1<<i; pagar(-500); }
      }
      return;
    }
    if(estado==1&&b>=220&&b<256){ estado=7; return; }
    if(estado==6){
      if(b>=80&&b<115){ inicio+=System.currentTimeMillis()-pausaT; estado=4; if(sonando&&pl!=null){ try{pl.start();}catch(Exception e){anotar(e);} } }
      else if(b>=140&&b<180){ if(!dur&&a<70&&vel>10) vel-=5; else if(!dur&&a>110&&vel<50) vel+=5; velMin=Math.min(velMin,vel); }
      else if(b>=205&&b<240){ callar(); estado=propia?9:infinito?3:2; }
    }
    else if(estado==4){ if(b<56&&a>134){ soltar(); pausaT=System.currentTimeMillis(); estado=6; if(pl!=null){ try{pl.stop();}catch(Exception e){} } } else pisar(Math.max(0,Math.min(L-1,a*L/180))); }
    else if(estado==0){ if(b<24&&a>140) quiere3D=!quiere3D; else estado=1; }
    else if(estado==1){
      if(b>=110&&b<150){infinito=false; estado=2;} else if(b>=170&&b<210){infinito=true; estado=3;} else if(b>260) estado=0;
    } else if(estado==2){
      if(b>260){ if(a<90) estado=1; }
      else if(b<34){ if(a<90) vel=vel>=50?10:vel+5; else { modo=(modo+1)%3; cuatro=modo==1; } }
      else if(b>=50&&b<260){ int n=Math.min(8,(b-50)/24); cancion=n; dur=modo==2; if(dur&&(logros[17]>>n&1)==0){ estado=7; tab=1; return; } L=dur?6:cuatro?4:2; vuelta=0; puntos=0; jugar(); }
    } else if(estado==3){
      if(b>260) estado=1;
      else if(b>=90&&b<120) cancion=(cancion+(a<90?8:1))%9;
      else if(b>=140&&b<170) L=a<90?2:4;
      else if(b>=200&&b<240){ vuelta=0; puntos=0; jugar(); }
    } else estado=propia?9:infinito?3:2;
  }
  protected void keyPressed(int key){ if(estado==11){ if(key>='0'&&key<='9') fijar(monto*10+key-'0'); else if(key=='*'||key==8||key==-8) fijar(monto/10); return; } if(estado==4&&!propia&&key=='5'){ int i=porAbrir(); if(i>=0) abrir(i); } if(estado==0){
      char c=key>32&&key<127?(char)key:0;
      try{ String x=getKeyName(key); if(x!=null&&x.length()==1) c=x.charAt(0); }catch(Exception e){}
      if(c!=0) tecleo(c);
    } if(key>='1'&&key<='4') pisar(key-'1'); }

  int mezcla(int a,int b,int i){ int r=0; for(int s=0;s<=16;s+=8){int x=(a>>s)&255,y=(b>>s)&255; r|=(x+(y-x)*i/9)<<s;} return r; }
  int medio(int y){ return 3+(y-HZ)*76/(META-HZ); }
  int orilla(int c,int y){ return 90-medio(y)+c*2*medio(y)/L; }
  void caja(int x,int y,int a,int al,int col){
    int d=a/2+1, lado=x<90?1:-1;
    for(int i=0;i<d;i++) px(lado>0?x+a/2+i:x-a/2-1-i,y-al-i/2,1,al,mezcla(col,0,4));
    for(int j=0;j<d/2;j++) px(x-a/2+lado*j*2,y-al-j-1,a,1,mezcla(col,0xffffff,3));
    px(x-a/2,y-al,a,al,col);
  }
  void cono(int x,int y,int a,int al,int col){
    for(int j=0;j<al;j++){ int an=a*j/al/2+1; px(x-an,y-al+j,an,1,mezcla(col,0xffffff,2)); px(x,y-al+j,an,1,mezcla(col,0,3)); }
  }
  void bola(int x,int y,int r,int col){
    for(int j=-r;j<=r;j++){ int an=(int)Math.sqrt(r*r-j*j); px(x-an,y+j,an*2+1,1,mezcla(col,0,(j+r)*4/(2*r+1))); }
    px(x-r/2,y-r/2,r/3+1,r/3+1,0xffffff);
  }
  void solido(int n,int x,int y,int e,int[] c){
    int u=e+2;
    if(n==0){ caja(x,y,u/3+1,u,0x6b3d14); for(int q=0;q<3;q++) cono(x,y-u/2-q*u/2,u*2-q*u/3,u,0x2f9a40); bola(x,y-u*5/2,u/4+1,c[6]); }
    else if(n==1){ for(int q=0;q<4;q++) caja(x,y-q*u*3/4,u-q*u/10,u*3/4,q%2==0?c[6]:0xf0f0f0); bola(x,y-u*13/4,u/2,0xffe86a); }
    else if(n==2){ caja(x,y,u*3/2,u*4,0x383060); for(int f=3;f<u*4-2;f+=4) for(int q=-u/2;q<u/2;q+=4) px(x+q,y-f,2,2,(f+q)%3==0?0x222040:c[7]); }
    else { cono(x,y,u,u*3,c[6]); bola(x,y-u*7/2,u*2/3,c[7]); }
  }
  void agua(long now){
    int sk=logros[15];
    int[][] mar={{0x042a5a,0x2fb6e8},{0x2a0850,0xb060e8},{0x04402c,0x3fe0a0},{0x50101c,0xff7a6a}};
    for(int y=0;y<vh;y+=3){
      int c;
      if(sk==1){ double o=(Math.sin(y*0.025+now*0.0007)+1)*4.5; c=mezcla(Math.sin(now*0.0002)>0?0x3a1c5a:0x1c2c6a,0xff8a5a,(int)o); }
      else if(sk==2) c=mezcla(0x05010f,0x3a0850,Math.min(9,y*9/vh));
      else c=mezcla(mar[logros[16]][0],mar[logros[16]][1],(int)((Math.sin(y*0.07+now*0.003)+1)*4));
      px(0,y,180,3,c);
    }
    if(sk==2) for(int i=0;i<20;i++) px(58-(i<10?i:19-i),30+i*3,64+2*(i<10?i:19-i),2,mezcla(0xffd21f,0xff2a9a,i/2));
    if(sk==3) for(int i=0;i<30;i++){ int x=(int)(i*37+Math.sin(now*0.002+i)*6)%180, y=vh-(int)((now/(18+i%5*5)+i*53)%vh); px(x,y,3+i%3,3+i%3,0xbfefff); px(x,y,1,1,0xffffff); }
    for(int y=HZ;y<vh;y++){
      int m=medio(y), z=y>HZ&&((154000/(y-HZ)+avance(now))/700)%2==0?0:1;
      int suelo=sk==1?0x101010:sk==2?0x0c0418:mar[logros[16]][0];
      int linea=sk==1?0xffffff:sk==2?0xff2a9a:0x9fe8ff;
      px(90-m,y,m*2,1,z==0?mezcla(suelo,linea,4):suelo);
      for(int q=0;q<=L;q++) px(90-m+q*2*m/L,y,1+(y-HZ)/90,1,linea);
      if(sk==2&&z==0){ px(0,y,90-m,1,0x20e0ff); px(90+m,y,90-m,1,0x20e0ff); }
    }
    for(int i=0;i<6;i++){
      long d=600+(i*1100+6600-avance(now)%6600)%6600; int y=HZ+(int)(154000/d), u=2+(y-HZ)/14;
      for(int l=-1;l<=1;l+=2){ int x=90+l*(medio(y)+8+u);
        if(sk==1) caja(x,y,u*2,u*2+(i%3)*u,i%2==0?0xe8e8e8:0x505050);
        else if(sk==2){ caja(x,y,u,u*5,0x1a0a30); px(x-u/2,y-u*5,u,2,color[i%4]); px(x-u/2,y-u*3,u,1,color[(i+1)%4]); bola(x,y-u*6,u/2+1,color[(i+1)%4]); }
        else { bola(x,y-u*2-(int)(Math.sin(now*0.004+i)*u),u+2,color[i%4]); cono(x,y,u*2,u*2,mar[logros[16]][1]); }
      }
    }
    for(int i=0;i<3;i++){ int x=30+i*60, y=62+(int)(Math.sin(now*0.0015+i*2)*9); if(sk==3) bola(x,y,7+i,color[i]); else caja(x,y,11+i*3,11+i*3,color[i]); }
  }
  int[][] mundos={
    {0xc83a62,0xffe4ee,0xf2b4c4,0x74223a,0xd8304e,0xffe6c0,0,0},{0x8a6ad0,0xffe0c0,0x7a3050,0xd8c8b0,0xf4ecd8,0xffd21f,1,0},
    {0xff6a2a,0xffd27a,0xd89a4a,0x8a5a3a,0x2f8a40,0xff4f7a,2,0},{0x050a24,0x2a3a70,0x102a30,0x40405a,0x1f6a50,0xf4f0d0,3,1},
    {0x1a1440,0x7a3c78,0x20203a,0x55505c,0x4a3a80,0xffd84a,4,1},{0x70b0e8,0xf0e8ff,0x4a7a5a,0x9a8a80,0xc8c0b8,0xd03050,5,3},
    {0x10002a,0xff3a8a,0x0c0418,0x20103a,0x20e0ff,0xff2a9a,6,1},{0xff8ab0,0xfff0b0,0x20a0b0,0xe8d090,0x2faa50,0xff8a3a,7,0},
    {0x101018,0x4a3a50,0x2a2430,0x504850,0x7a6a80,0x60e0ff,8,3},{0x08080c,0x203060,0x101420,0x303444,0x303038,0x4fd860,9,4},
    {0x200000,0xff6a20,0x301008,0x483030,0xff5a10,0xffe040,10,4},{0x100008,0x902040,0x200810,0x382028,0x909098,0xff2040,11,2},
    {0x0a1420,0x506878,0x0a3048,0x384858,0x8898a8,0xfff060,11,2},{0x000008,0x14204a,0x04081a,0x202048,0x8040c0,0x40ffb0,12,4},
    {0x040010,0x301860,0x080420,0x282050,0x80f0ff,0xffb0ff,13,4}};
  long avance(long now){ return now*8000/(estado==4||estado==6?Math.max(1,ver()):2000); }
  void solido(int n,int x,int y,int u,int c1,int c2){
    if(n==0){ caja(x,y,u/3+1,u,0x6b3d14); for(int q=0;q<3;q++) cono(x,y-u/2-q*u/2,u*2-q*u/3,u,0x2f9a40); bola(x,y-u*5/2,u/4+1,c1); }
    else if(n==1){ caja(x,y,u*3/2,u/2,c1); caja(x,y-u/2,u*2/3,u*3,c1); caja(x,y-u*7/2,u*3/2,u/2,c1); bola(x,y-u*9/2,u/3+1,c2); }
    else if(n==2){ caja(x,y,u/2+1,u*3,c1); caja(x-u*3/4,y-u*3/2,u/3+1,u,c1); caja(x+u*3/4,y-u,u/3+1,u,c1); bola(x,y-u*3,u/3+1,c2); }
    else if(n==3){ caja(x,y,u/3+1,u,0x302018); cono(x,y-u/2,u,u*4,c1); }
    else if(n==4){ caja(x,y,u*3/2,u*4,c1); for(int f=3;f<u*4-2;f+=4) for(int q=-u/2;q<u/2;q+=4) px(x+q,y-f,2,2,(f+q)%3==0?0x222040:c2); }
    else if(n==5){ caja(x,y,u,u*3,c1); cono(x,y-u*3,u*2,u*2,c2); px(x-1,y-u*2,u/4+1,u/2+1,0x202030); }
    else if(n==7){ for(int q=0;q<4;q++) caja(x+q*q*u/16,y-q*u,u/3+1,u,0x8a5a2a); for(int q=-2;q<=2;q++) bola(x+u*9/16+q*u*2/3,y-u*4+Math.abs(q)*u/3,u/2+1,c1); bola(x+u/2,y-u*7/2,u/3+1,c2); }
    else if(n==8){ cono(x-u/2,y,u*2,u*3,c1); cono(x+u/2,y,u,u*2,c2); }
    else if(n==9){ caja(x,y,u*2,u*3,c1); bola(x,y-u,u*2/3,0x101014); bola(x,y-u,u/4+1,c2); bola(x,y-u*9/4,u/3+1,c2); }
    else if(n==10){ caja(x,y,u,u,0x281810); cono(x,y-u,u*3/2,u*3,c1); cono(x,y-u,u*2/3,u*2,c2); }
    else if(n==11){ cono(x,y,u,u*5,c1); caja(x,y-u*3,u*2,u/4+1,c1); bola(x,y-u*5,u/2+1,c2); }
    else if(n==12){ caja(x,y,u/2+1,u*2,c1); bola(x,y-u*2,u,c1); bola(x-u/3,y-u*7/3,u/4+1,c2); }
    else { cono(x,y-u*2,u*3/2,u*2,c1); bola(x,y-u*3/2,u/2+1,c2); }
  }
  void arco(int y,int c){
    int m=medio(y)+4+(y-HZ)/10, al=m, g=1+(y-HZ)/30;
    caja(90-m,y,g,al,c); caja(90+m,y,g,al,c); px(90-m,y-al-g,m*2,g,c); px(90-m,y-al-g,m*2,1,0xffffff);
  }
  boolean en3D, probado=false, quiere3D=false; String titulo="";
  HD hd; boolean sinHD=false;
  boolean usarHD(Graphics g,long now,long t){
    if(sinHD||k!=2||logros[15]!=0||(estado!=4&&estado!=6)) return false;
    try{ if(hd==null) hd=new HD(); paleta(); hd.dibujar(g,this,now,t); return true; }catch(Throwable e){ sinHD=true; anotar(e); return false; }
  }
  boolean usar3D(Graphics g,long now,long t){ return false; }
  void paleta(){
    int[][] pal={{0xffc21a,0x2f9bff,0xff4f9a,0x4fd860},{0xf4f4f4,0x9a9a9a,0xd0d0d0,0x707070},{0x20e0ff,0xff2a9a,0xb060ff,0xffe02a},{0xbfefff,0x6fd0f0,0xe8fbff,0x8fe0ff}};
    for(int i=0;i<4;i++){ color[i]=pal[logros[15]][i]; sombra[i]=mezcla(color[i],0,4); }
  }
  void fondo(int n,long now){
    int[][] pal={{0xffc21a,0x2f9bff,0xff4f9a,0x4fd860},{0xf4f4f4,0x9a9a9a,0xd0d0d0,0x707070},{0x20e0ff,0xff2a9a,0xb060ff,0xffe02a},{0xbfefff,0x6fd0f0,0xe8fbff,0x8fe0ff}};
    for(int i=0;i<4;i++){ color[i]=pal[logros[15]][i]; sombra[i]=mezcla(color[i],0,4); }
    if(logros[15]>0){ agua(now); return; }
    int[] c=mundos[n]; long a=avance(now); int m4=n%4;
    for(int y=0;y<HZ;y+=3) px(0,y,180,3,mezcla(c[0],c[1],y*9/HZ));
    for(int y=HZ-30;y<HZ;y+=3) for(int x=(y/3)%2*3;x<180;x+=6) px(x,y,2,1,0xffffff);
    for(int f=0;f<3;f++) for(int i=-1;i<6;i++) sprite(motivos[m4],i*38+(int)((now/(90-f*20))%38)+f%2*19,82+f*22,16-f*2,mezcla(c[4],c[1],f*2+3),mezcla(c[4],c[1],f*2+1));
    for(int i=0;i<22;i++){ int y=(int)((i*41+now/60)%(HZ+40)); px((i*67)%180,y,1+i%2,1+i%2,0xffffff); }
    for(int y=HZ;y<vh;y++) px(0,y,180,1,mezcla(c[1],c[2],Math.min(9,(y-HZ)/3)));
    for(int i=13;i>=0;i--){
      int y=HZ+(int)(100000/(500+(i*450+6300-a%6300)%6300)), an=2+(y-HZ)/6, al=1+(y-HZ)/22, paso=12+(y-HZ)*2/3;
      for(int x=90%paso+(i%2)*paso/2-paso;x<190;x+=paso){ px(x,y,an,al,mezcla(c[2],c[4],5)); px(x+an/4,y-al/2,an/2,al*2,mezcla(c[2],c[4],5)); }
    }
    for(int y=HZ;y<vh;y++){
      int m=medio(y); long d=y>HZ?100000/(y-HZ):100000; long z=d+a;
      int base=(z/350)%2==0?c[3]:mezcla(c[3],0,1);
      px(90-m,y,m*2,1,base);
      for(int q=-2;q<=2;q++) px(90+q*m/2,y,1,1,mezcla(c[3],0,3));
      if(y>HZ+4&&(z%350)<d/14) px(90-m,y,m*2,1,mezcla(c[3],0,3));
      int an=1+(y-HZ)/16, borde=(z/200)%2==0?c[5]:0xa86838;
      px(90-m-an,y,an,1,borde); px(90+m,y,an,1,borde);
    }
    for(int i=5;i>=0;i--){
      long d=600+(i*900+5400-a%5400)%5400; int y=HZ+(int)(100000/d), e=3+(y-HZ)/5;
      for(int l=-1;l<=1;l+=2){
        int x=90+l*(medio(y)+6+(y-HZ)/3), t=(i+(l>0?2:0))%3;
        px(x-e/2,y,e,1+e/12,mezcla(c[2],0,3));
        if(t==0) sprite(rosa,x,y,e,c[4],0x2f7a3a);
        else if(t==1){ px(x-e/10,y-e,1+e/5,e,0xffd050); sprite(motivos[m4],x,y-e,e*2,c[4],mezcla(c[4],0,3)); }
        else sprite(globo,x,y-e/2,e*3/2,c[4],c[5]);
      }
    }
  }
  String[][] motivos={
    {"..aa...aa..",".aaaaaaaaa.","aaaabbbaaaa","bbbbbbbbbbb",".aaaaaaaaa.","...aaaaa..."},
    {"...aaaaa...",".aaaaaaaaa.","aaaabbbaaaa","aaaabbbaaaa",".aaaaaaaaa.","...aaaaa..."},
    {".....a.....","....aaa....","aaaaabaaaaa",".aaabbbaaa.","..aaa.aaa..",".aa.....aa."},
    {".aa...aa...","aaaa.aaaa..","..bbb...bbb",".aa...aa...","aaaa.aaaa..","..bbb...bbb"}};
  String[] rosa={"..aaaaa..",".aaaaaaa.",".aawaaaa.",".aaaawaa.","..aaaaa..","...aaa...","....b....",".bb.b....","..bbb.bb.","....bbb..","....b....","....b...."};
  String[] globo={"..abbba..",".aabbbaa.","aaabbbaaa","aaabbbaaa",".aabbbaa.",".aabbbaa.","..abbba..","...abba..","...k.k...","...k.k...","...kkk...","...kkk..."};
  String[] pieIzq={"...k.......k...","...aa.....aa...","....k.....k....","..bbk.bb.bb....","..aa.aa.aa.bb..","..aa.aa.aa.aa..",".waaaaaaaaaaaw.","wwaakaaaakaaaww","wwaakaaaakaaaww","wwaaaakkaaaaaww",".waaaaaaaaaaaw.","..kkkkkkkkkkk..","..ccccccccccc..","..kkkkkkkkkkk..","..ccccccccccc.."};
  void personaje(int x,int base,int z,boolean izq,boolean salta){
    if(salta) base-=4;
    int an=pieIzq[0].length();
    if(!izq) for(int q=0;q<8;q++){ int[] dx={-6,-7,-6,-3,3,6,7,6},dy={-10,-6,-2,-12,-12,-10,-6,-2}; bola(x+dx[q]*z/10,base+dy[q]*z/10,z/5,0x58a8ff); }
    for(int f=0;f<pieIzq.length;f++) for(int i=0;i<an;i++){
      char p=pieIzq[f].charAt(i); if(p=='.'||(!izq&&(f<3||p=='w'))) continue;
      int col=p=='a'?(izq?0xf4cc98:0xffd23a):p=='b'?(izq?0x6a4418:0x3a86ff):p=='w'?0xdff4ff:p=='c'?(izq?0xffc21a:0x3fa050):0x241820;
      px(x+(i*2-an)*z/20,base-(pieIzq.length-f)*z/10,z/10+1,z/10+1,col);
    }
    px(x-z*4/10,base-z*6/10,z/5+1,z/10+1,0xff8aa0); px(x+z*3/10,base-z*6/10,z/5+1,z/10+1,0xff8aa0);
  }
  void abeja3d(int x,int y,int r,int col){
    long now=System.currentTimeMillis(); int al=(int)((now/90)%2)*r/5, o=r/3+1;
    bola(x-r,y-r/3-al,r*2/3,0xcdefff); bola(x+r,y-r/3-al,r*2/3,0xcdefff);
    for(int l=-1;l<=1;l+=2){ for(int j=0;j<r/2;j++) px(x+l*(r/3+j/2),y-r-j,1,2,0x3a2430); bola(x+l*(r/3+r/4),y-r*3/2,r/5+1,0xff9ac0); }
    bola(x,y,r,col);
    for(int j=r/2;j<r;j+=r/4+1){ int an=(int)Math.sqrt(r*r-j*j); px(x-an,y+j,an*2+1,r/8+1,0x4a2c28); }
    for(int l=-1;l<=1;l+=2){
      int ex=x+l*r*2/5;
      bola(ex,y-r/8,o*2/3+1,0x201420); px(ex-o/2,y-r/8-o/2,o/2+1,o/2+1,0xffffff); px(ex+o/4,y-r/8+o/4,1,1,0xffffff);
      px(x+l*r*2/3-r/6,y+r/6,r/3+1,r/8+1,0xff7a90);
    }
    px(x-r/6,y+r/5,1,2,0x201420); px(x+r/6,y+r/5,1,2,0x201420); px(x-r/6+1,y+r/5+2,r/3-1,1,0x201420);
  }
  void boton(int x,int y,int a,int al,int col,String s){
    px(x+2,y+3,a,al,0x140c22); px(x,y,a,al,col); px(x+2,y+2,a-4,al-4,0x241838);
    texto(s,x+a/2,y+al/2-5,2,0xffffff);
  }
  protected void paint(Graphics g){
    pintar(g); avisarFallo(System.currentTimeMillis());
  }
  Image[][] baile=new Image[4][2];
  void pintar(Graphics g){
    if(estado==11){ G=g; px(0,0,180,vh,0x101420); texto("COMANDOS",90,20,3,0x60ff90); texto("MONEDAS "+monto,90,56,2,0xffd21f);
      boton(6,80,52,25,0x888888,"-1000"); boton(64,80,52,25,0x888888,"0"); boton(122,80,52,25,0x888888,"+1000");
      String[] t={"INVULNERABLE","SIN MISS","TODO PERFECTO","GANAR YA"}; boolean[] on={invul,sinMiss,perfecto,ganar};
      for(int i=0;i<4;i++) boton(10,115+i*30,160,25,on[i]?0x50e070:0x555566,t[i]+(on[i]?" SI":" NO"));
      boton(30,252,120,28,0xff4f9a,"CERRAR"); return; }
    if(estado==10){ G=g; long t0=System.currentTimeMillis(); px(0,0,180,vh,0x12020c);
      for(int q=0;q<40;q++) px((q*43)%180,(int)((q*61+t0/(20+q%5*6))%vh),1,5,0xa01840);
      texto("GAME",90,60+(int)(t0/300%2),8,0xff3060); texto("OVER",90,108,8,0xffffff); texto("PASOS "+pasos,90,155,2,0xffd21f);
      boton(30,180,120,35,0x50e070,"REINTENTAR"); boton(30,230,120,35,0xff4f9a,"SALIR"); return; }
    G=g; w=getWidth(); h=getHeight(); k=Math.max(1,w/180); ox=(w-180*k)/2; vh=h/k+1;
    if(System.currentTimeMillis()-grisT<300&&estado==4) ox+=(int)(System.currentTimeMillis()/30%2)*14-7;
    long now=estado==6?pausaT:System.currentTimeMillis(), t=estado==4||estado==6?now-inicio:0;
    g.setColor(0); g.fillRect(0,0,w,h);
    enJardin=false;
    if((estado==4||estado==6)&&petalos()&&k==2){ try{ if(jardin==null) jardin=new Jardin(); paleta(); jardin.dibujar(g,this,now,t); enJardin=true; }catch(Throwable e){ anotar(e); } }
    en3D=enJardin||usar3D(g,now,t)||usarHD(g,now,t);
    if(!en3D) fondo(estado==4||estado==6?(int)cancion:(int)(now/5000%8),now);
    if(estado==4){ juego(now,t); return; }
    if(estado==6){
      juego(now,t); boolean e=es();
      px(14,60,152,192,0xffd21f); px(17,63,146,186,0x140c22);
      texto(e?"PAUSA":"PAUSED",90,67,2,0xffffff);
      boton(30,80,120,35,color[3],e?"REANUDAR":"RESUME");
      texto(e?"VELOCIDAD":"SPEED",90,126,2,0xffd21f);
      boton(24,145,40,30,color[1],"-"); boton(116,145,40,30,color[1],"+");
      texto("X"+(vel/10)+"."+(vel%10),90,154,3,0xffffff);
      boton(30,205,120,35,color[2],e?"SALIR":"EXIT");
      return;
    }
    int brillo=color[(int)(now/250%4)];
    if(estado==0){
      texto("",164,4,1,0xffffff);
      texto("CAT",90,30+(int)(now/200%3),8,brillo);
      texto("BEAT",90,74+(int)(now/200%3),8,0xffffff);
      try{ if(baile[0][0]==null) for(int i=0;i<4;i++) for(int f=0;f<2;f++) baile[i][f]=Image.createImage("/dn"+i+f+".png");
        int golpe=(int)(now/480%2);
        for(int i=0;i<4;i++) G.drawImage(baile[i][(golpe+i)%2],ox+(23+i*45)*k,166*k-((golpe+i)%2==0?(int)(Math.max(0,240-now%480)/16):0),33);
      }catch(Throwable e){}
      if(now-okT<2500) texto("OK",90,6,4,0x4fd860);
      boton(30,176,120,30,brillo,es()?"JUEGA":"PLAY");
      if(now/500%2==0) texto(es()?"TOCA LA PANTALLA":"TOUCH THE SCREEN",90,238,2,0xffffff);
      return;
    }
    if(estado==9){
      boton(30,4,120,26,color[cuatro?2:1],cuatro?"4 TECLAS":"2 TECLAS");
      texto("MI MUSICA",90,36,2,brillo);
      for(int i=0;i<6&&hoja*6+i<lista.size();i++){
        String x=((String)lista.elementAt(hoja*6+i)).toUpperCase(); int y=50+i*34;
        boton(6,y,168,28,color[x.endsWith("/")?1:0],""); texto(x.substring(0,Math.min(38,x.length())),90,y+11,1,0xffffff);
      }
      texto(aviso,90,256,1,0xff4d4d);
      boton(4,268,54,24,0x888888,"ATRAS"); boton(63,268,54,24,color[1],"SUBIR"); boton(122,268,54,24,color[2],"MAS"); return;
    }
    if(estado==1){ boton(20,22,140,30,color[1],"MI MUSICA"); texto("ELIGE MODO",90,60,3,brillo); boton(20,110,140,40,color[0],"NIVELES"); boton(20,170,140,40,color[2],"INFINITO"); boton(20,220,140,36,color[3],"TIENDA"); texto("MONEDAS "+monedas(),90,88,2,0xffd21f); }
    else if(estado==2){
      boton(8,6,80,26,color[3],"X"+(vel/10)+"."+(vel%10));
      boton(92,6,80,26,color[cuatro?2:1],modo==2?"HARDCORE":cuatro?"4 TECLAS":"NORMAL");
      texto("MONEDAS "+monedas(),90,38,2,0xffd21f);
      for(int i=0;i<9;i++){
        int n=i, y=50+i*24, col=color[n%4];
        px(10,y+4,164,21,0x140c22); px(8,y+2,164,21,col); px(10,y+4,160,17,0x241838);
        px(12,y+14,30,9,col); texto(""+(n+1),27,y+13,2,0x140c22);
        for(int e=0;e<3;e++) astro(17+e*10,y+(e==1?9:11),9,(logros[n]>>e&1)!=0,now,n+e);
        texto(nombres[n],106,y+6,1,0xffffff);
        texto((n<5&&!cuatro?"2 TECLAS  ":"4 TECLAS  ")+"ESTRELLAS",106,y+14,1,col);
        if((logros[n]&8)!=0) astro(164,y+14,12,true,now,n);
      }
      boton(8,268,80,24,0x888888,"ATRAS"); return;
    } else if(estado==3){
      texto("INFINITO",90,50,3,brillo);
      boton(10,90,160,30,color[0],"-  "+(cancion+1)+"  -"); texto(nombres[cancion],90,126,1,0xffffff);
      boton(10,140,76,30,L==2?0xffffff:0x555555,"2 T"); boton(94,140,76,30,L==4?0xffffff:0x555555,"4 T");
      boton(30,200,120,40,color[3],"JUGAR");
    } else if(estado==7){
      texto("MONEDAS "+monedas(),90,14,2,0xffd21f);
      boton(8,40,80,28,tab==0?0xffffff:0x555555,"SKINS"); 
      boton(92,40,80,28,tab==1?0xffffff:0x555555,"HARD");
      for(int i=0;i<(tab==0?4:9);i++){
        int al=tab==0?34:20, y=80+i*al; boolean mia=tab==0?i==0||(logros[14]>>i&1)!=0:(logros[17]>>i&1)!=0;
        boton(8,y,164,al-4,color[i%4],"");
        texto(tab==0?skins[i]:nombres[i],90,y+4,1,0xffffff);
        texto(mia?(tab==1?"COMPRADO":logros[15]==i?"EN USO":"USAR"):"300",90,y+al-10,1,0xffd21f);
      }
    } else {
      if(!infinito) texto("GANASTE "+gana,90,214,2,0xffd21f);
      texto("FIN",90,30,6,brillo);
      for(int e=0;e<(propia?0:4);e++){
        boolean si=(logros[cancion]>>e&1)!=0; long d=now-finT-500-e*450;
        if(e==3&&!si) continue;
        int x=e==3?90:45+e*45, y=e==3?252:e==1?100:108;
        boolean ver=si&&((nuevos>>e&1)==0||d>0);
        astro(x,y,e==3?30:40,ver,now,e);
        if(ver&&(nuevos>>e&1)!=0&&d<500) for(int j=0;j<8;j++){ int[] dx={1,1,0,-1,-1,-1,0,1},dy={0,1,1,1,0,-1,-1,-1}; px(x+dx[j]*(int)d/14,y-14+dy[j]*(int)d/14,3,3,0xffd21f); }
      } texto("PASOS "+pasos,90,140,2,0xffffff);
      texto("DE "+total,90,158,2,0xffffff); texto("PUNTOS "+puntos,90,184,2,0xffd21f);
    }
    boton(50,268,80,24,0x888888,"ATRAS");
    if(now-okT<2500) texto("OK",90,2,3,0x4fd860);
  }
  int proy(long falta){ long d=1000+Math.max(-750L,falta*8000/ver()); return HZ+(int)((META-HZ)*1000L/d); }
  void cola(int i,long a,long b){
    int c=carril[i], fin=Math.min(vh,proy(a));
    for(int y=Math.max(HZ+3,proy(Math.min(b,(long)ver())));y<fin;y++){
      int x=orilla(c,y), an=orilla(c+1,y)-x;
      px(x+an/3,y,an/3+1,1,color[c]); px(x+an/2,y,1+an/16,1,0xffffff);
    }
  }
  int i2(){ return 94; }
  void juego(long now,long t){
    if(sosten>=0){
      long resto=VIAJE+(long)(sosten+largo[sosten])*paso()-t;
      if(resto<=0) soltar(); else { if(!en3D) cola(sosten,0,resto); perf[carril[sosten]]=now-60; }
    }
    for(int l=0;l<L&&!en3D;l++){
      boolean on=now-flash[l]<120;
      for(int y=META-13;y<=META+13;y++){
        int a=orilla(l,y)+3, b=orilla(l+1,y)-3; boolean marco=y<META-10||y>META+10;
        px(a,y,b-a,1,marco?color[l]:on?0xffffff:mezcla(mundos[cancion][3],0,3));
        px(a-1,y,1,1,0x140c22); px(b,y,1,1,0x140c22);
        if(!marco){ px(a,y,3,1,color[l]); px(b-3,y,3,1,color[l]); }
      }
    }
    for(int i=N-1;i>=0;i--){
      long falta=VIAJE+(long)i*paso()-t;
      if(hecho[i]||falta>ver()) continue;
      if(falta<-260){ hecho[i]=true; if(sinMiss) continue; combo=0; fallos++; if(!propia&&abre[i]) cambiar(); continue; }
      if(en3D) continue;
      if(largo[i]>0) cola(i,falta,falta+largo[i]*paso());
      int y=proy(falta), c=carril[i], alto=2+(y-HZ)/8, gr=1+(y-HZ)/14;
      for(int yy=y-alto/2;yy<=y+alto/2+gr&&yy<vh;yy++){
        int q=Math.min(yy,y+alto/2), a=orilla(c,q), b=orilla(c+1,q), in=1+(b-a)/9;
        boolean canto=yy==y-alto/2||yy==y+alto/2||yy==y+alto/2+gr;
        px(a+in,yy,b-a-2*in,1,canto?0xffffff:yy<y+alto/2?color[c]:sombra[c]);
        px(a+in,yy,1,1,0xffffff); px(b-in-1,yy,1,1,0xffffff);
      }
      if(alto>5){ int x=(orilla(c,y)+orilla(c+1,y))/2; px(x-alto/4,y-alto/4,alto/2,alto/3+1,sombra[c]); px(x-alto/4,y+alto/6,alto/2,1+alto/8,sombra[c]); }
    }
    for(int l=0;l<L;l++){
      int e=(int)(now-perf[l]); if(e>350) continue;
      int cx=(orilla(l,META)+orilla(l+1,META))/2, an=(orilla(l+1,META)-orilla(l,META))/2+e/14, al=12+e/12;
      px(cx-an,META-al,an*2,2,0xffffff); px(cx-an,META+al,an*2,2,0xffffff);
      px(cx-an,META-al,2,al*2,color[l]); px(cx+an-2,META-al,2,al*2,color[l]);
      for(int q=-1;q<=1;q++) px(cx+q*an*2/3-1,META-20-e/4,3,Math.max(1,70-e/5),0xffffff);
      for(int q=0;q<12;q++){ int r=e/8+q%3*4; int[] dx={2,2,1,0,-1,-2,-2,-2,-1,0,1,2},dy={0,-1,-2,-2,-2,-1,0,1,2,2,2,1}; px(cx+dx[q]*r/2,META+dy[q]*r/2,4,4,q%2==0?0xffffff:0xffe02a); }
    }
    if(enJardin){
      texto(nombres[cancion],78,6,2,0xffe4f0); texto(""+pasos,90,24,4,0xffffff);
      int av=(int)Math.max(0,Math.min(160,t*160/(VIAJE+(long)N*paso()))); px(10,48,160,2,0x6a4a78); px(10,48,av,2,0xffb8d6);
      px(159,2,19,17,0x2c1c3e); px(163,5,4,11,0xffffff); px(170,5,4,11,0xffffff);
      if(now-msgT<400) texto(msg+(combo>4?" X"+combo:""),90,108,2,msg.equals("PERFECTO")?0xffe27a:0xffffff);
      if(error!=null){ texto("SIN AUDIO",90,60,2,0xff8090); texto(error.substring(0,Math.min(44,error.length())),90,74,1,0xffffff); }
      return;
    }
    int pie=Math.min(vh-18,298);
    for(int l=0;l<L&&!en3D;l++){
      int x=(2*l+1)*90/L;
      personaje(x,pie,L==2?32:20,l%2==0,now-flash[l]<180);
      texto(es()?"PIE":l%2==0?"LEFT":"RIGHT",x,pie+3,1,color[l]);
      texto(es()?(l%2==0?"IZQ":"DER"):"FOOT",x,pie+10,1,color[l]);
    }
    if(en3D&&L==2) for(int l=0;l<2;l++) texto(es()?(l==0?"PIE IZQ":"PIE DER"):(l==0?"LEFT FOOT":"RIGHT FOOT"),45+l*90,303,2,color[l]);
    if(L==2){ texto(""+pasos,90,pie-30,4,0xffd21f); texto(es()?"PASOS":"STEPS",90,pie-6,1,0xffffff); }
    else texto(""+pasos,90,82,3,0xffd21f);
    texto("CAT BEAT",82,3,3,0xffffff);
    px(8,21,164,34,0xb89cf0); px(10,23,160,30,0x14102a);
    px(14,26,22,22,0x8a74c8); bola(25,37,9,0x141020); bola(25,37,3,0xb89cf0);
    px(25+(int)(Math.cos(now/300.0)*6),37+(int)(Math.sin(now/300.0)*6),2,2,0xffffff);
    String nom=propia?titulo:nombres[cancion]; if(nom.length()>32) nom=nom.substring(0,32);
    texto(nom,104,27,nom.length()<=16?2:1,0xffffff);
    texto(propia?"MI MUSICA":infinito?"LOOP "+(vuelta+1):"NIVEL "+(cancion+1),90,39,1,0xb89cf0);
    int pct=(int)Math.max(0,Math.min(100,t*100/(VIAJE+(long)N*paso())));
    px(42,48,100,2,0x3a3458); px(42,48,pct,2,0xb89cf0); px(41+pct,46,3,6,0xffffff); texto(""+pct,158,45,1,0xffffff);
    px(8,57,164,10,0x140c22);
    int[] arco={0xff5a40,0xff9a2a,0xffe02a,0x5ee04a,0x2fd0d0,0x4a8bff,0xb45aff};
    for(int i=0;i<20;i++) px(11+i*8,59,7,6,i<=pct/5?arco[i*7/20]:0x2a2840);
    int dif=3;
    texto(dif<3?"EASY":dif<5?"HARD":"EXTREME",60,70,1,0xffd21f);
    for(int i=0;i<5;i++) px(86+i*9,69,7,7,i<dif?arco[3-Math.min(3,i)]:0x2a2840);
    px(159,2,19,17,0x140c22); px(163,5,4,11,0xffffff); px(170,5,4,11,0xffffff);
    if(!propia) texto(new String[]{"INTRO","ESTROFA","CORO","PUENTE","FINAL"}[parte((int)Math.max(0,Math.min(511,(t-VIAJE)/paso())))],90,i2(),1,0xffffff);
    if(now-msgT<400) texto(msg+(combo>4?" X"+combo:""),90,108,msg.equals("PERFECTO")?3:2,msg.equals("PERFECTO")?0xffe02a:0xffffff);
    if(error!=null){ texto("SIN AUDIO",90,118,2,0xff4d4d);
      for(int i=0;i<error.length()&&i<132;i+=44) texto(error.substring(i,Math.min(error.length(),i+44)),90,76+i/44*8,1,0xffffff); }
  }
}
