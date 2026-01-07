import java.awt.Frame;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Image;
import java.awt.Point;
/**
*Ikkuna, jossa on piirrettynä allokoitu muisti, sekä käytössä oleva muistimäärä.
*@author Mikael Laine
*/
class RuntimeView extends Frame implements Runnable,WindowListener{
	double free=0;
	double total=0;
	double used=0;
	int bar_height=100;
	Image image;
	Graphics graphics;
	Runtime runtime;
	Thread thread;
	/**
	*Konstruktori
	*@param alkusijainti
	*/
	RuntimeView(Point initial_loc){
		this();
		setLocation(initial_loc);
	}
	/**
	*Konstruktori
	*/
	RuntimeView(){
		super();
		setResizable(false);
		resize(120,300);
		show();
		resize(120,300);
		runtime=Runtime.getRuntime();
		image=createImage(120,300);
		graphics=image.getGraphics();
		thread=new Thread(this);
		thread.start();
		getData();
		this.addWindowListener(this);
		hide();
	}
	/**
	*run
	*/
	public void run(){
		while(true){
			try{Thread.currentThread().sleep(7000);}catch(Exception e){}
			if(isShowing()){
				getData();
			}
		}
	}
	/**
	*Päivittää muistitiedot
	*/
	void getData(){
		runtime.runFinalization();
		total=((double)runtime.totalMemory())/1000000;
		free=((double)runtime.freeMemory())/1000000;
		used=total-free;
		graphics.setColor(Color.gray);
		graphics.fillRect(0,0,200,400);
		graphics.setColor(Color.black);
		graphics.drawString("Memory (MB)",10,80);
		graphics.fillRect(18,98,25,bar_height+2);
		graphics.setColor(Color.green);
		graphics.fillRect(20,100,20,bar_height-10);
		graphics.drawString(String.valueOf(total),42,100);
		graphics.setColor(Color.red);
		graphics.fillRect(20,(int)(bar_height*free/total)+100,20,(int)(bar_height*used/total));
		graphics.drawString(String.valueOf(used),42,(int)(bar_height*free/total)+120);

		repaint();
	}
	public void windowActivated		(WindowEvent e){getData();}
	public void windowClosed		(WindowEvent e){thread.stop();hide();}
	public void windowClosing		(WindowEvent e){thread.stop();hide();}
	public void windowDeactivated	(WindowEvent e){}
	public void windowDeiconified	(WindowEvent e){}
	public void windowIconified		(WindowEvent e){}
	public void windowOpened		(WindowEvent e){}
	public void update(Graphics g){
		g.drawImage(image,0,0,this);
	}
	/**
	*paint
	*/
	public void paint(Graphics g){
		if(image==null){return;}
		g.drawImage(image,0,0,this);
	}
}