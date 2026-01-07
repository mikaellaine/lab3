import java.awt.Cursor;
import java.awt.FileDialog;
import java.awt.Frame;
import java.util.Vector;
import java.awt.Point;
import java.awt.Color;
/**
*Pääluokka, jonka kautta ohjausdata siirtyy kontrolleista itse malliin ja päinvastoin.
*Pitää sisällään "osoittimet" kaikkiin tarvittaviin ikkunoihin ja mallinnettaviin kappalaihin.
*@author Mikael Laine
*/
public class Main{
 /**Kaikille laskentakerroille yhteinen aika: kuinka kauan yksi kierros kestää*/
 public float main_time=0.01f;
 /**Törmäysetäisyys:kuinka lähelle partikkelit pääsevät ennen kuin niiden välille luodaan "virtuaalinen linkki" törmäysenergiaa välittämään*/
 public float collide_dist=1.0f;
 /**Onko simulaattori käynnissä*/
 boolean running=false;
 /**Oliko simulaattori käynnissä*/
 boolean was_running=false;
 /**Onko painovoima päällä*/
 boolean gravity_on=false;
 /**Painovoima*/
 TDVector gravity_vector=new TDVector(0.0f,-.001f,0.0f);
 /**Valaistus*/
 TDVector light=new TDVector(-1.0f,-1.0f,1.0f);
 /**Kaikille näkymille yhteinen keskipiste.*/
 TDVector view_center=new TDVector();

 /**Uuden luotavan laatikon x-koko*/
 protected int box_size_x=4;
 /**Uuden luotavan laatikon y-koko*/
 protected int box_size_y=4;
 /**Uuden luotavan laatikon z-koko*/
 protected int box_size_z=4;

