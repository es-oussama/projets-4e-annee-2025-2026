using Microsoft.AspNet.Identity;
using Microsoft.AspNet.Identity.EntityFramework;
using GestionMagasin1.Models;

namespace GestionMagasin1.App_Start
{
    public static class IdentitySeed
    {
        public static void Seed()
        {
            using (var context = new ApplicationDbContext())
            {
                // Role manager
                var roleManager = new RoleManager<IdentityRole>(
                    new RoleStore<IdentityRole>(context));

                // User manager
                var userManager = new UserManager<ApplicationUser>(
                    new UserStore<ApplicationUser>(context));

                // 1) Ensure roles exist
                if (!roleManager.RoleExists("Admin"))
                    roleManager.Create(new IdentityRole("Admin"));

                if (!roleManager.RoleExists("Employe"))
                    roleManager.Create(new IdentityRole("Employe"));

                // 2) Ensure admin user exists
                string adminUser = "admin";
                string adminPass = "Admin@12345"; // change after first login

                var existing = userManager.FindByName(adminUser);
                if (existing == null)
                {
                    var user = new ApplicationUser { UserName = adminUser };
                    var result = userManager.Create(user, adminPass);

                    if (result.Succeeded)
                    {
                        userManager.AddToRole(user.Id, "Admin");
                    }
                }
                else
                {
                    // Ensure existing admin is in Admin role
                    if (!userManager.IsInRole(existing.Id, "Admin"))
                        userManager.AddToRole(existing.Id, "Admin");
                }
            }
        }
    }
}
