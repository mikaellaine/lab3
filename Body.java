import java.awt.*;
import java.util.Stack;
import java.util.Vector;

/**
 *	Luokka toteuttaa kappaleen, joka koostuu partikkeleista (Particle)
 *	@author Johannes Tuikkala
 */
public class Body implements java.io.Serializable {

	/*LINKIN KÄYTTÄMÄT MUUTTUJAT:*/
	/** Raja, jota enemmän linkki ei voi puristua */
	float press_lim=0.5f;
	/** Elastisuusraja */
	float 	elast_brd=1.003f;
	/** Suhteellisuusrajapituus */
	float 	relat_brd=1.03f;
	/** Katkeamisrajapituus */
	float 	break_brd=1.3f;

	/** Jousto-/kimmokerroin */
	float presscoeff=80f;
	/** Jousto-/kimmokerroin */
	float sqcoeff=20f;
	/** Jousto-/kimmokerroin */
	float sqcoef2=14f;

	/** Kerroin, joka kuvaa linkin muodonmuutosta*/
	float coeff1=8f;
	/** Kerroin, joka kuvaa linkin muodonmuutosta*/
	float coeff2=10f;
	/** Paljonko muodonmuutoksia saa olla */
	float stresslimit = 20000.0f;
	/*MUUT MUUTTUJAT*/

	/** Body:n partikkelien keskinopeus */
	TDVector avg_vel		 = new TDVector();
	/** Body:n massakeskipiste */
	TDVector center_of_mass  = new TDVector();
	/** Nopeuden muutos */
	TDVector dv				 = new TDVector();
	/** Body:n kuuluvat partikkelit */
	Vector 	 particles 		 = new Vector();
	/** Body:n väri nyt */
	Color  	 color 			 = Color.black;
	/** Body:n oikea väri*/
	Color    the_color		 = Color.black;

	/** Yhden partikkelin massa */
	float	 particle_mass   = 10.0f;
	/** Ajan muutos dt */
	float	 time			 = 0.01f;
	/** Uloimman partikkelin etäisyys massakeskipisteestä */
	float	 max_dist		 = 0.0f;
	/** Keskimmääräinen linkkien pituus */
	float	 avg_dist		 = 0.0f;
	/** Kitkakerroin */
	float    friction_factor = 0.5f;
	/** Toinen kitkakerroin (ei aina käytössä) */
	float	 temp1		     = 1.0f;

	Vector linked_to		 = new Vector();
	/** Viite pääohjelmaan */
	transient Main	 	 main;
	/** Body:n pintapartikkelit */
	transient Vector	 surfface		 = new Vector();
	/** Pinnan kolmiot piirtoa varten */
	transient Vector	 tris			 = new Vector();

	/** Body:n ikä l. montako kertaa step-metodia on kutsuttu */
	int 		age 		= 100;
	/** Onko Body kuolevainen */
	boolean 	dying   	= false;
	/** Tuottaako Body uusia kappaleita */
	boolean		breeding	= false;
	/** Sijainti (massakeskipisteen suhteen) johon uudet kappaleet syntyvät */
	TDVector	breed_loc   = new TDVector();

	/**
	 *	Konstruktori
	 *	@param	c	Bodyn:n väri
	 *	@param	m	Viite pääohjelmaan
	 *	@return
	 */
	public Body(Color c, Main m) {
		the_color 	= c;
		color 		= c;
		main  		= m;
	}

	/**
	 *	Konstruktori
	 *	@param	m	Viite pääohjelmaan
	 *	@return
	 */
	public Body(Main m) {
		main  		= m;
		the_color	= Color.blue;
		color 		= the_color;
	}

	/**
	 *	Konstruktori
	 *	@param	parts	Bodyn:n partikkelit
	 *	@param	m		Viite pääohjelmaan
	 *	@return
	 */
	public Body(Vector parts, Main m) {
		particles 	= parts;
		main 	  	= m;
		the_color	= Color.blue;
		color 		= the_color;
		init();
	}

