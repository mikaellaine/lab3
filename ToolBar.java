import java.awt.Cursor;
import java.awt.Toolkit;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.image.*;
import java.util.Vector;
import java.awt.MediaTracker;
import java.awt.Point;
import java.awt.event.*;
/**
*Työkalupalkki. Ikkuna, jossa on erilaisten työkalujen kuvakkeet.
*Kaikki työkalut eivät ole implementoituna
*@author Mikael Laine
*/
public class ToolBar extends Frame implements MouseListener{
 final static int ARROW=0;
 final static int HAND=1;
 final static int GLASS=2;
 final static int PEN=3;
 final static int LINE=4;
 final static int ERASER=5;
 final static int BOX=6;

 Main main;
 Vector images=new Vector();/*Images in this order: arrow, hand, glass, pen, line, eraser*/
 Vector cursors=new Vector();/*The cursors to use for tools*/
 int down=0;/*Which button is pressed down*/
 final int tool_count=7;
 final int WIDTH=24*tool_count;
 final int HEIGHT=24;
 Image image;
 Graphics graphics;
 Point origin=new Point(0,0);
 /**
 *Konstruktori
 *@param pääohjelma
 */
 ToolBar(Main m){
  super("Tools");
  setUndecorated(true);
  setBounds(400,400,WIDTH,HEIGHT);
  setResizable(false);
  show();
  image=createImage(24*tool_count,21);
  graphics=image.getGraphics();
  this.main=m;
  if(System.getProperty("os.name").substring(0,3).compareTo("Win")==0){
     origin.x=3;origin.y=23;
    }else{
     origin.x=0;origin.y=0;
  }
  setBounds(200,400,WIDTH+origin.x,HEIGHT+origin.y);
  try{
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/arrow.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/hand.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/glass.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/pen.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/line.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/eraser.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/box.gif"));

   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/arrow_down.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/hand_down.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/glass_down.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/pen_down.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/line_down.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/eraser_down.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("gui_images/box_down.gif"));

   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/arrow.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/hand.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/glass.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/pen.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/line.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/eraser.gif"));
   images.addElement(Toolkit.getDefaultToolkit().getImage("cursor_images/box.gif"));
   loadImages();
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(0+tool_count*2)),new Point(8,3), "cursor"+String.valueOf(0)));
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(1+tool_count*2)),new Point(7,5), "cursor"+String.valueOf(1)));
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(2+tool_count*2)),new Point(9,8), "cursor"+String.valueOf(2)));
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(3+tool_count*2)),new Point(7,11), "cursor"+String.valueOf(3)));
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(4+tool_count*2)),new Point(4,6), "cursor"+String.valueOf(4)));
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(5+tool_count*2)),new Point(4,16), "cursor"+String.valueOf(5)));
	   cursors.addElement(Toolkit.getDefaultToolkit().createCustomCursor(((Image)images.elementAt(6+tool_count*2)),new Point(12,10), "box"));
  }catch (Exception e) {System.out.println(e.toString());main.msg("Exception in ToolBar: "+e.toString());}
  this.addMouseListener(this);
  draw();
 }
 /**
 *Piirrä
 */
 void draw(){
	 for(int i=0;i<tool_count;i++){
		 graphics.drawImage((Image)images.get(i),i*24,0,this);
	 }
	 graphics.drawImage((Image)images.get(down+tool_count),down*24,0,this);
	 repaint();
 }
 /**
 *@param tapahtuma
 */
public void mouseClicked(MouseEvent e){
	down=e.getX()/24;
	if(down<0||down>=tool_count){down=0;}
	main.setViewCursor(((Cursor)cursors.elementAt(down)));
	switch(down){
		case 0:
			main.setTool(0);
		break;
		case 1:
			main.setTool(1);
		break;
		case 2:
			main.setTool(2);
		break;
		case 3:
			main.setTool(3);
		break;
		case 4:
			main.setTool(4);
		break;
		case 5:
			main.setTool(5);
		break;
		case 6:
			main.setTool(6);
		break;
		default:
			main.setTool(0);
			down=0;
		break;
	}
	draw();
}
public void mouseEntered(MouseEvent e){}
public void mouseExited(MouseEvent e){}
public void mousePressed(MouseEvent e){}
public void mouseReleased(MouseEvent e){}


 /**
 * update
 * @param grafiikkaolio
 */
 public void update(Graphics g){
 	 g.drawImage(image,origin.x,origin.y,this);
 }
 /**
 * paint
 * @param grafiikkaolio
 */
 public void paint(Graphics g){
	 if(image==null){return;}
	 g.drawImage(image,origin.x,origin.y,this);
 }
 /**
 * lataa painikkeen kuva
 * @param tiedoston polku
 */
 public Image loadImage(String tdsto) throws Exception{
  Image image = Toolkit.getDefaultToolkit().getImage(tdsto);
  MediaTracker tr = new MediaTracker(this);
  tr.addImage(image, 0);
  tr.waitForID(0);
  return image;
 }
 /**
 * lataa painikkeiden kuvat
 */
 public void loadImages() throws Exception{
   MediaTracker tr = new MediaTracker(this);
   for(int i=0;i<images.size();i++){
	tr.addImage(((Image)images.elementAt(i)), i);
   }
   tr.waitForAll();
 }
}