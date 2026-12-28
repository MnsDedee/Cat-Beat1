package catbeat;
import me.lcdui.*;
class Jardin {
  Image[][] mari=new Image[3][2]; Image[][] cielo=new Image[9][6], cuy=new Image[2][2]; Image[] luz=new Image[9], chispa=new Image[9], rayo=new Image[9];
  Graphics g; int ox;
  Jardin()throws Exception{
    for(int i=0;i<2;i++){ gato[i]=c("gd"+i); pata[i]=c("pata"+i); }
    for(int i=0;i<6;i++) mari[i/2][i%2]=c("m"+i/2+i%2);
    for(int s=0;s<9;s++){ luz[s]=c("g0"); chispa[s]=c("h0"); rayo[s]=c("r0"); }
    for(int i=0;i<2;i++) for(int f=0;f<2;f++) cuy[i][f]=c("cu"+i+f);
  }
  Image c(String n)throws Exception{ return Image.createImage("/"+n+".png"); }
  void r(int c,int x,int y,int w,int h){ g.setColor(c); g.fillRect(ox+x,y,w,h); }
  void quad(int c,int x1,int x2,int y1,int x3,int x4,int y2){
    g.setColor(c); g.fillTriangle(ox+x1,y1,ox+x2,y1,ox+x4,y2); g.fillTriangle(ox+x1,y1,ox+x4,y2,ox+x3,y2);
  }
  void linea(int c,int a,int b,int d,int e){ g.setColor(c); g.drawLine(ox+a,b,ox+d,e); }
  int medio(int y){ return 5+(y-276)*152/200; }
  int borde(int q,int L,int y){ return 180-medio(y)+q*2*medio(y)/L; }
  int[][] tg=new int[9][], tr=new int[9][]; Image[][] obj=new Image[8][8]; int[] buf=new int[360*364]; boolean gira;
  int[] textura(String n){
    try{ int[] t=new int[4096]; c(n).getRGB(t,0,64,0,0,64,64); return t; }catch(Exception e){ return new int[4096]; }
  }
  Image objeto(int s,int q){
    if(obj[s][q]==null) try{ obj[s][q]=c("o"+s+"_"+q); }catch(Exception e){}
    return obj[s][q];
  }
  // plano 3D: cada fila de pantalla es una distancia; la textura avanza igual que las teclas
  void suelo(int s,long a,int alto){
    if(tg[s]==null){ tg[s]=textura("tg"+s); tr[s]=textura("tr"+s); }
    for(int f=0;f<alto;f+=2){
      int d=200000/(f+2), v=(int)(((d+a)/11)&63)*64, m=medio(276+f), sombra=Math.min(256,70+f*3);
      for(int x=0;x<360;x+=2){
        int dx=x-180, c=(dx>-m&&dx<m)?tr[s][v+(dx+m)*63/(2*m)]:tg[s][v+((dx*d/9000)&63)];
        c=0xff000000|((((c&0xff00ff)*sombra)>>8)&0xff00ff)|((((c&0x00ff00)*sombra)>>8)&0x00ff00);
        if(gira) c=0xff000000|(c&0xff00)|((c>>16)&255)|((c&255)<<16);
        int q=f*360+x; buf[q]=c; buf[q+1]=c; if(f+1<alto){ buf[q+360]=c; buf[q+361]=c; }
      }
    }
    g.drawRGB(buf,0,360,ox,276,360,alto,false);
  }
  // tres paletas suaves por nivel: cielo, horizonte, adorno
  int[][][] tono={
    {{0xd98a6a,0xffe6c8,0xc8604a},{0xb0708a,0xffd0c0,0xa84a5a},{0x5a5a86,0xd8a8b8,0xc8785a}},
    {{0x6a74b0,0xd8d0f0,0xf0e0a0},{0x54589a,0xc0b0e0,0xd8d0f8},{0x343a70,0x9a90c8,0xa8e0e8}},
    {{0x8a62a8,0xf0c0e0,0x60c8d8},{0x5a6ab0,0xc0e0f0,0xe070b0},{0x403060,0xd090b0,0xf0b060}},
    {{0x8ac0e8,0xf0f8f0,0xe888b0},{0xc090c8,0xffdcd0,0xf0b050},{0x4a5890,0xb8b0d8,0x90b8f0}},
    {{0xe08880,0xffdcc0,0xe86a9a},{0x9a5a90,0xf0b0c0,0xf0c060},{0x3c2c5c,0xa870a0,0x70c8e0}},
    {{0xd07070,0xffd8a8,0xc84860},{0x804080,0xf090a8,0xf0d060},{0x282044,0x6080b0,0xe05078}},
    {{0x90c8f0,0xfff0e4,0xf080a8},{0xd89ab8,0xffe0b8,0x70b060},{0x40487c,0xb098c8,0xffb8d0}},
    {{0x40b0c0,0xf0f0d0,0xf06080},{0x7050a8,0xf0a0b0,0x60e0d0},{0x182050,0x5070b0,0xffd060}},
    {{0x40b0c0,0xf0f0d0,0xf06080},{0x7050a8,0xf0a0b0,0x60e0d0},{0x182050,0x5070b0,0xffd060}}};
  String[][] motivo={
    {"aaaaaaaaa","aaakaaaka","aaakaaaka","kkkkkkkkk","akaaakaaa","akaaakaaa","aaaaaaaaa"},
    {"...aaa...",".aaa.....","aaa......","aaa......","aaaa.....",".aaaaaaa.","...aaaa.."},
    {".....aaa.","....aaa..","...aaa...","..aaaaaa.","....aaa..","...aaa...","..aa....."},
    {".aa...aa.","aaaa.aaaa","aawaaawaa",".aaakaaa.","..aaaaa..",".aaakaaa.",".aa.k.aa."},
    {"..aaaaa..",".awawaaa.","aaa...awa","awa...aaa","aaa...aaa",".aaawaaa.","..aaaaa.."},
    {"....a....","...aaa...","...awa...","..aawaa..","..aaaaa..",".aaawaaa.","aaaaaaaaa"},
    {"...a.a...",".aaaaaaa.",".aaawaaa.","aaawwwaaa",".aaawaaa.",".aaaaaaa.","...a.a..."},
    {"..aaaaa..",".a.....a.","a.......a","aa.....aa","aaa...aaa","aaa...aaa",".a.....a."},
    {"..aaaaa..",".a.....a.","a.......a","aa.....aa","aaa...aaa","aaa...aaa",".a.....a."}};
  void cielo(Pista p,int s,int fase,long now){
    int[] c=tono[s][fase%3];
    for(int y=0;y<138;y+=3) p.px(0,y,180,3,p.mezcla(c[0],c[1],y*9/138));
    for(int f=0;f<3;f++) for(int i=-1;i<5;i++)
      p.sprite(motivo[s],i*46+(int)((now/(110-f*30))%46)+f%2*23,48+f*30,22-f*3,p.mezcla(c[2],c[1],4+f*2),c[1]);
    for(int i=-1;i<8;i++){ int x=i*28-(int)((now/60)%28), al=10+((i+(int)(now/1680))*7&15); p.px(x,138-al,24,al,p.mezcla(c[0],c[1],5)); }
    for(int y=120;y<138;y+=3) for(int x=(y/3)%2*3+(int)(now/200%6);x<180;x+=6) p.px(x,y,2,1,0xffffff);
  }
  Image[] gato=new Image[2], pata=new Image[2];
  void dibujar(Graphics gr,Pista p,long now,long t){
    g=gr; ox=p.ox; int s=p.cancion, L=p.L, h=p.h; long a=p.avance(now);
    int idx=(int)Math.max(0,Math.min(p.N-1,(t-p.VIAJE)/50)), e=p.fuerza[idx], fase=Math.min(5,idx*6/p.N);
    p.G=g;
    if(s==7) p.fondo(new int[]{0,6,1,7,3,11}[fase],now); else cielo(p,s,fase,now);
    int[] via={0x5a2830,0x1c2458,0x120424,0x4a3458,0x2a0c34,0x200010,0x96707a,0x40305a,0x202048}, raya={0xffb050,0x80d8ff,0xff30c8,0xffc8ee,0xff5ab0,0xff3040,0xffd2e1,0xc8a0ff,0x70f0e0};
    gira=fase>=3; if(s!=7){ suelo(s,a,Math.min(364,h-276)); p.G=g;
      for(int i=5;i>0;i--){ int y=138+100000/(600+(int)((i*1080+5400-a%5400)%5400)), z=6+(y-138)/3;
        for(int l=-1;l<=1;l+=2){ int x=90+l*(medio(y*2)/2+6+(y-138)/3); p.px(x-1,y-z,2,z,0x5a4a60); p.sprite(motivo[s],x,y-z,z,tono[s][fase%3][2],0xfff4e0); } }
    }
    for(int l=0;l<L;l++){ long d=now-p.perf[l];
      if(d<350) for(int y=286+(int)d/6;y<450;y+=3) linea((y/3)%2==0?0xffffff:p.color[l],borde(l,L,y)+2,y,borde(l+1,L,y)-2,y);
    }
    for(int l=0;l<L;l++){
      boolean on=now-p.flash[l]<150; int x1=borde(l,L,450)+4, x2=borde(l+1,L,450)-4, x3=borde(l,L,506)+4, x4=borde(l+1,L,506)-4;
      if(on){ g.drawImage(luz[s],ox+(x1+x2)/2,478,3); g.drawImage(rayo[s],ox+(x1+x2)/2,478,33); }
      quad(on?0xffffff:0x140c22,x1,x2,450,x3,x4,506);
      for(int k=0;k<4;k++){ linea(p.color[l],x1,450+k,x2,450+k); linea(p.color[l],x3,506-k,x4,506-k); linea(p.color[l],x1+k,450,x3+k,506); linea(p.color[l],x2-k,450,x4-k,506); }
    }
    for(int i=p.N-1;i>=0;i--){
      long falta=p.VIAJE+(long)i*p.paso()-t; boolean sost=i==p.sosten;
      if(!sost&&(p.hecho[i]||falta>p.ver()||falta<-260)) continue;
      int c=p.carril[i], y=2*p.proy(sost?0:falta); if(y>525) continue;
      int alto=3+(y-276)/7, y1=y-(y-276)/9, y2=y+(y-276)/9;
      if(p.abre[i]){ // tecla de abrir o cerrar: flechas
        int m=medio(y); r(0xffffff,180-m,y1-alto,m*2,y2-y1+alto); r(raya[s],180-m+3,y1-alto+3,m*2-6,y2-y1+alto-6);
        int d=(int)(now/60%10)*m/30, sen=L==2?1:-1;
        for(int l=-1;l<=1;l+=2){ int x=180+l*(m/3+d), punta=x+l*sen*m/4, my=(y1-alto+y2)/2;
          g.setColor(0x140c22); g.fillTriangle(ox+punta,my,ox+x,y1-alto+4,ox+x,y2-4); }
        continue;
      }
      if(c>=L) c%=L;
      if(p.largo[i]>0){ int yf=Math.max(280,2*p.proy(Math.min((long)p.ver(),falta+p.largo[i]*(long)p.paso()))), x1=(borde(c,L,yf)+borde(c+1,L,yf))/2, x2=(borde(c,L,y)+borde(c+1,L,y))/2;
        quad(p.color[c],x1-3,x1+3,yf,x2-(y-276)/12,x2+(y-276)/12,y); }
      int in=3+(y-276)/20, a1=borde(c,L,y1)+in, b1=borde(c+1,L,y1)-in, a2=borde(c,L,y2)+in, b2=borde(c+1,L,y2)-in, mx=(a2+b2)/2;
      g.drawImage(chispa[s],ox+mx,y,3);
      quad(p.color[c],a1,b1,y1-alto,a2,b2,y2-alto); quad(p.sombra[c],a2,b2,y2-alto,a2,b2,y2);
      linea(0xffffff,a1,y1-alto,b1,y1-alto); linea(0xffffff,a2,y2-alto,b2,y2-alto); linea(0xffffff,a1,y1-alto,a2,y2-alto); linea(0xffffff,b1,y1-alto,b2,y2-alto); linea(0xffffff,a2,y2,b2,y2);
      int q=(y2-y1)/4+1;
      if(s==0){ linea(p.sombra[c],mx,y1-alto,mx,y1-alto+q*2); linea(p.sombra[c],a1,y1-alto+q*2,b2,y1-alto+q*2); }
      else if(s==3) g.drawImage(mari[c%3][(int)(now/130%2)],ox+mx,y-alto,3);
      else if(s==4){ g.setColor(0xffffff); g.fillArc(ox+mx-q*2,y-alto-q,q*4,q*2,0,360); g.setColor(p.sombra[c]); g.fillArc(ox+mx-q/2,y-alto-q/3,q,q*2/3,0,360); }
      else if(s==1){ g.setColor(0xffffff); g.fillArc(ox+mx-q*2,y-alto-q,q*4,q*2,0,360); }
      else for(int k=-2;k<2;k++){ linea(0xffffff,mx+k*q*2,y-alto+q,mx+k*q*2+q*2,y-alto-q); linea(0xffffff,mx+k*q*2+q*2,y-alto-q,mx+k*q*2+q*2,y-alto+q); }
    }
    p.G=g;
    for(int i=0;i<10+e;i++) p.px((i*67)%180,(int)((i*41+now/(45+i%3*20))%(h/2)),1+i%2,1+i%2,0xffffff);
    for(int l=0;l<L;l++){ long d=now-p.perf[l];
      if(d<420) for(int i=0;i<14;i++){ int x=(borde(l,L,478)+borde(l+1,L,478))/2+(int)(Math.cos(i*0.45)*d/4), y=478+(int)(Math.sin(i*0.45)*d/6-d/9); g.drawImage(chispa[s],ox+x,y,3); r(0xffffff,x-2,y-2,5,5); } }
    for(int l=0;l<2;l++){
      int cx=90+l*180, lane=-1; long mejor=220;
      for(int q=l*L/2;q<(l+1)*L/2;q++) if(now-p.flash[q]<mejor){ mejor=now-p.flash[q]; lane=q; }
      int sube=(int)((now/400+l)%2)*3;
      g.drawImage(gato[l],ox+cx,642-sube,33);
      if(lane>=0){ int px=(borde(lane,L,488)+borde(lane+1,L,488))/2, hx=cx+(px<cx?-30:30);
        g.drawImage(pata[l],ox+px,482,3); }
    }
  }
}
