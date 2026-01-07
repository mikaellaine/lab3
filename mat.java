/**
*@author Mikael Laine
*/
public class mat{
 public static boolean within(int n, int a , int b){
  if(n<a){return false;}
  if(n>b){return false;}
  return true;
 }
 /**
 * jaa turvallisesti (ilman div by zero -virheitä)
 *
 * @param osoittaja
 * @param nimittäjä
 * @return osamäärä
 */
 public static int div(int a, int b){return (int)(div(((double)a),((double)b)));}
 /**
 * jaa turvallisesti (ilman div by zero -virheitä)
 *
 * @param osoittaja
 * @param nimittäjä
 * @return osamäärä
 */
 public static float div(float a, float b){return (float)div((double)a,(double)b);}
 /**
 * jaa turvallisesti (ilman div by zero -virheitä)
 *
 * @param osoittaja
 * @param nimittäjä
 * @return osamäärä
 */
 public static double div(double a, double b){
  b=unzero(b);
  return a/b;
 }
 /**
 * "epänollaa", eli muuta luku muuksi, kuin nollaksi.
 * Muutosta ei tehdä, jos luku ei ole nolla.
 *
 * @param luku, jonka pelätään olevan nolla
 * @return luku, joka ei ole nolla
 */
 public static float unzero(float a){return (float)unzero((float)a);}
 /**
 * "epänollaa", eli muuta luku muuksi, kuin nollaksi.
 * Muutosta ei tehdä, jos luku ei ole nolla.
 *
 * @param luku, jonka pelätään olevan nolla
 * @return luku, joka ei ole nolla
 */
 public static double unzero(double a){
  if(a==0.0){return 0.0001;}return a;
 }
 /**
 * etumerkki
 * @param luku
 * @return etumerkki
 */
 public static int sign(float f){
  return(f<0?-1:1);
 }
}