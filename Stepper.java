/**
*Säie, joka kutsuu main.step() -metodia kerran toisensa jälkeen
*@author Mikael Laine
*/
class Stepper extends Thread{
 Main main;
 /**
 *Konstruktori
 *@param pääohjelma
 */
 Stepper(Main main){
  super();
  this.main=main;
  this.setPriority(Thread.MIN_PRIORITY);
  start();
 }
 /**
 *run
 */
 public void run(){
  while(true){
   try{Thread.currentThread().sleep(1000);}catch(Exception e){main.msg(e.toString());}
   while(main.running){
    main.step();
   }
  }
 }
}