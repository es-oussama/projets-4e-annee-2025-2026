using System.Web.Mvc;
using GestionMagasin1.DAL;
using GestionMagasin1.Models;
using Rotativa;

namespace GestionMagasin1.Controllers
{
    [Authorize]
    public class AchatsController : Controller
    {
        // =========================
        // CREATE (GET)
        // =========================
        public ActionResult Create()
        {
            ProduitDAL pDal = new ProduitDAL();
            FournisseurDAL fDal = new FournisseurDAL();

            ViewBag.Produits = pDal.GetAll();
            ViewBag.Fournisseurs = fDal.GetAll();

            return View();
        }

        // =========================
        // CREATE (POST)
        // =========================
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(int produitId, int fournisseurId, int quantite, decimal prixAchat)
        {
            AchatDAL aDal = new AchatDAL();

            // Crée l'achat + met à jour le stock
            aDal.CreateAchat(produitId, fournisseurId, quantite, prixAchat);

            // 🔑 IMPORTANT :
            // On redirige vers la facture d'achat
            // (dernier achat créé)
            int idAchat = aDal.GetLastAchatId();

            return RedirectToAction("Details", new { id = idAchat });
        }

        // =========================
        // DETAILS (FACTURE ACHAT)
        // =========================
        public ActionResult Details(int id)
        {
            var dal = new AchatDAL();
            var achat = dal.GetAchat(id);
            if (achat == null) return HttpNotFound();
            return View(achat);
        }

        // =========================
        // PDF (MINIMALISTE)
        // =========================
        public ActionResult Pdf(int id)
        {
            var dal = new AchatDAL();
            var achat = dal.GetAchat(id);
            if (achat == null) return HttpNotFound();

            return new ViewAsPdf("Pdf", achat)
            {
                FileName = $"Achat_{id}.pdf",
                PageSize = Rotativa.Options.Size.A4,
                PageOrientation = Rotativa.Options.Orientation.Portrait,
                CustomSwitches = "--disable-smart-shrinking"
            };
        }
    }
}
