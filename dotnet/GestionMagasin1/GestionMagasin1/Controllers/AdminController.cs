using System.Linq;
using System.Web.Mvc;
using Microsoft.AspNet.Identity;
using Microsoft.AspNet.Identity.EntityFramework;
using GestionMagasin1.Models;

namespace GestionMagasin1.Controllers
{
    [Authorize(Roles = "Admin")]
    public class AdminController : Controller
    {
        private readonly ApplicationDbContext db = new ApplicationDbContext();

        public ActionResult Users()
        {
            var userManager = new UserManager<ApplicationUser>(new UserStore<ApplicationUser>(db));

            var vm = db.Users.ToList().Select(u => new AdminUserVM
            {
                Id = u.Id,
                UserName = u.UserName,
                Roles = userManager.GetRoles(u.Id).ToList()
            }).ToList();

            return View(vm);
        }

        public ActionResult CreateUser()
        {
            ViewBag.Roles = db.Roles.ToList();
            return View();
        }

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult CreateUser(string username, string password, string role)
        {
            var userManager = new UserManager<ApplicationUser>(new UserStore<ApplicationUser>(db));

            var user = new ApplicationUser { UserName = username };
            var result = userManager.Create(user, password);

            if (result.Succeeded)
            {
                if (!string.IsNullOrWhiteSpace(role))
                    userManager.AddToRole(user.Id, role);

                return RedirectToAction("Users");
            }

            ViewBag.Error = result.Errors.First();
            ViewBag.Roles = db.Roles.ToList();
            return View();
        }

        public ActionResult EditUser(string id)
        {
            var userManager = new UserManager<ApplicationUser>(new UserStore<ApplicationUser>(db));
            var user = db.Users.Find(id);
            if (user == null) return HttpNotFound();

            ViewBag.Roles = db.Roles.ToList();
            ViewBag.CurrentRoles = userManager.GetRoles(id).ToList();
            return View(user);
        }

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult EditUser(string id, string role)
        {
            var userManager = new UserManager<ApplicationUser>(new UserStore<ApplicationUser>(db));
            var user = db.Users.Find(id);
            if (user == null) return HttpNotFound();

            // remove all roles then add selected role
            var current = userManager.GetRoles(id).ToList();
            foreach (var r in current) userManager.RemoveFromRole(id, r);
            if (!string.IsNullOrWhiteSpace(role)) userManager.AddToRole(id, role);

            return RedirectToAction("Users");
        }

        public ActionResult DeleteUser(string id)
        {
            var user = db.Users.Find(id);
            if (user == null) return HttpNotFound();
            return View(user);
        }

        [HttpPost]
        [ValidateAntiForgeryToken]
        public ActionResult DeleteUserConfirmed(string id)
        {
            var user = db.Users.Find(id);
            if (user == null) return HttpNotFound();

            db.Users.Remove(user);
            db.SaveChanges();
            return RedirectToAction("Users");
        }
    }
}
