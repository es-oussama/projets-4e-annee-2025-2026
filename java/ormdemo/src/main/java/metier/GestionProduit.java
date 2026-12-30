package metier;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;
import javax.persistence.Query;

import dao.Produit;
import exception.ProductNotFoundException;
//import exception.ProductNotFoundException;

public class GestionProduit  implements IGestionProduit{
	private EntityManager em ;
	public GestionProduit() {
		EntityManagerFactory emf= Persistence.createEntityManagerFactory("UP_Prod");
		em = emf.createEntityManager();
	}
	@Override
	public void ajouterProduit(Produit p) {
		EntityTransaction tr = em.getTransaction();		
		try {
			tr.begin();
			em.persist(p);
			tr.commit();

		}catch(Exception e) {
			tr.rollback();
			e.printStackTrace();
		}
	}

	@Override
	public Produit rechercherProduit(int id) throws ProductNotFoundException{
		Produit p = em.find(Produit.class, id);
		if(p== null)
			throw new ProductNotFoundException("Produit introuvable!")
		return null;
	}

	@Override
	public void supprimerProduit(int id) {
		
		
		EntityTransaction tr = em.getTransaction();		
		try {
			tr.begin();
			Produit p = rechercherProduit(id);
			em.remove(p);
			tr.commit();

		}catch(Exception e) {
			tr.rollback();
			e.printStackTrace();
		}
		
		
		
		
	}

	@Override
	public void modifierProduit(Produit id) {
		EntityTransaction tr = em.getTransaction();		
		try {
			tr.begin();
			em.merge(p);
			tr.commit();

		}catch(Exception e) {
			tr.rollback();
			e.printStackTrace();
		}
		
		
		
		
		
		
	}

	@Override
	public List<Produit> listerProduits() {
		Query requette = em.createQuery("SELECT P FROM produit P"); 
		return requette.getResultList();
	}

}
