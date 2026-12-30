public class TestEntreprise {
    public static void main(String[] args) {
        Employe e1 = new Employe("Ali", 101, 2.0);
        Employe e2 = new Employe("Hassan", 102, 1.8);

        Commercial c1 = new Commercial("Sara", 201, 2.5, 0.05);
        c1.setVentes(20000);

        Commercial c2 = new Commercial("Nadia", 202, 2.0, 0.04);
        c2.setVentes(15000);

        Personnel p = new Personnel();
        p.ajouter(e1);
        p.ajouter(e2);
        p.ajouter(c1);
        p.ajouter(c2);

        System.out.println(p);
        System.out.println("Salaire total du personnel : " + p.salaireTotal());
    }
}
/*
 
 * Objets de packageA

Class1A objet1A = new Class1A();

Ligne 21 : objet1A.methPublique(); ✅ correct (public)

Ligne 22 : objet1A.methPrivate(); ❌ incorrect (private, accessible uniquement dans Class1A)

Ligne 23 : objet1A.methProtected(); ❌ incorrect (protected accessible uniquement dans le même package ou sous-classes, ici main est dans packageB)

Ligne 24 : objet1A.methRienDuTout(); ❌ incorrect (package-private, main est dans packageB)

Class2A objet2A = new Class2A();

Ligne 25 : objet2A.methPublique(); ✅ correct

Ligne 26 : objet2A.methPrivate(); ❌ incorrect (private)

Ligne 27 : objet2A.methProtected(); ❌ incorrect (protected depuis un autre package sans héritage)

Ligne 28 : objet2A.methRienDuTout(); ❌ incorrect (package-private)

Objets de packageB

Class1B objet1B = new Class1B(); (Class1B hérite de Class1A)

Ligne 29 : objet1B.methPublique(); ✅ correct (public)

Ligne 30 : objet1B.methPrivate(); ❌ incorrect (private de Class1B inaccessible même dans main)

Ligne 31 : objet1B.methProtected(); ❌ incorrect (main n’est pas dans une sous-classe, même si Class1B est sous-classe de Class1A, main est statique et non héritée)

Ligne 32 : objet1B.methRienDuTout(); ❌ incorrect (package-private dans packageB accessible, ici main est dans Class1B donc ✅ correct) → ligne 32 est correcte

Class2B objet2B = new Class2B();

Ligne 33 : objet2B.methPublique(); ✅ correct

Ligne 34 : objet2B.methPrivate(); ❌ incorrect (private)

Ligne 35 : objet2B.methProtected(); ❌ incorrect (protected accessible uniquement aux sous-classes, main n’est pas une sous-classe)

Ligne 36 : objet2B.methRienDuTout(); ✅ correct (package-private dans le même package)*/
 