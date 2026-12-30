using System.Web.Mvc;
using GestionMagasin1.DAL;
using GestionMagasin1.Models;

namespace GestionMagasin1.Controllers
{
    [Authorize]
    public class DashboardController : Controller
    {
        public ActionResult Index()
        {
            var dal = new DashboardDAL();

            dal.GetSeries7J(out var labels, out var ventes, out var achats);

            var vm = new DashboardViewModel
            {
                TotalVentes30J = dal.GetTotalVentes30J(),
                TotalAchats30J = dal.GetTotalAchats30J(),
                ProduitsStockFaible = dal.GetStockFaibleCount(),
                NbFournisseurs = dal.GetNbFournisseurs(),
                DernieresVentes = dal.GetDernieresVentes(8),
                DerniersAchats = dal.GetDerniersAchats(8),
                Labels7J = labels,
                Ventes7J = ventes,
                Achats7J = achats
            };

            return View(vm);
        }
    }
}
