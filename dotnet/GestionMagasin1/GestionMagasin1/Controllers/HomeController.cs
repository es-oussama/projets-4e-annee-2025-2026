using System.Web.Mvc;

namespace GestionMagasin1.Controllers
{
    public class HomeController : Controller
    {
        public ActionResult Index()
        {
            if (User?.Identity != null && User.Identity.IsAuthenticated)
            {
                return RedirectToAction("Index", "Dashboard");
            }
            return RedirectToAction("Login", "Account");
        }
    }
}