	/**
	 *	Konstruktori
	 *	@param	part	Bodyn:n partikkeli
	 *	@param	m		Viite pääohjelmaan
	 *	@param  c		Väri
	 *	@return
	 */
	public Body(Main m, TDVector part, Color c) {
		particles.add(new Particle(part,this));
		main 	  	=  m;
		the_color	=  c;
		color 		=  the_color;
		init();
	}

	/**
	 *	Lasketaan linkkien keskipituus
	 *	@return
	 */
	public void init() {
		float sum = 0.0f;
		int   lkm = 0;

		for (int i=0; i<particles.size(); i++) {
			Vector clinks = ((Particle)particles.get(i)).getLinks();
			for (int j=0; j<clinks.size(); j++) {
				sum += ((Link)clinks.get(j)).rb_len;
				lkm ++;
			}
		}
		avg_dist = sum/lkm;
		lkm = 0; sum = 0.0f;
		//System.out.println("avg_dis is "+avg_dist);

	}

	/**
	 *	Lisätään partikkeli kohtaan loc
	 *	@param	loc	Haluttu kohta
	 *	@return
	 */
	public void addParticle(TDVector loc) {
		addParticle(new Particle(loc, this));
	}

	/**
	 *	Lisätään partikkeli p
	 *	@param	p	lisättävä partikkeli
	 *	@return
	 */
	public void addParticle(Particle p) {
		particles.add(p);
		init();
	}

	/**
	 *	Hävitetään v:tä lähellä oleva (jos sellainen on)
	 *  partikkeli ja sen linkit
	 *	@param	l	Sijainti, jonka läheltä partikkeli hävitetään
	 *	@return
	 */
	public void removeParticle(TDVector l) {
		Particle tmp,tmpp;
		float x,y,z,dist = 100.0f,d=0.0f;
		TDVector tt;
		tmp = (Particle)particles.get(0);
		// etsitään lähin partikkeli
		for (int i=0; i<particles.size(); i++) {
			tmpp = (Particle)particles.get(i);
		    tt = tmpp.loc;

			if ((d = TDVector.Distance(tt,l)) < dist) {
				tmp = tmpp;
				dist = d;
			}
		}
		particles.remove(tmp);
	}
	/**
	 *  Poistetaan i:s partikkeli
	 *	@param	i	Poistettavan part.:n indeksi
	 *	@return
	 */
	public void removeParticle(int i) {
		Particle p = (Particle)particles.remove(i);
		p.removeAllLinks();
		p = null;
	}

	/**
	 *	Hävitetään kaikki partikkelit, jotka löytyvät v:stä
	 *	@param	v	v:n partikkelit poistetaan Body:stä, jos niitä siellä on
	 *	@return
 	 */
	public void removeParticles(Vector v) {
		particles.removeAll(v);
		init();
	}

	/**
	 *	Lisätään v:n partikkelit
	 *	@param	v	Lisättävät partikkelit
	 *	@return
	 */
	public void addParticles(Vector v) {
		particles.addAll(v);
		init();
	}

	/**
	 *	Palautetaan i:s partikkeli
	 *	@param	i			Palautettavan part.:n indeksi
	 *	@return	Particle	Haluttu part.
	 */
	public Particle getParticle(int i) {
		return (Particle)particles.get(i);
	}

	/**
	 *	Palautetaan i:s partikkeli
	 *	@param	i			Palautettavan part.:n indeksi
	 *	@return	Particle	Haluttu part.
	 */
	public Particle get(int i){
		return getParticle(i);
	}

	/**
	 *	Palautetaan i:s partikkeli pintapartikkeleista
	 *	@param	i			Palautettavan part.:n indeksi
	 *	@return	Particle	Haluttu part.
	 */
	public Particle getSurfface(int i) {
			return (Particle)surfface.get(i);
	}

	/**
	 *	Tutkitaan onko nollatason alapuolella partikkeleita
	 *	@return	bool	Haluttu tieto
	 */
	public boolean hasBelowSurfface(){
		for(int i=0;i<particles.size();i++){
			if(get(i).loc.y<=0){return true;}
		}
		return false;
	}

