
import java.awt.Button;
import java.awt.event.*;
import java.awt.Graphics;
import java.awt.Choice;
import java.awt.Checkbox;
import java.awt.Color;
import java.awt.Point;
import java.awt.Image;
import java.awt.Frame;
import java.util.Vector;
import java.awt.TextField;
import java.awt.Label;
import java.awt.Panel;
/**
*Ikkuna tietojen editointia varten
*@author Mikael Laine
*/
public class DataView extends Frame implements ItemListener, ActionListener,WindowListener{
	/**Viimeksi valittu kappale (merge -ja link -operaatioita varten)*/
	int last_sel=0;
	/**valittu kappale*/
	Body sel_body;
	/**merge -operaation aikana käytettävä apumuuttuja*/
	Body held_body;
	/**main.bodies*/
	Vector bodies=new Vector();
	Vector the_bodies=new Vector();
	/**osoitin pääluokkaan*/
	Main main;
	/*null Layout:ia varten*/
	Point origin=new Point(0,0);
	/*Kappaleen valinta*/
	Choice body_choice=new Choice();
	/*Tekstialue merge- ja link -operaatioita varten*/
	Label body_label=new Label("---");

	/*Väri*/
	Label body_color_label=new Label("Body color (r,g,b)");
	TextField body_color_r=new TextField();
	TextField body_color_g=new TextField();
	TextField body_color_b=new TextField();

	/*Nopeus*/
	Label vel_label=new Label("Body velocity (x,y,z)");
	TextField vel_x=new TextField();
	TextField vel_y=new TextField();
	TextField vel_z=new TextField();
	/*kitka*/
	Label friction_label=new Label("Body friction factor");
	TextField friction_field=new TextField("");

	/*Operaationapit*/
	Button merge_button=new Button("Merge");
	Button link_button=new Button("Link");
	Button remove_button=new Button("Remove");

	/*Tuottaja komponentit (rakettimoottori)*/
	Checkbox breeder_check=new Checkbox("Is breeder");
	Label breed_label=new Label("Breed loc (x,y,z)");
	TextField breed_x=new TextField();
	TextField breed_y=new TextField();
	TextField breed_z=new TextField();


 	/*arvojen asetus*/
 	Button set_button=new Button("Set values");

