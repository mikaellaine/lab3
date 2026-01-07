import java.awt.Button;
import java.awt.Toolkit;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.*;
import java.util.Vector;
import java.awt.MediaTracker;
import java.awt.Point;
import java.awt.event.*;
import java.awt.Button;
import java.awt.FlowLayout;
import java.awt.FileDialog;
import java.io.*;

/**
* Pääkontrolleri.
* Antaa käyttäjälle mahdollisuuden:
* -asettaa painovoiman päälle/pois
* -tyhjentää alueen kappaleista
* -simuloida askel kerraallaan tai animoituna
* -tarkastella muistin tilaa
* -lopettaa ohjelma
* -luoda uusia näkymiä
* -muokata tietoja
* -tallentaa
* -avata tallennetun
* -palata tallennettuun
*
* @author Mikael Laine
*/
public class mainControl extends Frame implements ActionListener, ComponentListener {
 Button gravity_button,set_reset_button,clear_button,step_button,runtime_button,run_button,quit_button,new_view_button,edit_button,save_button,open_button,revert_button;
 FileDialog open_dialog, save_dialog;
 Main main;
 String last_saved = "";
 final int WIDTH=100;
 final int HEIGHT=200;

 /**
 * @param pääohjelma
 * @param mihin ikkuna luodaan aluksi
 */
 mainControl(Main m,Point initial_loc){
	 this(m);
	 setLocation(initial_loc);
 }
 /**
 * Alustaa awt -komponentit
 * @param pääohjelma
 */
 mainControl(Main m){
  super("Control");
  setResizable(false);
  reshape(0,0,WIDTH,HEIGHT);
  show();
  main=m;
  gravity_button	=new Button("Gravity is off");
  clear_button		=new Button("Clear");
  step_button		=new Button("Step");
  run_button		=new Button(" Run ");
  runtime_button	=new Button("Memory");
  quit_button		=new Button("Quit");
  new_view_button	=new Button("New View");
  edit_button		=new Button("Edit data");
  save_button		=new Button("Save");
  open_button		=new Button("Open");
  revert_button		=new Button("Revert");
  setLayout(new FlowLayout());


  add(gravity_button);
  add(clear_button);
  add(step_button);
  add(run_button);
  add(runtime_button);
  add(new_view_button);
  add(edit_button);
  add(save_button);
  add(open_button);
  add(revert_button);
  add(quit_button);
  pack();

  gravity_button.addActionListener(this);
  clear_button.addActionListener(this);
  step_button.addActionListener(this);
  runtime_button.addActionListener(this);
  run_button.addActionListener(this);
  quit_button.addActionListener(this);
  new_view_button.addActionListener(this);
  edit_button.addActionListener(this);
  save_button.addActionListener(this);
  open_button.addActionListener(this);
  revert_button.addActionListener(this);
  this.addComponentListener(this);
 }
 /**
 *actionPerformed
 *@param tapahtuma
 */
 public void actionPerformed(ActionEvent evt){
	 if(evt.getSource().equals(run_button)){
		main.run();
		if(main.running){run_button.setLabel("Stop");}
		else{run_button.setLabel(" Run ");}
	 }
	 if(evt.getSource().equals(runtime_button)){main.showRuntime();}
	 if(evt.getSource().equals(clear_button)){main.bodies.setSize(0);main.drawAllViews();}
	 if(evt.getSource().equals(gravity_button)){if(main.Gravity()){gravity_button.setLabel("Gravity is on");}else{gravity_button.setLabel("Gravity is off");}}
	 if(evt.getSource().equals(step_button)){main.justonestep();}
	 if(evt.getSource().equals(quit_button)){main.terminate();}
	 if(evt.getSource().equals(new_view_button)){main.addView(0);}
	 if(evt.getSource().equals(edit_button)){main.data_view.show();}
	 if(evt.getSource().equals(save_button)){save();}
	 if(evt.getSource().equals(open_button)){open();}
	 if(evt.getSource().equals(revert_button)){revert();}
 }
  public void componentHidden(ComponentEvent e){}
  public void componentMoved(ComponentEvent e){main.setAllVisible();}
  public void componentResized(ComponentEvent e){}
  public void componentShown(ComponentEvent e){main.setAllVisible();}
 /**
 *Avaa tiedosto. Heitä FileDialog polun löytämiseksi.
 */
 void open() {
	main.msg("Opening");
	try{
	String file_name;
	Vector vtoret = new Vector();

 	if (open_dialog==null)
	 	open_dialog = new FileDialog(this,"Load",FileDialog.LOAD);
	open_dialog.setVisible(true);
	file_name = open_dialog.getDirectory() + open_dialog.getFile();

	try {
		Object obj;
		FileInputStream   in = new FileInputStream(file_name);
		ObjectInputStream s  = new ObjectInputStream(in);
		while ((obj = s.readObject()) != null) {
			if (obj instanceof Body) {
				((Body)obj).initialize(main);

				vtoret.add((Body)obj);
				//System.out.println("object read");
			}
		}
		s.close();
	} catch(EOFException ie) {}
	main.bodies = vtoret;
	main.drawAllViews();
	System.out.println("ready");
	}catch(Exception e){main.msg("Sorry :"+e.toString());}
	main.msghide();
 }
 /**
 *Avaa tiedosto. Heitä FileDialog polun löytämiseksi.
 */
 void save() {
	try{
	String file_name;
	Vector bodies = main.bodies;

 	if (save_dialog==null)
		save_dialog = new FileDialog(this,"Save",FileDialog.SAVE);
	save_dialog.setVisible(true);
	file_name = save_dialog.getDirectory() + save_dialog.getFile();

	try {
		FileOutputStream out = new FileOutputStream(file_name);
		ObjectOutputStream 	 s   = new ObjectOutputStream(out);

		for (int i=0; i<bodies.size(); i++) {
			s.writeObject((Body)bodies.get(i));
			//System.out.println("object written");
			s.flush();
		}

		s.close();

	} catch(EOFException ie) {}
	//System.out.println("ready");
	last_saved = file_name;
	}catch(Exception e){main.msg("I'm sorry: "+e.toString());}
 }
 /**
 *palaa tallennettuun, mikäli sellainen on.
 */
 void revert() {
	Vector vtoret = new Vector();
 	try {
		Object obj;
		FileInputStream   in = new FileInputStream(last_saved);
		ObjectInputStream s  = new ObjectInputStream(in);
		while ((obj = s.readObject()) != null) {
			if (obj instanceof Body) {
				vtoret.add((Body)obj);
				((Body)vtoret.lastElement()).main = main;
				//System.out.println("object read");
			}
		}
		s.close();
	} catch(Exception ie) {}
	main.bodies = vtoret;

	main.drawAllViews();
	//System.out.println("ready");

 }

}