	/**
	 *	Lasketaan millaisia voimia on syntymässä ja
	 *	määrätään käytettävä dt sen perusteella
	 *	@return	float	Uusi aika
	 */
	public float prestep() {

		this.time = 0.1f;
		float new_time=0.0f;

		Vector 	 clinks;
		Particle cpart;

		// suurimman voiman itseisarvo
		float    maxf  = 0.0f;
		float	 tmp   = 0.0f;

		// suoritetaan jokaiselle partikkelille:
		for (int i=0; i<particles.size(); i++) {
			// haetaan ko. partikkeli ja sen linkit
			cpart  = (Particle)particles.get(i);
			clinks = cpart.getLinks();

			// lasketaan partikkeliin kohdistuva resultanttivoima F = sum(Fi)
			// linkkien osalta
			for (int j=0; j<clinks.size(); j++) {
				(cpart.curr_force).plus(((Link)clinks.get(j)).rbForce(cpart));
			}

			// etsitään suurin partikkeleissa olevista voimista
			if ((tmp = (cpart.curr_force).Length()) > maxf)
				{maxf = tmp;}

		}

		// suurien voimien vaikuttaessa tarvitaan tarkempaa
		// laskemista, joten aikayksikköä dt on pienennettävä
		if (maxf > 0.5f) {
			new_time = 0.5f/(maxf*4);
		}
		else
			new_time = 0.1f;

		for (int i=0; i<particles.size(); i++) {
			// Nollataan partikkelissa oleva voima
			(((Particle)particles.get(i)).curr_force).assign(0.0f,0.0f,0.0f);
		}

		return new_time;
	}

	/**
	 *	Annetaan voimien vaikuttaa vähän
	 *	@param	time	Yhden iteraation dt
	 *	@return	float	Uusi mahdollisesti pienempi dt
	 */
	public float step(float time) {
		if(particles.size()<3){dying=true;}
		if (dying) {
			age--;
		}

		this.time=time;
		avg_vel.zero();
		float new_time=0.0f;
		Vector 	 clinks;
		float fperal=1f;
		Particle cpart;
		Link	 link;

		// suurimman voiman itseisarvo
		float    maxf  = 0.0f;
		float	 tmp   = 0.0f;

		max_dist       = 0.0f;

		// suoritetaan jokaiselle partikkelille:
		for (int i=0; i<particles.size(); i++) {
			// haetaan ko. partikkeli ja sen linkit
			cpart  = (Particle)particles.get(i);
			clinks = cpart.getLinks();
			if(clinks.size()==0){cpart.body.dying=true;}

			// lasketaan partikkeliin kohdistuva resultanttivoima F = sum(Fi)
			// linkkien osalta
			for (int j=0; j<clinks.size(); j++) {
				link = (Link)clinks.get(j);
				link.checked = false;
				(cpart.curr_force).plus(link.rbForce(cpart));
			}


			// otetaan painovoiman vaikutus huomioon
			if (main.gravity_on) {
				cpart.vel.plus(main.gravity_vector.Multiply(time));
				if (cpart.loc.y < 0.0f) {
					// nollatason vastavoima
					cpart.curr_force.y=0.0f;
					// nollataan nopeus
					(cpart.vel).assign(cpart.vel.x*(1f-friction_factor), 0.0f ,cpart.vel.z*(1f-friction_factor));
					// autetaan partikkelia vähän
					cpart.loc.y += 0.01f;
				}
			}

			// etsitään suurin partikkeleissa olevista voimista
			if ((tmp = (cpart.curr_force).Length()) > maxf)
				{maxf = tmp;}
			if((fperal=cpart.curr_force.Length()/20f)>1f){cpart.curr_force.multiply(1f/fperal);}

			// etsitään suurin etäisyys massakeskipisteestä
			if ((tmp = TDVector.Distance(cpart.loc,center_of_mass)) > max_dist)
				{max_dist = tmp;}

			// nopeuden muutos (dv = at)

			(cpart.vel).plus(((cpart.curr_force).Multiply(1.0f/(particle_mass))).Multiply(time));
			temp1 = cpart.vel.Length();
			if (temp1 > 0.05) {
				(cpart.vel).multiply(1.0f-0.00012f*temp1*temp1);
			}


			avg_vel.plus(cpart.vel);


		}/*end for*/

		// suurien voimien vaikuttaessa tarvitaan tarkempaa
		// laskemista, joten aikayksikköä dt on pienennettävä
		if (maxf > 0.5f) {
			new_time = 0.5f/(maxf*4);
 			//System.out.println(""+time);
		}
		else
			new_time = 0.1f;

		avg_vel.multiply(1.0f/particles.size());


		return new_time;
	}