 /**valittu työkalu*/
 int tool=0;
 /**Virheilmoitusten käsittelijä*/
 ErrorMessageHandler msghandler;
 /**Työkalupalkki*/
 ToolBar toolbar;
 /**kontrollinapit*/
 mainControl controlpanel;
 /**tietonäkymä tietojen editoimiseen*/
 DataView data_view;
 /**muistinäkymä*/
 RuntimeView runtime_view;
 /**askellin*/
 Stepper stepper;
 /**Näkymät*/
 Vector views=new Vector();
 /**Kappaleet*/
 Vector bodies=new Vector();/*bodies of mass*/
 /**
 * main metodi
 * @param args[]
 */
 public static void main(String args[]){
  Main m=new Main();
  m.live();
 }
 /**
 *aloitusmetodi
 */
 void live(){
  init();
 }
 /**
 *alustusmetodi
 */
 void init(){

  /*Dataikkunan lisäys*/
  data_view=new DataView(this,new Point(120,560));
  /*muisti-ikkunan valmistus*/
  runtime_view=new RuntimeView(new Point(0,500));

  /*työkalupalkin lisäys*/
  toolbar=new ToolBar(this);
  /*stepperin lisäys*/
  stepper=new Stepper(this);

  /*controllipaneelin lisäys (päänappulasto)*/
  controlpanel=new mainControl(this,new Point(120,500));
  msghandler=new ErrorMessageHandler(controlpanel);
  /*lisää kolme näkymää*/
  addView(0);
  addView(1);
  addView(4);
 }
 /**
 * Asettaa luotavien kappaleiden dimensiot
 * @param leveys
 * @param korkeus
 * @param syvyys
 */
 void setBoxSize(int xs,int ys, int zs){
	if(xs%2==1&&xs>1){box_size_x=xs-1;}
	if(xs%2==0){box_size_x=xs;}
	if(xs>20){box_size_x=20;}

	if(ys%2==1&&ys>1){box_size_y=ys-1;}
	if(ys%2==0){box_size_y=ys;}
	if(ys>20){box_size_y=20;}

	if(zs%2==1&&zs>1){box_size_z=zs-1;}
	if(zs%2==0){box_size_z=zs;}
	if(zs>20){box_size_z=20;}
 }
 /**
 * luotavien kappaleiden leveys
 * @return leveys
 */
 int getBoxSizeX(){
	 return box_size_x;
 }
 /**
 * luotavien kappaleiden korkeus
 * @return korkeus
 */
 int getBoxSizeY(){
 	 return box_size_y;
 }
 /**
 * luotavien kappaleiden syvyys
 * @return syvyys
 */
 int getBoxSizeZ(){
 	 return box_size_z;
 }
 /**
 * Heitä ruudulle viesti
 * @param viesti
 */
 void msg(String s){
  try{
  msghandler.add(s);
  }catch(Exception e){System.out.println("MAIN::MSG: "+s);}
 }
 /**
 * Sulje kaikki viesti-ikkunat
 */
 void msghide(){
	 msghandler.hide();
 }
 /**
 * Sulje näkymäikkuna
 * @param suljettava ikkuna
 */
 void closeView(View v){
	 for(int i=0;i<views.size();i++){
		 if(v.equals(views.elementAt(i))){
			 views.removeElementAt(i);break;
		 }
	 }
	 controlpanel.show();setAllVisible();

 }
 /**
 * Näytä kaikki ikkunat
 */
 void setAllVisible(){
	 for(int i=0;i<views.size();i++){
		 ((View)views.elementAt(i)).show();
	 }
	 //data_view.show();
	 toolbar.show();
 }
 /**
 * Päivitä kaikki näkymät
 */
 void drawAllViews(){
	 for(int i=0;i<views.size();i++){
		 ((View)views.elementAt(i)).drawView();
	 }
	 //data_view.valuesUpdate();
 }
 /**
 * Näytää muistitilanteen
 */
 void showRuntime(){
	 runtime_view.show();
 }
 /**
 * Lisä näkymän
 * @param näkymän tyyppi
 */
 void addView(int type){
	 boolean taken[][]=new boolean[3][2];
	 int x_wins=3;
	 int y_wins=3;
	 int x_width=400;
	 int y_height=400;

	for(int i=0;i<views.size();i++){
	  int lx=((View)views.elementAt(i)).getLocation().x / x_width;
	  int ly=((View)views.elementAt(i)).getLocation().y / y_height;
	   if (lx < 3 && ly < 3){
		taken[lx][ly]=true;
	   }
	}

	 all_loop:
	 for(int y=0;y<y_wins;y++){
		 for(int x=0;x<x_wins;x++){
			 if(!taken[x][y]){
				views.addElement(new View(type,this,new Point(x*x_width,y*y_height)));break all_loop;
			}
	 	 }
 	 }
 }
 /**
 * sulje ohjelma
 */
 void terminate(){
	 System.exit(0);
 }
 /**
 * Kappale getteri
 * @param indeksi
 * @return kappale
 */
 Body getBody(int i){
	 if(i<0||i>=bodies.size()){return null;}
	 return ((Body)bodies.elementAt(i));
 }
 /**
 * Kappaleen indeksin haku
 * @param kappale
 * @return indeksi
 */
 int indexOfBody(Body body){
	 return bodies.indexOf(body);
 }
 /**
 * Kappaleen lisäys
 * @param kappale
 */
 void addBody(Body b){
	 b.findSurfface();
	 bodies.addElement(b);
 }
 /**
 * Kappaleen lisäys
 * @param sijainti x
 * @param sijainti y
 * @param sijainti z
 */
 void addBoxAt(float x, float y, float z){
	 addBoxAt(new TDVector(x,y,z));
 }
 /**
 * Kappaleen lisäys
 * @param sijainti
 */
 void addBoxAt(TDVector loc){
	loc.x+=.5;
	loc.y+=.5;
	loc.z+=.5;
 	int sidex=box_size_x;
 	int sidey=box_size_y;
 	int sidez=box_size_z;
 	Body new_box=new Body(this);
 	Particle curr_part;
 	int counter=0;
 	int curr_pt_index=0;
 	int max=(sidex)*(sidey)*(sidez);
 	/*Lähtee kohdasta loc-(sidex/2,sidey/2,sidez/2) ja kulkee kohti loc+(sidex/2,sidey/2,sidez/2)*/
 	/*Lisää partikkelit ja niiden väliset linkit*/
 	for(float dx=-sidex/2;dx<=sidex/2-1;dx++){
 		for(float dy=-sidey/2;dy<=sidey/2-1;dy++){
 			for(float dz=-sidez/2;dz<=sidez/2-1;dz++){
 				new_box.addParticle(new TDVector(	loc.x+dx,
 													loc.y+dy,
 													loc.z+dz));
 				curr_part=new_box.getParticle(new_box.particles.size()-1);
 				curr_pt_index=new_box.particles.size()-1;
 				if(curr_pt_index>=1&&curr_pt_index%sidez!=0)					{curr_part.link(new_box.getParticle(curr_pt_index-1));}
 				if(curr_pt_index-sidez>=0&&curr_pt_index%(sidey*sidez)>=sidez)	{curr_part.link(new_box.getParticle(curr_pt_index-sidez));}//
 				if(curr_pt_index-sidey*sidez>=0)								{curr_part.link(new_box.getParticle(curr_pt_index-sidey*sidez));}

 				if(curr_pt_index>=sidey*sidez&&curr_pt_index%(sidey*sidez)<sidey*sidez-sidez&&curr_pt_index%sidez!=sidez-1)	{curr_part.link(new_box.getParticle(curr_pt_index-sidey*sidez+sidez+1));}
 				if(curr_pt_index>=sidey*sidez&&curr_pt_index%(sidey*sidez)>=sidez&&curr_pt_index%sidez!=sidez-1)		  	{curr_part.link(new_box.getParticle(curr_pt_index-sidey*sidez-sidez+1));}

 				if(curr_pt_index>=sidey*sidez&&curr_pt_index%(sidey*sidez)<sidey*sidez-sidez&&curr_pt_index%sidez!=0)		{curr_part.link(new_box.getParticle(curr_pt_index-sidey*sidez+sidez-1));}
 				if(curr_pt_index>=sidey*sidez&&curr_pt_index%(sidey*sidez)>sidez&&curr_pt_index%sidez!=0)		  			{curr_part.link(new_box.getParticle(curr_pt_index-sidey*sidez-sidez-1));}

 				counter++;
 			}
 		}
 	}
 	new_box.update();
 	addBody(new_box);
 	drawAllViews();
 }
 /**
 * Asettaa kursorin kaikkiin näkymiin
 * @param kursori
 */
 void setViewCursor(Cursor c){
	 for(int i=0;i<views.size();i++){
	 		 ((View)views.elementAt(i)).setCursor(c);
	 }
 }
 /**
 * Asettaa työkalun
 * @param työkalu
 */
 void setTool(int tool){
	this.tool=tool;
 }
 /**
 * Poistaa kappaleen listasta. Keskeyttää simuloinnin siksi aikaa.
 * @param kappale
 */
 void remove(Body b) throws Exception{
	 was_running=running;
	 if(running){running=false;}

	 int index=bodies.indexOf(b);
	 bodies.removeElementAt(index);
	 drawAllViews();
	 running=was_running;
 }
 /**
 *Hiiren klikkaukset
 *@param sijainti
 *@param mittakaava
 */
 void click(TDVector where,float scale){
	 switch(tool){
		 case ToolBar.ARROW:

		 break;
		 case ToolBar.PEN:
			Body new_body_p=new Body(this);
			new_body_p.addParticle(new TDVector((where.x>3E37f?view_center.x:where.x),
												(where.y>3E37f?view_center.y:where.y),
												(where.z>3E37f?view_center.z:where.z)));
			new_body_p.findSurfface();
			new_body_p.avg_dist=1.0f;
			bodies.addElement(new_body_p);
			drawAllViews();
		 break;
		 case ToolBar.LINE:

		 break;
		 case ToolBar.ERASER:

		 break;
		 case ToolBar.BOX:
		 	was_running=running;
			if(running){running=false;}
			addBoxAt((where.x>3E37f?view_center.x:where.x),(where.y>3E37f?view_center.y:where.y),(where.z>3E37f?view_center.z:where.z));
			running=was_running;
		 break;

	 }

 }
 /**
 *Satunnainen liekkiväri
 *@return väri
 */
 Color random_fire_color(){
	 return new Color(255,(int)(Math.random()*255),0);
 }
 /**
 *Askel. Askelia tehdään niin monta, kuin tarpeen.
 *Askeleen pituus riippuu voimista. Mikäli jossain kappaleessa syntyy suuria voimia, on odotettavissa
 *ongelmia: nopeudet voivat kasvaa suuremmiksi, kuin linkkien pituudet ja vastustusvoima
 *jää laskematta.
 *Askeleen pituus asetetaan tällöin pienemmäksi ja niitä tehdään useampia
 */
 void step(){
	Body cbody;
	Body cibody;
	Body cjbody;
	Body new_body;
	try{
	int steps=(int)(1.0f/main_time);
	float new_time;
	float smallest_new_time=1000.0f;
	/*käy askeleet läpi*/
	for(int j=0;j<steps;j++){
		smallest_new_time=1000.0f;
		/*kaikille kappaleille*/
		for(int i=0;i<bodies.size();i++){
			/*laske voimat jne.*/
			new_time=getBody(i).step(main_time);
			if(new_time<smallest_new_time){smallest_new_time=new_time;}
		}
		main_time=smallest_new_time;
		steps=(int)(1.0f/main_time);
		/*Siirrä kappaletta vasta täällä*/
		for(int i=0;i<bodies.size();i++){
			getBody(i).move_step();
		}
	}
	/*Tuottaja, eli rakettimoottori:*/
	for(int i=0;i<bodies.size();i++){
		cbody=getBody(i);
		/*jos rakettimoottori, luo uusi kuoleva partikkeli*/
		if(cbody.breeding){
			new_body=new Body(this, TDVector.Sum(cbody.center_of_mass,cbody.breed_loc),random_fire_color());

			new_body.age=1000;
			new_body.particle_mass=30;
			new_body.dying=true;
			new_body.breeding=false;
			new_body.findSurfface();
			bodies.addElement(new_body);
		}
		if(cbody.age<1){remove(cbody);break;}
	}
	/*Törmäykset: käy läpi kaikki kappaleet ja niitä kohti kaikki muut kappaleet. Törmäytä!*/
	for(int i=0;i<bodies.size();i++){
		cibody=getBody(i);
		for(int j=0;j<bodies.size();j++){
			cjbody=getBody(j);
			if(i!=j){
				if(!cibody.linked_to.contains(cjbody)){
					if(TDVector.Distance(cibody.center_of_mass,cjbody.center_of_mass)<=cibody.max_dist+cjbody.max_dist){
						cibody.collide(cjbody);
					}
				}
			}
		}
	}
	drawAllViews();
	}catch(Exception e){msg("Error in step:"+e.toString());}
 }
 /**
 *run (ei Runnable.run())
 *Aloittaa simulaation pyörityksen.
 *Aluksi tarkistaa, onko kappaleita maan alla jos painovoima on päällä
 */
 void run(){
	 for(int i=0;i<bodies.size();i++){
	 	getBody(i).findSurfface();
	 	if(!running&&getBody(i).hasBelowSurfface()&&gravity_on){
			AskDialog ad=new AskDialog("Some particles are under the surfface. This may result in unstable simulation. Continue?",controlpanel);
			ad.show();
			if(ad.getResult()==AskDialog.NO||ad.getResult()==AskDialog.CANCEL){return;}else{break;}
		}
	 }
	 running=!running;
 }
 /**
 *Yksi askel.
 */
 void justonestep(){
	 for(int i=0;i<bodies.size();i++){
	 	getBody(i).findSurfface();
	 	if(getBody(i).hasBelowSurfface()&&gravity_on){
			AskDialog ad=new AskDialog("Some particles are under the surfface. This may result in unstable simulation. Continue with step?",controlpanel);
			ad.show();
			if(ad.getResult()==AskDialog.NO||ad.getResult()==AskDialog.CANCEL){return;}
		}
	 }
	 step();
 }
 /**
 * Painovoiman asetus. Jos simulaatio on käynnissä ja kappale on maan alla, voi syntyä ongelmatilanne.
 * Kysytään halutaanko jatkaa.
 * @param tuliko painovoima päälle
 */
 boolean Gravity(){
	 for(int i=0;i<bodies.size();i++){
		 if(running&&getBody(i).hasBelowSurfface()){
		 	AskDialog ad=new AskDialog("Some particles are under the surfface. Adding gravity now may result in unstable simulation. Continue?",controlpanel);
		 	ad.show();
		 	if(ad.getResult()==AskDialog.NO||ad.getResult()==AskDialog.CANCEL){gravity_on=false;return gravity_on;}
		 }
 	 }
	 if(gravity_on){gravity_on=false;}else{gravity_on=true;}
	 return gravity_on;
 }
}