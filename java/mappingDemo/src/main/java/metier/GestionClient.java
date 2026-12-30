package metier;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class GestionClient implements IGestionClient{
	private EntityManager em;
	public GestionClient() {
		EntityManagerFactory emf=Persistence.createEntityManagerFactory("UP_Stock");
		em =emf.createEntityManager();
	}

}
