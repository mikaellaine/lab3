import java.awt.*;
import java.util.Vector;

/**
 *	Luokka toteuttaa partikkeli-olion, joista voidaan koostaa kappaleita (Body)
 *	@author	Johannes Tuikkala
 */
public class Particle implements java.io.Serializable {
	/** Viite Body:n, johon partikkeli kuuluu */
	transient Body		body;
	/** Sijainti */
	TDVector 	loc 		= new TDVector();
	/** Voima */
	TDVector 	curr_force  = new TDVector();
	/** Nopeus */
	TDVector	vel 		= new TDVector();
	/** Partikkeliin liittyvät linkit */
	Vector 		links;

	/**
	 *	Konstruktori
	 *	@param	l	Sijainti
	 *	@param	b	Viite omistaja Body:n
	 */
	public Particle(TDVector l, Body b) {
		loc        = l;
		links  	   = new Vector();
		curr_force = new TDVector();
		body       = b;
	}

	/**
	 *	Yhtäsuuruusvertailumetodi
	 *	@param	op		Partikkeli, johon verrataan
	 *	@return	boolean	Vertailun tulos
	 */
	boolean equals(Particle op){
		if(op.loc.equals(this.loc)){
			return true;
		}else{return false;}
	}

	/**
	 *	Kulutetaan voimaa linkkeihin
	 *	@return
	 */
	public void pushLinks(){
		Link clink;
		for(int i=0;i<links.size();i++){
			clink=getLink(i);
			clink.sink(this);
		}
	}

	/**
	 *	Poistetaan kaikki part.:n liittyvät linkit
	 *	@return
	 */
	public void removeAllLinks() {
		for (int i=0; i<links.size(); i++)
			removeLink((Link)links.get(i));
	}

	/**
	 *	Poistetaan linkki
	 *	@param	l	Poistettava linkki
	 *	@return
	 */
	public void removeLink(Link l) {
		Particle pt1 = l.getParticle(this);
		pt1.links.remove(l);
		links.remove(l);
	}

	/**
	 *	Poistetaan linkki ja tarkastetaan säilyykö body ehjänä
	 *	@param	l	Poistettava linkki
	 *	@return
	 */
	public void removeLinkSafe(Link l) {

		Vector test = body.particles;
		Vector secd = new Vector();
		Vector tmp1 = new Vector();

		// linkin toinen partikkeli
		Particle pt1 = l.getParticle(this);
		Particle pt2;

		removeLink(l);

		// joukko, joka sisältää kaikki pt1:n kytketyt partikkelit
		secd.add(pt1);
		// apujoukko
		tmp1.add(pt1);

		while (tmp1.size()>0) {
			pt1 = (Particle)tmp1.remove(0);

			for (int j=0; j<pt1.links.size(); j++) {
				// linkin päässä oleva partikkeli
				pt2 = ((Link)pt1.links.get(j)).getParticle(pt1);
				// lisätään partikkeli joukkoihin tarvittaessa
				if (!secd.contains(pt2)) {
					secd.add(pt2);
					tmp1.add(pt2);
				}
			}
		}

		// jos muodostunut joukko ei ole sama kuin alkuperäinen joukko,
		// niin ne ovat erilliset, jolloin luodaan uusi Body ja poistetaan
		// vanhasta uuden partikkelit
		if (secd.size() != test.size()) {
			System.out.println("secd="+secd.size()+"test="+test.size()+" A new Body is created");
			Body b = new Body(secd,body.main);
			body.main.addBody(b);
			body.removeParticles(secd);
			for (int i=0; i<b.particles.size(); i++) {
				b.getParticle(i).body = b;
			}
		}

		pt1 = null; pt2 = null; test = null; secd = null; tmp1 = null;
	}

	/**
	 *	Linkitetään kaksi partikkelit
	 *	@param	p	Linkitettävä partikkeli
	 *	@return
	 */
	public void link(Particle p) {
		Link l1 = new Link(this,p);
		for (int i=0; i<links.size(); i++) {
			if ( ((Link)links.get(i)).equals(l1) )
				return;
		}
		links.add(l1);
		//if (!p.links.contains(l1))
		p.links.add((Link)links.elementAt(links.size()-1));
	}

	/**
	 *	Linkitetään kaksi partikkelia heikosti (törmäyslinkki)
	 *	@param	p	Linkitettävä partikkeli
	 *	@return
	 */
	public void link2(Particle p) {
		links.add(new Link(this,p,true));
		p.links.add((Link)links.elementAt(links.size()-1));
	}

	/**
	 *	Palautetaan i:s linkki
	 *	@param	i		Linkin indeksi
	 *	@return Link	Haluttu linkki
	 */
	public Link getLink(int i) {
		return (Link)links.get(i);
	}

	/**
	 *	Palautetaan kaikki linkit
	 *	@return Vector	Halutut linkit
	 */
	public Vector getLinks() {
		return links;
	}

	/**
	 *	Palautetaan kaikki tähän linkeillä liittyvät partikkelit
	 *	@return	Vector	Halutut partikkelit
	 */
	public Vector getParticles() {
		Vector v=new Vector();
		for(int i=0;i<links.size();i++){
			v.add(getLink(i).getParticle(this));
		}
		return v;
	}
}
