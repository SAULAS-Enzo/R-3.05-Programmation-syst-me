public class Main{
    public static void main(String args[]){
        // Une seule instance 'o' partagée entre t1 et t2 => un seul moniteur partagé => pas d'entrelacement !
        // (Si on créait O o1 = new O(); O o2 = new O(); pour t1 et t2, leurs affichages s'entrelaceraient).
        O o = new O();
        
        T1 t1 = new T1(o);
        T2 t2 = new T2(o);

        t1.start();
        t2.start();
    }
}