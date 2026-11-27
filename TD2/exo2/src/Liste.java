import java.util.List;
import java.util.ArrayList;
class Liste{

    List<Integer> liste;

    public void Liste(){
        liste = new ArrayList<Integer>();
    }

    public synchronized int get(int index){
        return liste.get(index);
    }

    public synchronized void incrémente(int index){
        int valeur = liste.get(index);
        valeur = valeur +1;
        liste.set(index,valeur);
    }
}