	/*uusien kappaleiden koko*/
 	Label size_label=new Label("Size for new bodies: (x, y, z)");
 	TextField sizex_field=new TextField("4");
 	TextField sizey_field=new TextField("4");
 	TextField sizez_field=new TextField("4");
/**
*Konstruktori
*@param main
*@param sijainti
*/
 DataView(Main main, Point init_loc){
	 this(main);
	 setLocation(init_loc);
 }
 /**
 *Konstruktori alustaa awt -komponentit ja päivittää näkymän
 *@param main
 */
 DataView(Main main){
	 super("DataView");
	 if(System.getProperty("os.name").substring(0,3).compareTo("Win")==0){
	 	     origin.x=3;origin.y=23;
	 	    }else{
	 	     origin.x=3;origin.y=30;
  	}
	 this.main=main;/*link*/
	 this.bodies=main.bodies;/*link*/
	 this.setSize(330,400);
	 this.setLayout(null);
	 body_choice.setBounds		(origin.x		,origin.y		,300,20);
	 body_label.setBounds		(origin.x		,origin.y+20	,300,20);
	 merge_button.setBounds		(origin.x		,origin.y+40	,100,20);
	 link_button.setBounds		(origin.x+100	,origin.y+40	,100,20);
	 remove_button.setBounds	(origin.x+200	,origin.y+40	,100,20);

	 body_color_label.setBounds	(origin.x		,origin.y+80	,100,20);
	 body_color_r.setBounds		(origin.x		,origin.y+100	,100,20);
	 body_color_g.setBounds		(origin.x+100	,origin.y+100	,100,20);
	 body_color_b.setBounds		(origin.x+200	,origin.y+100	,100,20);

	 vel_label.setBounds		(origin.x		,origin.y+120	,100,20);
	 vel_x.setBounds			(origin.x		,origin.y+140	,100,20);
	 vel_y.setBounds			(origin.x+100	,origin.y+140	,100,20);
	 vel_z.setBounds			(origin.x+200	,origin.y+140	,100,20);

	 friction_label.setBounds	(origin.x		,origin.y+160	,100,20);
	 friction_field.setBounds	(origin.x+100	,origin.y+160	,100,20);

	 breeder_check.setBounds	(origin.x		,origin.y+200	,100,20);
	 breed_label.setBounds		(origin.x		,origin.y+220	,100,20);
	 breed_x.setBounds			(origin.x		,origin.y+240	,100,20);
	 breed_y.setBounds			(origin.x+100	,origin.y+240	,100,20);
	 breed_z.setBounds			(origin.x+200	,origin.y+240	,100,20);

	 set_button.setBounds		(origin.x		,origin.y+280	,300,20);

	 size_label.setBounds		(origin.x ,origin.y+300,300,20);
	 sizex_field.setBounds		(origin.x		,origin.y+320,100,20);
	 sizey_field.setBounds		(origin.x+100	,origin.y+320,100,20);
	 sizez_field.setBounds		(origin.x+200	,origin.y+320,100,20);

	 body_choice.addItemListener(this);
	 this.add(body_choice);
	 this.add(body_label);
	 this.add(merge_button);
	 this.add(link_button);
	 this.add(remove_button);

	 this.add(body_color_label);
	 this.add(body_color_r);
	 this.add(body_color_g);
	 this.add(body_color_b);

	 this.add(vel_label);
	 this.add(vel_x);
	 this.add(vel_y);
	 this.add(vel_z);

	 this.add(friction_label);
	 this.add(friction_field);

	 this.add(breeder_check);
	 this.add(breed_label);
	 this.add(breed_x);
	 this.add(breed_y);
	 this.add(breed_z);

	 this.add(set_button);
	 this.add(size_label);
	 this.add(sizex_field);
	 this.add(sizey_field);
	 this.add(sizez_field);

	 merge_button.addActionListener(this);
	 link_button.addActionListener(this);
	 remove_button.addActionListener(this);
	 set_button.addActionListener(this);

	 this.addWindowListener(this);
	 show();
	 validate();
	 update();
	 hide();
 }
 /**
 *Avaa ikkunan
 */
 public void show(){
	 sel_body=null;
	 valuesUpdate();
	 super.show();
 }
 /**
 *sulkee ikkunan
 */
 public void hide(){
	Body cbody;
	for(int i=0;i<main.bodies.size();i++){
		cbody=main.getBody(i);
		cbody.color=cbody.the_color;
	}
	held_body=null;
	body_label.setText("---");
	super.hide();
 }
 /*#####################################################################################*/
 /**
 * itemStateChanged
 *
 * @param tapahtuma
 */
 public void itemStateChanged(ItemEvent evt){
	String linksto="Linked to:";
	try{
 		Body cbody;
 		if(evt.getSource().equals(body_choice)){
			if(body_choice.getSelectedIndex()==0){sel_body=null;return;}
			if(main.bodies.size()==0){return;}
			for(int i=0;i<main.bodies.size();i++){
				cbody=main.getBody(i);
				cbody.color=cbody.the_color;
			}
			sel_body=(Body)(the_bodies.elementAt(body_choice.getSelectedIndex()-1));
			sel_body.color=View.SELECTED_COLOR;
			last_sel=body_choice.getSelectedIndex()-1;
			main.drawAllViews();
 			valuesUpdate();
			for(int i=0;i<sel_body.linked_to.size();i++){
				try{
					linksto+=",";
					linksto+=String.valueOf(the_bodies.indexOf((Body)(sel_body.linked_to.elementAt(i))));
				}catch(Exception e){}
			}
			body_label.setText(linksto);

		}
	}catch(Exception e){main.msg(e.toString());}
 }
 /*#####################################################################################*/
 /**
 * actionPerformed
 *
 * @param tapahtuma
 */
 public void actionPerformed(ActionEvent evt){
	if(evt.getSource().equals(merge_button)){
		if(sel_body==null){return;}
		if(held_body==null){held_body=sel_body;body_label.setText("Select next body to merge with #"+String.valueOf(last_sel));return;}/*init merge cycle by setting first body*/
		if(sel_body.equals(held_body)){return;}
		held_body.merge(sel_body);
		held_body=null;
		body_label.setText("--------------");
 	}
	if(evt.getSource().equals(set_button)){
		getValues();
		hide();
	}
	if(evt.getSource().equals(remove_button)){
		if(sel_body==null){return;}
		try{main.remove(sel_body);}catch(Exception e){main.msg("DataView.remove: "+e.toString());}
	}
	if(evt.getSource().equals(link_button)){
		if(sel_body==null){return;}
		if(held_body==null){held_body=sel_body;body_label.setText("Select next body to link with #"+String.valueOf(last_sel));return;}/*init merge cycle by setting first body*/
		if(sel_body.equals(held_body)){return;}
		held_body.link(sel_body);
		held_body=null;
		body_label.setText("--------------");
 	}
 }
 /*#####################################################################################*/
 /**
 *Päivitys: luo valikon uudestaan ja valitsee siitä edellisen valinnan. Kutsuu valuesUpdate
 */
 void update(){
	int ii=0;
	/*update choice*/
	body_choice.removeAll();
	body_choice.add("<select: none>");
	the_bodies.clear();
	if(main.bodies.size()==0){return;}
	for(int i=0;i<main.bodies.size();i++){
		if(!main.getBody(i).dying){
			body_choice.add("Body #"+String.valueOf(ii));
			the_bodies.add(main.getBody(ii));
			ii++;
		}
	}
	if(the_bodies.size()==0){return;}
	try{
		body_choice.select(last_sel+1);
	}catch(Exception e){body_choice.select(0);}
	valuesUpdate();
 }
 /**
 *Päivittää valitun kappaleen tiedot awt komponentteihin
 */
 void valuesUpdate(){
	if(sel_body==null){
		body_color_r.setText("");
		body_color_g.setText("");
		body_color_b.setText("");

		vel_x.setText("");
		vel_y.setText("");
		vel_z.setText("");

		friction_field.setText("");

		breeder_check.setState(false);
		breed_x.setText("");
		breed_y.setText("");
		breed_z.setText("");
		return;
	}
	body_color_r.setText(String.valueOf(sel_body.the_color.getRed()));
	body_color_g.setText(String.valueOf(sel_body.the_color.getGreen()));
	body_color_b.setText(String.valueOf(sel_body.the_color.getBlue()));

	vel_x.setText(String.valueOf(sel_body.avg_vel.x));
	vel_y.setText(String.valueOf(sel_body.avg_vel.y));
	vel_z.setText(String.valueOf(sel_body.avg_vel.z));

	friction_field.setText(String.valueOf(sel_body.friction_factor));

	breeder_check.setState(sel_body.breeding);
	breed_x.setText(String.valueOf(sel_body.breed_loc.x));
	breed_y.setText(String.valueOf(sel_body.breed_loc.y));
	breed_z.setText(String.valueOf(sel_body.breed_loc.z));
 }
 /**
 *Asettaa valitun kappaleen arvot AWT komponeteista löytyviin arvoihin.
 */
 void getValues(){
	try{
		main.setBoxSize(Integer.parseInt(sizex_field.getText()),Integer.parseInt(sizey_field.getText()),Integer.parseInt(sizez_field.getText()));
		sizex_field.setText(String.valueOf(main.getBoxSizeX()));
		sizey_field.setText(String.valueOf(main.getBoxSizeY()));
		sizez_field.setText(String.valueOf(main.getBoxSizeZ()));
		if(sel_body==null){return;}
		sel_body.the_color=new Color(Integer.parseInt(body_color_r.getText()),Integer.parseInt(body_color_g.getText()),Integer.parseInt(body_color_b.getText()));

		for(int i=0;i<sel_body.particles.size();i++){
			sel_body.get(i).vel.x=Float.parseFloat(vel_x.getText());
			sel_body.get(i).vel.y=Float.parseFloat(vel_y.getText());
			sel_body.get(i).vel.z=Float.parseFloat(vel_z.getText());
		}
		sel_body.avg_vel.x=Float.parseFloat(vel_x.getText());
		sel_body.avg_vel.y=Float.parseFloat(vel_y.getText());
		sel_body.avg_vel.z=Float.parseFloat(vel_z.getText());

		sel_body.friction_factor=Float.parseFloat(friction_field.getText());

		if(breeder_check.getState()){
			sel_body.breeding=true;
			sel_body.breed_loc.x=Float.parseFloat(breed_x.getText());
			sel_body.breed_loc.y=Float.parseFloat(breed_y.getText());
			sel_body.breed_loc.z=Float.parseFloat(breed_z.getText());
		}else{sel_body.breeding=false;}
	}catch(Exception e){}
	main.drawAllViews();
 }

 public void windowActivated	(WindowEvent e){update();}
 public void windowClosed		(WindowEvent e){}
 public void windowClosing		(WindowEvent e){hide();}
 public void windowDeactivated	(WindowEvent e){}
 public void windowDeiconified	(WindowEvent e){}
 public void windowIconified	(WindowEvent e){}
 public void windowOpened		(WindowEvent e){}
}