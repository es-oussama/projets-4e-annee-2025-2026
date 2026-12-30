// Interface
 interface Criant {
    void crier();
}

// Chat qui crie
 class Chat implements Criant {
    public void crier() {
        System.out.println("Miaou !");
    }
}

// Chien qui crie
 class Chien implements Criant {
    public void crier() {
        System.out.println("Woof !");
    }
}

// Lapin qui ne crie pas
 class Lapin {
	public void crier() {}
    // Pas de méthode crier
}
