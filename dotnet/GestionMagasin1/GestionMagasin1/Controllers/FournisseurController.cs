using System.Web.Mvc;
using GestionMagasin1.DAL;
using GestionMagasin1.Models;

namespace GestionMagasin1.Controllers
{
    [Authorize]
    public class FournisseursController : Controller
    {
        private readonly FournisseurDAL dal = new FournisseurDAL();

        public ActionResult Index() => View(dal.GetAll());

        public ActionResult Create() => View();

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create(Fournisseur f)
        {
            dal.Add(f);
            return RedirectToAction("Index");
        }

        public ActionResult Edit(int id)
        {
            var f = dal.GetById(id);
            if (f == null) return HttpNotFound();
            return View(f);
        }

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Edit(Fournisseur f)
        {
            dal.Update(f);
            return RedirectToAction("Index");
        }

        public ActionResult Delete(int id)
        {
            var f = dal.GetById(id);
            if (f == null) return HttpNotFound();
            return View(f);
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