	/**
	 *	Liikutetaan partikkeleita voimien mukaisesti
	 *	@return
	 */
	public void move_step() {

		Particle cpart;
		Vector   clinks;
		Link     link;
		float 	 sum   = 0.0f;
		int		 lkm   = 0;

		/*MUUTETAAN PAIKAT*/
		for(int i=0;i<particles.size();i++){
			// paikan muutos (ds = vdt)
			cpart  = (Particle)particles.get(i);
			//cpart.pushLinks();/*Kuluta energiaa linkkien puristamiseen*/
			(cpart.loc).plus((cpart.vel).Multiply(time));
		}

		for (int i=0; i<particles.size(); i++) {

			clinks = ((Particle)particles.get(i)).getLinks();

			// päivitetään linkit
			for (int j=0; j<clinks.size(); j++) {
				link = (Link)clinks.get(j);
				if (!link.checked) {
					link.update();
					sum += link.rb_len;
					lkm ++;
				}
			}

			// Nollataan partikkelissa oleva voima
			(((Particle)particles.get(i)).curr_force).assign(0.0f,0.0f,0.0f);
		}

		avg_dist = sum/lkm;
		lkm = 0; sum = 0.0f;

		update();

	}

	/**
	 *	Kaksi kappaletta törmää
	 *	@param	b	Törmäävä Body
	 *	@return
	 */
	public void collide(Body b) {
		//System.out.println("*Crash*");
		Vector   parts1 = b.getPartsNear(this,avg_dist);
		Vector   parts2;
		Particle cpart1,cpart2;

		for (int i=0; i<parts1.size(); i++) {
			cpart1  = (Particle)parts1.get(i);
			parts2 = getPartsNear(cpart1, main.collide_dist);
			for (int j=0; j<parts2.size(); j++) {
				cpart2 = (Particle)parts2.get(j);
				// lähimpien part.;n välille muodostetaan heikko linkki
				// välittämään törmäyksen energian
				cpart1.link2(cpart2);
			}
		}
	}

	/**
	 *	Haetaan kaikki partikkelit paikan loc ympäriltä ja sen akselin
	 *	suuntaisesti, joka on merkitty loc:ssa >= 3*10^38
	 *	@param		loc		Haluttu paikka
	 *	@param		eps		Haluttu ympäristö, so. kuinka kaukaa part.:a valitaa
	 *	@return		Vector	Halutut part.:t
	 */
	public Vector getParticlesNear(TDVector loc, float eps) {
		Vector vtoret = new Vector();
		Particle tmpl;

		if (loc.x >= 3E37f) {
			for (int i=0; i<particles.size(); i++) {
				tmpl = ((Particle)particles.get(i));
				if (Math.abs(tmpl.loc.y - loc.y) < eps && Math.abs(tmpl.loc.z - loc.z) < eps)
					vtoret.add(tmpl);
			}
		}
		else if (loc.y >= 3E37f) {
			for (int i=0; i<particles.size(); i++) {
				tmpl = ((Particle)particles.get(i));
				if (Math.abs(tmpl.loc.x - loc.x) < eps && Math.abs(tmpl.loc.z - loc.z) < eps)
					vtoret.add(tmpl);
			}
		}
		else {
			for (int i=0; i<particles.size(); i++) {
				tmpl = ((Particle)particles.get(i));
				if (Math.abs(tmpl.loc.x - loc.x) < eps && Math.abs(tmpl.loc.y - loc.y) < eps)
					vtoret.add(tmpl);
			}
		}
		return vtoret;
	}

	/**
	 *	Päivitetään Body:n massakeskipiste
	 *	@return
	 */
	public void update() {
		float x,y,z;
		x=y=z=0.0f;
		TDVector loca;

		if (particles.size() == 0) return;

		for (int i=0; i<particles.size(); i++) {
			loca = ((Particle)(particles.get(i))).loc;
			x += loca.x;
			y += loca.y;
			z += loca.z;
		}

		x /= particles.size();
		y /= particles.size();
		z /= particles.size();

		center_of_mass.assign(x,y,z);
		loca = null;
	}

