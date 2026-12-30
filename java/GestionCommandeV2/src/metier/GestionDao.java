package metier;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import dao.Client;
import dao.Commande;
import dao.LigneCommande;
import dao.Produit;
import exception.ObjetNomRetrouver;
import exception.PrixNegativeEXecption;
import exception.QuantiteStockNegatifExeption;

public class GestionDao <T> implements IGestionDao<T>{
	private Set<T> collection;
	private String classNom;
	public GestionDao(Class<T> classN) {
		collection =new HashSet<T>();
		classNom = classN.getSimpleName();	
		}

	public void ajouter(T obj) throws QuantiteStockNegatifExeption ,PrixNegativeEXecption{
		if (obj != null ) {

			if (obj instanceof Produit) {
				if(((Produit)obj).getQteStock()<=0)
					throw new QuantiteStockNegatifExeption("la quantitede stock ne pas etre negatifeou null");
				if(((Produit)obj).getPrixUnitaire()<=0)
					throw new PrixNegativeEXecption("Le prix ne peut pas etre neg ou null");
				Produit p = (Produit) rechercher(((Produit)obj).getId());
				if(p!=null) {
					p.setQteStock((((Produit)obj).getQteStock()+p.getQteStock()));
					return;
				}
				collection.add(obj);
			}
		}
		@Override
		public T rechercher(int id) {
			Iterator<T> i = collection .iterator();
			while(i.hasNext()) {
				T obj= i.next();
				if((obj instanceof Produit )&&(((Produit)obj).getId()==id))
					return obj;
				if((obj instanceof Commande )&&(((Commande)obj).getId()==id))
					return obj;
				if((obj instanceof LigneCommande )&&(((LigneCommande)obj).getId()==id))
					return obj;
				if((obj instanceof Client )&&(((Client)obj).getId()==id))
					return obj;
			}

			return null;

		}
		@Override
		public void supprimer(int id) {
		T = obj.rechercher(id);
		if(!=null) 
			collection.remove(obj);
		else 
			throw new ObjetNomRetrouver("Aucun" + classNom+"n est pas trouver")
			 
		

		}

		@Override
		public Set<T> lister() {
		    return collection;
		}

	}
