using System.Linq;
using System.Web.Mvc;
using GestionMagasin1.DAL;
using GestionMagasin1.Models;

namespace GestionMagasin1.Controllers
{
    [Authorize]
    public class ProduitsController : Controller
    {
        private readonly ProduitDAL dal = new ProduitDAL();

        public ActionResult Index(string q = "")
        {
            var list = dal.GetAll();

            if (!string.IsNullOrWhiteSpace(q))
            {
                q = q.ToLower();
                list = list.Where(p =>
                    (p.Nom ?? "").ToLower().Contains(q) ||
                    (p.CodeProduit ?? "").ToLower().Contains(q)
                ).ToList();
            }

            ViewBag.Query = q;
            return View(list);
        }

        public ActionResult Create() => View();

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(Produit p)
        {
            if (!ModelState.IsValid) return View(p);
            dal.Add(p);
            return RedirectToAction("Index");
        }

        public ActionResult Edit(int id)
        {
            var p = dal.GetById(id);
            if (p == null) return HttpNotFound();
            return View(p);
        }

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Edit(Produit p)
        {
            if (!ModelState.IsValid) return View(p);
            dal.Update(p);
            return RedirectToAction("Index");
        }

        public ActionResult Delete(int id)
        {
            var p = dal.GetById(id);
            if (p == null) return HttpNotFound();
            return View(p);
        }

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult DeleteConfirmed(int id)
        {
            dal.Delete(id);
            return RedirectToAction("Index");
        }
    }
}
