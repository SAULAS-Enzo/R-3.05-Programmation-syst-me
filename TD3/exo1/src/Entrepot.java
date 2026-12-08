import java.util.HashMap;
import java.util.Map;

public class Entrepot {
    
    private Map<String, Donnee> dicoStock; 

    public Entrepot(){
        this.dicoStock = new HashMap<String,Donnee>();
        dicoStock.put("vis", new Donnee());
        dicoStock.put("boullon", new Donnee());
        dicoStock.put("ecrou", new Donnee());
    }

    public void ajout(Donnee data){

    }

    // public Donnee retrait(String objet){
    //     for (Map.Entry<String, Donnee> entry : dicoStock.entrySet()){
    //         if (entry.getKey() == objet){
    //             return entry.getValue();
    //         }
    //     }
    // }

}