   /**
	*	Palautetaan ne partikkelit (tästä) Bodysta, jotka ovat lähellä b:tä
	*	@param	b			Toinen Body
	*	@param	max_dist	Maksimietäisyys
	*	@return	Vector		Halutut part.:t
	*/
	Vector getPartsNear(Body b, float max_dist){
		Vector vtoret=new Vector();
		Particle ourcpart;
		for(int i=0;i<particles.size();i++){
			ourcpart=getParticle(i);
			getone:
			for(int j=0;j<b.particles.size();j++){
				if(TDVector.Distance(ourcpart.loc,b.getParticle(j).loc)<max_dist){
					vtoret.add(ourcpart);
					break getone;
				}
			}
		}
		return vtoret;
	}

   /**
	*	Palautetaan ne partikkelit (tästä) Bodysta, jotka ovat lähellä p:tä
	*	@param	p			Partikkeli
	*	@param	max_dist	Maksimietäisyys
	*	@return	Vector		Halutut part.:t
	*/
	Vector getPartsNear(Particle p, float max_dist){
		Vector vtoret=new Vector();
		for(int i=0;i<particles.size();i++){
			if(TDVector.Distance(getParticle(i).loc,p.loc)<max_dist){
				vtoret.add(getParticle(i));
			}
		}
		return vtoret;
	}

   /**
	*	Yhdistetään tämä Body ja b
	*	@param	b	Toinen Body
	*/
	void merge(Body b){
		try{
			Vector this_near=new Vector();/*Points in this body that are close to the other*/
			Vector they_near=new Vector();/*Points in their body that are close to this*/
			Particle cpa;
			Particle cpb;


			/*get this_near and they_near*/
			for(int i=0;i<particles.size();i++){
				cpa=get(i);
				for(int j=0;j<b.particles.size();j++){
					cpb=b.get(j);
					cpb.body=this;/*We can take care of this little thing here*/
					if(cpa.loc.DistanceTo(cpb.loc)<=avg_dist){
						this_near.add(cpa);
						if(!they_near.contains(cpb)){
						they_near.add(cpb);}
					}
				}
			}
			if(this_near.size()==0||they_near.size()==0){main.msg("Merge: not close enough");return;}

			/*create a link from a this_near point to the closest they_near point */
			/*Then create links the same they_near point from a this_near point that is close to the current this_near point*/
			float min_dist=1000.0f;
			Particle min_dist_part=null;
			float curr_dist=0.0f;
			for(int i=0;i<this_near.size();i++){
				cpa=(Particle)this_near.get(i);
				min_dist=1000.0f;
				/*find closest they_near point*/
				for(int j=0;j<they_near.size();j++){
					curr_dist=cpa.loc.DistanceTo(((Particle)they_near.get(j)).loc);
					if(curr_dist<min_dist){min_dist=curr_dist;min_dist_part=(Particle)they_near.get(j);}
				}
				/*OK, min_dist_part should now be the closest particle.*/
				/*Get this_near points that are linked and close to cpa (cpa is the current this_near)*/
				/*and link them to min_dist_part*/
				/*but first link this to the nearest:*/
				cpa.link(min_dist_part);
				if (min_dist_part == null) System.out.println("mdp == null");
				for(int j=0;j<cpa.links.size();j++){
					cpb=(Particle)cpa.getLink(j).getParticle(cpa);
					curr_dist=cpa.loc.DistanceTo(cpb.loc);
					if(curr_dist<=1.1*avg_dist){
						min_dist_part.link(cpb);
					}
				}
			}
			particles.addAll(b.particles);

			findSurfface();
			main.remove(b);


		}catch(Exception e) {main.msg("Merge: "+e);}
	}

