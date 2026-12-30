using System.Collections.Generic;
using System.Web.Mvc;
using GestionMagasin1.DAL;
using GestionMagasin1.Models;
using Rotativa;

namespace GestionMagasin1.Controllers
{
    [Authorize]
    public class RetoursController : Controller
    {
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(int idVente)
        {
            VenteDAL vDal = new VenteDAL();
            var lignesVente = vDal.GetLignesVente(idVente);

            List<LigneRetour> lignesRetour = new List<LigneRetour>();
            foreach (var l in lignesVente)
            {
                lignesRetour.Add(new LigneRetour
                {
                    IdProduit = l.IdProduit,
                    Quantite = l.Quantite,
                    PrixUnitaire = l.PrixUnitaire
                });
            }

            RetourDAL rDal = new RetourDAL();
            int idRetour = rDal.CreateRetour(idVente, lignesRetour);

            return RedirectToAction("Details", new { id = idRetour });
        }

        public ActionResult Details(int id)
        {
            RetourDAL dal = new RetourDAL();
            var retour = dal.GetRetour(id);
            return View(retour);
        }

        public ActionResult Pdf(int id)
        {
            RetourDAL dal = new RetourDAL();
            var retour = dal.GetRetour(id);

            return new ViewAsPdf("Details", retour)
            {
                FileName = $"Remboursement_{id}.pdf"
            };
        }
    }
}
