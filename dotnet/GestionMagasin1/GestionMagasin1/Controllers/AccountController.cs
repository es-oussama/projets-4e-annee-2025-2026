using GestionMagasin1.Models;
using Microsoft.AspNet.Identity;
using Microsoft.AspNet.Identity.EntityFramework;
using Microsoft.Owin.Security;
using System.Threading.Tasks;
using System.Web;
using System.Web.Mvc;

namespace GestionMagasin1.Controllers
{
    public class AccountController : Controller
    {
        ApplicationDbContext context = new ApplicationDbContext();

        private IAuthenticationManager Auth =>
            HttpContext.GetOwinContext().Authentication;

        [AllowAnonymous]
        public ActionResult Login()
        {
            return View();
        }

        [HttpPost]
        [AllowAnonymous]
        [ValidateAntiForgeryToken]
        public async Task<ActionResult> Login(string username, string password)
        {
            var userManager = new UserManager<ApplicationUser>(
                new UserStore<ApplicationUser>(context));

            var user = await userManager.FindAsync(username, password);

            if (user != null)
            {
                var identity = await userManager.CreateIdentityAsync(
                    user, "ApplicationCookie");

                Auth.SignIn(identity);
                return RedirectToAction("Index", "Home");
            }

            ViewBag.Error = "Login invalide";
            return View();
        }

        public ActionResult Logout()
        {
            Auth.SignOut("ApplicationCookie");
            return RedirectToAction("Login");
        }
    }
}
