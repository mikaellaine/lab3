import java.awt.event.*;
import java.awt.Button;
import java.awt.Graphics;
import java.awt.Choice;
import java.awt.Checkbox;
import java.awt.Label;
import java.awt.Color;
import java.awt.Point;
import java.awt.Image;
import java.awt.Frame;
import java.util.Vector;
import java.awt.Polygon;
/**
*Näkymä
*Näkymiä on 7:ää eri tyyppiä
*Edestä, takaa, vasemmalta, oikealta, ylhäältä, alhaalta ja vapaasti määriteltävästä suunnasta (cam)
*@author Mikael Laine
*/
class View extends Frame implements ItemListener, MouseListener, ActionListener, MouseMotionListener,WindowListener,ComponentListener{

 final int FRONT=0;
 final int RIGHT=1;
 final int BACK=2;
 final int LEFT=3;
 final int TOP=4;
 final int BOTTOM=5;
 final int CAM=6;

 int type=0;/**Näkymän tyyppi*/
 boolean mouse_down=false;/**Onko nappi alhaalla?*/
 TDVector last_view_center=new TDVector(0.0f,0.0f,0.0f);/**Edellinen keskipiste*/
 Cam cam;/**kamera*/

 boolean shape_tool=false;/**onko piirtotyökalu käytössä*/
 Point in_loc=new Point(0,0);/**kursorin sijainti*/
 Point pressed_loc=new Point(0,0);/**napin painalluksen sijainti*/
 Point released_loc=new Point(0,0);/**napin vapautuksen sijainti*/

 Point frame_center=new Point(0,0);/**center of the frame (w/2, h/2)*/
 Point origin=new Point(0,0);/**upper-left point of the drawing area (awt origin)*/
 TDVector view_center=new TDVector(0.0f,0.0f,0.0f);/**view center in space*/
 /**coordinate translator matrix (space to frame)*/
 Matrix view_matrix=new Matrix(	1,0,0,
 								0,1,0,
 								0,0,0);
 /**coordinate translator matrix (frame to space)*/
 Matrix enter_matrix=new Matrix(1,0,0,
 								0,1,0,
								0,0,0);
 /**unpecified coordinate matrix*/
 Matrix unsp_matrix=new Matrix(	0,0,1,
 								0,0,1,
 								0,0,1);
 float scale=16;

 Main main;
 /**Erilaiset painikkeet*/
 Button orbitleft=new Button("Left");
 Button orbitright=new Button("Right");
 Button orbitup=new Button("Up");
 Button orbitdown=new Button("Down");
 Button out=new Button("Out");
 Button in=new Button("In");

 Choice type_choice=new Choice();
 Checkbox solid_check=new Checkbox("Solid draw");
 Image view_image;
 Graphics graphics;
 Vector parts_under_cursor=new Vector();/*Particles that are under the cursor (one of their coordinates is nearly same)*/
 static Color fore_color=new Color(0,100,0),bg_color=new Color(200,255,200),SELECTED_COLOR=new Color(255,100,0);

 /*Dynamic variables for all to use:*/
 Vector s_tris=new Vector();

