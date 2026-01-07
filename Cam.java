
import java.awt.Color;
import java.awt.Polygon;
import java.awt.Graphics;
import java.util.Vector;
/**
*Cam on yksinkertainen "kamera" kolmiulotteisten kolmioiden piirtämiseen
*Käyttää luokkaa QuickSort kolmioiden järjestämiseen
*Tämä luokka on kirjoitettu Labra 3:n ulkopuolella. Kommentointi on siksi jätetty tekemättä
*@author Mikael Laine
*/
class Cam{
Graphics graphics;
TDVector r,u,f;
TDVector loc;
int xres,yres;
Matrix trans;

Color bgcolor=new Color(100,100,255);
Color ccolor=bgcolor;
Vector tris=new Vector();
Tri ctri;


QuickSort sorter;
final int CLIPPING_PLANE=2;
float tanfov=1;
float fov=(float).8;
int x[]=new int[3];
int y[]=new int[3];
/*---CLIPPING VARIABLES:*/
int i=0;
int a=0;/*amount of points closer than clipping point;*/
int i_b=0;
int i_a=0;
int i_clip=0;/*index of the point that we have to clip*/
int i_f=0;
int i_ba=0;
int i_bb=0;
Tri one,two;
float az,bz,zsum;
/*---*/

Cam(Graphics g){
 this(g,100,100);
}
//Constructor
Cam (Graphics g,int xdim, int ydim){
 this.graphics=g;
 this.xres=(int)(xdim/2);
 this.yres=(int)(ydim/2);
 this.r=new TDVector(1,0,0);
 this.u=new TDVector(0,1,0);
 this.f=new TDVector(0,0,1);
 this.loc=new TDVector(0,0,0);
 this.sorter=new QuickSort(tris);
 setup();
}
void changeFov(float f){
 fov+=f;
 tanfov=(float)Math.tan(fov);
}
//CamSetup creates the transformation matrix
void setup(){
 trans=Matrix.Translator(r,u,f);
}
/**
* draw all triangles in a vector
*/
void draw(Vector tris){
 try{
  this.tris=tris;
  sorter.list=tris;
  /*Collect all drawable tris (ones whose distance < visibility)*/
  /*and transform them to this cam's coordinates*/
  for (i=0;i<this.tris.size();i++){
   ctri=getTri(i);
   if (ctri.loc[0].FastDistTo(this.loc)>ctri.vis){
    tris.removeElementAt(i);i--;
   }else{
    ctri.tloc[0].assign(ctri.loc[0]);
    ctri.tloc[1].assign(ctri.loc[1]);
    ctri.tloc[2].assign(ctri.loc[2]);
    ctri.tloc[0].minus(this.loc);
    ctri.tloc[0].multiply(trans);

    ctri.tloc[1].minus(this.loc);
    ctri.tloc[1].multiply(trans);
    /*second test: if the first two points are behind, then don't bother to draw*/
    if(ctri.tloc[0].z<-CLIPPING_PLANE||ctri.tloc[1].z<-CLIPPING_PLANE){tris.removeElementAt(i);i--;}
    else{
	    ctri.tloc[2].minus(this.loc);
	    ctri.tloc[2].multiply(trans);
		ctri.dist=ctri.loc[0].z;
	}
   }
  }
  two=one=ctri;
  /*Sort tris according to z*/
  sorter.sort();
  /*draw each triangle (farthest comes first, after sort)*/
  for (i=0;i<this.tris.size();i++){
   ctri=getTri(i);
   graphics.setColor(ctri.getColor());
   draw(ctri);
  }
 }catch(IndexOutOfBoundsException ioobe){}
 //do quicksort on these
}//end look(TriObj)
void draw(){
 graphics.setColor(bgcolor);
 graphics.fillRect(0,0,xres*3,yres*3);
}




/**Draws transformed triangles*/
void draw(Tri thetri){
 try{
 a=0;
 i_clip=0;	i_b=0;	i_a=0;
 i_f=0;		i_ba=0;	i_bb=0;
 //find which TDVector(s) have z<0
 for (int j=0;j<3;j++){
  if (thetri.tloc[j].z<CLIPPING_PLANE){
   a++;
   i_clip=j;
   if(j==0){i_a=1;i_b=2;}
   if(j==1){i_a=0;i_b=2;}
   if(j==2){i_a=0;i_b=1;}
  }else{
   i_f=j;
   if(i_f==0){i_ba=1;i_bb=2;}
   if(i_f==1){i_ba=0;i_bb=2;}
   if(i_f==2){i_ba=0;i_bb=1;}
  }
 }
 }catch(Exception e){System.out.println("draw(tri):beginning:"+e.toString());}
 switch(a){
  case 0://WHOLE TRI BEFORE US, JUST DRAW
   try{
   for (int j=0;j<3;j++){
	x[j]=(int)(xres+xres*((thetri.tloc[j].x)/(thetri.tloc[j].z))/tanfov);
	y[j]=(int)(yres-yres*((thetri.tloc[j].y)/(thetri.tloc[j].z))/tanfov);
   }
   graphics.fillPolygon(x,y,3);
   }catch(Exception e){System.out.println("draw(tri):switch:0"+e.toString());}
  return;
  case 1://ONE POINT BEHIND: CLIP
   /*Create triangle one:*/
   one.tloc[0]=clip(thetri.tloc[i_clip],thetri.tloc[i_a]);
   one.tloc[1]=thetri.tloc[i_a];
   one.tloc[2]=thetri.tloc[i_b];

   two.tloc[0]=one.tloc[0];
   two.tloc[1]=thetri.tloc[i_b];
   two.tloc[2]=clip(thetri.tloc[i_clip],thetri.tloc[i_b]);
   draw(one);
   draw(two);return;

  case 2://TWO POINTS BEHIND: CLIP THEM AND CALL RECURSIVELY
   one.tloc[0]=clip(thetri.tloc[i_f],thetri.tloc[i_ba]);
   one.tloc[1]=clip(thetri.tloc[i_f],thetri.tloc[i_bb]);
   one.tloc[2]=thetri.tloc[i_f];
   draw(one);return;
  case 3:
   //Whole triangle.Z<0
   //Can't even see it
   //so could we ever hope to paint it!
  break;
 }


}

/**
* Clips a TDVector (a,b) on to the plane (z=CLIPPING_PLANE)
* point a and b are on different sides of the x -axis
* @param point a
* @param point b
* @return clipped point, whose Z==CLIPPING_PLANE
*/
TDVector clip(TDVector a, TDVector b){
 TDVector clipv;
 az=Math.abs(a.z-CLIPPING_PLANE);
 bz=Math.abs(b.z-CLIPPING_PLANE);
 zsum=az+bz;
 clipv=TDVector.Sum(a.Multiply(bz/zsum),b.Multiply(az/zsum));
 clipv.z=(float)CLIPPING_PLANE;
 return clipv;
}

void rotateHorizontal(float angle){
 this.f.rotateAroundTDVector(this.u,angle);
 this.r.rotateAroundTDVector(this.u,angle);
 this.setup();
}
void orbitHorizontal(float angle){
 this.f.rotateAroundTDVector(this.u,angle);
 this.r.rotateAroundTDVector(this.u,angle);
 this.loc.rotateAroundTDVector(this.u,angle);
 this.setup();
}

void rotateVertical(float angle){
 this.f.rotateAroundTDVector(this.r,angle);
 this.u.rotateAroundTDVector(this.r,angle);
 this.setup();
}
void orbitVertical(float angle){
 this.f.rotateAroundTDVector(this.r,angle);
 this.u.rotateAroundTDVector(this.r,angle);
 this.loc.rotateAroundTDVector(this.r,angle);
 this.setup();
}
void roll(float angle){
 this.r.rotateAroundTDVector(this.f,angle);
 this.u.rotateAroundTDVector(this.f,angle);
 this.setup();
}
void multiply(Matrix m){
 this.loc.multiply(m);
 this.r.multiply(m);
 this.u.multiply(m);
 this.f.multiply(m);
 setup();
}
void orbitAround(TDVector v, float angle){
 this.f.rotateAroundTDVector(v,angle);
 this.u.rotateAroundTDVector(v,angle);
 this.r.rotateAroundTDVector(v,angle);
 this.loc.rotateAroundTDVector(v,angle);
 this.setup();
}

Tri getTri(int i) throws IndexOutOfBoundsException{
 if(mat.within(i,0,tris.size()-1)){return (Tri)tris.elementAt(i);}else{throw new IndexOutOfBoundsException("not in [0,size)");}
}
}
