import java.awt.*;
import java.util.Vector;

/**
 *	Luokka toteuttaa partikkelien väliset vuorovaikutukset
 *	@author	Johannes Tuikkala
 */
public class Link implements java.io.Serializable, Cloneable {

	/** Linkin toinen pää */
	Particle p1;
	/** Linkin toinen pää */
	Particle p2;

	/** Tämän hetkinen pituus */
	float curr_len;
	/** Alkuperäinen pituus*/
	float orig_len;
	/** pituus, johon palataan*/
	float rb_len;
	/** Muodonmuutosten tallennus, jos liikaa linkki katkeaa */
	float totalstress = 0.0f;
	/** Palauttavan voiman suuruus */
	float rbforce;
	/** Onko linkki törmäyslinkki */
	boolean collide=false;
	// Onko linkki tarkistettu
	boolean checked = false;

	/**
	 *	Konstruktori
	 *	@param	p_1		Toinen pääty
	 *	@param	p_2		Toinen pääty
	 *	@return
	 */
	public Link(Particle p_1, Particle p_2) {
		p1 = p_1;
		p2 = p_2;
		rb_len = curr_len  = orig_len = TDVector.Distance(p1.loc,p2.loc);


		rbforce	  = 0.0f;
		update();
	}

	/**
	 *	Konstruktori heikoille törmäyslinkeille
	 *	@param	p_1		Toinen pääty
	 *	@param	p_2		Toinen pääty
	 *	@parem	b		ei käytetä
	 *	@return
	 */
	public Link(Particle p_1, Particle p_2, boolean b) {
		collide=true;
		p1 = p_1;
		p2 = p_2;
		rb_len = curr_len  = orig_len = TDVector.Distance(p1.loc,p2.loc);
		if(p1.body.breeding||p2.body.breeding){
			orig_len=1.0f;
			rb_len=1.0f;
		}
		/*press_lim = 0.5f;

		elast_brd = 1f;
		relat_brd = 1f;
		break_brd = 1f;

		presscoeff= 100f;

		sqcoeff	  = 0.0f;
		sqcoef2	  = 0.0f;
		coeff1    = 0.0f;
		coeff2    = 0.0f;
		rbforce	  = 0.0f;*/
		update();

	}

	/**
	 *	Palautetaan linkkiin varastoitunut voima
	 *	@param	p			Mille partikkelille voima halutaan
	 *	@return	TDVector	Haluttu voima
	 */
	public TDVector rbForce(Particle p) {
		TDVector vtoret;
		if (p.equals(p1)){
			TDVector a=TDVector.Subtract(p2.loc,p1.loc);
			TDVector b=a.Multiply(1.0f/curr_len);
			vtoret=b.Multiply(rbforce);

			}
		else if (p.equals(p2)){
			TDVector a=TDVector.Subtract(p1.loc,p2.loc);
			TDVector b=a.Multiply(1.0f/curr_len);
			vtoret=b.Multiply(rbforce);
			}
		else{
			vtoret= new TDVector();}
		vtoret.revive();
		return vtoret;
	}


	/**
	 *	Kulutetaan voimaa
	 *	@param	thisp	Partikkeli, jonka kautta voimaa kulutetaan
	 */
	void sink(Particle thisp){
		float len=thisp.vel.Length();
		float difference=0.0f;
		Particle theyp=getParticle(thisp);
		TDVector thistothey=TDVector.Subtract(theyp.loc,thisp.loc);
		TDVector thisvelonus=TDVector.Projection(thisp.vel,thistothey);
		TDVector theyvelonus=TDVector.Projection(theyp.vel,thistothey);
		thisp.vel.minus(thisvelonus);
		difference=thisvelonus.Length()-theyvelonus.Length();
		if(difference>.01f){thisvelonus.multiply(.9f);}
		thisp.vel.plus(thisvelonus);

		if(Math.abs(thisvelonus.Length()-theyvelonus.Length())>.01f){
			//System.out.println("vel += "+(thisp.vel.Length()-len));
		}
	}

	/**
	 *	Palautetaan toinen pääty
	 *	@param	who			Toinen pääty
	 *	@return	Particle	Toinen pääty
	 */
	public Particle getParticle(Particle who) {
		if (who.equals(p1)) return p2;
		else return p1;
	}

	/**
	 *	Päivitetään linkin pituus ja palauttavan voiman suuruus
	 *	@return
	 */
	public void update() {

		checked = true;

		// Pituuden päivitys
		curr_len 	   = TDVector.Distance(p1.loc,p2.loc);

		float delta    = curr_len / orig_len;
		float rb_delta = curr_len / rb_len;

		if(delta<(collide?0.5f:p1.body.press_lim)){rbforce=(collide?100f:p1.body.presscoeff)*(rb_delta-1);return ;}
		if(delta<1){rbforce=(collide?100f:p1.body.presscoeff)*(rb_delta-1);/*squeeze*/return ;}

		if(delta <= (collide?1.f:p1.body.elast_brd) ){
			// Linkki palautuu takaisin alkuperäiseen pituuteen ja
			// palauttava voima on suoraan verrannollinen venymään
			// ja alkuperäiseen pituuteen.
			//totalstress += delta/10;
			rbforce      = (collide?0.0f:p1.body.sqcoeff)*(delta-1);
		}
		else if (delta > (collide?1.0f:p1.body.elast_brd)&& delta <  (collide?1.0f:p1.body.relat_brd) ) {
			// likki ei palaudu enään alkuperäiseen pituuteen
			// lasketaan uusi pituus
			// voima edelleen lineaarinen
			totalstress *= delta;
			rbforce      = (collide?0.0f:p1.body.sqcoeff)*(rb_delta-1);

			//System.out.println("...");
		}
		else if (delta >= (collide?1.0f:p1.body.relat_brd) && delta < (collide?1.0f:p1.body.break_brd)) {
			// Hooken laki ei enää voimassa
			// linkki venyy helpommin nyt
			totalstress *= delta*2;
			rbforce      = (collide?0.0f:p1.body.sqcoef2)*(rb_delta-1);
			//System.out.println("...krrr...");
		}
		else if (delta >= (collide?1.0f:p1.body.break_brd)) {
			// linkki katkeaa
			p1.removeLink(this);
			p2.removeLink(this);
			return ;
		}
		else if (totalstress >= p1.body.stresslimit)
		{p1.removeLink(this);
		p2.removeLink(this);}
		return ;
	}

	/**
	 *	Onko linkit samoja
	 *	@param	l			Vertailtava linkki
	 *	@return	boolean 	Vertailun tulos
	 */
	public boolean equals(Link l) {
		return ( (p1.equals(l.p1)&&p2.equals(l.p2)) || (p1.equals(l.p2)&&p2.equals(l.p1)) );
	}
}