 TDVector td_vector=new TDVector(0,0,0);
 Point a_point=new Point(0,0);
 Point b_point=new Point(0,0);
 /**
 * Näkymä
 * @param pääohjelma
 * @param alkusijainti
 */
 View(Main main, Point initial_loc){
	 this(0,main);
	 setLocation(initial_loc);
 }
 /**
 *Näkymä
 * @param tyyppi
 * @param pääohjelma
 * @param alkusijainti
 */
 View(int type, Main main, Point initial_loc){
	 this(type,main);
	 setLocation(initial_loc);
 }
 /**
 *Näkymä
 * @param pääohjelma
 */
 View(Main main){
	 this(0,main);
 }
 /**
 *Näkymä
 * @param tyyppi
 * @param pääohjelma
 */
 View(int type,Main main){
	super();
	if(System.getProperty("os.name").substring(0,3).compareTo("Win")==0){
	     origin.x=3;origin.y=23;
	    }else{
	     origin.x=4;origin.y=30;
  	}
  	show();
	this.main=main;
	resizeFrame(400,400);
	type_choice.add("Front");
	type_choice.add("Right");
	type_choice.add("Back");
	type_choice.add("Left");
	type_choice.add("Top");
	type_choice.add("Bottom");
	type_choice.add("Cam");
	type_choice.addItemListener(this);
	type_choice.reshape(origin.x,origin.y,100,20);
	solid_check.reshape(origin.x+100,origin.y,100,20);



	orbitleft	.addActionListener(this);
	orbitright	.addActionListener(this);
	orbitup		.addActionListener(this);
	orbitdown	.addActionListener(this);
	out			.addActionListener(this);
	in			.addActionListener(this);

	this.add(orbitleft);
	this.add(orbitright);
	this.add(orbitup);
	this.add(orbitdown);
	this.add(out);
	this.add(in);

	orbitleft.setVisible(false);
	orbitright.setVisible(false);
	orbitup.setVisible(false);
	orbitdown.setVisible(false);
	out.setVisible(false);
	in.setVisible(false);


	solid_check.setBackground(bg_color);
	this.setLayout(null);
	this.add(type_choice);
	this.add(solid_check);
	setType(type);
	type_choice.select(type);
	show();

	this.addMouseListener(this);
	this.addMouseMotionListener(this);
	this.addWindowListener(this);
	this.addComponentListener(this);
 }
 /**
 *päivitä ruutu (koon muuttaminen)
 */
 void resizeFrame(){
	 resizeFrame(this.getSize().width,this.getSize().height);
 }
 /**
 *päivitä ruutu (koon muuttaminen)
 * @param leveys
 * @param korkeus
 */
 void resizeFrame(int w, int h){
	 resize(w,h);
	 getViewCenter();
	 frame_center.x=(int)(((float)w)/2.0f);
	 frame_center.y=(int)(((float)h)/2.0f);
	 if(this.isShowing()){
		 view_image=this.createImage(this.size().width,this.size().height);
		 graphics=view_image.getGraphics();
	 }
	 orbitleft	.reshape(origin.x,origin.y+this.getSize().height-50,60,20);
	 orbitright	.reshape(origin.x+60,origin.y+this.getSize().height-50,60,20);
	 orbitup	.reshape(origin.x+120,origin.y+this.getSize().height-50,60,20);
	 orbitdown	.reshape(origin.x+180,origin.y+this.getSize().height-50,60,20);
	 out		.reshape(origin.x+240,origin.y+this.getSize().height-50,60,20);
	 in			.reshape(origin.x+300,origin.y+this.getSize().height-50,60,20);
	 cam=new Cam(graphics,this.getSize().height,this.getSize().width);
	 cam.bgcolor=this.bg_color;
	 drawView();
 }
 /**
 *zoomaa sisään
 */
 void zoomIn(){
	 scale*=2;
 }
 /**
 *zoomaa ulos
 */
 void zoomOut(){
	 scale/=2;
 }

 /**
 *given a point on screen, translateToView returns a point in its own coordinate - space.
 **/
 TDVector translateToView(Point sp){
	TDVector tdv=new TDVector(	(((float)-frame_center.x)	+((float)sp.x))/scale,
								(((float)frame_center.y)	-((float)sp.y))/scale,
								1.0f);/*z -value is one to allow 3E38 to be placed where nececarry*/
	tdv=enter_matrix.Multiply(tdv);
	tdv.plus(view_center);
	//System.out.println("("+sp.x+","+sp.y+")->("+tdv.x+","+tdv.y+","+tdv.z+")");
	return tdv;
 }

 /**
 *given a point in space - coordinates, returns the corresponding point in frame - space.
 **/
 Point translateToFrame(TDVector vp){
	vp.revive();
	TDVector a_v=new TDVector(0,0,0);
	a_v.assign(vp);
	a_v.minus(view_center);

	a_v=view_matrix.Multiply(a_v);
	//System.out.println("("+a_v.x+","+a_v.y+","+a_v.z+")");
	Point p=new Point(	(int)(a_v.x*scale+frame_center.x),
						(int)(-a_v.y*scale+frame_center.y));
	//System.out.println("("+vp.x+","+vp.y+","+vp.z+")->("+p.x+","+p.y+")");
	return p;

 }






