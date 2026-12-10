// Thread 1 : partage une référence vers l'objet O et appelle sa méthode synchronisée m1(1)
class T1 extends Thread{
    O o;
    public T1(O o){
        this.o= o;
    }
    @Override
    public void run(){
        o.m1(1);
    }
}