using System;
using System.Collections.Generic;
using System.Data;
using System.Data.Entity;
using System.Linq;
using System.Net;
using System.Web;
using System.Web.Mvc;
using Projet_App_ACHAT.Models;

namespace Projet_App_ACHAT.Controllers
{
    public class CommandesController : Controller
    {
        private Model1Container db = new Model1Container();

        // GET: Commandes
        public ActionResult Index()
        {
            var commandeSet = db.CommandeSet.Include(c => c.Client);
            return View(commandeSet.ToList());
        }

        // GET: Commandes/Details/5
        public ActionResult Details(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }
            Commande commande = db.CommandeSet.Find(id);
            if (commande == null)
            {
                return HttpNotFound();
            }
            return View(commande);
        }

        // GET: Commandes/Create
        public ActionResult Create()
        {
            ViewBag.Client_numcli = new SelectList(db.ClientSet, "numcli", "ville");
            return View();
        }

        // POST: Commandes/Create
        // Afin de déjouer les attaques par survalidation, activez les propriétés spécifiques auxquelles vous voulez établir une liaison. Pour 
        // plus de détails, consultez https://go.microsoft.com/fwlink/?LinkId=317598.
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Create([Bind(Include = "numcom,datecom,Client_numcli")] Commande commande)
        {
            if (ModelState.IsValid)
            {
                db.CommandeSet.Add(commande);
                db.SaveChanges();
                return RedirectToAction("Index");
            }

            ViewBag.Client_numcli = new SelectList(db.ClientSet, "numcli", "ville", commande.Client_numcli);
            return View(commande);
        }

        // GET: Commandes/Edit/5
        public ActionResult Edit(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }
            Commande commande = db.CommandeSet.Find(id);
            if (commande == null)
            {
                return HttpNotFound();
            }
            ViewBag.Client_numcli = new SelectList(db.ClientSet, "numcli", "ville", commande.Client_numcli);
            return View(commande);
        }

        // POST: Commandes/Edit/5
        // Afin de déjouer les attaques par survalidation, activez les propriétés spécifiques auxquelles vous voulez établir une liaison. Pour 
        // plus de détails, consultez https://go.microsoft.com/fwlink/?LinkId=317598.
        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult Edit([Bind(Include = "numcom,datecom,Client_numcli")] Commande commande)
        {
            if (ModelState.IsValid)
            {
                db.Entry(commande).State = EntityState.Modified;
                db.SaveChanges();
                return RedirectToAction("Index");
            }
            ViewBag.Client_numcli = new SelectList(db.ClientSet, "numcli", "ville", commande.Client_numcli);
            return View(commande);
        }

        // GET: Commandes/Delete/5
        public ActionResult Delete(int? id)
        {
            if (id == null)
            {
                return new HttpStatusCodeResult(HttpStatusCode.BadRequest);
            }
            Commande commande = db.CommandeSet.Find(id);
            if (commande == null)
            {
                return HttpNotFound();
            }
            return View(commande);
        }

        // POST: Commandes/Delete/5
        [HttpPost, ActionName("Delete")]
        [ValidateAntiForgeryToken]
        public ActionResult DeleteConfirmed(int id)
        {
            Commande commande = db.CommandeSet.Find(id);
            db.CommandeSet.Remove(commande);
            db.SaveChanges();
            return RedirectToAction("Index");
        }

        protected override void Dispose(bool disposing)
        {
            if (disposing)
            {
                db.Dispose();
            }
            base.Dispose(disposing);
        }
    }
}