 /**
 *Aseta näkymän keskipiste
 */
 void makeViewCenter(TDVector tdv){
  if(tdv.x<3E37f){main.view_center.x=view_center.x=tdv.x;}
  if(tdv.y<3E37f){main.view_center.y=view_center.y=tdv.y;}
  if(tdv.z<3E37f){main.view_center.z=view_center.z=tdv.z;}
 }
 /**
 *Aseta näkymän keskipiste
 *Hae se pääohjelmasta (jaettu keskipiste)
 */
 void makeViewCenter(){
	 makeViewCenter(view_center);
 }
 /**
 *aseta näkymän keskipiste pääohjelman keskipisteeksi.
 */
 void getViewCenter(){
	 makeViewCenter(main.view_center);
 }
 /**
 *@param tapahtuma
 */
 public void actionPerformed(ActionEvent e){
	if(e.getSource().equals(orbitleft)){cam.multiply(Matrix.YRot(.1f));}
	if(e.getSource().equals(orbitright)){cam.multiply(Matrix.YRot(-.1f));}
	if(e.getSource().equals(orbitup)){cam.orbitVertical(-.1f);}
	if(e.getSource().equals(orbitdown)){cam.orbitVertical(.1f);}
	if(e.getSource().equals(out)){cam.loc.minus(cam.f);}
	if(e.getSource().equals(in)){cam.loc.plus(cam.f);}
	drawView();
}
 /**
 *@param tapahtuma
 */
 public void itemStateChanged(ItemEvent evt){
 	if(evt.getSource().equals(type_choice)){
 		setType(type_choice.getSelectedIndex());
 	}
 }
 /**
 *@param tapahtuma
 */
 public void mouseClicked(MouseEvent evt){
	 //graphics.drawLine(view_center.x,view_center.y,view_center.x+evt.getPoint().x,view_center.y+evt.getPoint().y);
	 if(main.tool==ToolBar.GLASS){
		makeViewCenter(translateToView(evt.getPoint()));
		scale*=(evt.isAltDown()?.5f:2.0f);
		drawView();return;
	 }
	 if(main.tool==ToolBar.HAND){drawView();return;}
	 main.click(translateToView(evt.getPoint()),scale);
	 drawView();
 }
 /*####################################################################################*/
 public void mouseEntered		(MouseEvent e){if(main.tool==ToolBar.BOX){shape_tool=true;}}
 public void mouseExited		(MouseEvent e){shape_tool=false;drawView();}
 public void mousePressed		(MouseEvent evt){pressed_loc=evt.getPoint();last_view_center.assign(view_center);mouse_down=true;}
 public void mouseReleased		(MouseEvent e){released_loc=e.getPoint();mouse_down=false;}
 /**
 *@param tapahtuma
 */
 public void mouseDragged		(MouseEvent e){
	 TDVector center_move_vector=new TDVector();
	 if(main.tool==ToolBar.HAND){
		TDVector pressed=new TDVector((float)-pressed_loc.x, (float)pressed_loc.y,0.0f);
		center_move_vector=new TDVector((float)-e.getX(), (float)e.getY(),0.0f);
		center_move_vector.minus(pressed);
		center_move_vector=(center_move_vector.Multiply((float)(1.0f/((float)scale))));
		//System.out.println("Hand vector");
		//System.out.println("("+center_move_vector.x+","+center_move_vector.y+","+center_move_vector.z+")");
		view_center.assign(last_view_center);
		view_center.plus(enter_matrix.Multiply(center_move_vector));
		makeViewCenter();
	 	drawView();
	 }
 }
 /*####################################################################################*/
 public void mouseMoved			(MouseEvent e){in_loc=e.getPoint();if(main.tool==ToolBar.BOX){shape_tool=true;drawView();}else{shape_tool=false;}}
 public void windowActivated	(WindowEvent e){main.toolbar.setLocation(this.getLocation().x,this.getLocation().y+this.getSize().height);}
 public void windowClosed		(WindowEvent e){main.closeView(this);hide();}
 public void windowClosing		(WindowEvent e){main.closeView(this);hide();}
 public void windowDeactivated	(WindowEvent e){}
 public void windowDeiconified	(WindowEvent e){}
 public void windowIconified	(WindowEvent e){}
 public void windowOpened		(WindowEvent e){}
 public void componentHidden	(ComponentEvent evt){}
 public void componentMoved		(ComponentEvent evt){main.toolbar.setLocation(this.getLocation().x,this.getLocation().y+this.getSize().height);}
 /**
 *
 */
 public void componentResized	(ComponentEvent evt){
	 resizeFrame();
	 main.toolbar.setLocation(this.getLocation().x,this.getLocation().y+this.getSize().height);
 }
 /*####################################################################################*/
 public void componentShown(ComponentEvent evt){}
 /**
 *aseta näkymän tyyppi
 *@param tyyppi
 */
 public void setType(int type){
	this.type=type;
	/*Seuraavissa vaiheissa, aseta matriisit ja komponentit*/
	switch(type){
		case FRONT:
			orbitleft.setVisible(false);
			orbitright.setVisible(false);
			orbitup.setVisible(false);
			orbitdown.setVisible(false);
			out.setVisible(false);
			in.setVisible(false);
			view_matrix=new Matrix(	1,0,0,
									0,1,0,
									0,0,0);
			enter_matrix=new Matrix(1,0,0,
									0,1,0,
									0,0,3E38f);
			unsp_matrix=new Matrix(	0,0,1,
									0,0,1,
									0,0,1);
			getViewCenter();
			this.setTitle("Front (x,y)");
			drawView();
		break;
		case RIGHT:
			orbitleft.setVisible(false);
			orbitright.setVisible(false);
			orbitup.setVisible(false);
			orbitdown.setVisible(false);
			out.setVisible(false);
			in.setVisible(false);
			view_matrix=new Matrix(	0,0,1,
									0,1,0,
									0,0,0);
			enter_matrix=new Matrix(0,0,3E38f,
									0,1,0,
									1,0,0);
			unsp_matrix=new Matrix(	-1,0,0,
									-1,0,0,
									-1,0,0);
			getViewCenter();
			this.setTitle("Right (z,y)");
			drawView();
		break;
		case BACK:
			orbitleft.setVisible(false);
			orbitright.setVisible(false);
			orbitup.setVisible(false);
			orbitdown.setVisible(false);
			out.setVisible(false);
			in.setVisible(false);
			view_matrix=new Matrix(	-1,0,0,
									0,1,0,
									0,0,0);
			enter_matrix=new Matrix(-1,0,0,
									0,1,0,
									0,0,3E38f);
			unsp_matrix=new Matrix(	0,0,-1,
									0,0,-1,
									0,0,-1);
			getViewCenter();
			this.setTitle("Back (-x,y)");
			drawView();
		break;
		case LEFT:
			orbitleft.setVisible(false);
			orbitright.setVisible(false);
			orbitup.setVisible(false);
			orbitdown.setVisible(false);
			out.setVisible(false);
			in.setVisible(false);
			view_matrix=new Matrix(	0,0,-1,
									0,1,0,
									0,0,0);
			enter_matrix=new Matrix(0,0,3E38f,
									0,1,0,
									-1,0,0);
			unsp_matrix=new Matrix(	1,0,0,
									1,0,0,
									1,0,0);
			getViewCenter();
			this.setTitle("Left (-z,y)");
			drawView();
		break;
		case TOP:
			orbitleft.setVisible(false);
			orbitright.setVisible(false);
			orbitup.setVisible(false);
			orbitdown.setVisible(false);
			out.setVisible(false);
			in.setVisible(false);
			view_matrix=new Matrix(	1,0,0,
									0,0,1,
									0,0,0);
			enter_matrix=new Matrix(1,0,0,
									0,0,3E38f,
									0,1,0);
			unsp_matrix=new Matrix(	0,-1,0,
									0,-1,0,
									0,-1,0);
			getViewCenter();
			this.setTitle("Top (x,z)");
			drawView();
		break;
		case BOTTOM:
			orbitleft.setVisible(false);
			orbitright.setVisible(false);
			orbitup.setVisible(false);
			orbitdown.setVisible(false);
			out.setVisible(false);
			in.setVisible(false);
			view_matrix=new Matrix(	1,0,0,
									0,0,-1,
									0,0,0);
			enter_matrix=new Matrix(1,0,0,
									0,0,3E38f,
									0,-1,0);
			unsp_matrix=new Matrix(	0,1,0,
									0,1,0,
									0,1,0);
			getViewCenter();
			this.setTitle("Bottom (x,-z)");
			drawView();
		break;
		case CAM:
			orbitleft.setVisible(true);
			orbitright.setVisible(true);
			orbitup.setVisible(true);
			orbitdown.setVisible(true);
			out.setVisible(true);
			in.setVisible(true);

			cam.loc.assign(0,0,-30);
			this.setTitle("Cam");
			drawView();
		break;
	}
 }

