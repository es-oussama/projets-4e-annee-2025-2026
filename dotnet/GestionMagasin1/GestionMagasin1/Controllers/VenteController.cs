using System.Web.Mvc;
using GestionMagasin1.DAL;
using GestionMagasin1.Models;
using Rotativa;
using System.Collections.Generic;

namespace GestionMagasin1.Controllers
{
    [Authorize]
    public class VentesController : Controller
    {
        // =========================
        // CREATE (GET)
        // =========================
        public ActionResult Create()
        {
            ProduitDAL pDal = new ProduitDAL();
            ViewBag.Produits = pDal.GetAll();
            return View();
        }

        // =========================
        // CREATE (POST)
        // =========================
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(int produitId, int quantite)
        {
            ProduitDAL pDal = new ProduitDAL();
            VenteDAL vDal = new VenteDAL();

            var produit = pDal.GetById(produitId);

            if (produit == null || quantite <= 0 || produit.QuantiteStock < quantite)
            {
                ViewBag.Produits = pDal.GetAll();
                ViewBag.Error = "Stock insuffisant ou données invalides.";
                return View();
            }

            // 1️⃣ Créer vente
            decimal total = produit.Prix * quantite;
            int idVente = vDal.CreateVente(total);

            // 2️⃣ Ajouter ligne vente
            vDal.AddLigneVente(idVente, new LigneVente
            {
                IdProduit = produitId,
                Quantite = quantite,
                PrixUnitaire = produit.Prix
            });

            // 3️⃣ Mettre à jour stock
            produit.QuantiteStock -= quantite;
            pDal.Update(produit);

            // 4️⃣ Rediriger vers facture
            return RedirectToAction("Details", new { id = idVente });
        }

        // =========================
        // DETAILS (FACTURE)
        // =========================
        public ActionResult Details(int id)
        {
            FactureDAL dal = new FactureDAL();
            var facture = dal.GetFacture(id);

            if (facture == null)
                return HttpNotFound();

            return View(facture);
        }

        // =========================
        // ALIAS /Ventes/Facture/{id}
        // =========================
        public ActionResult Facture(int id)
        {
            return RedirectToAction("Details", new { id });
        }

        // =========================
        // PDF FACTURE (MINIMAL + QR)
        // =========================
        public ActionResult Pdf(int id)
        {
            FactureDAL dal = new FactureDAL();
            var facture = dal.GetFacture(id);

            if (facture == null)
                return HttpNotFound();

            return new ViewAsPdf("Pdf", facture)
            {
                FileName = $"Facture_{id}.pdf",
                PageSize = Rotativa.Options.Size.A4,
                PageOrientation = Rotativa.Options.Orientation.Portrait,
                CustomSwitches = "--disable-smart-shrinking"
            };
        }
    }
}
