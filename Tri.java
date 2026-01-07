import java.awt.Color;
/**
*	Kolmioluokka
*	@author Johannes Tuikkala
*/
public class Tri implements java.io.Serializable, QuickSortable{

	/** Mihin Body:n kolmio kuuluu */
	Body		the_body;
	/** Kärki a */
	TDVector	vert_a;
	/** Kärki b */
	TDVector	vert_b;
	/** Kärki c */
	TDVector	vert_c;
	/** Kärkien keskiarvo */
	TDVector	vert_avg;
	/** Absoluuttinen xy-sijainti */
	TDVector	loc[]=new TDVector[3];
	/** xy-sijainti kameran suhteen kts. Cam */
	TDVector	tloc[]=new TDVector[3];
	/** Kolmion etäisyys lajittelua varten */
	float		dist;
	/** Kuinka kaukaa kolmio näkyy */
	short 		vis=100;

	/**
	 *	Konstruktori
	 *	@param	a kärki
	 *	@param	b kärki
	 *	@param	c kärki
	 *	@param	bb	Viite omistaja Body:n
	 */
	public Tri(Body bb,TDVector a, TDVector b, TDVector c) {
		loc[0]=new TDVector();
		loc[1]=new TDVector();
		loc[2]=new TDVector();
		tloc[0]=new TDVector();
		tloc[1]=new TDVector();
		tloc[2]=new TDVector();
		the_body=bb;
		loc[0]=vert_a = a;
		loc[1]=vert_b = b;
		loc[2]=vert_c = c;

	}

	/**
	 *	Konstruktori
	 *	@param	bb	Viite omistaja Body:n
	 */
	public Tri(Body bb) {
		the_body=bb;
		loc[0]=new TDVector();
		loc[1]=new TDVector();
		loc[2]=new TDVector();
		tloc[0]=new TDVector();
		tloc[1]=new TDVector();
		tloc[2]=new TDVector();
		loc[0]=vert_a = new TDVector(0.0f,0.0f,0.0f);
		loc[1]=vert_b = new TDVector(0.0f,0.0f,0.0f);
		loc[2]=vert_c = new TDVector(0.0f,0.0f,0.0f);
	}

	/**
	 *	Yhtäsuuruusvertailumetodi
	 *	@param	t	Kolmio, johon verrataan
	 *	@return	boolean	Vertailun tulos
	 */
	public boolean equals(Tri t) {
		return (TDVector.Distance(vert_a,t.vert_a)<0.1f&&
				TDVector.Distance(vert_b,t.vert_b)<0.1f&&
				TDVector.Distance(vert_c,t.vert_c)<0.1f);
	}

	/**
	 *	Kolmion lajitteluarvo
	 *	@return	int	kolmion etäisyys
	 */
	public int getSortValue(){
		return (int)(10.0f*dist);
	}

	/**
	 *	Kolmion kärkien keskiarvon laskenta
	 *	@return	TDVector keskiarvo-vektori
	 */
	public TDVector getVertAvg(){
		return(vert_avg==null?vert_a:vert_avg);
	}

	/**
	 *	Kolmion kärkien keskiarvon laskenta
	 *	@return
	 */
	public void calcVertAvg(){
		vert_avg=vert_a.Average(vert_b);
		vert_avg=vert_avg.Average(vert_c);
	}

	/**
	 *	Kolmion värin määritys sen sijainnin ja Body:n suhteen
	 *	@return	Color Haluttu väri
	 */
	public Color getColor(){
		TDVector dir=new TDVector(getVertAvg());
		dir.minus(the_body.center_of_mass);
		float angle=dir.AngleTo(the_body.main.light);
		float brightness=(float)(angle/(Math.PI));
		brightness+=.3;
		if(brightness>1.0f){brightness=1.0f;}
		Color lightedcolor=new Color(	(int)(((float)the_body.color.getRed())*brightness),
			 							(int)(((float)the_body.color.getGreen())*brightness),
	 									(int)(((float)the_body.color.getBlue())*brightness));
		return lightedcolor;
	}
}