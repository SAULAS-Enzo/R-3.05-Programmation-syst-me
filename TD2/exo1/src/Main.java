public class Main{
    public static void main(String args[]){
        O o = new O();
        
        T1 t1 = new T1(o);
        T2 t2 = new T2(o);

        t1.start();
        t2.start();
    }
}