   /**
	*	Linkataan tämä Body ja b
	*	@param	b	Toinen Body
	*/
	void link(Body b){
		try{
			if(linked_to.contains(b)){return;}
			Vector this_near=new Vector();/*Points in this body that are close to the other*/
			Vector they_near=new Vector();/*Points in their body that are close to this*/
			Particle cpa;
			Particle cpb;


			/*get this_near and they_near*/
			for(int i=0;i<particles.size();i++){
				cpa=get(i);
				for(int j=0;j<b.particles.size();j++){
					cpb=b.get(j);
					if(cpa.loc.DistanceTo(cpb.loc)<=avg_dist){
						this_near.add(cpa);
						if(!they_near.contains(cpb)){
						they_near.add(cpb);}
					}
				}
			}
			if(this_near.size()==0||they_near.size()==0){main.msg("Merge: not close enough");return;}

			/*create a link from a this_near point to the closest they_near point */
			/*Then create links the same they_near point from a this_near point that is close to the current this_near point*/
			float min_dist=1000.0f;
			Particle min_dist_part=null;
			float curr_dist=0.0f;
			for(int i=0;i<this_near.size();i++){
				cpa=(Particle)this_near.get(i);
				min_dist=1000.0f;
				/*find closest they_near point*/
				for(int j=0;j<they_near.size();j++){
					curr_dist=cpa.loc.DistanceTo(((Particle)they_near.get(j)).loc);
					if(curr_dist<min_dist){min_dist=curr_dist;min_dist_part=(Particle)they_near.get(j);}
				}
				/*OK, min_dist_part should now be the closest particle.*/
				/*Get this_near points that are linked and close to cpa (cpa is the current this_near)*/
				/*and link them to min_dist_part*/
				/*but first link this to the nearest:*/
				cpa.link(min_dist_part);
				if (min_dist_part == null) System.out.println("mdp == null");
				for(int j=0;j<cpa.links.size();j++){
					cpb=(Particle)cpa.getLink(j).getParticle(cpa);
					curr_dist=cpa.loc.DistanceTo(cpb.loc);
					if(curr_dist<=1.1*avg_dist){
						min_dist_part.link(cpb);
					}
				}
			}
			this.linked_to.add(b);
			b.linked_to.add(this);
		}catch(Exception e) {main.msg("Merge: "+e);}
	}


	/*-----------------------*/

   /**
	*	Poistetaan null linkit
	*	@return
	*/
	void removeNullLinks(){
		Vector v=new Vector();
		for(int i=0;i<particles.size();i++){
			v=getParticle(i).getLinks();
			for(int j=0;j<v.size();j++){
				if(((Link)v.get(j)).p1==null||((Link)v.get(j)).p2==null){
					getParticle(i).removeLink((Link)v.get(j));
				}
			}
		}
	}/*----------------------*/



   /**
	*	Etsitään Bodyn pinnalla olevat part.:t
	*	@return
	*/
	void findSurfface(){
		int avg_links=0;
		for(int i=0;i<particles.size();i++){
			avg_links+=get(i).links.size();
		}
		avg_links /= particles.size();
		for(int i=0;i<particles.size();i++){
			if(get(i).links.size()<avg_links+4){
				surfface.add(get(i));
			}
		}
		triangulate();
	}


	/**
	 *	Kolmioidaan ulkopinta
	 *	@return
	 */
	public void triangulate() {
		Particle  part1,part2,part3,partm;
		Link	  link1,link2;
		Vector	  links1,links2;
		Tri  tri;
		float	  dist;
		float	  min_dist;
		int 	  index;
		if(particles.size()==0){return;}
		for (int i=0; i<surfface.size(); i++) {
			partm = part1 = (Particle)surfface.get(i);
			links1 	      = (Vector)(part1.links).clone();

			index = 0;
			while (index < links1.size()-1) {
				link1  = (Link)links1.get(index++); 	// linkki a--b
				part2  = link1.getParticle(part1);  	// piste  b
				links2 = part2.links;					// b:n linkit

				dist     = 0.0f;
				min_dist = 3E37f;
				label_a:
				for (int j=0; j<links2.size(); j++) {
					link2 = (Link)links2.get(j);		// linkki b--c
					part3 = link2.getParticle(part2);	// piste c
					if ((dist = TDVector.Distance(part1.loc,part3.loc)) < min_dist && !part1.equals(part3)) {
						min_dist = dist;
						partm    = part3;
						if (surfface.contains(part2)&&surfface.contains(partm)) {
							tri = new Tri(this,part1.loc,part2.loc,partm.loc);
							tris.add(tri);
							//break label_a;
						}
					}
				}

			}
		}
	}