 /**
 *piirrä näkymä.
 */
 void drawView(){
	 /*Jos kamera*/
	 if(type==CAM){drawCam();return;}


	 Vector ctris=new Vector();
	 if(view_image==null){return;}
	 graphics.setColor(bg_color);
	 graphics.fillRect(0,0,3000,3000);
	 Point view_origin_frame=translateToFrame(new TDVector(0.0f,0.0f,0.0f));
	 Body curr_body=null;
	 Particle curr_p=null;
	 /*Piirrä kappaleet pisteinä tai kolmioina (solid)*/
	if(solid_check.getState()){
		/*Kolmioina*/
		for(int i=0;i<main.bodies.size();i++){
			curr_body=main.getBody(i);
			ctris.addAll(curr_body.tris);
		}
		sortTriangles(ctris);
		for(int p=0;p<ctris.size();p++){
			drawTri((Tri)ctris.elementAt(p));
		}
	}else{
		/*Pisteinä*/
		for(int i=0;i<main.bodies.size();i++){
			curr_body=main.getBody(i);
			ctris=curr_body.tris;
		/*yksinkertainen piirtosilmukka*/
		for(int p=0;p<curr_body.surfface.size();p++){
			try{
				drawParticle(curr_body.getSurfface(p),curr_body.color);
			}catch(Exception e){/*main.msg(e.toString());*/}
		}
		}
	}
	/*Piirrä koordinaattiakselit*/
	//System.out.println("Drawing coordinates");
	graphics.setColor(fore_color);
	TDVector coords=new TDVector();
	coords.assign(view_matrix.Multiply(view_center));
	graphics.drawString(String.valueOf(coords.x),frame_center.x+origin.x,frame_center.y*2+origin.y-40);
	graphics.drawString(String.valueOf(coords.y),origin.x,frame_center.y+origin.y-40);
	graphics.drawString(String.valueOf(scale)+"X",origin.x,frame_center.y*2+origin.y-40);
	graphics.drawLine((int)view_origin_frame.x,(int)view_origin_frame.y,(int)(view_origin_frame.x+7000),(int)view_origin_frame.y);
	graphics.drawLine((int)view_origin_frame.x,(int)view_origin_frame.y,(int)view_origin_frame.x,(int)(view_origin_frame.y+7000));
	graphics.drawLine((int)view_origin_frame.x,(int)view_origin_frame.y,(int)(view_origin_frame.x-7000),(int)view_origin_frame.y);
	graphics.drawLine((int)view_origin_frame.x,(int)view_origin_frame.y,(int)view_origin_frame.x,(int)(view_origin_frame.y-7000));

	if(main.tool==ToolBar.HAND){
		graphics.setColor(SELECTED_COLOR);
		graphics.drawLine(frame_center.x+4,frame_center.y,frame_center.x+40, frame_center.y);
		graphics.drawLine(frame_center.x,frame_center.y+4,frame_center.x, frame_center.y+40);
		graphics.drawLine(frame_center.x-4,frame_center.y,frame_center.x-40, frame_center.y);
		graphics.drawLine(frame_center.x,frame_center.y-4,frame_center.x, frame_center.y-40);
	}
	/*Jos kappaletyökalu on käytössä, piirrä "bounding box", eli uuden kappaleen äärirajat*/
	if(shape_tool){
		TDVector translsize=new TDVector(main.box_size_x,main.box_size_y,main.box_size_z);

		translsize=view_matrix.Multiply(translsize);
		translsize.x=Math.abs(translsize.x);
		translsize.y=Math.abs(translsize.y);
		translsize.z=Math.abs(translsize.z);

		graphics.setColor(SELECTED_COLOR);
		int xsize=(int)(scale*(translsize.x-1));
		int ysize=(int)(scale*(translsize.y-1));
		graphics.drawRect(in_loc.x-xsize/2,in_loc.y-ysize/2,xsize,ysize);

		//graphics.setColor(SELECTED_COLOR);
		//int ssize=(int)(scale*main.box_size_x);
		//graphics.drawRect(in_loc.x-ssize/2,in_loc.y-ssize/2,ssize,ssize);
	}

	repaint();
 }
 /**
 *Piirrä partikkeli
 *@param partikkeli
 *@param väri
 */
 void drawParticle(Particle p,Color c){
	 p.loc.revive();
	 a_point=translateToFrame(p.loc);
	 graphics.setColor(c);
	 graphics.fillRect(a_point.x-2,a_point.y-2,4,4);
	 for(int i=0;i<p.links.size();i++){
		 p.getLink(i).getParticle(p).loc.revive();
		 b_point=translateToFrame(p.getLink(i).getParticle(p).loc);
		 graphics.setColor(c.darker());
		 graphics.drawLine(a_point.x,a_point.y,b_point.x,b_point.y);
	 }
 }
 /**
 *Piirrä kolmio
 *@param kolmio
 */
 void drawTri(Tri t){
	/*luo valaistu väritys*/
	Body cbody=t.the_body;
	TDVector dir=new TDVector(t.getVertAvg());
	dir.minus(cbody.center_of_mass);
	float angle=dir.AngleTo(main.light);
	float brightness=(float)(angle/(Math.PI));
	brightness+=.3;
	if(brightness>1.0f){brightness=1.0f;}
	Color lightedcolor=new Color(	(int)(((float)cbody.color.getRed())*brightness),
	 								(int)(((float)cbody.color.getGreen())*brightness),
	 								(int)(((float)cbody.color.getBlue())*brightness));
	graphics.setColor(lightedcolor);

	Point apoint;
	int x[]=new int[3];
	int y[]=new int[3];
	apoint=translateToFrame(t.vert_a);
	x[0]=apoint.x;
	y[0]=apoint.y;
	apoint=translateToFrame(t.vert_b);
	x[1]=apoint.x;
	y[1]=apoint.y;
	apoint=translateToFrame(t.vert_c);
	x[2]=apoint.x;
	y[2]=apoint.y;
	//for(int i=0;i<3;i++){if(x[i]<1||y[i]<1){return;}}
	graphics.fillPolygon(x,y,3);

 }
 /**
 *piirrä kameranäkymä
 */
 void drawCam(){
	Vector tris=new Vector();
	Body cbody;
	for(int i=0;i<main.bodies.size();i++){
		cbody=main.getBody(i);
		tris.addAll(cbody.tris);
	}
	cam.draw();
	cam.draw(tris);
	repaint();
 }
 /**
 *järjestä kolmiot etäisyyden mukaan
 *@param kolmiot vektorina
 */
 void sortTriangles(Vector tris){
	Tri ctri;
	for(int i=0;i<tris.size();i++){
		ctri=(Tri)tris.elementAt(i);
		ctri.calcVertAvg();
		ctri.dist=unsp_matrix.Multiply(ctri.getVertAvg()).x;
	}
	QuickSort qs=new QuickSort(tris);
	qs.sort();
 }

 /**
 *update
 *@param Graphics -olio
 */
 public void update(Graphics g){
	g.drawImage(view_image,0,0,this);
 }
 /**
 *paint (kutsutaan, kun ikkuna tulee näkyviin toisen takaa)
 *@param Graphics -olio
 */
 public void paint(Graphics g){
	if(view_image==null){return;}
	g.drawImage(view_image,0,0,this);
 }
}