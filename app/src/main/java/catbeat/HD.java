package catbeat;
import me.lcdui.*;
class HD {
  Image[] fondo=new Image[4]; Image[][] labio=new Image[4][8], prop=new Image[3][8], pie=new Image[2][2];
  Graphics g; int ox;
  HD()throws Exception{
    for(int n=0;n<4;n++){ fondo[n]=carga("f"+n); for(int i=0;i<8;i++) labio[n][i]=carga("l"+n+"_"+i); }
    for(int t=0;t<3;t++) for(int i=0;i<8;i++) prop[t][i]=carga("p"+t+"_"+i);
    for(int l=0;l<2;l++) for(int f=0;f<2;f++) pie[l][f]=carga("c"+l+f);
  }
  Image carga(String n)throws Exception{ return Image.createImage("/"+n+".png"); }
  void quad(int c,int x1,int x2,int y1,int x3,int x4,int y2){
    g.setColor(c); g.fillTriangle(ox+x1,y1,ox+x2,y1,ox+x4,y2); g.fillTriangle(ox+x1,y1,ox+x4,y2,ox+x3,y2);
  }
  void linea(int c,int x1,int y1,int x2,int y2){ g.setColor(c); g.drawLine(ox+x1,y1,ox+x2,y2); }
  // medio ancho de la pista y borde de carril, en pixeles de 360x640
  int medio(int y){ return 5+(y-276)*152/200; }
  int borde(int q,int L,int y){ return 180-medio(y)+q*2*medio(y)/L; }
  void dibujar(Graphics gr,Pista p,long now,long t){
    g=gr; ox=p.ox; int n=p.cancion%4, L=p.L, h=p.h; long a=p.avance(now);
    g.drawImage(fondo[n],ox,0,20);
    for(int i=13;i>0;i--){
      int y=276+(int)(200000L/(500+(i*450+6300-a%6300)%6300)), s=Math.min(7,(y-276)/34), paso=24+(y-276)*2/3;
      for(int x=180%paso+(i%2)*paso/2-paso;x<360+paso;x+=paso) g.drawImage(labio[n][s],ox+x,y,3);
    }
    int[] vino={0x74203a,0x322060,0x7a3a20,0x14506a};
    quad(vino[n],180-medio(277),180+medio(277),277,180-medio(h),180+medio(h),h);
    for(int i=15;i>0;i--){
      int y=276+(int)(200000L/(500+(i*400+6000-a%6000)%6000)); if(y>=h) continue;
      int y2=y+2+(y-276)/14, m=medio(y), e=2+(y-276)/22;
      g.setColor(0x3e0c20); g.fillRect(ox+180-m,y,m*2,1+(y-276)/70);
      for(int s=-1;s<=1;s+=2) quad(i%2==0?0xfff0cc:0xb9693f,180+s*m,180+s*(m+e),y,180+s*medio(y2),180+s*(medio(y2)+e),y2);
    }
    for(int q=0;q<=L;q++) linea(0x3e0c20,borde(q,L,277),277,borde(q,L,h),h);
    for(int i=6;i>0;i--){
      int y=276+(int)(200000L/(600+(i*900+5400-a%5400)%5400)), s=Math.min(7,(y-276)/28);
      for(int l=-1;l<=1;l+=2) g.drawImage(prop[(i+(l>0?1:0))%3][s],ox+180+l*(medio(y)+14+(y-276)/3),y,33);
    }
    for(int l=0;l<L;l++){
      int x1=borde(l,L,450)+6, x2=borde(l+1,L,450)-6, x3=borde(l,L,506)+6, x4=borde(l+1,L,506)-6;
      quad(now-p.flash[l]<120?0xffffff:0x3a0a24,x1,x2,450,x3,x4,506);
      for(int k=-1;k<6;k++){ int c=k<0||k>3?0x1b0f22:p.color[l];
        linea(c,x1,450+k,x2,450+k); linea(c,x3,506-k,x4,506-k); linea(c,x1+k,450,x3+k,506); linea(c,x2-k,450,x4-k,506); }
    }
    for(int i=p.N-1;i>=0;i--){
      long falta=p.VIAJE+(long)i*p.paso()-t; boolean sost=i==p.sosten;
      if(!sost&&(p.hecho[i]||falta>p.ver()||falta<-260)) continue;
      int c=p.carril[i], y=2*p.proy(sost?0:falta); if(y>530) continue;
      if(p.largo[i]>0){ int yf=Math.max(280,2*p.proy(Math.min((long)p.ver(),falta+p.largo[i]*(long)p.paso())));
        int w1=(borde(1,L,yf)-borde(0,L,yf))/6, w2=(borde(1,L,y)-borde(0,L,y))/6, m1=(borde(c,L,yf)+borde(c+1,L,yf))/2, m2=(borde(c,L,y)+borde(c+1,L,y))/2;
        quad(p.color[c],m1-w1,m1+w1,yf,m2-w2,m2+w2,y); }
      int y1=y-(y-276)/9, y2=y+(y-276)/9, alto=2+(y-276)/7, in=1+(y-276)/22;
      int a1=borde(c,L,y1)+in*2, b1=borde(c+1,L,y1)-in*2, a2=borde(c,L,y2)+in*2, b2=borde(c+1,L,y2)-in*2;
      quad(p.color[c],a1,b1,y1-alto,a2,b2,y2-alto);
      quad(p.sombra[c],a2,b2,y2-alto,a2,b2,y2);
      linea(0xffffff,a1,y1-alto,b1,y1-alto); linea(0xffffff,a2,y2-alto,b2,y2-alto); linea(0xffffff,a1,y1-alto,a2,y2-alto); linea(0xffffff,b1,y1-alto,b2,y2-alto);
      linea(0xffffff,a2,y2,b2,y2); linea(0xffffff,a2,y2-alto,a2,y2); linea(0xffffff,b2,y2-alto,b2,y2);
      int mx=(a1+b2)/2, r=(y2-y1)/3; g.setColor(p.sombra[c]);
      g.fillArc(ox+mx-r,y1-alto+r/3,r*2,r*3/2,0,360); g.fillRect(ox+mx-r*2/3,y2-alto-r*2/3,r*4/3,r/2);
    }
    for(int l=0;l<L;l++){
      int x=(2*l+1)*180/L, salto=now-p.flash[l]<180?8:(int)((now/250+l)%2)*2;
      g.drawImage(pie[l%2][now-p.flash[l]<180?1:0],ox+x,598-salto,33);
    }
  }
}