	/**
	 *	Etsitään suurin etäisyys massakeskipisteestä
	 *	@return
	 */
	void findMaxDist(){
		update();
		float tmp=0;
		max_dist=0;
		Particle cpart;
		for(int i=0;i<particles.size();i++){
			cpart=getParticle(i);
			if ((tmp = TDVector.Distance(cpart.loc,center_of_mass)) > max_dist)
			max_dist = tmp;
		}
	}

	/**
	 *	Suoritetaan serialisoinnin jälkeiset alustukset
	 *	@param m	Viite Main:n
	 *	@return
	 */
	void initialize(Main m) {
		main = m;
		tris = new Vector();
		surfface = new Vector();
		findSurfface();
		for (int i=0; i<particles.size(); i++) {
			getParticle(i).body = this;
		}
	}
   /**
	*	Tarkastaa, onko kaksi partikkelia samassa linkitetyssä joukossa. Jos ei ole, on syytä tehdä uusi kapple kantamaan erilliset joukot.
	* 	@param	a	Toinen partikkeli
	*	@param	b	Toinen partikkeli
	*	@return	boolean Haluttu tieto
	*/
	boolean inSameBody(Particle a, Particle b){
		Stack a_front=new Stack();/*Particle*/
		Stack b_front=new Stack();/*Particle*/
		Stack a_done=new Stack();/*Particle*/
		Stack b_done=new Stack();/*Particle*/
		Stack a_new=new Stack();/*Particle*/
		Stack b_new=new Stack();/*Particle*/

		Particle a_curr,b_curr;

		a_front.addAll(a.getParticles());
		b_front.addAll(b.getParticles());

		while(a_front.size()>0&&b_front.size()>0){
			/*Check if the current fronts collide*/
			for(int i=0;i<a_front.size();i++){
				a_curr=(Particle)a_front.get(i);

				for(int j=0;j<b_front.size();j++){
					b_curr=(Particle)b_front.get(j);
					if(a_curr.equals(b_curr)){
						return true;
					}
				}
				a_new.addAll(a_curr.getParticles());
				a_done.add(a_curr);
			}
			for(int i=0;i<b_front.size();i++){
				b_curr=(Particle)b_front.get(i);
				b_new.addAll(b_curr.getParticles());
				b_done.add(b_curr);
			}
			a_front.setSize(0);
			b_front.setSize(0);
			/*Lisää rintamapinoihin a_new:stä ja b_new:stä kaikki paitsi kaksoiskappaleet ja tarkastetut*/
			for(int i=0;i<a_new.size();i++){
				a_curr=(Particle)a_new.pop();
				if(!a_done.contains(a_curr)&&!a_front.contains(a_curr)){a_front.add(a_curr);}
			}
			for(int i=0;i<b_new.size();i++){
				b_curr=(Particle)b_new.pop();
				if(!b_done.contains(b_curr)&&!b_front.contains(b_curr)){b_front.add(b_curr);}
			}
		}
		return false;

	}
	/**
	 *	Palauttaa uuden Bodyn, jossa p ja kaikki siihen liittyvät part:t ovat
	 *	@param	p	Partikkeli, josta kappaleen rakentaminen alkaa
	 *	@param	m	Viite Main:n
	 *	@return	Body	Uusi Body
	 */
	static Body getAdjacent(Particle p,Main m){
		Body b=new Body(m);
		Particle c_new;
		Particle n_curr;
		Stack front=new Stack();
		Stack next_front=new Stack();
		Stack final_pts=new Stack();

		front.addAll(p.getParticles());
		final_pts.add(p);
		while(front.size()>0){
			c_new=(Particle)front.pop();
			if(!final_pts.contains(c_new)){final_pts.add(c_new);}
			for(int i=0;i<c_new.getParticles().size();i++){
				n_curr=(Particle)c_new.getParticles().elementAt(i);
				if(!next_front.contains(n_curr)){next_front.add(c_new.getParticles());}
			}
		}
		return b;
	}
}
