// Thread 2 : partage la même référence O (ou une autre selon le test) et appelle m1(2) (ou m2(2))
public class T2 extends Thread{
    O o;
    public T2(O o){
        this.o= o;
    }
    
    @Override
    public void run(){
        o.m1(2);
    }
} 