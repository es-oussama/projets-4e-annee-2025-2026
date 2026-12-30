using App_Voyage.Areas.Identity.Data;
using APP_Voyage.Data;
using APP_Voyage.Models;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);

// Add services to the container.
builder.Services.AddControllersWithViews();

// Contexte pour l’application
builder.Services.AddDbContext<BdAeroportContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("gestionAeroportContextConnection")));

// Contexte Identity
builder.Services.AddDbContext<APP_VoyageContext>(options =>
    options.UseSqlServer(builder.Configuration.GetConnectionString("gestionAeroportContextConnection")));

// Identity avec Userper et rôles
builder.Services.AddIdentity<Userper, IdentityRole>(options =>
{
    options.SignIn.RequireConfirmedAccount = false;

    // Politique mot de passe simple pour les tests (optionnel)
    options.Password.RequireDigit = false;
    options.Password.RequireLowercase = false;
    options.Password.RequireNonAlphanumeric = false;
    options.Password.RequireUppercase = false;
    options.Password.RequiredLength = 6;
})
.AddEntityFrameworkStores<APP_VoyageContext>()
.AddDefaultUI()
.AddDefaultTokenProviders();

builder.Services.AddRazorPages();

var app = builder.Build();

// --- Partie création des rôles et comptes ---
await CreateRolesAndUsersAsync(app.Services);

async Task CreateRolesAndUsersAsync(IServiceProvider services)
{
    using var scope = services.CreateScope();
    var roleManager = scope.ServiceProvider.GetRequiredService<RoleManager<IdentityRole>>();
    var userManager = scope.ServiceProvider.GetRequiredService<UserManager<Userper>>();

    // 1. Création des rôles
    string[] roles = { "ADMIN", "MANAGER", "USER" };
    foreach (var role in roles)
    {
        if (!await roleManager.RoleExistsAsync(role))
        {
            var roleResult = await roleManager.CreateAsync(new IdentityRole(role));
            if (!roleResult.Succeeded)
            {
                foreach (var error in roleResult.Errors)
                    Console.WriteLine($"Erreur création rôle {role} : {error.Description}");
            }
        }
    }

    // 2. Comptes Admin
    var adminEmails = new List<string>
    {
        "admin1@example.com",
        "admin2@example.com",
        "admin3@example.com",
        "admin4@example.com"
    };

    foreach (var email in adminEmails)
    {
        var adminUser = await userManager.FindByEmailAsync(email);
        if (adminUser == null)
        {
            adminUser = new Userper { UserName = email, Email = email, Nom = "Admin" };
            var result = await userManager.CreateAsync(adminUser, "ADMIN@123");

            if (!result.Succeeded)
            {
                foreach (var error in result.Errors)
                    Console.WriteLine($"Erreur création Admin {email} : {error.Description}");
                continue;
            }
        }

        if (!await userManager.IsInRoleAsync(adminUser, "ADMIN"))
        {
            var roleResult = await userManager.AddToRoleAsync(adminUser, "ADMIN");
            if (!roleResult.Succeeded)
            {
                foreach (var error in roleResult.Errors)
                    Console.WriteLine($"Erreur attribution rôle ADMIN pour {email} : {error.Description}");
            }
        }
    }

    // 3. Comptes Manager
    var managerEmails = new List<string>
    {
        "manager1@example.com",
        "manager2@example.com",
        "manager3@example.com",
        "manager4@example.com"
    };

    foreach (var email in managerEmails)
    {
        var managerUser = await userManager.FindByEmailAsync(email);
        if (managerUser == null)
        {
            managerUser = new Userper { UserName = email, Email = email, Nom = "Manager" };
            var result = await userManager.CreateAsync(managerUser, "MANAGER@123");

            if (!result.Succeeded)
            {
                foreach (var error in result.Errors)
                    Console.WriteLine($"Erreur création Manager {email} : {error.Description}");
                continue;
            }
        }

        if (!await userManager.IsInRoleAsync(managerUser, "MANAGER"))
        {
            var roleResult = await userManager.AddToRoleAsync(managerUser, "MANAGER");
            if (!roleResult.Succeeded)
            {
                foreach (var error in roleResult.Errors)
                    Console.WriteLine($"Erreur attribution rôle MANAGER pour {email} : {error.Description}");
            }
        }
    }
}
// --- Fin partie création des rôles et comptes ---

app.UseHttpsRedirection();
app.UseStaticFiles();
app.UseRouting();

app.UseAuthentication(); // Obligatoire pour Identity
app.UseAuthorization();

app.MapRazorPages();

app.MapControllerRoute(
    name: "default",
    pattern: "{controller=Home}/{action=Index}/{id?}");

app.Run();
